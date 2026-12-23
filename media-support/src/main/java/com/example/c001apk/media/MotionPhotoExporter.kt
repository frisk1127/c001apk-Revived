package com.example.c001apk.media

import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.StringReader
import java.io.StringWriter
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.OutputKeys
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult
import org.xml.sax.InputSource

internal object MotionPhotoExporter {

    fun export(
        sourceImage: File,
        video: File?,
        destination: File,
        presentationTimestampUs: Long?,
    ): File {
        require(sourceImage.isFile) { "Motion photo source image is unavailable" }
        destination.parentFile?.mkdirs()
        val staging = File(destination.parentFile, "${destination.name}.part")
        if (staging.exists()) staging.delete()

        try {
            val sourceInfo = MotionPhotoParser.parse(sourceImage, expectMotionPhoto = true)
            sourceImage.copyTo(staging, overwrite = true)
            if (sourceInfo.embeddedVideoLength == null) {
                val motionVideo = requireNotNull(video?.takeIf { it.isFile && isMp4(it) }) {
                    "Motion photo video is unavailable"
                }
                updateMotionPhotoXmp(
                    image = staging,
                    videoLength = motionVideo.length(),
                    presentationTimestampUs = presentationTimestampUs ?: 0L,
                )
                ensureXiaomiMotionPhotoExif(staging)
                FileOutputStream(staging, true).use { output ->
                    motionVideo.inputStream().use { input -> input.copyTo(output) }
                }
            } else {
                // Ensure embedded motion photos from other vendors also carry standard V2 XMP and Xiaomi EXIF tag 0x8897.
                updateMotionPhotoXmp(
                    image = staging,
                    videoLength = sourceInfo.embeddedVideoLength,
                    presentationTimestampUs = sourceInfo.presentationTimestampUs ?: presentationTimestampUs ?: 0L,
                )
                ensureXiaomiMotionPhotoExif(staging)
            }

            val exportedInfo = MotionPhotoParser.parse(staging, expectMotionPhoto = true)
            check(exportedInfo.embeddedVideoLength != null) {
                "Exported file does not contain a readable motion photo video"
            }
            if (destination.exists()) check(destination.delete())
            if (!staging.renameTo(destination)) {
                staging.copyTo(destination, overwrite = true)
                check(staging.delete())
            }
            return destination
        } catch (error: Throwable) {
            staging.delete()
            throw error
        }
    }

    private fun updateMotionPhotoXmp(
        image: File,
        videoLength: Long,
        presentationTimestampUs: Long,
    ) {
        val document = readStandardXmp(image)
            ?.takeIf(String::isNotBlank)
            ?.let(::parseDocument)
            ?: newDocument()
        val rdf = document.findOrCreateRdf()
        val description = rdf.findMotionDescription() ?: document.createElementNS(
            RDF_NAMESPACE,
            "rdf:Description",
        ).also(rdf::appendChild)

        description.declareNamespace("GCamera", GCAMERA_NAMESPACE)
        description.declareNamespace("Container", CONTAINER_NAMESPACE)
        description.declareNamespace("Item", ITEM_NAMESPACE)
        if (!description.hasAttributeNS(RDF_NAMESPACE, "about")) {
            description.setAttributeNS(RDF_NAMESPACE, "rdf:about", "")
        }
        description.setAttributeNS(GCAMERA_NAMESPACE, "GCamera:MotionPhoto", "1")
        description.setAttributeNS(GCAMERA_NAMESPACE, "GCamera:MotionPhotoVersion", "1")
        description.setAttributeNS(
            GCAMERA_NAMESPACE,
            "GCamera:MotionPhotoPresentationTimestampUs",
            presentationTimestampUs.toString(),
        )
        // Remove legacy V1 MicroVideo attributes so Motion Photo V2 / UltraHDR parsers (HyperOS Gallery, MT Manager) do not conflict.
        description.removeAttributeNS(GCAMERA_NAMESPACE, "MicroVideo")
        description.removeAttributeNS(GCAMERA_NAMESPACE, "MicroVideoVersion")
        description.removeAttributeNS(GCAMERA_NAMESPACE, "MicroVideoOffset")

        updateMotionPhotoDirectory(document, description, videoLength)
        writeStandardXmp(image, serialize(document))
    }

