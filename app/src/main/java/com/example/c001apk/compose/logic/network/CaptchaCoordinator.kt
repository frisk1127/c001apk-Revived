package com.example.c001apk.compose.logic.network

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import com.example.c001apk.compose.ui.captcha.CaptchaActivity
import java.lang.ref.WeakReference
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton

sealed interface CaptchaVerifyOutcome {
    data class Verified(val proof: String) : CaptchaVerifyOutcome
    data object CompletedByPeer : CaptchaVerifyOutcome
    data object Cancelled : CaptchaVerifyOutcome
    data object Unavailable : CaptchaVerifyOutcome
}

/**
 * Serializes user-facing NEC captcha prompts across concurrent OkHttp requests so only one
 * verification screen opens at a time, while peer requests can reuse the established session proof.
 */
@Singleton
class CaptchaCoordinator @Inject constructor() {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val verificationLock = Any()
    private val epoch = AtomicLong(0L)
    private val pendingLatches = ConcurrentHashMap<String, PendingChallenge>()
    @Volatile
    private var activeResumedActivity: WeakReference<Activity>? = null
    @Volatile
    private var activeAttemptLatch: CountDownLatch? = null
    @Volatile
    private var lastAttemptSucceeded: Boolean = false

    private class PendingChallenge(
        val challenge: CaptchaChallenge,
        val latch: CountDownLatch = CountDownLatch(1),
        @Volatile var proof: String? = null,
    )

    fun currentEpoch(): Long = epoch.get()

    fun register(application: Application) {
        application.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            override fun onActivityResumed(activity: Activity) {
                if (activity !is CaptchaActivity) {
                    activeResumedActivity = WeakReference(activity)
                }
            }

            override fun onActivityPaused(activity: Activity) {
                if (activeResumedActivity?.get() === activity) {
                    activeResumedActivity = null
                }
            }

            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
            override fun onActivityStarted(activity: Activity) = Unit
            override fun onActivityStopped(activity: Activity) = Unit
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
            override fun onActivityDestroyed(activity: Activity) {
                if (activeResumedActivity?.get() === activity) {
                    activeResumedActivity = null
                }
            }
        })
    }

    fun requestVerification(
        challenge: CaptchaChallenge,
        requestEpoch: Long,
        onBeforePrompt: () -> Unit = {},
    ): CaptchaVerifyOutcome {
        val peerLatch: CountDownLatch?
        val requestToken: String
        val pending: PendingChallenge
        val attemptLatch: CountDownLatch

        synchronized(verificationLock) {
            val running = activeAttemptLatch
            if (running != null) {
                peerLatch = running
                requestToken = ""
                pending = PendingChallenge(challenge)
                attemptLatch = running
            } else {
                if (requestEpoch != epoch.get()) {
                    return if (lastAttemptSucceeded) {
                        CaptchaVerifyOutcome.CompletedByPeer
                    } else {
                        CaptchaVerifyOutcome.Cancelled
                    }
                }
                val hostActivity = activeResumedActivity?.get()?.takeUnless {
                    it.isFinishing || it.isDestroyed
                } ?: return CaptchaVerifyOutcome.Unavailable

                peerLatch = null
                epoch.incrementAndGet()
                lastAttemptSucceeded = false
                attemptLatch = CountDownLatch(1)
                activeAttemptLatch = attemptLatch
                requestToken = UUID.randomUUID().toString()
                pending = PendingChallenge(challenge)
                pendingLatches[requestToken] = pending
                onBeforePrompt()

                mainHandler.post {
                    val target = activeResumedActivity?.get()?.takeUnless {
                        it.isFinishing || it.isDestroyed
                    } ?: hostActivity
                    if (target.isFinishing || target.isDestroyed) {
                        deliverValidate(requestToken, null)
                    } else {
                        runCatching {
                            target.startActivity(
                                CaptchaActivity.createIntent(target, requestToken, challenge.captchaId)
                            )
                        }.onFailure {
                            deliverValidate(requestToken, null)
                        }
                    }
                }
            }
        }

        if (peerLatch != null) {
            peerLatch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            return if (lastAttemptSucceeded) {
                CaptchaVerifyOutcome.CompletedByPeer
            } else {
                CaptchaVerifyOutcome.Cancelled
            }
        }

        return try {
            pending.latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            val proof = pending.proof?.takeIf { challenge.acceptsProof(it) }
            synchronized(verificationLock) {
                lastAttemptSucceeded = proof != null
                activeAttemptLatch = null
            }
            attemptLatch.countDown()
            if (proof != null) CaptchaVerifyOutcome.Verified(proof) else CaptchaVerifyOutcome.Cancelled
        } finally {
            pendingLatches.remove(requestToken)
            synchronized(verificationLock) {
                if (activeAttemptLatch === attemptLatch) {
                    activeAttemptLatch = null
                }
            }
            attemptLatch.countDown()
        }
    }

    fun deliverValidate(requestToken: String, validate: String?) {
        val pending = pendingLatches.remove(requestToken) ?: return
        pending.proof = validate?.let { pending.challenge.proof(it) }
        pending.latch.countDown()
    }

    private companion object {
        const val TIMEOUT_SECONDS = 180L
    }
}
