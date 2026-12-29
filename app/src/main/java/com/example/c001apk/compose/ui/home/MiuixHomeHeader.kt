package com.example.c001apk.compose.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.ui.component.design.MiuixSymbols
import com.example.c001apk.compose.ui.component.design.MiuixTabTopAppBar
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.theme.isMiuixOs4
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.basic.TabRowWithContour
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBarDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun MiuixHomeHeader(
    labels: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    onSearch: () -> Unit,
    onEditTabs: () -> Unit,
) {
    if (!isMiuixOs4()) {
        val haptic = rememberHapticClick {}
        Column(
            Modifier
                .fillMaxWidth()
                .background(com.example.c001apk.compose.ui.component.design.barBackground(MiuixTheme.colorScheme.surface))
                .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
        ) {
            Row(
                Modifier.fillMaxWidth().height(TopAppBarDefaults.CollapsedHeight).padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(Modifier.width(96.dp))
                Box(
                    Modifier.weight(1f).fillMaxHeight(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "主页",
                        style = MiuixTheme.textStyles.title3,
                        fontWeight = FontWeight.Medium,
                        color = MiuixTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(modifier = Modifier.size(48.dp), onClick = rememberHapticClick(onClick = onSearch)) {
                    Icon(MiuixSymbols.Search, "搜索", Modifier.size(24.dp), tint = MiuixTheme.colorScheme.onSurface)
                }
                IconButton(modifier = Modifier.size(48.dp), onClick = rememberHapticClick(onClick = onEditTabs)) {
                    Icon(MiuixSymbols.ListView, "编辑首页板块", Modifier.size(24.dp), tint = MiuixTheme.colorScheme.onSurface)
                }
            }
            if (labels.isNotEmpty()) BoxWithConstraints(Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, bottom = 8.dp)) {
                TabRowWithContour(
                    tabs = labels,
                    selectedTabIndex = selectedTabIndex.coerceIn(labels.indices),
                    onTabSelected = { haptic(); onTabSelected(it) },
                    minWidth = 56.dp,
                    maxWidth = maxWidth.coerceAtLeast(56.dp),
                    colors = TabRowDefaults.tabRowColors(
                        backgroundColor = Color.Transparent,
                        selectedBackgroundColor = MiuixTheme.colorScheme.surfaceContainer,
                        contentColor = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        selectedContentColor = MiuixTheme.colorScheme.onSurface,
                    ),
                )
            }
        }
        return
    }
    val railCollapsed = com.example.c001apk.compose.ui.component.design.LocalGlassRailCollapsed.current
    MiuixTabTopAppBar(
        title = if (railCollapsed) "" else "主页",
        tabs = labels,
        selectedTabIndex = selectedTabIndex,
        onTabSelected = onTabSelected,
        scrollableTabs = labels.size > 4,
        navigationIcon = {
            if (railCollapsed) {
                com.example.c001apk.compose.ui.component.design.MiuixTopBarIconButton(
                    onClick = rememberHapticClick(onClick = onSearch),
                    modifier = Modifier.focusProperties { canFocus = false },
                ) {
                    Icon(MiuixSymbols.Search, "搜索", Modifier.size(24.dp), tint = MiuixTheme.colorScheme.onSurface)
                }
            }
        },
        actions = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!railCollapsed) {
                    com.example.c001apk.compose.ui.component.design.MiuixTopBarIconButton(
                        onClick = rememberHapticClick(onClick = onSearch),
                        modifier = Modifier.focusProperties { canFocus = false },
                    ) {
                        Icon(MiuixSymbols.Search, "搜索", Modifier.size(24.dp), tint = MiuixTheme.colorScheme.onSurface)
                    }
                }
                com.example.c001apk.compose.ui.component.design.MiuixTopBarIconButton(
                    onClick = rememberHapticClick(onClick = onEditTabs),
                    modifier = Modifier.focusProperties { canFocus = false },
                ) {
                    Icon(MiuixSymbols.ListView, "编辑首页板块", Modifier.size(24.dp), tint = MiuixTheme.colorScheme.onSurface)
                }
            }
        },
    )
}