    private fun updateMotionPhotoDirectory(
        document: Document,
        description: Element,
        videoLength: Long,
    ) {
        val existingDirectory = document.getElementsByTagNameNS(CONTAINER_NAMESPACE, "Directory")
            .item(0) as? Element
        if (existingDirectory == null) {
            description.appendChild(document.createMotionPhotoDirectory(videoLength))
            return
        }
        val seq = existingDirectory.getElementsByTagNameNS(RDF_NAMESPACE, "Seq")
            .item(0) as? Element
            ?: document.createElementNS(RDF_NAMESPACE, "rdf:Seq").also(existingDirectory::appendChild)

        var hasPrimary = false
        val items = seq.getElementsByTagNameNS(RDF_NAMESPACE, "li")
        val toRemove = mutableListOf<Element>()
        for (i in 0 until items.length) {
            val li = items.item(i) as? Element ?: continue
            val item = li.getElementsByTagNameNS(CONTAINER_NAMESPACE, "Item").item(0) as? Element ?: continue
            val semantic = item.getAttributeNS(ITEM_NAMESPACE, "Semantic")
            val mime = item.getAttributeNS(ITEM_NAMESPACE, "Mime")
            if (semantic.equals("Primary", ignoreCase = true)) {
                hasPrimary = true
                // Per Motion Photo V2 / UltraHDR spec, Primary omits Item:Length.
                item.removeAttributeNS(ITEM_NAMESPACE, "Length")
            } else if (semantic.equals("MotionPhoto", ignoreCase = true) || mime.equals("video/mp4", ignoreCase = true)) {
                toRemove += li
            }
        }
        toRemove.forEach { it.parentNode?.removeChild(it) }
        if (!hasPrimary) {
            val primary = document.createPrimaryItem()
            val firstChild = seq.firstChild
            if (firstChild != null) seq.insertBefore(primary, firstChild) else seq.appendChild(primary)
        }
        seq.appendChild(document.createMotionPhotoItem("video/mp4", "MotionPhoto", videoLength))
    }

    private fun readStandardXmp(image: File): String? =
        DataInputStream(BufferedInputStream(image.inputStream())).use { input ->
            require(input.readUnsignedShort() == JPEG_SOI) { "Source is not a JPEG image" }
            while (true) {
                val marker = readMarker(input)
                if (marker == JPEG_SOS || marker == JPEG_EOI) return@use null
                if (marker.isStandaloneJpegMarker()) continue
                val data = readSegment(input)
                if (marker == JPEG_APP1 && data.startsWith(XMP_HEADER)) {
                    return@use String(
                        data,
                        XMP_HEADER.size,
                        data.size - XMP_HEADER.size,
                        Charsets.UTF_8,
                    ).trimEnd('\u0000')
                }
            }
            null
        }

