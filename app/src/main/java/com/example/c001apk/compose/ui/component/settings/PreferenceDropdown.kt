package com.example.c001apk.compose.ui.component.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.c001apk.compose.ui.component.design.GlobalPopupBlur
import com.example.c001apk.compose.ui.component.design.activeWindowGlassBackdrop
import com.example.c001apk.compose.ui.component.rememberHapticClick
import kotlinx.coroutines.delay
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference

@Composable
internal fun PreferenceDropdown(
    title: String,
    items: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
) {
    var expanded by remember { mutableStateOf(false) }
    var backdropHeld by remember { mutableStateOf(false) }
    LaunchedEffect(expanded) {
        if (expanded) {
            backdropHeld = true
        } else if (backdropHeld) {
            delay(450L)
            backdropHeld = false
        }
    }
    GlobalPopupBlur(expanded)
    val click = rememberHapticClick {}
    val haptics = remember(click) {
        object : HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = click()
        }
    }
    PreferenceFrame {
        CompositionLocalProvider(LocalHapticFeedback provides haptics) {
            if (com.example.c001apk.compose.ui.theme.isMiuixOs4()) {
                GlassDropdownPreference(
                    title = title,
                    summary = summary,
                    items = items,
                    selectedIndex = selectedIndex,
                    onSelectedIndexChange = onSelectedIndexChange,
                    backdrop = activeWindowGlassBackdrop(active = backdropHeld),
                    enabled = enabled,
                    modifier = modifier,
                    onExpandedChange = { expanded = it },
                )
            } else {
                top.yukonga.miuix.kmp.preference.OverlayDropdownPreference(
                    title = title,
                    summary = summary,
                    items = items,
                    selectedIndex = selectedIndex,
                    onSelectedIndexChange = onSelectedIndexChange,
                    enabled = enabled,
                    modifier = modifier,
                    onExpandedChange = { expanded = it },
                )
            }
        }
    }
}
