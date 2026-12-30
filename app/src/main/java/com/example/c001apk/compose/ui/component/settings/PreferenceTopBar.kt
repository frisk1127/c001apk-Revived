package com.example.c001apk.compose.ui.component.settings

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.ui.component.BackButton
import com.example.c001apk.compose.ui.component.design.LocalGlassRailStartPadding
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
        val hideForRail = onBack == null && com.example.c001apk.compose.ui.component.design.LocalGlassRailCollapsed.current
        val railStart = if (onBack == null) LocalGlassRailStartPadding.current else 0.dp
        GlassTopAppBar(
            title = if (hideForRail) "" else title,
            expandable = !wide && !hideForRail,
            progressiveBlur = true,
            backdrop = activeGlassBackdrop(),
            scrollBehavior = scrollBehavior,
            navigationIcon = navigation,
            actions = actions,
            contentModifier = if (railStart > 0.dp) Modifier.padding(start = railStart) else Modifier,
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
