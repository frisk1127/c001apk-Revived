package com.example.c001apk.compose.ui.component.settings

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import com.example.c001apk.compose.ui.component.BackButton
import com.example.c001apk.compose.ui.component.design.TopAppBar
import com.example.c001apk.compose.ui.component.design.activeGlassBackdrop
import com.example.c001apk.compose.ui.theme.isMiuix
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.glass.GlassTopAppBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreferenceTopBar(
    title: String,
    scrollBehavior: ScrollBehavior,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val navigation: @Composable () -> Unit = { onBack?.let { BackButton(it) } }
    if (isMiuix()) {
        val displayDensity = LocalContext.current.resources.displayMetrics.density
        val wide = LocalWindowInfo.current.containerSize.width / displayDensity >= 600f
        GlassTopAppBar(
            title = title,
            expandable = !wide,
            progressiveBlur = true,
            backdrop = activeGlassBackdrop(),
            scrollBehavior = scrollBehavior,
            navigationIcon = navigation,
            actions = actions,
            modifier = Modifier.testTag(if (wide) "compact-preference-header" else "collapsing-preference-header"),
        )
    } else {
        TopAppBar(title = title, navigationIcon = navigation, actions = actions)
    }
}
