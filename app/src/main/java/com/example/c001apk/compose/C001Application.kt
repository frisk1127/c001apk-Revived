package com.example.c001apk.compose

import android.app.Application
import android.content.pm.ApplicationInfo
import android.os.Build
import android.util.Log
import coil.Coil
import coil.ImageLoader
import coil.disk.DiskCache
import com.example.c001apk.compose.dev.DevLog
import com.example.c001apk.compose.logic.repository.UserPreferencesRepository
import com.example.c001apk.compose.util.CookieUtil
import com.example.c001apk.compose.util.CookieUtil.materialYou
import com.example.c001apk.compose.util.AddCookiesInterceptor
import com.example.c001apk.compose.util.dp
import com.google.android.material.color.DynamicColors
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import me.zhanghai.android.appiconloader.coil.AppIconFetcher
import me.zhanghai.android.appiconloader.coil.AppIconKeyer
import com.example.c001apk.compose.util.MojitoOkHttpImageLoader
import net.mikaelzero.mojito.Mojito
import net.mikaelzero.mojito.view.sketch.SketchImageLoadFactory
import okhttp3.OkHttpClient
import org.lsposed.hiddenapibypass.HiddenApiBypass
import java.io.File
import kotlin.concurrent.thread

/**
 * Created by bggRGjQaUbCoE on 2024/5/29
 */
lateinit var c001Application: C001Application

@HiltAndroidApp
class C001Application : Application() {
    @javax.inject.Inject lateinit var apiCookies: AddCookiesInterceptor
    @javax.inject.Inject lateinit var userPreferencesRepository: UserPreferencesRepository
    @javax.inject.Inject lateinit var captchaCoordinator: com.example.c001apk.compose.logic.network.CaptchaCoordinator

    companion object {
        fun setEnableOnBackInvokedCallback(appInfo: ApplicationInfo, enable: Boolean) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return
            try {
                val method = ApplicationInfo::class.java.getDeclaredMethod(
                    "setEnableOnBackInvokedCallback",
                    Boolean::class.javaPrimitiveType,
                )
                method.isAccessible = true
                method.invoke(appInfo, enable)
            } catch (error: ReflectiveOperationException) {
                Log.w("C001Application", "Could not configure predictive back", error)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()

        c001Application = this
        DevLog.init(this)
        captchaCoordinator.register(this)
        runCatching {
            runBlocking { userPreferencesRepository.migrateProtocolParams() }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            HiddenApiBypass.addHiddenApiExemptions(
                "Landroid/content/pm/ApplicationInfo;->setEnableOnBackInvokedCallback"
            )
            val enablePredictiveBack = runCatching {
                runBlocking { userPreferencesRepository.data.first().predictiveBack }
            }.getOrDefault(true)
            CookieUtil.predictiveBack = enablePredictiveBack
            setEnableOnBackInvokedCallback(applicationInfo, enablePredictiveBack)
        }
        if (materialYou) {
            DynamicColors.applyToActivitiesIfAvailable(this)
        }

        Coil.setImageLoader(
            ImageLoader.Builder(this)
                .crossfade(true)
                .diskCache {
                    DiskCache.Builder()
                        .directory(File(cacheDir, "image_cache"))
                        .maxSizeBytes(100L * 1024L * 1024L)
                        .build()
                }
                .okHttpClient {
                    OkHttpClient.Builder()
                        .addInterceptor(apiCookies)
                        .build()
                }
                .components {
                    add(AppIconKeyer())
                    add(AppIconFetcher.Factory(48.dp, false, this@C001Application))
                }
                .build()
        )

        Mojito.initialize(
            MojitoOkHttpImageLoader(this),
            SketchImageLoadFactory()
        )

        trimImageCachesAsync()
    }

    private fun trimImageCachesAsync() {
        thread(name = "cache-trim", isDaemon = true) {
            val dayMs = 24L * 60L * 60L * 1000L
            MojitoOkHttpImageLoader.trimDirectoryLru(
                File(cacheDir, MojitoOkHttpImageLoader.CACHE_DIR_NAME),
                MojitoOkHttpImageLoader.MAX_CACHE_BYTES,
            )
            MojitoOkHttpImageLoader.trimDirectoryLru(
                File(cacheDir, "motion-photo"),
                30L * 1024L * 1024L,
            )
            MojitoOkHttpImageLoader.trimDirectoryLru(
                File(cacheDir, "live-photo-video"),
                30L * 1024L * 1024L,
            )
            MojitoOkHttpImageLoader.trimDirectoryLru(
                File(cacheDir, "live-photo-export"),
                10L * 1024L * 1024L,
                maxAgeMs = 60L * 60L * 1000L,
            )
            MojitoOkHttpImageLoader.trimDirectoryLru(
                File(cacheDir, "image-download-tmp"),
                0L,
                maxAgeMs = 60L * 60L * 1000L,
            )
            externalCacheDir?.let { ext ->
                MojitoOkHttpImageLoader.trimDirectoryLru(
                    File(ext, "imageShare"),
                    15L * 1024L * 1024L,
                    maxAgeMs = dayMs,
                )
            }
        }
    }

}
