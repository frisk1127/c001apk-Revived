package com.example.c001apk.compose.ui.component

import android.os.SystemClock
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import com.example.c001apk.compose.ui.component.design.Icon
import com.example.c001apk.compose.ui.component.design.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.c001apk.compose.logic.model.HapticStrength
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.util.performConfiguredHapticFeedback

class SwitchHapticController internal constructor(
    val hapticFeedback: HapticFeedback,
    private val fallbackTrigger: () -> Unit,
    private val lastTriggeredMs: () -> Long,
) {
    /**
     * Fires configured haptics for row-level taps while avoiding double vibration when the nested
     * Switch already triggered LocalHapticFeedback during drag or direct thumb click.
     */
    fun triggerIfNotHandledBySwitch() {
        if (SystemClock.uptimeMillis() - lastTriggeredMs() > 80L) {
            fallbackTrigger()
        }
    }
}

@Composable
fun rememberSwitchHapticController(
    strength: HapticStrength? = null,
): SwitchHapticController {
    val prefs = LocalUserPreferences.current
    val context = LocalContext.current
    val platformHaptics = LocalHapticFeedback.current
    val hapticStrength = strength ?: prefs.hapticStrength
    return remember(
        context,
        platformHaptics,
        prefs.hapticFeedback,
        prefs.customHaptics,
        prefs.reverseHapticEffects,
        hapticStrength,
    ) {
        var lastMs = 0L
        val fire: (HapticFeedbackType) -> Unit = { type ->
            if (prefs.hapticFeedback) {
                lastMs = SystemClock.uptimeMillis()
                context.performConfiguredHapticFeedback(
                    fallback = { platformHaptics.performHapticFeedback(type) },
                    enabled = prefs.hapticFeedback,
                    strength = hapticStrength,
                    customHaptics = prefs.customHaptics,
                    reverseEffects = prefs.reverseHapticEffects,
                )
            }
        }
        val bridge = object : HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                fire(hapticFeedbackType)
            }
        }
        SwitchHapticController(
            hapticFeedback = bridge,
            fallbackTrigger = { fire(HapticFeedbackType.TextHandleMove) },
            lastTriggeredMs = { lastMs },
        )
    }
}

@Composable
fun rememberHapticClick(
    type: HapticFeedbackType = HapticFeedbackType.TextHandleMove,
    strength: HapticStrength? = null,
    onClick: () -> Unit,
): () -> Unit {
    val prefs = LocalUserPreferences.current
    val context = LocalContext.current
    val hapticFeedback = LocalHapticFeedback.current
    val hapticStrength = strength ?: prefs.hapticStrength
    return remember(
        context,
        prefs.hapticFeedback,
        prefs.customHaptics,
        prefs.reverseHapticEffects,
        hapticStrength,
        hapticFeedback,
        type,
        onClick,
    ) {
        {
            if (prefs.hapticFeedback) {
                context.performConfiguredHapticFeedback(
                    fallback = { hapticFeedback.performHapticFeedback(type) },
                    enabled = prefs.hapticFeedback,
                    strength = hapticStrength,
                    customHaptics = prefs.customHaptics,
                    reverseEffects = prefs.reverseHapticEffects,
                )
            }
            onClick()
        }
    }
}

@Composable
fun MoreMenuButton(onClick: () -> Unit) {
    if (com.example.c001apk.compose.ui.theme.isMiuix()) {
        top.yukonga.miuix.kmp.basic.IconButton(
            onClick = rememberHapticClick(onClick = onClick),
        ) {
            top.yukonga.miuix.kmp.basic.Icon(
                imageVector = com.example.c001apk.compose.ui.component.design.MiuixSymbols.More,
                contentDescription = "更多选项",
            )
        }
    } else {
        IconButton(onClick = rememberHapticClick(onClick = onClick)) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "更多选项"
            )
        }
    }
}
