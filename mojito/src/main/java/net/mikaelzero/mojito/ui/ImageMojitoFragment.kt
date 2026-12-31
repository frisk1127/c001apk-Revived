package net.mikaelzero.mojito.ui

import android.content.res.Configuration
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.os.BundleCompat
import androidx.fragment.app.Fragment
import com.gyf.immersionbar.ImmersionBar
import net.mikaelzero.mojito.Mojito.Companion.imageLoader
import net.mikaelzero.mojito.Mojito.Companion.imageViewFactory
import net.mikaelzero.mojito.Mojito.Companion.mojitoConfig
import net.mikaelzero.mojito.MojitoView
import net.mikaelzero.mojito.bean.FragmentConfig
import net.mikaelzero.mojito.databinding.FragmentImageBinding
import net.mikaelzero.mojito.interfaces.IMojitoFragment
import net.mikaelzero.mojito.interfaces.IProgress
import net.mikaelzero.mojito.interfaces.ImageViewLoadFactory
import net.mikaelzero.mojito.interfaces.OnMojitoViewCallback
import net.mikaelzero.mojito.loader.ContentLoader
import net.mikaelzero.mojito.loader.DefaultImageCallback
import net.mikaelzero.mojito.loader.FragmentCoverLoader
import net.mikaelzero.mojito.loader.ImageLoader
import net.mikaelzero.mojito.loader.OnLongTapCallback
import net.mikaelzero.mojito.loader.OnTapCallback
import net.mikaelzero.mojito.tools.BitmapUtil
import net.mikaelzero.mojito.tools.DataWrapUtil
import net.mikaelzero.mojito.tools.MojitoConstant
import net.mikaelzero.mojito.tools.ScreenUtils
import java.io.File


class ImageMojitoFragment : Fragment(), IMojitoFragment, OnMojitoViewCallback {
    private var _binding: FragmentImageBinding? = null
    private val binding get() = _binding!!
    lateinit var fragmentConfig: FragmentConfig
    private var showView: View? = null
    private var mImageLoader: ImageLoader? = null
    private var mViewLoadFactory: ImageViewLoadFactory? = null
    private var contentLoader: ContentLoader? = null
    private var mainHandler = Handler(Looper.getMainLooper())
    private var iProgress: IProgress? = null
    private var fragmentCoverLoader: FragmentCoverLoader? = null
    private var lastLongPressTime: Long = 0L
    private val tempLocation = IntArray(2)
    private var isTargetLoadStarted = false
    private var isTargetLoaded = false
    private var hasLoadedDiskFile = false
    private var isEnterAnimRunning = false
    private var hasVisibleContent = false
    private var pendingImageFile: File? = null
    private var pendingResetSize = false
    private var deferredNetworkUrl: String? = null
    private var deferredNeedHandleTarget = false
    private var deferredIsTargetRequest = false

