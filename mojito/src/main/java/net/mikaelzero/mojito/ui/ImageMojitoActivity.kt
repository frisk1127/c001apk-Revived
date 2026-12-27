package net.mikaelzero.mojito.ui

import android.content.Context
import android.content.pm.ActivityInfo
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import android.view.View
import android.view.Window
import android.view.animation.PathInterpolator
import androidx.activity.BackEventCompat
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentPagerAdapter
import androidx.viewpager.widget.ViewPager
import com.gyf.immersionbar.ImmersionBar
import net.mikaelzero.mojito.BuildConfig
import net.mikaelzero.mojito.MojitoView
import net.mikaelzero.mojito.Mojito
import net.mikaelzero.mojito.bean.ActivityConfig
import net.mikaelzero.mojito.bean.FragmentConfig
import net.mikaelzero.mojito.bean.ViewPagerBean
import net.mikaelzero.mojito.bean.ViewParams
import net.mikaelzero.mojito.databinding.ActivityImageBinding
import net.mikaelzero.mojito.interfaces.ActivityCoverLoader
import net.mikaelzero.mojito.interfaces.IIndicator
import net.mikaelzero.mojito.interfaces.IMojitoActivity
import net.mikaelzero.mojito.interfaces.IMojitoFragment
import net.mikaelzero.mojito.interfaces.IProgress
import net.mikaelzero.mojito.interfaces.OnMojitoListener
import net.mikaelzero.mojito.loader.FragmentCoverLoader
import net.mikaelzero.mojito.loader.InstanceLoader
import net.mikaelzero.mojito.loader.MultiContentLoader
import net.mikaelzero.mojito.tools.DataWrapUtil
import java.lang.ref.WeakReference


class ImageMojitoActivity : AppCompatActivity(), IMojitoActivity {
    private lateinit var binding: ActivityImageBinding
    private var viewParams: List<ViewParams>? = null
    lateinit var activityConfig: ActivityConfig
    private lateinit var imageViewPagerAdapter: FragmentPagerAdapter
    val fragmentMap = hashMapOf<Int, ImageMojitoFragment?>()
    private var backHandled = false
    private var viewPagerScrollState = ViewPager.SCROLL_STATE_IDLE
    private var isStatusBarHidden = false
    private var finishPosted = false
    private var isFinishingPreview = false
    private var backStartTouchY = 0f
    private var hasPredictiveProgress = false
    private val updateStatusBarRunnable = Runnable { updateStatusBarForCurrentImage() }