    private fun writeStandardXmp(image: File, xmp: String) {
        val xmpData = XMP_HEADER + xmp.toByteArray(Charsets.UTF_8)
        require(xmpData.size + 2 <= 0xffff) { "Motion photo XMP packet is too large" }
        val rewritten = File(image.parentFile, "${image.name}.xmp")
        if (rewritten.exists()) rewritten.delete()

        try {
            DataInputStream(BufferedInputStream(image.inputStream())).use { input ->
                DataOutputStream(BufferedOutputStream(rewritten.outputStream())).use { output ->
                    require(input.readUnsignedShort() == JPEG_SOI) { "Source is not a JPEG image" }
                    output.writeShort(JPEG_SOI)
                    var replaced = false
                    while (true) {
                        val marker = readMarker(input)
                        if (marker == JPEG_SOS) {
                            if (!replaced) writeXmpSegment(output, xmpData)
                            output.writeByte(JPEG_MARKER_PREFIX)
                            output.writeByte(marker)
                            val scanHeader = readSegment(input)
                            output.writeShort(scanHeader.size + 2)
                            output.write(scanHeader)
                            input.copyTo(output)
                            break
                        }
                        if (marker == JPEG_EOI) {
                            if (!replaced) writeXmpSegment(output, xmpData)
                            output.writeByte(JPEG_MARKER_PREFIX)
                            output.writeByte(marker)
                            input.copyTo(output)
                            break
                        }

                        output.writeByte(JPEG_MARKER_PREFIX)
                        output.writeByte(marker)
                        if (marker.isStandaloneJpegMarker()) continue
                        val data = readSegment(input)
                        if (marker == JPEG_APP1 && data.startsWith(XMP_HEADER) && !replaced) {
                            output.writeShort(xmpData.size + 2)
                            output.write(xmpData)
                            replaced = true
                        } else {
                            output.writeShort(data.size + 2)
                            output.write(data)
                        }
                    }
                }
            }
            check(image.delete())
            check(rewritten.renameTo(image))
        } catch (error: Throwable) {
            rewritten.delete()
            throw error
        }
    }

    private fun readMarker(input: DataInputStream): Int {
        require(input.readUnsignedByte() == JPEG_MARKER_PREFIX) { "Invalid JPEG marker" }
        var marker = input.readUnsignedByte()
        while (marker == JPEG_MARKER_PREFIX) marker = input.readUnsignedByte()
        require(marker != 0) { "Unexpected stuffed JPEG marker before image data" }
        return marker
    }

    private fun readSegment(input: DataInputStream): ByteArray {
        val length = input.readUnsignedShort()
        require(length >= 2) { "Invalid JPEG segment length" }
        return ByteArray(length - 2).also(input::readFully)
    }

    private fun writeXmpSegment(output: DataOutputStream, xmpData: ByteArray) {
        output.writeByte(JPEG_MARKER_PREFIX)
        output.writeByte(JPEG_APP1)
        output.writeShort(xmpData.size + 2)
        output.write(xmpData)
    }

    private fun ByteArray.startsWith(prefix: ByteArray): Boolean =
        size >= prefix.size && prefix.indices.all { this[it] == prefix[it] }

    private fun Int.isStandaloneJpegMarker(): Boolean =
        this == 0x01 || this in 0xd0..0xd8

    private fun parseDocument(xmp: String): Document {
        require(!xmp.contains("<!DOCTYPE", ignoreCase = true)) {
            "Motion photo XMP must not contain a document type declaration"
        }
        return documentBuilderFactory()
            .newDocumentBuilder()
            .parse(InputSource(StringReader(xmp)))
    }

    private fun newDocument(): Document = documentBuilderFactory()
        .newDocumentBuilder()
        .newDocument()
        .apply {
            val xmpMeta = createElementNS(XMP_META_NAMESPACE, "x:xmpmeta").apply {
                declareNamespace("x", XMP_META_NAMESPACE)
            }
            appendChild(xmpMeta)
            xmpMeta.appendChild(createElementNS(RDF_NAMESPACE, "rdf:RDF").apply {
                declareNamespace("rdf", RDF_NAMESPACE)
            })
        }

