package com.example.c001apk.compose.util

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.os.Build.VERSION.SDK_INT
import android.os.Environment
import android.provider.MediaStore
import android.webkit.MimeTypeMap
import com.example.c001apk.compose.R
import com.example.c001apk.compose.c001Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.Locale


/**
 * Created by bggRGjQaUbCoE on 2024/6/7
 */
object ImageDownloadUtil {

    private val downloadScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val downloadSemaphore = Semaphore(permits = 3)
    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(c001Application.apiCookies)
            .build()
    }

    enum class SaveOutcome {
        SAVED,
        ALREADY_EXISTS,
        FAILED,
    }

    fun saveImagesInBackground(
        context: Context,
        urls: List<String>,
        userAgent: String?,
    ) {
        if (urls.isEmpty()) return
        val appContext = context.applicationContext
        if (urls.size > 1) {
            appContext.makeToast("开始后台保存 ${urls.size} 张图片")
        }
        downloadScope.launch {
            val outcomes = urls.map { url ->
                async {
                    downloadSemaphore.withPermit {
                        saveSingleImage(appContext, url, userAgent)
                    }
                }
            }.awaitAll()

            val savedCount = outcomes.count { it == SaveOutcome.SAVED }
            val existsCount = outcomes.count { it == SaveOutcome.ALREADY_EXISTS }
            val failedCount = outcomes.count { it == SaveOutcome.FAILED }
            val message = when {
                urls.size == 1 -> when (outcomes.first()) {
                    SaveOutcome.SAVED -> "保存图片成功"
                    SaveOutcome.ALREADY_EXISTS -> "文件已存在"
                    SaveOutcome.FAILED -> "保存图片失败"
                }
                failedCount == 0 && existsCount == 0 -> "已保存全部 $savedCount 张图片"
                failedCount == 0 && savedCount == 0 -> "图片已全部存在"
                failedCount == 0 -> "已保存 $savedCount 张，跳过 $existsCount 张已存在"
                savedCount > 0 -> "已保存 $savedCount 张，$failedCount 张失败"
                else -> "保存图片失败"
            }
            withContext(Dispatchers.Main) {
                appContext.makeToast(message)
            }
        }
    }

    fun shareImageInBackground(
        context: Context,
        imageUrl: String,
        userAgent: String?,
    ) {
        val appContext = context.applicationContext
        val fileName = resolveFileName(imageUrl)
        downloadScope.launch {
            val shareDir = File(appContext.externalCacheDir, "imageShare").apply { mkdirs() }
            val shareFile = File(shareDir, fileName)
            val ready = if (shareFile.isFile && shareFile.length() > 0L) {
                true
            } else {
                val cached = MojitoOkHttpImageLoader.findCachedFile(appContext, imageUrl)
                if (cached != null) {
                    runCatching { cached.copyTo(shareFile, overwrite = true); true }.getOrDefault(false)
                } else {
                    downloadToFile(imageUrl, shareFile, userAgent) != null
                }
            }
            MojitoOkHttpImageLoader.trimDirectoryLru(shareDir, 15L * 1024L * 1024L)
            withContext(Dispatchers.Main) {
                if (ready) {
                    ImageShowUtil.shareImage(context, shareFile, null)
                } else {
                    appContext.makeToast("图片分享准备失败")
                }
            }
        }
    }

    suspend fun saveMotionPhoto(
        context: Context,
        source: File,
        fileName: String,
    ): Boolean = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        if (!source.isFile) return@withContext false
        if (SDK_INT >= 29) {
            saveMotionPhotoAboveQ(appContext, source, fileName)
        } else {
            saveMotionPhotoBelowQ(appContext, source, fileName)
        }
    }

    suspend fun downloadImage(
        context: Context,
        imageUrl: String,
        fileName: String,
        isEnd: Boolean,
        isShare: Boolean = false,
        userAgent: String?,
    ) {
        if (isShare) {
            shareImageInBackground(context, imageUrl, userAgent)
            return
        }
        val appContext = context.applicationContext
        downloadScope.launch {
            val outcome = saveSingleImage(appContext, imageUrl, userAgent, fileName)
            if (isEnd || outcome == SaveOutcome.FAILED) {
                val msg = when (outcome) {
                    SaveOutcome.SAVED -> "保存图片成功"
                    SaveOutcome.ALREADY_EXISTS -> "文件已存在"
                    SaveOutcome.FAILED -> "保存图片失败"
                }
                withContext(Dispatchers.Main) {
                    appContext.makeToast(msg)
                }
            }
        }
    }

    private suspend fun saveSingleImage(
        appContext: Context,
        imageUrl: String,
        userAgent: String?,
        explicitFileName: String? = null,
    ): SaveOutcome = withContext(Dispatchers.IO) {
        val fileName = explicitFileName ?: resolveFileName(imageUrl)
        if (isAlreadySaved(appContext, fileName)) {
            return@withContext SaveOutcome.ALREADY_EXISTS
        }

        // Reuse already downloaded image from Mojito disk cache without redundant network transfer.
        val cachedFile = MojitoOkHttpImageLoader.findCachedFile(appContext, imageUrl)
        if (cachedFile != null) {
            val mimeType = guessMimeType(fileName, null)
            val saved = saveFileToGallery(appContext, cachedFile, fileName, mimeType)
            return@withContext if (saved) SaveOutcome.SAVED else SaveOutcome.FAILED
        }

        val tempDir = File(appContext.cacheDir, "image-download-tmp").apply { mkdirs() }
        val tempFile = File.createTempFile("dl_", ".tmp", tempDir)
        try {
            val contentType = downloadToFile(imageUrl, tempFile, userAgent)
                ?: return@withContext SaveOutcome.FAILED
            val mimeType = guessMimeType(fileName, contentType)
            val saved = saveFileToGallery(appContext, tempFile, fileName, mimeType)
            if (saved) SaveOutcome.SAVED else SaveOutcome.FAILED
        } finally {
            tempFile.delete()
        }
    }

    private fun isAlreadySaved(appContext: Context, fileName: String): Boolean {
        val appDir = appContext.getString(R.string.app_name)
        val file = if (SDK_INT >= 29) {
            File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                "$appDir/$fileName",
            )
        } else {
            File(Environment.getExternalStorageDirectory(), "$appDir/$fileName")
        }
        return file.exists() && file.length() > 0L
    }

    private fun saveFileToGallery(
        appContext: Context,
        source: File,
        fileName: String,
        mimeType: String,
    ): Boolean {
        return if (SDK_INT >= 29) {
            saveStreamAboveQ(appContext, source, fileName, mimeType)
        } else {
            saveFileBelowQ(appContext, source, fileName, mimeType)
        }
    }

    private fun saveStreamAboveQ(
        appContext: Context,
        source: File,
        fileName: String,
        mimeType: String,
    ): Boolean {
        val resolver = appContext.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.DESCRIPTION, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, mimeType)
            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES + "/${appContext.getString(R.string.app_name)}/"
            )
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            ?: return false
        return try {
            resolver.openOutputStream(uri, "w")?.use { output ->
                source.inputStream().use { input -> input.copyTo(output) }
                output.flush()
            } ?: error("Unable to open gallery destination")
            resolver.update(
                uri,
                ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) },
                null,
                null,
            )
            true
        } catch (e: Exception) {
            e.printStackTrace()
            resolver.delete(uri, null, null)
            false
        }
    }

    private fun saveFileBelowQ(
        appContext: Context,
        source: File,
        fileName: String,
        mimeType: String,
    ): Boolean = try {
        val directory = File(
            Environment.getExternalStorageDirectory(),
            appContext.getString(R.string.app_name),
        ).apply { mkdirs() }
        val destination = File(directory, fileName)
        source.copyTo(destination, overwrite = true)
        MediaScannerConnection.scanFile(
            appContext,
            arrayOf(destination.absolutePath),
            arrayOf(mimeType),
            null,
        )
        true
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }

    private fun saveMotionPhotoAboveQ(
        context: Context,
        source: File,
        fileName: String,
    ): Boolean {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES + "/${context.getString(R.string.app_name)}/"
            )
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: return false
        return try {
            resolver.openOutputStream(uri, "w")?.use { output ->
                source.inputStream().use { input -> input.copyTo(output) }
            } ?: error("Unable to open motion photo destination")
            resolver.update(
                uri,
                ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) },
                null,
                null,
            )
            true
        } catch (error: Exception) {
            error.printStackTrace()
            resolver.delete(uri, null, null)
            false
        }
    }

    private fun saveMotionPhotoBelowQ(
        context: Context,
        source: File,
        fileName: String,
    ): Boolean = try {
        val directory = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
            context.getString(R.string.app_name),
        ).apply { mkdirs() }
        val destination = File(directory, fileName)
        source.copyTo(destination, overwrite = true)
        MediaScannerConnection.scanFile(
            context,
            arrayOf(destination.absolutePath),
            arrayOf("image/jpeg"),
            null,
        )
        true
    } catch (error: Exception) {
        error.printStackTrace()
        false
    }

    private fun downloadToFile(
        imageUrl: String,
        destination: File,
        userAgent: String?,
    ): String? {
        return try {
            val requestBuilder = Request.Builder().url(imageUrl)
            if (!userAgent.isNullOrBlank()) {
                requestBuilder.header("User-Agent", userAgent)
            }
            httpClient.newCall(requestBuilder.build()).execute().use { response ->
                if (!response.isSuccessful) return null
                val body = response.body ?: return null
                body.byteStream().use { input: InputStream ->
                    FileOutputStream(destination).use { output ->
                        input.copyTo(output)
                        output.flush()
                    }
                }
                if (destination.length() <= 0L) return null
                response.header("Content-Type")?.substringBefore(';')?.trim() ?: "image/jpeg"
            }
        } catch (e: Exception) {
            e.printStackTrace()
            destination.delete()
            null
        }
    }

    private fun resolveFileName(url: String): String {
        val clean = url.substringBefore('?').substringBefore('#')
        val raw = clean.substringAfterLast('/', "")
        return if (raw.isNotBlank()) raw else "coolapk_${System.currentTimeMillis()}.jpg"
    }

    private fun guessMimeType(fileName: String, responseContentType: String?): String {
        if (!responseContentType.isNullOrBlank() && responseContentType.startsWith("image/", ignoreCase = true)) {
            return responseContentType.lowercase(Locale.US)
        }
        val ext = fileName.substringAfterLast('.', "").lowercase(Locale.US)
        return when (ext) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "gif" -> "image/gif"
            "webp" -> "image/webp"
            "heic" -> "image/heic"
            "heif" -> "image/heif"
            else -> MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "image/jpeg"
        }
    }
}
