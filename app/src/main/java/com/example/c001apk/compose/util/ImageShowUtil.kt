package com.example.c001apk.compose.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build.VERSION.SDK_INT
import android.os.Environment
import android.util.Log
import android.view.View
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.isVisible
import androidx.fragment.app.FragmentActivity
import com.example.c001apk.compose.BuildConfig
import com.example.c001apk.compose.R
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.constant.Constants.SUFFIX_THUMBNAIL
import com.example.c001apk.compose.view.CircleIndexIndicator
import com.example.c001apk.compose.view.NineGridImageView
import com.example.c001apk.media.HdrMojitoActivityCoverLoader
import com.example.c001apk.media.LivePhotoVideoUrlResolver
import com.example.c001apk.media.MojitoMediaImageFactory
import com.example.c001apk.media.MojitoMediaPlaybackSession
import com.example.c001apk.media.RichMediaHint
import com.example.c001apk.media.coolApkRichMediaHint
import com.example.c001apk.media.mayContainCoolApkRichMedia
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.mikaelzero.mojito.Mojito
import net.mikaelzero.mojito.MojitoBuilder
import net.mikaelzero.mojito.ext.mojito
import net.mikaelzero.mojito.impl.DefaultPercentProgress
import net.mikaelzero.mojito.impl.DefaultTargetFragmentCover
import net.mikaelzero.mojito.impl.SimpleMojitoViewCallback
import net.mikaelzero.mojito.interfaces.ImageViewLoadFactory
import net.mikaelzero.mojito.loader.ContentLoader
import java.io.File

object ImageShowUtil {

    @Volatile
    private var livePhotoVideoUrlResolver: LivePhotoVideoUrlResolver? =
        CoolApkLivePhotoVideoUrlResolver

    fun setLivePhotoVideoUrlResolver(resolver: LivePhotoVideoUrlResolver?) {
        livePhotoVideoUrlResolver = resolver
    }

    fun startBigImgView(
        nineGridView: NineGridImageView,
        imageView: ImageView,
        urlList: List<String>,
        position: Int,
        cookie: String? = null,
        userAgent: String? = null,
    ) {
        val originList = urlList.map {
            if (it.contains(SUFFIX_THUMBNAIL)) it.replace(SUFFIX_THUMBNAIL, EMPTY_STRING).http2https
            else it.http2https
        }
        val autoLoadOriginal = shouldAutoLoadTarget()
        val thumbnailList = urlList.mapIndexed { index, url ->
            if (autoLoadOriginal || !originList[index].mayContainCoolApkRichMedia()) url.http2https
            else originList[index]
        }
        Mojito.start(imageView.context) {
            urls(thumbnailList, originList)
            val mediaFactories = enableRichMedia(
                urls = originList,
                previewUrls = thumbnailList,
            )
            position(position)
            progressLoader {
                DefaultPercentProgress()
            }
            if (urlList.size != 1)
                setIndicator(CircleIndexIndicator())
            views(nineGridView.getImageViews().toTypedArray())
            exitTopClipPx(nineGridView.exitTopClipPx)
            autoLoadTarget(autoLoadOriginal)
            if (!autoLoadOriginal && thumbnailList.indices.any { thumbnailList[it] != originList[it] }) {
                fragmentCoverLoader {
                    DefaultTargetFragmentCover()
                }
            }
            setOnMojitoListener(
                object : SimpleMojitoViewCallback() {
                    override fun onStartAnim(position: Int) {
                        nineGridView.getImageViewAt(position)?.apply {
                            postDelayed({
                                this.isVisible = false
                            }, 120)
                        }
                    }

                    override fun onMojitoViewFinish(pagePosition: Int) {
                        nineGridView.getImageViews().forEach {
                            it.isVisible = true
                        }
                    }

                    override fun onViewPageSelected(position: Int) {
                        nineGridView.getImageViews().forEachIndexed { index, imageView ->
                            imageView.isVisible = position != index
                        }
                    }

                    override fun onLongClick(
                        fragmentActivity: FragmentActivity?,
                        view: View,
                        x: Float,
                        y: Float,
                        position: Int
                    ) {
                        if (BuildConfig.DEBUG) {
                            Log.d(
                                "MojitoLongPress",
                                "ImageShowUtil onLongClick pos=$position x=$x y=$y activity=${fragmentActivity != null}"
                            )
                        }
                        if (fragmentActivity != null) {
                            showSaveImgDialog(
                                fragmentActivity,
                                originList[position],
                                originList,
                                userAgent,
                                mediaFactories[position],
                            )
                        } else {
                            if (BuildConfig.DEBUG) {
                                Log.i("Mojito", "fragmentActivity is null, skip save image")
                            }
                        }
                    }
                },
            )
        }

    }

