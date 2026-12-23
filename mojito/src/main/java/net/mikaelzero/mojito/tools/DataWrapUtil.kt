package net.mikaelzero.mojito.tools

import android.graphics.Bitmap
import net.mikaelzero.mojito.bean.ActivityConfig

/**
 * @Author:         MikaelZero
 * @CreateDate:     2020/9/24 1:22 PM
 * @Description:
 */
class DataWrapUtil {
    companion object {
        var config: ActivityConfig? = null
        private val previewBitmaps = hashMapOf<Int, Bitmap>()

        fun put(config: ActivityConfig) {
            this.config = config
        }

        fun get(): ActivityConfig? = config

        fun putPreviewBitmaps(bitmaps: Map<Int, Bitmap>) {
            previewBitmaps.clear()
            previewBitmaps.putAll(bitmaps)
        }

        fun getPreviewBitmap(position: Int): Bitmap? {
            val bitmap = previewBitmaps[position] ?: return null
            return if (bitmap.isRecycled) null else bitmap
        }

        fun remove() {
            config = null
            previewBitmaps.clear()
        }
    }
}