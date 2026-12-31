package com.example.c001apk.compose.ui.component.settings

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import com.example.c001apk.compose.ui.component.BackButton
import com.example.c001apk.compose.ui.component.design.LocalGlassRailInsets
import com.example.c001apk.compose.ui.component.design.LocalGlassRailState
import com.example.c001apk.compose.ui.component.design.activeGlassBackdrop
import com.example.c001apk.compose.ui.theme.isMiuix
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.glass.GlassTopAppBar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PreferenceTopBar(
    title: String,
    scrollBehavior: ScrollBehavior,
    onBack: (() -> Unit)? = null,
    md3ScrollBehavior: androidx.compose.material3.TopAppBarScrollBehavior? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val navigation: @Composable () -> Unit = { onBack?.let { BackButton(it) } }
    if (com.example.c001apk.compose.ui.theme.isMiuixOs4()) {
        val displayDensity = LocalContext.current.resources.displayMetrics.density
        val wide = LocalWindowInfo.current.containerSize.width / displayDensity >= 600f
        val railState = if (onBack == null) LocalGlassRailState.current else null
        val railInsets = if (onBack == null) LocalGlassRailInsets.current else null
        GlassTopAppBar(
            title = title,
            expandable = !wide && railState == null,
            progressiveBlur = true,
            backdrop = activeGlassBackdrop(),
            scrollBehavior = scrollBehavior,
            navigationIcon = navigation,
            actions = actions,
            contentModifier = if (railInsets != null) Modifier.windowInsetsPadding(railInsets) else Modifier,
            titleAlpha = { railState?.progress ?: 1f },
            modifier = Modifier.testTag(if (wide) "compact-preference-header" else "collapsing-preference-header"),
        )
    } else if (isMiuix()) {
        val displayDensity = LocalContext.current.resources.displayMetrics.density
        val wide = LocalWindowInfo.current.containerSize.width / displayDensity >= 600f
        val barColor = com.example.c001apk.compose.ui.component.design.barBackground(
            top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.surface,
        )
        if (wide) {
            top.yukonga.miuix.kmp.basic.SmallTopAppBar(
                title = title,
                color = barColor,
                scrollBehavior = scrollBehavior,
                navigationIcon = navigation,
                actions = actions,
                modifier = Modifier.testTag("compact-preference-header"),
            )
        } else {
            top.yukonga.miuix.kmp.basic.TopAppBar(
                title = title,
                color = barColor,
                scrollBehavior = scrollBehavior,
                navigationIcon = navigation,
                actions = actions,
                modifier = Modifier.testTag("collapsing-preference-header"),
            )
        }
    } else {
        MediumFlexibleTopAppBar(
            title = { Text(title) },
            navigationIcon = navigation,
            actions = actions,
            scrollBehavior = md3ScrollBehavior,
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ),
        )
    }
}