    fun startBigImgViewSimple(
        context: Context,
        urlList: List<String>,
        cookie: String? = null,
        userAgent: String? = null,
        originBounds: androidx.compose.ui.geometry.Rect? = null,
    ) {
        val originList = urlList.map {
            if (it.contains(SUFFIX_THUMBNAIL)) it.replace(SUFFIX_THUMBNAIL, EMPTY_STRING).http2https
            else it.http2https
        }
        val autoLoadOriginal = shouldAutoLoadTarget()
        val thumbnailList = urlList.mapIndexed { index, url ->
            when {
                !autoLoadOriginal && originList[index].mayContainCoolApkRichMedia() -> originList[index]
                url.contains(SUFFIX_THUMBNAIL) -> url.http2https
                else -> originList[index]
            }
        }
        val hasDistinctThumbnails = thumbnailList.indices.any { thumbnailList[it] != originList[it] }
        Mojito.start(context) {
            if (hasDistinctThumbnails) {
                urls(thumbnailList, originList)
            } else {
                urls(originList)
            }
            if (originBounds != null && originBounds.width > 1f && originBounds.height > 1f) {
                viewParams(
                    listOf(
                        net.mikaelzero.mojito.bean.ViewParams().apply {
                            left = originBounds.left.toInt()
                            top = originBounds.top.toInt()
                            width = originBounds.width.toInt()
                            height = originBounds.height.toInt()
                        }
                    )
                )
            }
            val mediaFactories = enableRichMedia(
                urls = originList,
                previewUrls = if (hasDistinctThumbnails) thumbnailList else null,
            )
            autoLoadTarget(autoLoadOriginal || !hasDistinctThumbnails)
            if (!autoLoadOriginal && hasDistinctThumbnails) {
                fragmentCoverLoader {
                    DefaultTargetFragmentCover()
                }
            }
            progressLoader {
                DefaultPercentProgress()
            }
            if (urlList.size > 1)
                setIndicator(CircleIndexIndicator())
            setOnMojitoListener(object : SimpleMojitoViewCallback() {
                override fun onLongClick(
                    fragmentActivity: FragmentActivity?,
                    view: View,
                    x: Float,
                    y: Float,
                    position: Int
                ) {
                    if (BuildConfig.DEBUG) {
                        Log.d(
                            "MojitoLongPress",
                            "ImageShowUtilSimple onLongClick pos=$position x=$x y=$y activity=${fragmentActivity != null}"
                        )
                    }
                    if (fragmentActivity != null) {
                        showSaveImgDialog(
                            fragmentActivity,
                            originList[position],
                            originList,
                            userAgent,
                            mediaFactories[position],
                        )
                    } else {
                        if (BuildConfig.DEBUG) {
                            Log.i("Mojito", "fragmentActivity is null, skip save image")
                        }
                    }
                }
            })
        }
    }

    fun startBigImgViewSimple(
        imageView: ImageView,
        url: String,
        cookie: String? = null,
        userAgent: String? = null,
        exitTopClipPx: Int = 0,
    ) {
        imageView.mojito(
            url = url,
            builder = {
                val mediaFactories = enableRichMedia(
                    urls = listOf(url),
                )
                exitTopClipPx(exitTopClipPx)
                progressLoader {
                    DefaultPercentProgress()
                }
                setOnMojitoListener(object : SimpleMojitoViewCallback() {
                    override fun onLongClick(
                    fragmentActivity: FragmentActivity?,
                    view: View,
                    x: Float,
                    y: Float,
                    position: Int
                ) {
                        if (BuildConfig.DEBUG) {
                            Log.d(
                                "MojitoLongPress",
                                "ImageShowUtilSingle onLongClick pos=$position x=$x y=$y activity=${fragmentActivity != null}"
                            )
                        }
                        if (fragmentActivity != null) {
                            showSaveImgDialog(
                                fragmentActivity,
                                url,
                                null,
                                userAgent,
                                mediaFactories[position],
                            )
                        } else {
                            if (BuildConfig.DEBUG) {
                                Log.i("Mojito", "fragmentActivity is null, skip save image")
                            }
                        }
                    }
                })
            },
        )
    }