    override fun onCreate(savedInstanceState: Bundle?) {
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, 0, 0)
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
        }
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (BuildConfig.DEBUG) {
            Log.d("MojitoStatusBar", "onCreate")
        }
        if (Mojito.mojitoConfig().transparentNavigationBar()) {
            ImmersionBar.with(this).transparentBar().init()
        } else {
            ImmersionBar.with(this).transparentStatusBar().init()
        }
        if (DataWrapUtil.config == null) {
            finish()
            return
        }
        activityConfig = DataWrapUtil.get()!!
        if (activityConfig.preferHdrColorMode && Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            window.colorMode = ActivityInfo.COLOR_MODE_HDR
        }
        binding = ActivityImageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.userCustomLayout.removeAllViews()
        activityCoverLoader?.apply {
            attach(this@ImageMojitoActivity)
            binding.userCustomLayout.addView(providerView())
        }
        val currentPosition = activityConfig.position
        viewParams = activityConfig.viewParams

        val viewPagerBeans = mutableListOf<ViewPagerBean>()
        if (activityConfig.originImageUrls == null) {
            finish()
            return
        }
        for (i in activityConfig.originImageUrls!!.indices) {
            var targetImageUrl: String? = null
            if (activityConfig.targetImageUrls != null) {
                if (i < activityConfig.targetImageUrls!!.size) {
                    targetImageUrl = activityConfig.targetImageUrls!![i]
                }
            }

            val model = when {
                viewParams == null -> {
                    null
                }

                i >= viewParams!!.size -> {
                    null
                }

                else -> {
                    viewParams?.get(i)
                }
            }
            viewPagerBeans.add(
                ViewPagerBean(
                    activityConfig.originImageUrls!![i],
                    targetImageUrl, i,
                    currentPosition != i,
                    model
                )
            )
        }
        imageViewPagerAdapter = object :
            FragmentPagerAdapter(supportFragmentManager, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {
            override fun getItem(position: Int): Fragment {
                val fragment = fragmentMap[position]
                return if (fragment == null) {
                    val fragmentConfig = FragmentConfig(
                        viewPagerBeans[position].url,
                        viewPagerBeans[position].targetUrl,
                        viewPagerBeans[position].viewParams,
                        position,
                        activityConfig.autoLoadTarget,
                        viewPagerBeans[position].showImmediately,
                        if (activityConfig.errorDrawableResIdList[position] != null) {
                            activityConfig.errorDrawableResIdList[position]!!
                        } else {
                            0
                        }
                    )
                    val imageFragment = ImageMojitoFragment.newInstance(fragmentConfig)
                    fragmentMap[position] = imageFragment
                    imageFragment
                } else {
                    fragment
                }
            }

            override fun getCount(): Int = viewPagerBeans.size
        }
        binding.viewPager.adapter = imageViewPagerAdapter
        binding.viewPager.setCurrentItem(currentPosition, false)
        binding.viewPager.post(updateStatusBarRunnable)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            private val cancelInterpolator = PathInterpolator(0.2f, 0f, 0f, 1f)
            private var startBgAlpha = 1f

            override fun handleOnBackStarted(backEvent: BackEventCompat) {
                if (!activityConfig.predictiveBackPreview || backHandled) return
                binding.viewPager.animate().cancel()
                binding.activityBackgroundView.animate().cancel()
                binding.indicatorLayout.animate().cancel()
                binding.userCustomLayout.animate().cancel()
                backStartTouchY = backEvent.touchY
                hasPredictiveProgress = false
                setViewPagerLock(true)
                val mojitoView = currentMojitoView()
                startBgAlpha = (mojitoView?.backgroundAlpha ?: 1f).coerceIn(0f, 1f)
                binding.activityBackgroundView.visibility = View.VISIBLE
                binding.activityBackgroundView.alpha = startBgAlpha
                mojitoView?.setPredictiveBackActive(true)
            }

            override fun handleOnBackProgressed(backEvent: BackEventCompat) {
                if (!activityConfig.predictiveBackPreview || backHandled) return
                val rawProgress = backEvent.progress.coerceIn(0f, 1f)
                val eased = 1f - (1f - rawProgress) * (1f - rawProgress)
                hasPredictiveProgress = eased > 0.001f
                val direction = if (backEvent.swipeEdge == BackEventCompat.EDGE_LEFT) 1f else -1f
                val scale = 1f - eased * 0.16f
                binding.viewPager.scaleX = scale
                binding.viewPager.scaleY = scale
                binding.viewPager.translationX = direction * binding.viewPager.width * eased * 0.10f
                val dy = (backEvent.touchY - backStartTouchY) * 0.14f
                val maxTy = binding.viewPager.height * 0.08f
                binding.viewPager.translationY = dy.coerceIn(-maxTy, maxTy)
                val overlayAlpha = (1f - eased * 1.4f).coerceIn(0f, 1f)
                binding.indicatorLayout.alpha = overlayAlpha
                binding.userCustomLayout.alpha = overlayAlpha
                // Fade full-screen background smoothly in place so no scaled dark rectangle mask appears.
                binding.activityBackgroundView.alpha = (startBgAlpha * (1f - eased * 0.78f)).coerceAtLeast(0f)
                currentMojitoView()?.setPredictiveBackCornerProgress(eased)
            }

            override fun handleOnBackCancelled() {
                if (!activityConfig.predictiveBackPreview) return
                hasPredictiveProgress = false
                setViewPagerLock(false)
                binding.viewPager.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .translationX(0f)
                    .translationY(0f)
                    .setDuration(220L)
                    .setInterpolator(cancelInterpolator)
                    .start()
                binding.indicatorLayout.animate().alpha(1f).setDuration(180L).start()
                binding.userCustomLayout.animate().alpha(1f).setDuration(180L).start()
                binding.activityBackgroundView.animate()
                    .alpha(startBgAlpha)
                    .setDuration(220L)
                    .setInterpolator(cancelInterpolator)
                    .withEndAction {
                        if (!hasPredictiveProgress && !backHandled) {
                            currentMojitoView()?.restoreBackgroundAfterPredictiveCancel()
                            binding.activityBackgroundView.visibility = View.GONE
                            binding.activityBackgroundView.alpha = 0f
                        }
                    }
                    .start()
            }

            override fun handleOnBackPressed() {
                if (backHandled) return
                backHandled = true
                binding.viewPager.animate().cancel()
                binding.activityBackgroundView.animate().cancel()
                setViewPagerLock(true)
                if (activityConfig.predictiveBackPreview && hasPredictiveProgress) {
                    hasPredictiveProgress = false
                    binding.indicatorLayout.alpha = 0f
                    binding.userCustomLayout.alpha = 0f
                    beginExitIfNeeded()
                    val mojitoView = currentMojitoView()
                    if (mojitoView != null) {
                        mojitoView.backToMinFromPredictiveBack(binding.viewPager, binding.activityBackgroundView)
                    } else {
                        backToMin()
                    }
                } else {
                    currentMojitoView()?.restoreBackgroundAfterPredictiveCancel()
                    binding.activityBackgroundView.visibility = View.GONE
                    binding.activityBackgroundView.alpha = 0f
                    backToMin()
                }
            }
        })

        binding.viewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrollStateChanged(state: Int) {
                viewPagerScrollState = state
            }

            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
            }

            override fun onPageSelected(position: Int) {
                activityCoverLoader?.pageChange(viewPagerBeans.size, position)
                onMojitoListener?.onViewPageSelected(position)
                if (BuildConfig.DEBUG) {
                    Log.d("MojitoStatusBar", "onPageSelected: position=$position")
                }
                binding.viewPager.removeCallbacks(updateStatusBarRunnable)
                binding.viewPager.post(updateStatusBarRunnable)
            }
        })
        activityCoverLoader?.pageChange(viewPagerBeans.size, activityConfig.position)
        if (!activityConfig.originImageUrls.isNullOrEmpty()) {
            iIndicator?.attach(binding.indicatorLayout)
            iIndicator?.onShow(binding.viewPager)
        }
        Mojito.currentActivity = WeakReference<ImageMojitoActivity>(this)
    }

    fun setViewPagerLock(isLock: Boolean) {
        binding.viewPager.isLocked = isLock
    }

    fun finishView() {
        if (finishPosted) {
            return
        }
        finishPosted = true
        isFinishingPreview = true
        if (BuildConfig.DEBUG) {
            Log.d("MojitoStatusBar", "finishView")
        }
        binding.viewPager.removeCallbacks(updateStatusBarRunnable)
        restoreSystemBars()
        binding.root.post { finishInternal() }
    }

    private fun finishInternal() {
        if (BuildConfig.DEBUG) {
            Log.d("MojitoStatusBar", "finishInternal")
        }
        progressLoader = null
        fragmentCoverLoader = null
        multiContentLoader = null
        iIndicator = null
        activityCoverLoader = null
        onMojitoListener = null
        viewParams = null
        fragmentMap.clear()
        Mojito.clean()
        finish()
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }
    }

    private fun currentMojitoView(): MojitoView? {
        val fragment = getCurrentFragment() as? ImageMojitoFragment ?: return null
        return fragment.view?.findViewById(net.mikaelzero.mojito.R.id.mojitoView)
    }

    fun backToMin() {
        // Block status bar toggles during exit animation to avoid flicker.
        beginExitIfNeeded()
        (imageViewPagerAdapter.getItem(binding.viewPager.currentItem) as ImageMojitoFragment).backToMin()
    }

    fun updateStatusBarForCurrentImage() {
        if (isFinishingPreview) {
            return
        }
        val fragment = getCurrentFragment() as? ImageMojitoFragment ?: return
        val shouldHide = fragment.shouldHideStatusBar()
        if (BuildConfig.DEBUG) {
            Log.d(
                "MojitoStatusBar",
                "updateStatusBarForCurrentImage: shouldHide=$shouldHide hidden=$isStatusBarHidden info=${fragment.getStatusBarOverlapInfo()}"
            )
        }
        if (shouldHide == isStatusBarHidden) {
            return
        }
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (shouldHide) {
            controller.hide(WindowInsetsCompat.Type.statusBars())
        } else {
            controller.show(WindowInsetsCompat.Type.statusBars())
        }
        isStatusBarHidden = shouldHide
    }


    companion object {
        var hasShowedAnimMap = hashMapOf<Int, Boolean>()
        var progressLoader: InstanceLoader<IProgress>? = null
        var fragmentCoverLoader: InstanceLoader<FragmentCoverLoader>? = null
        var multiContentLoader: MultiContentLoader? = null
        var iIndicator: IIndicator? = null
        var activityCoverLoader: ActivityCoverLoader? = null
        var lastGlobalLongPressTime: Long = 0L
        var onMojitoListener: OnMojitoListener? = null
    }

    override fun getCurrentFragment(): IMojitoFragment? {
        return imageViewPagerAdapter.getItem(binding.viewPager.currentItem) as IMojitoFragment?
    }

    override fun getContext(): Context {
        return this
    }

    override fun onDestroy() {
        if (BuildConfig.DEBUG) {
            Log.d("MojitoStatusBar", "onDestroy")
        }
        super.onDestroy()
        binding.viewPager.removeCallbacks(updateStatusBarRunnable)
        if (isStatusBarHidden) {
            restoreSystemBars()
        }
        if (isFinishing && onMojitoListener != null) {
            onMojitoListener?.onMojitoViewFinish(binding.viewPager.currentItem)
        }

        progressLoader = null
        fragmentCoverLoader = null
        multiContentLoader = null
        iIndicator = null
        activityCoverLoader = null
        onMojitoListener = null
        viewParams = null

    }

    fun restoreSystemBars() {
        if (BuildConfig.DEBUG) {
            Log.d("MojitoStatusBar", "restoreSystemBars")
        }
        WindowInsetsControllerCompat(window, window.decorView)
            .show(WindowInsetsCompat.Type.statusBars())
        isStatusBarHidden = false
    }

    fun beginExitIfNeeded() {
        if (isFinishingPreview) {
            return
        }
        isFinishingPreview = true
        binding.viewPager.removeCallbacks(updateStatusBarRunnable)
    }

    fun tryDispatchLongPress(x: Float, y: Float): Boolean {
        val fragment = getCurrentFragment() as? ImageMojitoFragment ?: return false
        val originUrl = fragment.fragmentConfig.originUrl ?: ""
        val targetUrl = fragment.fragmentConfig.targetUrl ?: ""
        if (originUrl.contains(".gif", true) || targetUrl.contains(".gif", true)) {
            if (BuildConfig.DEBUG) {
                Log.d("MojitoLongPress", "tryDispatchLongPress skipped gif x=$x y=$y")
            }
            return false
        }
        if (viewPagerScrollState != ViewPager.SCROLL_STATE_IDLE) {
            if (BuildConfig.DEBUG) {
                Log.d("MojitoLongPress", "tryDispatchLongPress blocked by scroll state x=$x y=$y")
            }
            return false
        }
        val now = SystemClock.uptimeMillis()
        if (now - lastGlobalLongPressTime < 500L) {
            if (BuildConfig.DEBUG) {
                Log.d("MojitoLongPress", "tryDispatchLongPress throttled x=$x y=$y")
            }
            return false
        }
        val mojitoView = fragment.view?.findViewById<MojitoView>(net.mikaelzero.mojito.R.id.mojitoView)
        if (mojitoView?.isDrag == true) {
            if (BuildConfig.DEBUG) {
                Log.d("MojitoLongPress", "tryDispatchLongPress ignored drag x=$x y=$y")
            }
            return false
        }
        lastGlobalLongPressTime = now
        if (BuildConfig.DEBUG) {
            Log.d("MojitoLongPress", "tryDispatchLongPress dispatch x=$x y=$y")
        }
        onMojitoListener?.onLongClick(
            this@ImageMojitoActivity,
            fragment.view ?: binding.viewPager,
            x,
            y,
            fragment.fragmentConfig.position
        )
        return true
    }

}
