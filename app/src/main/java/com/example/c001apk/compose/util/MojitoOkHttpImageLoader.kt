package com.example.c001apk.compose.util

import android.content.Context
import android.net.Uri
import net.mikaelzero.mojito.loader.ImageLoader
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread

class MojitoOkHttpImageLoader(context: Context) : ImageLoader {

    private val client = OkHttpClient.Builder()
        .addInterceptor(com.example.c001apk.compose.c001Application.apiCookies)
        .build()

    private val callMap = ConcurrentHashMap<Int, Call>()
    private val cacheDir = File(context.applicationContext.cacheDir, CACHE_DIR_NAME).apply { mkdirs() }
    private val cachePublishLock = Any()
    private val trimScheduled = AtomicBoolean(false)

    override fun loadImage(
        requestId: Int,
        uri: Uri,
        onlyRetrieveFromCache: Boolean,
        callback: ImageLoader.Callback
    ) {
        val scheme = uri.scheme?.lowercase()
        val isNetwork = scheme == "http" || scheme == "https"
        val cacheFile = resolveCacheFile(cacheDir, uri)

        if (!isNetwork) {
            val localFile = if (scheme == "file") File(uri.path ?: "") else cacheFile
            if (localFile.exists()) {
                callback.onSuccess(localFile)
            } else {
                callback.onFail(IOException("file not found"))
            }
            callback.onFinish()
            return
        }

        if (onlyRetrieveFromCache) {
            if (cacheFile.exists() && cacheFile.length() > 0L) {
                touchFile(cacheFile)
                callback.onSuccess(cacheFile)
            } else {
                callback.onFail(IOException("cache miss"))
            }
            callback.onFinish()
            return
        }

        if (cacheFile.exists()) {
            if (cacheFile.length() > 0L) {
                touchFile(cacheFile)
                callback.onSuccess(cacheFile)
                callback.onFinish()
                return
            } else {
                cacheFile.delete()
            }
        }

        if (!cacheDir.exists()) {
            cacheDir.mkdirs()
        }

        // Only notify loading start when a network fetch is actually required.
        callback.onStart()
        val request = Request.Builder().url(uri.toString()).build()
        val call = client.newCall(request)
        callMap[requestId] = call
        thread(name = "mojito-loader-$requestId") {
            var tempFile: File? = null
            try {
                call.execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IOException("http ${response.code}")
                    }
                    val body = response.body ?: throw IOException("empty body")
                    val total = body.contentLength().coerceAtLeast(0L)
                    tempFile = File.createTempFile("${cacheFile.name}.", ".tmp", cacheDir)
                    var current = 0L
                    var lastReportedProgress = -1
                    var lastEmitTimeMs = 0L
                    body.byteStream().use { input ->
                        FileOutputStream(tempFile).use { output ->
                            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                            var read: Int
                            while (input.read(buffer).also { read = it } != -1) {
                                output.write(buffer, 0, read)
                                current += read
                                if (total > 0L) {
                                    val progress = ((current * 100L) / total).toInt().coerceIn(0, 100)
                                    val now = android.os.SystemClock.uptimeMillis()
                                    if (progress != lastReportedProgress && (progress >= 100 || now - lastEmitTimeMs >= 32L)) {
                                        lastReportedProgress = progress
                                        lastEmitTimeMs = now
                                        callback.onProgress(progress)
                                    }
                                }
                            }
                            output.flush()
                        }
                    }
                    if (total > 0L && current != total) {
                        throw IOException("incomplete response: expected $total bytes, received $current")
                    }
                    synchronized(cachePublishLock) {
                        if (cacheFile.exists() && cacheFile.length() > 0L) {
                            tempFile.delete()
                        } else {
                            if (cacheFile.exists()) {
                                cacheFile.delete()
                            }
                            if (!tempFile.renameTo(cacheFile)) {
                                throw IOException("cache rename failed")
                            }
                        }
                        touchFile(cacheFile)
                    }
                    scheduleCacheTrim()
                    callback.onSuccess(cacheFile)
                }
            } catch (e: Exception) {
                if (e !is IOException && e.cause is IOException) {
                    callback.onFail(e.cause as IOException)
                } else {
                    callback.onFail(e)
                }
            } finally {
                tempFile?.delete()
                callback.onFinish()
                callMap.remove(requestId)
            }
        }
    }

    override fun prefetch(uri: Uri) {
        loadImage(uri.hashCode(), uri, false, object : ImageLoader.Callback {
            override fun onStart() {}
            override fun onProgress(progress: Int) {}
            override fun onFinish() {}
            override fun onSuccess(image: File) {}
            override fun onFail(error: Exception) {}
        })
    }

    override fun cancel(requestId: Int) {
        callMap.remove(requestId)?.cancel()
    }

    override fun cancelAll() {
        callMap.values.forEach { it.cancel() }
        callMap.clear()
    }

    override fun cleanCache() {
        cacheDir.listFiles()?.forEach { it.delete() }
    }

    private fun scheduleCacheTrim() {
        if (!trimScheduled.compareAndSet(false, true)) return
        trimExecutor.execute {
            try {
                trimDirectoryLru(cacheDir, MAX_CACHE_BYTES, TARGET_CACHE_BYTES)
            } finally {
                trimScheduled.set(false)
            }
        }
    }

    companion object {
        const val CACHE_DIR_NAME = "mojito"
        const val MAX_CACHE_BYTES = 80L * 1024L * 1024L
        private const val TARGET_CACHE_BYTES = 60L * 1024L * 1024L
        private val trimExecutor = Executors.newSingleThreadExecutor()

        fun findCachedFile(context: Context, imageUrl: String): File? {
            val dir = File(context.applicationContext.cacheDir, CACHE_DIR_NAME)
            val file = resolveCacheFile(dir, Uri.parse(imageUrl))
            return if (file.isFile && file.length() > 0L) {
                touchFile(file)
                file
            } else {
                null
            }
        }

        fun trimDirectoryLru(dir: File, maxBytes: Long, targetBytes: Long = (maxBytes * 3) / 4, maxAgeMs: Long = 0L) {
            if (!dir.isDirectory) return
            val now = System.currentTimeMillis()
            val files = dir.listFiles()?.filter { it.isFile }?.toMutableList() ?: return
            // Remove leftover partial temp files older than 5 minutes.
            val staleTempCutoff = now - 5L * 60L * 1000L
            files.removeAll { file ->
                val isTemp = file.name.endsWith(".tmp") || file.name.endsWith(".part")
                val expired = (isTemp && file.lastModified() < staleTempCutoff) ||
                    (maxAgeMs > 0L && now - file.lastModified() > maxAgeMs)
                if (expired) {
                    file.delete()
                    true
                } else {
                    false
                }
            }
            var totalBytes = files.sumOf { it.length() }
            if (totalBytes <= maxBytes) return
            files.sortBy { it.lastModified() }
            for (file in files) {
                if (totalBytes <= targetBytes) break
                val len = file.length()
                if (file.delete()) {
                    totalBytes -= len
                }
            }
        }

        private fun touchFile(file: File) {
            runCatching { file.setLastModified(System.currentTimeMillis()) }
        }

        private fun resolveCacheFile(dir: File, uri: Uri): File {
            val url = uri.toString()
            val extension = uri.lastPathSegment
                ?.substringBefore('?')
                ?.substringBefore('#')
                ?.substringAfterLast('.', "")
                ?.ifBlank { "img" }
                ?: "img"
            val name = md5(url)
            return File(dir, "$name.$extension")
        }

        private fun md5(value: String): String {
            val digest = MessageDigest.getInstance("MD5")
            val bytes = digest.digest(value.toByteArray())
            val builder = StringBuilder(bytes.size * 2)
            for (b in bytes) {
                builder.append(String.format("%02x", b))
            }
            return builder.toString()
        }
    }
}