    private fun showSaveImgDialog(
        context: Context,
        url: String,
        urlList: List<String>?,
        userAgent: String?,
        mediaFactory: MojitoMediaImageFactory?,
    ) {
        val actions = saveDialogActions(mediaFactory)
        com.example.c001apk.compose.ui.component.design.showAppDialog(
            context, "图片操作", actions = emptyList(), choices = actions.map { action ->
                com.example.c001apk.compose.ui.component.design.DialogAction(action.title) {
                    handleSaveDialogAction(context, url, urlList, userAgent, mediaFactory, action)
                }
            },
        )
    }

    private fun handleSaveDialogAction(
        context: Context,
        url: String,
        urlList: List<String>?,
        userAgent: String?,
        mediaFactory: MojitoMediaImageFactory?,
        action: SaveImageAction,
    ) {
        when (action) {
            SaveImageAction.SAVE_IMAGE -> {
                if (mediaFactory?.supportsLivePhotoExport == true) {
                    saveLivePhoto(context, url, mediaFactory, fallbackUserAgent = userAgent)
                } else {
                    ImageDownloadUtil.saveImagesInBackground(
                        context = context,
                        urls = listOf(url),
                        userAgent = userAgent,
                    )
                }
            }

            SaveImageAction.SAVE_ALL -> ImageDownloadUtil.saveImagesInBackground(
                context = context,
                urls = if (urlList.isNullOrEmpty()) listOf(url) else urlList,
                userAgent = userAgent,
            )

            SaveImageAction.SHARE -> ImageDownloadUtil.shareImageInBackground(
                context = context,
                imageUrl = url,
                userAgent = userAgent,
            )

            SaveImageAction.COPY_URL -> context.copyText(url)
        }
    }

    private fun saveDialogActions(mediaFactory: MojitoMediaImageFactory?): List<SaveImageAction> =
        listOf(
            SaveImageAction.SAVE_IMAGE,
            SaveImageAction.SAVE_ALL,
            SaveImageAction.SHARE,
            SaveImageAction.COPY_URL,
        )

    private fun saveLivePhoto(
        context: Context,
        url: String,
        mediaFactory: MojitoMediaImageFactory?,
        fallbackUserAgent: String? = null,
    ) {
        val appContext = context.applicationContext
        if (mediaFactory == null) {
            ImageDownloadUtil.saveImagesInBackground(appContext, listOf(url), fallbackUserAgent)
            return
        }
        val exportDirectory = File(appContext.cacheDir, "live-photo-export").apply { mkdirs() }
        val fileName = "MVIMG_${System.currentTimeMillis()}.jpg"
        val exportFile = File(exportDirectory, fileName)
        val started = mediaFactory.exportLivePhoto(exportFile) { result ->
            result.fold(
                onSuccess = { source ->
                    CoroutineScope(Dispatchers.IO).launch {
                        val saved = ImageDownloadUtil.saveMotionPhoto(appContext, source, fileName)
                        source.delete()
                        withContext(Dispatchers.Main) {
                            appContext.makeToast(
                                if (saved) "保存实况图片成功" else "保存实况图片失败"
                            )
                        }
                    }
                },
                onFailure = { error ->
                    Log.w("MotionPhotoExport", "Unable to export $url", error)
                    exportFile.delete()
                    // Fall back to saving the static original image if external video cannot be packaged.
                    ImageDownloadUtil.saveImagesInBackground(appContext, listOf(url), fallbackUserAgent)
                },
            )
        }
        if (!started) {
            appContext.makeToast("实况图片尚未加载完成")
        }
    }

    private fun getFileProvider(context: Context, file: File): Uri {
        val authority = context.packageName + ".fileprovider"
        return FileProvider.getUriForFile(context, authority, file)
    }

