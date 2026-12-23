package net.mikaelzero.mojito.tools

import android.graphics.BitmapFactory
import android.os.Build
import androidx.exifinterface.media.ExifInterface
import java.util.Locale

/**
 * @Author:         MikaelZero
 * @CreateDate:     2020/6/18 1:19 PM
 * @Description:
 */
class BitmapUtil {
    companion object {

        fun shouldApplyExifRotation(mimeType: String?, sourcePath: String, outWidth: Int, outHeight: Int): Boolean {
            val lower = mimeType?.lowercase(Locale.US)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
                (lower == "image/heif" || lower == "image/heic" || lower == "image/avif")
            ) {
                return false
            }
            if (lower != null && lower != "image/jpeg" && lower != "image/webp") {
                return false
            }
            if (lower == "image/webp" && outWidth > 0 && outHeight > 0 && outWidth != outHeight) {
                runCatching {
                    val exif = ExifInterface(sourcePath)
                    var exifW = exif.getAttributeInt(ExifInterface.TAG_IMAGE_WIDTH, 0)
                    var exifH = exif.getAttributeInt(ExifInterface.TAG_IMAGE_LENGTH, 0)
                    if (exifW <= 0 || exifH <= 0) {
                        exifW = exif.getAttributeInt(ExifInterface.TAG_PIXEL_X_DIMENSION, 0)
                        exifH = exif.getAttributeInt(ExifInterface.TAG_PIXEL_Y_DIMENSION, 0)
                    }
                    if (exifW > 0 && exifH > 0 && exifW != exifH && (exifW > exifH) != (outWidth > outHeight)) {
                        return false
                    }
                }
            }
            return true
        }

        private fun getImageOrientation(sourcePath: String): Int {
            return try {
                val exifInfo = ExifInterface(sourcePath)
                exifInfo.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_UNDEFINED
                )
            } catch (ignored: Exception) {
                ExifInterface.ORIENTATION_UNDEFINED
            }
        }

        fun getAdjustSize(sourcePath: String, option: BitmapFactory.Options): Array<Int> {
            if (!shouldApplyExifRotation(option.outMimeType, sourcePath, option.outWidth, option.outHeight)) {
                return arrayOf(option.outWidth, option.outHeight)
            }
            return when (getImageOrientation(sourcePath)) {
                ExifInterface.ORIENTATION_ROTATE_90,
                ExifInterface.ORIENTATION_TRANSPOSE -> {
                    arrayOf(option.outHeight, option.outWidth)
                }
                ExifInterface.ORIENTATION_ROTATE_270,
                ExifInterface.ORIENTATION_TRANSVERSE -> {
                    arrayOf(option.outHeight, option.outWidth)
                }
                else -> {
                    arrayOf(option.outWidth, option.outHeight)
                }
            }
        }
    }
}