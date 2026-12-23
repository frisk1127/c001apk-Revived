package com.example.c001apk.compose.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.ui.component.design.MiuixSymbols
import com.example.c001apk.compose.ui.component.design.MiuixTabTopAppBar
import com.example.c001apk.compose.ui.component.design.rememberTopBarButtonSurfaceAlpha
import com.example.c001apk.compose.ui.component.rememberHapticClick
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun MiuixHomeHeader(
    labels: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    onSearch: () -> Unit,
    onEditTabs: () -> Unit,
) {
    MiuixTabTopAppBar(
        title = "主页",
        tabs = labels,
        selectedTabIndex = selectedTabIndex,
        onTabSelected = onTabSelected,
        scrollableTabs = labels.size > 4,
        actions = {
            val surfaceAlpha = rememberTopBarButtonSurfaceAlpha()
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassIconButton(
                    onClick = rememberHapticClick(onClick = onSearch),
                    surfaceAlpha = surfaceAlpha,
                    modifier = Modifier.focusProperties { canFocus = false },
                ) {
                    Icon(MiuixSymbols.Search, "搜索", Modifier.size(24.dp), tint = MiuixTheme.colorScheme.onSurface)
                }
                GlassIconButton(
                    onClick = rememberHapticClick(onClick = onEditTabs),
                    surfaceAlpha = surfaceAlpha,
                    modifier = Modifier.focusProperties { canFocus = false },
                ) {
                    Icon(MiuixSymbols.ListView, "编辑首页板块", Modifier.size(24.dp), tint = MiuixTheme.colorScheme.onSurface)
                }
            }
        },
    )
}