    private inline fun runOnMainSync(crossinline action: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            if (!isDetached && context != null && _binding != null) {
                action()
            }
        } else {
            mainHandler.post {
                if (!isDetached && context != null && _binding != null) {
                    action()
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentImageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (context == null || activity == null) {
            return
        }
        if (arguments != null) {
            fragmentConfig = BundleCompat.getParcelable(
                requireArguments(),
                MojitoConstant.KEY_FRAGMENT_PARAMS,
                FragmentConfig::class.java
            )!!
        }
        mImageLoader = imageLoader()
        mViewLoadFactory = if (ImageMojitoActivity.multiContentLoader != null) {
            ImageMojitoActivity.multiContentLoader?.providerLoader(fragmentConfig.position)
        } else {
            imageViewFactory()
        }
        fragmentCoverLoader = ImageMojitoActivity.fragmentCoverLoader?.providerInstance()
        binding.imageCoverLayout.removeAllViews()
        val fragmentCoverAttachView = fragmentCoverLoader?.attach(
            this,
            fragmentConfig.targetUrl == null || fragmentConfig.autoLoadTarget
        )
        if (fragmentCoverAttachView != null) {
            binding.imageCoverLayout.visibility = View.VISIBLE
            binding.imageCoverLayout.addView(fragmentCoverAttachView)
        } else {
            binding.imageCoverLayout.visibility = View.GONE
        }

        iProgress = ImageMojitoActivity.progressLoader?.providerInstance()
        iProgress?.attach(fragmentConfig.position, binding.loadingLayout)
        contentLoader = mViewLoadFactory?.newContentLoader()

        binding.mojitoView.setBackgroundAlpha(
            if (ImageMojitoActivity.hasShowedAnimMap[fragmentConfig.position] == true) 1f else if (fragmentConfig.showImmediately) 1f else 0f
        )
        binding.mojitoView.setOnMojitoViewCallback(this)
        binding.mojitoView.setContentLoader(
            contentLoader,
            fragmentConfig.originUrl,
            fragmentConfig.targetUrl
        )
        showView = contentLoader?.providerRealView()
        contentLoader?.onTapCallback(object : OnTapCallback {
            override fun onTap(view: View, x: Float, y: Float) {
                backToMin()
                ImageMojitoActivity.onMojitoListener?.onClick(view, x, y, fragmentConfig.position)
            }
        })
        binding.loadingLayout.setOnClickListener {
            backToMin()
            ImageMojitoActivity.onMojitoListener?.onClick(view, 0f, 0f, fragmentConfig.position)
        }
        contentLoader?.onLongTapCallback(object : OnLongTapCallback {
            override fun onLongTap(view: View, x: Float, y: Float) {
                if (!binding.mojitoView.isDrag) {
                    val now = android.os.SystemClock.uptimeMillis()
                    if (now - lastLongPressTime < 500L) {
                        return
                    }
                    lastLongPressTime = now
                    ImageMojitoActivity.lastGlobalLongPressTime = lastLongPressTime
                    ImageMojitoActivity.onMojitoListener?.onLongClick(
                        activity,
                        view,
                        x,
                        y,
                        fragmentConfig.position
                    )
                }
            }
        })

        binding.imageCoverLayout.setOnTouchListener { layoutView, event ->
            val targetView =
                layoutView.findViewById<View>(net.mikaelzero.mojito.R.id.seeTargetImageTv)
            if (targetView != null && targetView.visibility == View.VISIBLE &&
                isPointInsideView(targetView, event)
            ) {
                if (event.actionMasked == MotionEvent.ACTION_UP) {
                    targetView.performClick()
                }
                return@setOnTouchListener true
            }
            val forwarded = MotionEvent.obtain(event)
            val handled = binding.mojitoView.dispatchTouchEvent(forwarded)
            forwarded.recycle()
            handled
        }
        binding.loadingLayout.setOnTouchListener { _, event ->
            val forwarded = MotionEvent.obtain(event)
            val handled = binding.mojitoView.dispatchTouchEvent(forwarded)
            forwarded.recycle()
            handled
        }

        loadImage()
    }

    private fun loadImage() {
        val previewBitmap = DataWrapUtil.getPreviewBitmap(fragmentConfig.position)
        val hasPreviewBitmap = previewBitmap != null && !previewBitmap.isRecycled
        if (hasPreviewBitmap) {
            (showView as? ImageView)?.setImageBitmap(previewBitmap)
            hasVisibleContent = true
        }
        val targetEnable = if (ImageMojitoActivity.multiContentLoader == null) {
            true
        } else {
            ImageMojitoActivity.multiContentLoader?.providerEnableTargetLoad(fragmentConfig.position)
                ?: false
        }
        val targetUrl = fragmentConfig.targetUrl
        val hasDistinctTarget = !targetUrl.isNullOrEmpty() && targetUrl != fragmentConfig.originUrl
        // If HD target is already cached locally, load it directly to avoid thumbnail->HD flash.
        if (fragmentConfig.autoLoadTarget && targetEnable && hasDistinctTarget) {
            mImageLoader?.loadImage(showView.hashCode(), Uri.parse(targetUrl), true, object : DefaultImageCallback() {
                override fun onSuccess(image: File) {
                    runOnMainSync {
                        isTargetLoaded = true
                        hasLoadedDiskFile = true
                        fragmentCoverLoader?.imageCacheHandle(isCache = true, hasTargetUrl = true)
                        val realSizes = getRealSizeFromFile(image)
                        val previewMismatch = isPreviewAspectMismatched(previewBitmap, realSizes[0], realSizes[1])
                        if (!hasVisibleContent || previewMismatch) {
                            applyImageFileNow(image, resetSize = false)
                            startAnim(realSizes[0], realSizes[1])
                        } else {
                            startAnim(realSizes[0], realSizes[1])
                            applyOrDeferImageFile(image, resetSize = false)
                        }
                    }
                }

                override fun onFail(error: Exception) {
                    runOnMainSync {
                        loadOriginOrFallback(previewBitmap, hasPreviewBitmap, targetEnable)
                    }
                }
            })
            return
        }
        loadOriginOrFallback(previewBitmap, hasPreviewBitmap, targetEnable)
    }

    private fun loadOriginOrFallback(
        previewBitmap: android.graphics.Bitmap?,
        hasPreviewBitmap: Boolean,
        targetEnable: Boolean,
    ) {
        val isFile: Boolean = File(fragmentConfig.originUrl).isFile
        val uri = if (isFile) {
            Uri.fromFile(File(fragmentConfig.originUrl))
        } else {
            Uri.parse(fragmentConfig.originUrl)
        }
        mImageLoader?.loadImage(showView.hashCode(), uri, !isFile, object : DefaultImageCallback() {
            override fun onSuccess(image: File) {
                runOnMainSync {
                    hasLoadedDiskFile = true
                    if (fragmentConfig.originUrl == fragmentConfig.targetUrl) {
                        isTargetLoaded = true
                    }
                    val realSizes = getRealSizeFromFile(image)
                    val previewMismatch = isPreviewAspectMismatched(previewBitmap, realSizes[0], realSizes[1])
                    if (!hasVisibleContent || previewMismatch) {
                        applyImageFileNow(image, resetSize = false)
                        startAnim(realSizes[0], realSizes[1])
                    } else {
                        startAnim(realSizes[0], realSizes[1])
                        applyOrDeferImageFile(image, resetSize = false)
                    }
                }
            }

            override fun onFail(error: Exception) {
                runOnMainSync {
                    val urlDims = parseUrlDimensions(fragmentConfig.targetUrl)
                        ?: parseUrlDimensions(fragmentConfig.originUrl)
                    val rawW: Int
                    val rawH: Int
                    when {
                        urlDims != null -> {
                            rawW = urlDims.first
                            rawH = urlDims.second
                        }
                        hasPreviewBitmap && previewBitmap != null -> {
                            rawW = previewBitmap.width
                            rawH = previewBitmap.height
                        }
                        else -> {
                            rawW = ScreenUtils.getScreenWidth(context)
                            rawH = ScreenUtils.getScreenHeight(context)
                        }
                    }
                    val isLong = contentLoader?.isLongImage(rawW, rawH) == true
                    val initialWidth = if (isLong) ScreenUtils.getScreenWidth(context) else rawW
                    val initialHeight = if (isLong) ScreenUtils.getScreenHeight(context) else rawH
                    if (!isLong && shouldUseFitCenterDuringEnter(previewBitmap, initialWidth, initialHeight)) {
                        (showView as? ImageView)?.scaleType = ImageView.ScaleType.FIT_CENTER
                    }
                    // When thumbnail pixels are already displayed from source view and auto-original is enabled,
                    // fetch the target original directly after entering fullscreen to avoid any enter-time flash.
                    val directTargetUrl = if (hasPreviewBitmap && fragmentConfig.autoLoadTarget &&
                        targetEnable && !fragmentConfig.targetUrl.isNullOrEmpty()
                    ) {
                        fragmentConfig.targetUrl!!
                    } else {
                        fragmentConfig.originUrl
                    }
                    startAnim(
                        initialWidth,
                        initialHeight,
                        originLoadFail = true,
                        needLoadImageUrl = directTargetUrl,
                        directTarget = directTargetUrl == fragmentConfig.targetUrl && directTargetUrl != fragmentConfig.originUrl,
                        hasPreviewBitmap = hasPreviewBitmap,
                    )
                }
            }
        })
    }

    private fun applyImageFileNow(image: File, resetSize: Boolean) {
        val targetView = showView ?: return
        hasVisibleContent = true
        mViewLoadFactory?.loadSillContent(targetView, Uri.fromFile(image))
        if (resetSize) {
            val realSizes = getRealSizeFromFile(image)
            binding.mojitoView.resetSize(realSizes[0], realSizes[1])
        }
    }

    private fun applyOrDeferImageFile(image: File, resetSize: Boolean) {
        if (showView == null) return
        // Avoid replacing drawable mid-enter-animation when preview pixels are already visible.
        if (isEnterAnimRunning && hasVisibleContent) {
            pendingImageFile = image
            pendingResetSize = pendingResetSize || resetSize
            return
        }
        applyImageFileNow(image, resetSize)
    }

    private fun parseUrlDimensions(url: String?): Pair<Int, Int>? {
        if (url.isNullOrEmpty()) return null
        val from = url.lastIndexOf("@")
        val middle = url.lastIndexOf("x")
        val end = url.lastIndexOf(".")
        if (from != -1 && middle > from && end > middle) {
            val parsedW = url.substring(from + 1, middle).toIntOrNull()
            val parsedH = url.substring(middle + 1, end).toIntOrNull()
            if (parsedW != null && parsedH != null && parsedW > 0 && parsedH > 0) {
                return parsedW to parsedH
            }
        }
        return null
    }

    private fun isPreviewAspectMismatched(
        previewBitmap: android.graphics.Bitmap?,
        targetW: Int,
        targetH: Int,
    ): Boolean {
        if (previewBitmap == null || previewBitmap.isRecycled) return false
        if (previewBitmap.width <= 0 || previewBitmap.height <= 0 || targetW <= 0 || targetH <= 0) return false
        val previewRatio = previewBitmap.width.toFloat() / previewBitmap.height.toFloat()
        val targetRatio = targetW.toFloat() / targetH.toFloat()
        return kotlin.math.abs(previewRatio - targetRatio) / targetRatio > 0.08f
    }

    private fun shouldUseFitCenterDuringEnter(
        previewBitmap: android.graphics.Bitmap?,
        targetW: Int,
        targetH: Int,
    ): Boolean {
        if (targetW <= 0 || targetH <= 0) return false
        val vp = fragmentConfig.viewParams
        if (vp != null && vp.getWidth() > 0 && vp.getHeight() > 0) {
            val originRatio = vp.getWidth().toFloat() / vp.getHeight().toFloat()
            val targetRatio = targetW.toFloat() / targetH.toFloat()
            if (kotlin.math.abs(originRatio - targetRatio) / targetRatio <= 0.14f) {
                return true
            }
        }
        return isPreviewAspectMismatched(previewBitmap, targetW, targetH)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        loadImage()
    }

    private fun startAnim(image: File) {
        val realSizes = getRealSizeFromFile(image)
        startAnim(realSizes[0], realSizes[1])
    }


    private fun startAnim(
        w: Int,
        h: Int,
        originLoadFail: Boolean = false,
        needLoadImageUrl: String = "",
        directTarget: Boolean = false,
        hasPreviewBitmap: Boolean = false,
    ) {
        if (!fragmentConfig.showImmediately) {
            ImageMojitoActivity.onMojitoListener?.onStartAnim(fragmentConfig.position)
        }
        val showImmediately = ImageMojitoActivity.hasShowedAnimMap[fragmentConfig.position] == true ||
            fragmentConfig.showImmediately
        isEnterAnimRunning = !showImmediately
        if (fragmentConfig.viewParams == null) {
            binding.mojitoView.showWithoutView(w, h, showImmediately)
        } else {
            binding.mojitoView.putData(
                fragmentConfig.viewParams!!.getLeft(), fragmentConfig.viewParams!!.getTop(),
                fragmentConfig.viewParams!!.getWidth(), fragmentConfig.viewParams!!.getHeight(),
                w, h,
                fragmentConfig.viewParams!!.getCornerRadius()
            )
            binding.mojitoView.show(showImmediately)
        }

        val targetEnable = if (ImageMojitoActivity.multiContentLoader == null) {
            true
        } else {
            ImageMojitoActivity.multiContentLoader?.providerEnableTargetLoad(fragmentConfig.position)
                ?: false
        }
        val needFollowupTarget = !directTarget && fragmentConfig.targetUrl != null &&
            fragmentConfig.targetUrl != fragmentConfig.originUrl && targetEnable
        val isTargetReq = directTarget || needLoadImageUrl == fragmentConfig.targetUrl

        // If we are animating into fullscreen with visible preview pixels, defer network fetches
        // until showFinish() so original image download/decoding never interrupts or flashes the transition.
        if (isEnterAnimRunning && hasPreviewBitmap) {
            if (originLoadFail && needLoadImageUrl.isNotEmpty()) {
                deferredNetworkUrl = needLoadImageUrl
                deferredNeedHandleTarget = needFollowupTarget
                deferredIsTargetRequest = isTargetReq
            }
            return
        }

        if (originLoadFail && needLoadImageUrl.isNotEmpty()) {
            if (isTargetReq) {
                isTargetLoadStarted = true
            }
            loadImageWithoutCache(
                needLoadImageUrl,
                needFollowupTarget,
                isTargetRequest = isTargetReq,
            )
        } else if (fragmentConfig.targetUrl != null &&
            fragmentConfig.targetUrl != fragmentConfig.originUrl && targetEnable
        ) {
            val immediately = if (ImageMojitoActivity.hasShowedAnimMap[fragmentConfig.position] == true) true else fragmentConfig.showImmediately
            if (immediately && !isTargetLoaded) {
                replaceImageUrl(fragmentConfig.targetUrl!!)
            }
        } else if (needLoadImageUrl.isNotEmpty()) {
            loadImageWithoutCache(needLoadImageUrl)
        }
    }


    private fun replaceImageUrl(url: String, forceLoadTarget: Boolean = false, onlyCache: Boolean? = null) {
        /**
         * forceLoadTarget 查看原图功能
         * 如果打开了自动加载原图  则隐藏查看原图
         * 如果关闭了自动加载原图:
         * 1. 需要用户点击按钮 才进行加载  forceLoadTarget 为true  强制加载目标图
         * 2. 默认进入的时候 判断是否有缓存  有的话直接加载 隐藏查看原图按钮
         */
        val onlyRetrieveFromCache: Boolean = onlyCache ?: if (forceLoadTarget) {
            !forceLoadTarget
        } else {
            !fragmentConfig.autoLoadTarget
        }
        if (!onlyRetrieveFromCache) {
            if (isTargetLoadStarted || isTargetLoaded) {
                return
            }
            isTargetLoadStarted = true
        }
        mImageLoader?.loadImage(
            showView.hashCode(),
            Uri.parse(url),
            onlyRetrieveFromCache,
            object : DefaultImageCallback() {
                override fun onStart() {
                    if (!onlyRetrieveFromCache) {
                        handleImageOnStart()
                    }
                }

                override fun onProgress(progress: Int) {
                    if (!onlyRetrieveFromCache) {
                        handleImageOnProgress(progress)
                    }
                }

                override fun onFail(error: Exception?) {
                    if (!onlyRetrieveFromCache) {
                        isTargetLoadStarted = false
                        loadImageFail(onlyRetrieveFromCache)
                    }
                }

                override fun onSuccess(image: File) {
                    mainHandler.post {
                        if (isDetached || context == null) {
                            return@post
                        }
                        isTargetLoadStarted = false
                        isTargetLoaded = true
                        handleImageOnSuccess(image)
                    }
                }
            })
    }

    /**
     *  如果图片还未加载出来  则加载图片  最后通知修改宽高
     */
    private fun loadImageWithoutCache(
        url: String,
        needHandleTarget: Boolean = false,
        isTargetRequest: Boolean = false,
    ) {
        mImageLoader?.loadImage(
            showView.hashCode(),
            Uri.parse(url),
            false,
            object : DefaultImageCallback() {
                override fun onStart() {
                    handleImageOnStart()
                }

                override fun onProgress(progress: Int) {
                    handleImageOnProgress(progress)
                }

                override fun onFail(error: Exception?) {
                    if (isTargetRequest) {
                        isTargetLoadStarted = false
                    }
                    loadImageFail(false)
                }

                override fun onSuccess(image: File) {
                    mainHandler.post {
                        if (isDetached || context == null) {
                            return@post
                        }
                        if (isTargetRequest) {
                            isTargetLoadStarted = false
                            isTargetLoaded = true
                        }
                        handleImageOnSuccess(image, resetSize = true)
                        if (needHandleTarget) {
                            replaceImageUrl(fragmentConfig.targetUrl!!)
                        }
                    }
                }
            })
    }

    private fun handleImageOnStart() {
        mainHandler.post {
            if (isDetached || context == null || _binding == null) {
                return@post
            }
            if (binding.loadingLayout.visibility != View.VISIBLE) {
                binding.loadingLayout.visibility = View.VISIBLE
            }
            iProgress?.onStart(fragmentConfig.position)
        }
    }

    private fun handleImageOnProgress(progress: Int) {
        mainHandler.post {
            if (isDetached || context == null || _binding == null) {
                return@post
            }
            if (binding.loadingLayout.visibility != View.VISIBLE) {
                binding.loadingLayout.visibility = View.VISIBLE
            }
            iProgress?.onProgress(fragmentConfig.position, progress)
        }
    }

    private fun handleImageOnSuccess(image: File, resetSize: Boolean = false) {
        iProgress?.onFinish(fragmentConfig.position)
        if (iProgress == null && binding.loadingLayout.visibility == View.VISIBLE) {
            binding.loadingLayout.visibility = View.GONE
        }
        fragmentCoverLoader?.imageCacheHandle(isCache = true, hasTargetUrl = true)
        applyOrDeferImageFile(image, resetSize = resetSize)
    }

    override fun loadTargetUrl() {
        if (fragmentConfig.targetUrl == null) {
            fragmentCoverLoader?.imageCacheHandle(isCache = false, hasTargetUrl = false)
        } else {
            replaceImageUrl(fragmentConfig.targetUrl!!, true)
        }
    }

    private fun isPointInsideView(view: View, event: MotionEvent): Boolean {
        val rect = android.graphics.Rect()
        view.getHitRect(rect)
        val x = event.x.toInt()
        val y = event.y.toInt()
        return rect.contains(x, y)
    }

    private fun getRealSizeFromFile(image: File): Array<Int> {
        val options = BitmapFactory.Options()
        options.inJustDecodeBounds = true
        BitmapFactory.decodeFile(image.absolutePath, options)
        val arr = BitmapUtil.getAdjustSize(image.path, options)
        var w = arr[0]
        var h = arr[1]
        // Trust actual EXIF-corrected file bounds; only fall back to URL @WxH if file bounds failed.
        if (w <= 0 || h <= 0) {
            parseUrlDimensions(fragmentConfig.targetUrl)?.let { (parsedW, parsedH) ->
                w = parsedW
                h = parsedH
            }
        }
        if (w <= 0 || h <= 0) {
            w = ScreenUtils.getScreenWidth(context)
            h = ScreenUtils.getScreenHeight(context)
        }
        val isLongImage = contentLoader?.isLongImage(w, h)
        if (isLongImage != null && isLongImage) {
            w = ScreenUtils.getScreenWidth(context)
            h = ScreenUtils.getScreenHeight(context)
        } else if (isEnterAnimRunning || !hasLoadedDiskFile) {
            val previewBitmap = DataWrapUtil.getPreviewBitmap(fragmentConfig.position)
            if (shouldUseFitCenterDuringEnter(previewBitmap, w, h)) {
                (showView as? ImageView)?.scaleType = ImageView.ScaleType.FIT_CENTER
            }
        }
        return arrayOf(w, h)
    }

    private fun loadImageFail(onlyRetrieveFromCache: Boolean) {
        if (!onlyRetrieveFromCache) {
            val errorDrawableResId =
                if (fragmentConfig.errorDrawableResId != 0) fragmentConfig.errorDrawableResId else mojitoConfig().errorDrawableResId()
            if (errorDrawableResId != 0) {
                mViewLoadFactory?.loadContentFail(showView!!, errorDrawableResId)
            }
        }
        mainHandler.post {
            if (isDetached || context == null) {
                return@post
            }
            if (binding.loadingLayout.visibility == View.GONE) {
                binding.loadingLayout.visibility = View.VISIBLE
            }
            iProgress?.onFailed(fragmentConfig.position)
            fragmentCoverLoader?.imageCacheHandle(isCache = false, hasTargetUrl = true)
        }
    }

    private fun postToMain(r: Runnable) {
        mainHandler.post {
            if (isDetached || context == null) {
                return@post
            }
            r.run()
        }
    }

    override fun backToMin() {
        (activity as? ImageMojitoActivity)?.beginExitIfNeeded()
        _binding?.mojitoView?.backToMin()
    }

    override fun providerContext(): Fragment {
        return this
    }

    override fun onResume() {
        contentLoader?.pageChange(false)
        super.onResume()
    }

    override fun onPause() {
        contentLoader?.pageChange(true)
        super.onPause()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        mImageLoader?.cancel(showView.hashCode())
        iProgress = null
        fragmentCoverLoader = null
        contentLoader = null
        mViewLoadFactory = null
        showView = null
        mImageLoader = null
    }

    companion object {
        fun newInstance(fragmentConfig: FragmentConfig): ImageMojitoFragment {
            val args = Bundle()
            args.putParcelable(MojitoConstant.KEY_FRAGMENT_PARAMS, fragmentConfig)
            val fragment = ImageMojitoFragment()
            fragment.arguments = args
            return fragment
        }
    }

    override fun onMojitoViewFinish() {
        ImageMojitoActivity.onMojitoListener?.onMojitoViewFinish(fragmentConfig.position)
        if (context is ImageMojitoActivity) {
            (context as ImageMojitoActivity).finishView()
        }
    }

    override fun onDrag(view: MojitoView, moveX: Float, moveY: Float) {
        ImageMojitoActivity.iIndicator?.move(moveX, moveY)
        ImageMojitoActivity.activityCoverLoader?.move(moveX, moveY)
        fragmentCoverLoader?.move(moveX, moveY)
        ImageMojitoActivity.onMojitoListener?.onDrag(view, moveX, moveY)
        (activity as? ImageMojitoActivity)?.updateStatusBarForCurrentImage()
    }

    override fun onRelease(isToMax: Boolean, isToMin: Boolean) {
        ImageMojitoActivity.iIndicator?.fingerRelease(isToMax, isToMin)
        fragmentCoverLoader?.fingerRelease(isToMax, isToMin)
        ImageMojitoActivity.activityCoverLoader?.fingerRelease(isToMax, isToMin)
        (activity as? ImageMojitoActivity)?.updateStatusBarForCurrentImage()
    }

    override fun showFinish(mojitoView: MojitoView, showImmediately: Boolean) {
        isEnterAnimRunning = false
        ImageMojitoActivity.onMojitoListener?.onShowFinish(mojitoView, showImmediately)
        val deferredFile = pendingImageFile
        val deferredReset = pendingResetSize
        pendingImageFile = null
        pendingResetSize = false
        if (deferredFile != null && showView != null) {
            hasVisibleContent = true
            hasLoadedDiskFile = true
            mViewLoadFactory?.loadSillContent(showView!!, Uri.fromFile(deferredFile))
            if (deferredReset) {
                val realSizes = getRealSizeFromFile(deferredFile)
                binding.mojitoView.resetSize(realSizes[0], realSizes[1])
            }
        }
        val deferredUrl = deferredNetworkUrl
        val needTarget = deferredNeedHandleTarget
        val isTargetReq = deferredIsTargetRequest
        deferredNetworkUrl = null
        deferredNeedHandleTarget = false
        deferredIsTargetRequest = false
        if (!showImmediately) {
            ImageMojitoActivity.hasShowedAnimMap[fragmentConfig.position] = true
        }
        if (deferredUrl != null) {
            if (isTargetReq) {
                isTargetLoadStarted = true
            }
            loadImageWithoutCache(
                url = deferredUrl,
                needHandleTarget = needTarget,
                isTargetRequest = isTargetReq,
            )
        } else if (!showImmediately) {
            val targetEnable = if (ImageMojitoActivity.multiContentLoader == null) {
                true
            } else {
                ImageMojitoActivity.multiContentLoader?.providerEnableTargetLoad(fragmentConfig.position)
                    ?: false
            }
            val hasDistinctTarget = !fragmentConfig.targetUrl.isNullOrEmpty() &&
                fragmentConfig.targetUrl != fragmentConfig.originUrl
            if (fragmentConfig.autoLoadTarget && targetEnable && hasDistinctTarget && !isTargetLoaded && !isTargetLoadStarted) {
                loadTargetUrl()
            }
        }
        view?.post { (activity as? ImageMojitoActivity)?.updateStatusBarForCurrentImage() }
    }

    override fun onLongImageMove(ratio: Float) {
        ImageMojitoActivity.onMojitoListener?.onLongImageMove(ratio)
    }

    override fun onLock(isLock: Boolean) {
        if (context is ImageMojitoActivity) {
            (context as ImageMojitoActivity).setViewPagerLock(isLock)
        }
    }

    fun hasValidBounds(): Boolean {
        val targetView = showView ?: contentLoader?.providerRealView() ?: return false
        val rect = contentLoader?.displayRect ?: return false
        if (targetView.width == 0 || targetView.height == 0) {
            return false
        }
        return rect.width() > 0f && rect.height() > 0f
    }

    fun getStatusBarOverlapInfo(): String {
        val targetView = showView ?: contentLoader?.providerRealView()
        if (targetView == null) {
            return "view=null"
        }
        val rect = contentLoader?.displayRect
        if (rect == null) {
            return "rect=null"
        }
        targetView.getLocationOnScreen(tempLocation)
        val viewTop = tempLocation[1]
        val imageTop = viewTop + rect.top
        val imageBottom = viewTop + rect.bottom
        val statusBarHeight = ImmersionBar.getStatusBarHeight(requireActivity())
        return "top=$imageTop bottom=$imageBottom height=${rect.height()} statusBar=$statusBarHeight"
    }

    fun shouldHideStatusBar(): Boolean {
        val targetView = showView ?: contentLoader?.providerRealView() ?: return false
        val rect = contentLoader?.displayRect ?: return false
        if (targetView.width == 0 || targetView.height == 0) {
            return false
        }
        targetView.getLocationOnScreen(tempLocation)
        val viewTop = tempLocation[1]
        val imageTop = viewTop + rect.top
        val imageBottom = viewTop + rect.bottom
        val statusBarHeight = ImmersionBar.getStatusBarHeight(requireActivity())
        return imageTop <= statusBarHeight && imageBottom >= statusBarHeight
    }

}