    fun shareImage(context: Context, file: File, title: String?) {
        try {
            val contentUri = getFileProvider(context, file)
            val intent = Intent(Intent.ACTION_SEND)
            intent.type = "image/*"
            intent.putExtra(Intent.EXTRA_STREAM, contentUri)
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            ContextCompat.startActivity(context, Intent.createChooser(intent, title), null)
        } catch (e: ActivityNotFoundException) {
            context.makeToast("failed to share image")
            e.printStackTrace()
        }
    }

    fun getImageLp(url: String): Pair<Int, Int> {
        var imgWidth = 1
        var imgHeight = 1
        val at = url.lastIndexOf("@")
        val x = url.lastIndexOf("x")
        val dot = url.lastIndexOf(".")
        if (at != -1 && x != -1 && dot != -1) {
            imgWidth = url.substring(at + 1, x).toInt()
            imgHeight = url.substring(x + 1, dot).toInt()
        }
        return Pair(imgWidth, imgHeight)
    }

    private fun MojitoBuilder.enableRichMedia(
        urls: List<String>,
        previewUrls: List<String>? = null,
    ): MutableMap<Int, MojitoMediaImageFactory> {
        predictiveBackPreview(CookieUtil.predictiveBack)
        val mediaFactories = mutableMapOf<Int, MojitoMediaImageFactory>()
        val mediaHints = urls.map(String::coolApkRichMediaHint)
        val richMediaPositions = urls.indices
            .filterTo(mutableSetOf()) { mediaHints[it] != RichMediaHint.NONE }
        if (urls.any { it.contains("-uhdr", ignoreCase = true) || it.contains("-xhdr", ignoreCase = true) }) {
            preferHdrColorMode(true)
        }
        val gifPositions = urls.indices
            .filterTo(mutableSetOf()) { urls[it].isGifUrl }
        if (richMediaPositions.isEmpty() && gifPositions.isEmpty()) return mediaFactories

        val defaultFactory = Mojito.imageViewFactory() ?: return mediaFactories
        val gifFactories = mutableMapOf<Int, ImageViewLoadFactory>()
        val playbackSession = MojitoMediaPlaybackSession()
        multiContentLoader(
            providerLoader = { position ->
                when (position) {
                    in richMediaPositions -> mediaFactories.getOrPut(position) {
                        MojitoMediaImageFactory(
                            delegate = defaultFactory,
                            imageUrl = urls[position],
                            previewUrl = previewUrls?.getOrNull(position),
                            videoUrlResolver = livePhotoVideoUrlResolver,
                            mediaHint = mediaHints[position],
                            playbackSession = playbackSession,
                            pagePosition = position,
                            deferMediaBindingUntilTarget = previewUrls
                                ?.getOrNull(position)
                                ?.let { it != urls[position] } == true,
                        )
                    }
                    in gifPositions -> gifFactories.getOrPut(position) {
                        SingleBindGifImageFactory(defaultFactory)
                    }
                    else -> defaultFactory
                }
            },
            providerEnableTargetLoad = { position -> position !in gifPositions },
        )
        if (richMediaPositions.isNotEmpty()) {
            setActivityCoverLoader(HdrMojitoActivityCoverLoader(playbackSession))
        }
        return mediaFactories
    }

    private class SingleBindGifImageFactory(
        private val delegate: ImageViewLoadFactory,
    ) : ImageViewLoadFactory {
        private var boundFileKey: String? = null

        override fun loadSillContent(view: View, uri: Uri) {
            val file = uri.path?.let(::File)
            val fileKey = file?.let { "${it.absolutePath}:${it.length()}" }
            if (fileKey != null && fileKey == boundFileKey) return

            boundFileKey = fileKey
            delegate.loadSillContent(view, uri)
        }

        override fun loadContentFail(view: View, @DrawableRes drawableResId: Int) {
            delegate.loadContentFail(view, drawableResId)
        }

        override fun newContentLoader(): ContentLoader {
            boundFileKey = null
            return delegate.newContentLoader()
        }
    }

    private fun shouldAutoLoadTarget(): Boolean = when (CookieUtil.imageQuality) {
        0 -> NetWorkUtil.isWifiConnected()
        1 -> true
        else -> false
    }

    private enum class SaveImageAction(val title: String) {
        SAVE_IMAGE("保存图片"),
        SAVE_ALL("保存全部图片"),
        SHARE("图片分享"),
        COPY_URL("复制图片地址"),
    }

}