    private fun documentBuilderFactory(): DocumentBuilderFactory =
        DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = true
            isExpandEntityReferences = false
            runCatching {
                setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            }
        }

    private fun Document.findOrCreateRdf(): Element {
        val existing = getElementsByTagNameNS(RDF_NAMESPACE, "RDF")
            .item(0) as? Element
        if (existing != null) return existing
        val root = documentElement ?: createElementNS(XMP_META_NAMESPACE, "x:xmpmeta").also {
            it.declareNamespace("x", XMP_META_NAMESPACE)
            appendChild(it)
        }
        return createElementNS(RDF_NAMESPACE, "rdf:RDF").also {
            it.declareNamespace("rdf", RDF_NAMESPACE)
            root.appendChild(it)
        }
    }

    private fun Element.findMotionDescription(): Element? {
        val descriptions = getElementsByTagNameNS(RDF_NAMESPACE, "Description")
        for (index in 0 until descriptions.length) {
            val description = descriptions.item(index) as? Element ?: continue
            if (description.hasAttributeNS(GCAMERA_NAMESPACE, "MotionPhoto") ||
                description.hasAttributeNS(GCAMERA_NAMESPACE, "MicroVideo")
            ) {
                return description
            }
        }
        return descriptions.item(0) as? Element
    }

    private fun Document.createMotionPhotoDirectory(videoLength: Long): Element {
        val directory = createElementNS(CONTAINER_NAMESPACE, "Container:Directory")
        val sequence = createElementNS(RDF_NAMESPACE, "rdf:Seq")
        directory.appendChild(sequence)
        sequence.appendChild(createPrimaryItem())
        sequence.appendChild(createMotionPhotoItem("video/mp4", "MotionPhoto", videoLength))
        return directory
    }

    private fun Document.createPrimaryItem(): Element =
        createElementNS(RDF_NAMESPACE, "rdf:li").apply {
            setAttributeNS(RDF_NAMESPACE, "rdf:parseType", "Resource")
            appendChild(createElementNS(CONTAINER_NAMESPACE, "Container:Item").apply {
                setAttributeNS(ITEM_NAMESPACE, "Item:Mime", "image/jpeg")
                setAttributeNS(ITEM_NAMESPACE, "Item:Semantic", "Primary")
            })
        }

    private fun Document.createMotionPhotoItem(
        mime: String,
        semantic: String,
        length: Long,
    ): Element = createElementNS(RDF_NAMESPACE, "rdf:li").apply {
        setAttributeNS(RDF_NAMESPACE, "rdf:parseType", "Resource")
        appendChild(createElementNS(CONTAINER_NAMESPACE, "Container:Item").apply {
            setAttributeNS(ITEM_NAMESPACE, "Item:Mime", mime)
            setAttributeNS(ITEM_NAMESPACE, "Item:Semantic", semantic)
            setAttributeNS(ITEM_NAMESPACE, "Item:Length", length.toString())
            setAttributeNS(ITEM_NAMESPACE, "Item:Padding", "0")
        })
    }

    /**
     * Ensures Xiaomi HyperOS Gallery's Motion Photo EXIF flag (ExifIFD tag 0x8897, BYTE = 1)
     * is present while preserving all existing EXIF/GPS/MakerNote offsets intact.
     */
    private fun ensureXiaomiMotionPhotoExif(image: File) {
        val rewritten = File(image.parentFile, "${image.name}.exif")
        if (rewritten.exists()) rewritten.delete()
        try {
            var changed = false
            DataInputStream(BufferedInputStream(image.inputStream())).use { input ->
                DataOutputStream(BufferedOutputStream(rewritten.outputStream())).use { output ->
                    require(input.readUnsignedShort() == JPEG_SOI) { "Source is not a JPEG image" }
                    output.writeShort(JPEG_SOI)
                    var handledExif = false
                    while (true) {
                        val marker = readMarker(input)
                        if (marker == JPEG_SOS || marker == JPEG_EOI) {
                            if (!handledExif) {
                                val minimalExif = EXIF_HEADER + buildMinimalXiaomiExifTiff()
                                writeApp1Segment(output, minimalExif)
                                handledExif = true
                                changed = true
                            }
                            output.writeByte(JPEG_MARKER_PREFIX)
                            output.writeByte(marker)
                            if (marker == JPEG_SOS) {
                                val scanHeader = readSegment(input)
                                output.writeShort(scanHeader.size + 2)
                                output.write(scanHeader)
                            }
                            input.copyTo(output)
                            break
                        }
                        if (marker.isStandaloneJpegMarker()) {
                            output.writeByte(JPEG_MARKER_PREFIX)
                            output.writeByte(marker)
                            continue
                        }
                        val data = readSegment(input)
                        if (marker == JPEG_APP1 && data.startsWith(EXIF_HEADER) && !handledExif) {
                            handledExif = true
                            val tiff = data.copyOfRange(EXIF_HEADER.size, data.size)
                            val updatedTiff = patchTiffWithXiaomiMotionTag(tiff)
                            if (updatedTiff != null && EXIF_HEADER.size + updatedTiff.size + 2 <= 0xffff) {
                                writeApp1Segment(output, EXIF_HEADER + updatedTiff)
                                changed = true
                            } else {
                                writeApp1Segment(output, data)
                            }
                        } else {
                            output.writeByte(JPEG_MARKER_PREFIX)
                            output.writeByte(marker)
                            output.writeShort(data.size + 2)
                            output.write(data)
                        }
                    }
                }
            }
            if (changed) {
                check(image.delete())
                check(rewritten.renameTo(image))
            } else {
                rewritten.delete()
            }
        } catch (error: Throwable) {
            rewritten.delete()
            // Never fail export if an unusual EXIF layout cannot be patched; XMP alone still remains valid.
        }
    }

    private fun writeApp1Segment(output: DataOutputStream, payload: ByteArray) {
        output.writeByte(JPEG_MARKER_PREFIX)
        output.writeByte(JPEG_APP1)
        output.writeShort(payload.size + 2)
        output.write(payload)
    }

    private fun buildMinimalXiaomiExifTiff(): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        // Big-endian TIFF header ("MM", 42, IFD0 offset = 8)
        out.write(byteArrayOf('M'.code.toByte(), 'M'.code.toByte(), 0x00, 0x2a, 0x00, 0x00, 0x00, 0x08))
        // IFD0: 1 entry (0x8769 ExifIFD, LONG, count=1, value=26), next IFD = 0
        writeU16(out, 1, littleEndian = false)
        writeU16(out, EXIF_TAG_EXIF_IFD, littleEndian = false)
        writeU16(out, 4, littleEndian = false)
        writeU32(out, 1, littleEndian = false)
        writeU32(out, 26, littleEndian = false)
        writeU32(out, 0, littleEndian = false)
        // ExifIFD at offset 26: 1 entry (0x8897 XiaomiMotionPhoto, BYTE, count=1, value=1), next IFD = 0
        writeU16(out, 1, littleEndian = false)
        writeU16(out, EXIF_TAG_XIAOMI_MOTION_PHOTO, littleEndian = false)
        writeU16(out, 1, littleEndian = false)
        writeU32(out, 1, littleEndian = false)
        out.write(byteArrayOf(0x01, 0x00, 0x00, 0x00))
        writeU32(out, 0, littleEndian = false)
        return out.toByteArray()
    }

    private fun patchTiffWithXiaomiMotionTag(tiff: ByteArray): ByteArray? {
        if (tiff.size < 8) return null
        val littleEndian = when {
            tiff[0] == 'I'.code.toByte() && tiff[1] == 'I'.code.toByte() -> true
            tiff[0] == 'M'.code.toByte() && tiff[1] == 'M'.code.toByte() -> false
            else -> return null
        }
        if (readU16(tiff, 2, littleEndian) != 42) return null
        val ifd0Offset = readU32(tiff, 4, littleEndian)
        if (ifd0Offset < 8 || ifd0Offset + 2 > tiff.size) return null
        val ifd0Count = readU16(tiff, ifd0Offset, littleEndian)
        val ifd0EntriesEnd = ifd0Offset + 2 + ifd0Count * 12
        if (ifd0EntriesEnd + 4 > tiff.size) return null

        var exifPtrEntryOffset = -1
        var exifIfdOffset = -1
        for (i in 0 until ifd0Count) {
            val entryOff = ifd0Offset + 2 + i * 12
            val tag = readU16(tiff, entryOff, littleEndian)
            if (tag == EXIF_TAG_EXIF_IFD) {
                exifPtrEntryOffset = entryOff
                exifIfdOffset = readU32(tiff, entryOff + 8, littleEndian)
                break
            }
        }

        val newEntry = ByteArray(12).apply {
            putU16(this, 0, EXIF_TAG_XIAOMI_MOTION_PHOTO, littleEndian)
            putU16(this, 2, 1, littleEndian) // BYTE
            putU32(this, 4, 1, littleEndian) // count = 1
            this[8] = 1
        }

        if (exifPtrEntryOffset >= 0 && exifIfdOffset >= 8 && exifIfdOffset + 2 <= tiff.size) {
            val exifCount = readU16(tiff, exifIfdOffset, littleEndian)
            val exifEnd = exifIfdOffset + 2 + exifCount * 12
            if (exifEnd + 4 > tiff.size) return null
            val existingEntries = mutableListOf<Pair<Int, ByteArray>>()
            for (i in 0 until exifCount) {
                val off = exifIfdOffset + 2 + i * 12
                val tag = readU16(tiff, off, littleEndian)
                if (tag == EXIF_TAG_XIAOMI_MOTION_PHOTO) return null // Already present.
                existingEntries += tag to tiff.copyOfRange(off, off + 12)
            }
            val nextExifIfd = readU32(tiff, exifEnd, littleEndian)
            existingEntries += EXIF_TAG_XIAOMI_MOTION_PHOTO to newEntry
            existingEntries.sortBy { it.first }

            val paddedLen = (tiff.size + 1) and 1.inv()
            val out = java.io.ByteArrayOutputStream(paddedLen + 2 + existingEntries.size * 12 + 4)
            val mutableBase = tiff.copyOf(paddedLen)
            putU32(mutableBase, exifPtrEntryOffset + 8, paddedLen, littleEndian)
            out.write(mutableBase)
            writeU16(out, existingEntries.size, littleEndian)
            existingEntries.forEach { out.write(it.second) }
            writeU32(out, nextExifIfd, littleEndian)
            return out.toByteArray()
        }

        // IFD0 has no ExifIFD pointer yet: relocate IFD0 and append a fresh ExifIFD at the end.
        val ifd0Entries = mutableListOf<Pair<Int, ByteArray>>()
        for (i in 0 until ifd0Count) {
            val off = ifd0Offset + 2 + i * 12
            ifd0Entries += readU16(tiff, off, littleEndian) to tiff.copyOfRange(off, off + 12)
        }
        val nextIfd0 = readU32(tiff, ifd0EntriesEnd, littleEndian)
        val newIfd0Offset = (tiff.size + 1) and 1.inv()
        val newExifIfdOffset = newIfd0Offset + 2 + (ifd0Entries.size + 1) * 12 + 4
        val exifPtrEntry = ByteArray(12).apply {
            putU16(this, 0, EXIF_TAG_EXIF_IFD, littleEndian)
            putU16(this, 2, 4, littleEndian) // LONG
            putU32(this, 4, 1, littleEndian)
            putU32(this, 8, newExifIfdOffset, littleEndian)
        }
        ifd0Entries += EXIF_TAG_EXIF_IFD to exifPtrEntry
        ifd0Entries.sortBy { it.first }

        val mutableBase = tiff.copyOf(newIfd0Offset)
        putU32(mutableBase, 4, newIfd0Offset, littleEndian)
        val out = java.io.ByteArrayOutputStream(newExifIfdOffset + 2 + 12 + 4)
        out.write(mutableBase)
        writeU16(out, ifd0Entries.size, littleEndian)
        ifd0Entries.forEach { out.write(it.second) }
        writeU32(out, nextIfd0, littleEndian)
        writeU16(out, 1, littleEndian)
        out.write(newEntry)
        writeU32(out, 0, littleEndian)
        return out.toByteArray()
    }

    private fun readU16(buf: ByteArray, off: Int, le: Boolean): Int =
        if (le) (buf[off].toInt() and 0xff) or ((buf[off + 1].toInt() and 0xff) shl 8)
        else ((buf[off].toInt() and 0xff) shl 8) or (buf[off + 1].toInt() and 0xff)

    private fun readU32(buf: ByteArray, off: Int, le: Boolean): Int =
        if (le) (buf[off].toInt() and 0xff) or ((buf[off + 1].toInt() and 0xff) shl 8) or
            ((buf[off + 2].toInt() and 0xff) shl 16) or ((buf[off + 3].toInt() and 0xff) shl 24)
        else ((buf[off].toInt() and 0xff) shl 24) or ((buf[off + 1].toInt() and 0xff) shl 16) or
            ((buf[off + 2].toInt() and 0xff) shl 8) or (buf[off + 3].toInt() and 0xff)

    private fun putU16(buf: ByteArray, off: Int, value: Int, le: Boolean) {
        if (le) {
            buf[off] = (value and 0xff).toByte()
            buf[off + 1] = ((value ushr 8) and 0xff).toByte()
        } else {
            buf[off] = ((value ushr 8) and 0xff).toByte()
            buf[off + 1] = (value and 0xff).toByte()
        }
    }

    private fun putU32(buf: ByteArray, off: Int, value: Int, le: Boolean) {
        if (le) {
            buf[off] = (value and 0xff).toByte()
            buf[off + 1] = ((value ushr 8) and 0xff).toByte()
            buf[off + 2] = ((value ushr 16) and 0xff).toByte()
            buf[off + 3] = ((value ushr 24) and 0xff).toByte()
        } else {
            buf[off] = ((value ushr 24) and 0xff).toByte()
            buf[off + 1] = ((value ushr 16) and 0xff).toByte()
            buf[off + 2] = ((value ushr 8) and 0xff).toByte()
            buf[off + 3] = (value and 0xff).toByte()
        }
    }

    private fun writeU16(out: java.io.ByteArrayOutputStream, value: Int, littleEndian: Boolean) {
        val b = ByteArray(2)
        putU16(b, 0, value, littleEndian)
        out.write(b)
    }

    private fun writeU32(out: java.io.ByteArrayOutputStream, value: Int, littleEndian: Boolean) {
        val b = ByteArray(4)
        putU32(b, 0, value, littleEndian)
        out.write(b)
    }

    private fun Element.declareNamespace(prefix: String, namespace: String) {
        setAttributeNS(XMLConstants.XMLNS_ATTRIBUTE_NS_URI, "xmlns:$prefix", namespace)
    }

    private fun serialize(document: Document): String {
        val writer = StringWriter()
        TransformerFactory.newInstance().newTransformer().apply {
            setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes")
            setOutputProperty(OutputKeys.ENCODING, "UTF-8")
            setOutputProperty(OutputKeys.INDENT, "no")
        }.transform(DOMSource(document), StreamResult(writer))
        return writer.toString()
    }

    private fun isMp4(file: File): Boolean = runCatching {
        file.inputStream().use { input ->
            val header = ByteArray(8)
            input.read(header) == header.size &&
                header.copyOfRange(4, 8).contentEquals("ftyp".toByteArray(Charsets.US_ASCII))
        }
    }.getOrDefault(false)

    private const val XMP_META_NAMESPACE = "adobe:ns:meta/"
    private const val RDF_NAMESPACE = "http://www.w3.org/1999/02/22-rdf-syntax-ns#"
    private const val GCAMERA_NAMESPACE = "http://ns.google.com/photos/1.0/camera/"
    private const val CONTAINER_NAMESPACE = "http://ns.google.com/photos/1.0/container/"
    private const val ITEM_NAMESPACE = "http://ns.google.com/photos/1.0/container/item/"
    private const val JPEG_MARKER_PREFIX = 0xff
    private const val JPEG_SOI = 0xffd8
    private const val JPEG_APP1 = 0xe1
    private const val JPEG_SOS = 0xda
    private const val JPEG_EOI = 0xd9
    private const val EXIF_TAG_EXIF_IFD = 0x8769
    private const val EXIF_TAG_XIAOMI_MOTION_PHOTO = 0x8897
    private val XMP_HEADER = "http://ns.adobe.com/xap/1.0/\u0000".toByteArray(Charsets.US_ASCII)
    private val EXIF_HEADER = "Exif\u0000\u0000".toByteArray(Charsets.US_ASCII)
}
