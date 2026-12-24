package com.example.c001apk.compose.ui.component.design

import androidx.compose.foundation.layout.BoxWithConstraints

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.theme.isMiuix
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.GlassTabRow
import top.yukonga.miuix.kmp.glass.glassSurface
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecondaryTabRow(
    selectedTabIndex: Int,
    labels: List<String>,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    indicator: @Composable TabIndicatorScope.() -> Unit = {},
    divider: @Composable () -> Unit = {},
    tabs: @Composable () -> Unit,
) {
    if (isMiuix()) NativeTabs(labels, selectedTabIndex, onTabSelected, modifier, scrollable = false)
    else {
        val safeIndex = selectedTabIndex.coerceIn(0, (labels.size - 1).coerceAtLeast(0))
        val haptic = rememberHapticClick {}
        androidx.compose.material3.PrimaryTabRow(
            selectedTabIndex = safeIndex,
            modifier = modifier,
            containerColor = containerColor,
            contentColor = contentColor,
            indicator = {},
            divider = divider,
        ) {
            labels.forEachIndexed { index, label ->
                ExpressiveTabPill(
                    label = label,
                    selected = safeIndex == index,
                    onClick = { haptic(); onTabSelected(index) },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecondaryScrollableTabRow(
    selectedTabIndex: Int,
    labels: List<String>,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    edgePadding: Dp = TabRowDefaults.ScrollableTabRowEdgeStartPadding,
    indicator: @Composable TabIndicatorScope.() -> Unit = {},
    divider: @Composable () -> Unit = {},
    tabs: @Composable () -> Unit,
) {
    if (isMiuix()) NativeTabs(labels, selectedTabIndex, onTabSelected, modifier, scrollable = true)
    else {
        val safeIndex = selectedTabIndex.coerceIn(0, (labels.size - 1).coerceAtLeast(0))
        val haptic = rememberHapticClick {}
        androidx.compose.material3.PrimaryScrollableTabRow(
            selectedTabIndex = safeIndex,
            modifier = modifier,
            containerColor = containerColor,
            contentColor = contentColor,
            edgePadding = edgePadding,
            indicator = {},
            divider = divider,
        ) {
            labels.forEachIndexed { index, label ->
                ExpressiveTabPill(
                    label = label,
                    selected = safeIndex == index,
                    onClick = { haptic(); onTabSelected(index) },
                )
            }
        }
    }
}

@Composable
private fun ExpressiveTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    Box(
        modifier = Modifier
            .height(48.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .padding(vertical = 6.dp)
                .clip(CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(),
                    role = Role.Tab,
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.material3.Text(
                text = label,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                color = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun NativeTabs(
    labels: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier,
    scrollable: Boolean = false,
) {
    val haptic = rememberHapticClick {}
    FilledTabs(labels, selected, { haptic(); onSelect(it) }, modifier.padding(horizontal = 12.dp, vertical = 6.dp), scrollable)
}

@Composable
fun FilledTabs(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    scrollable: Boolean = tabs.size > 4,
) {
    if (tabs.isEmpty()) return
    val backdrop = activeGlassBackdrop()
    val safeIndex = selectedTabIndex.coerceIn(tabs.indices)
    if (!com.example.c001apk.compose.ui.theme.isMiuixOs4()) {
        TabBarSurface(modifier.fillMaxWidth()) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                top.yukonga.miuix.kmp.basic.TabRowWithContour(
                    tabs = tabs,
                    selectedTabIndex = safeIndex,
                    onTabSelected = onTabSelected,
                    maxWidth = maxWidth.coerceAtLeast(top.yukonga.miuix.kmp.basic.TabRowDefaults.TabRowWithContourMinWidth),
                    height = 52.dp,
                    cornerRadius = top.yukonga.miuix.kmp.basic.TabRowDefaults.TabRowCornerRadius,
                    colors = top.yukonga.miuix.kmp.basic.TabRowDefaults.tabRowColors(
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
    if (scrollable) {
        AutoTrackingScrollableTabs(
            tabs = tabs,
            selectedIndex = safeIndex,
            onSelect = onTabSelected,
            backdrop = backdrop,
            surfaceAlpha = 1f,
            modifier = modifier.fillMaxWidth(),
        )
    } else {
        GlassTabRow(
            tabs = tabs,
            selectedIndex = safeIndex,
            onSelect = onTabSelected,
            backdrop = backdrop,
            modifier = modifier.fillMaxWidth(),
        )
    }
}

@Composable
internal fun AutoTrackingScrollableTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdrop: Backdrop? = null,
    surfaceAlpha: Float = 1f,
    modifier: Modifier = Modifier,
) {
    val safeIndex = selectedIndex.coerceIn(tabs.indices)
    val listState = rememberLazyListState()
    val pillGlassVisuals = GlassPopupDefaults.visuals()
    LaunchedEffect(safeIndex, tabs.size) {
        if (tabs.isEmpty()) return@LaunchedEffect
        val info = listState.layoutInfo
        val visible = info.visibleItemsInfo.firstOrNull { it.index == safeIndex }
        val viewportWidth = info.viewportEndOffset - info.viewportStartOffset
        if (visible != null && viewportWidth > 0) {
            val itemCenter = visible.offset + visible.size / 2
            val delta = (itemCenter - viewportWidth / 2).toFloat()
            if (abs(delta) > 8f) {
                listState.animateScrollBy(delta)
            }
        } else {
            listState.animateScrollToItem(safeIndex)
        }
    }
    LazyRow(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        itemsIndexed(tabs) { index, label ->
            val selected = index == safeIndex
            val containerColor by animateColorAsState(
                targetValue = if (selected) {
                    MiuixTheme.colorScheme.primary
                } else {
                    MiuixTheme.colorScheme.surfaceContainerHigh.copy(alpha = if (surfaceAlpha > 0.5f) 0.78f else 0.55f)
                },
                animationSpec = tween(180),
                label = "tab-pill-bg",
            )
            val contentColor by animateColorAsState(
                targetValue = if (selected) {
                    MiuixTheme.colorScheme.onPrimary
                } else {
                    MiuixTheme.colorScheme.onSurfaceVariantSummary
                },
                animationSpec = tween(180),
                label = "tab-pill-fg",
            )
            val useGlass = !selected && backdrop != null
            val glassModifier = if (useGlass) {
                glassSurface(backdrop = backdrop, visuals = pillGlassVisuals)(CircleShape)
            } else {
                Modifier.background(containerColor)
            }
            Box(
                modifier = Modifier
                    .height(38.dp)
                    .contentPress(enabled = true)
                    .clip(CircleShape)
                    .then(glassModifier)
                    .then(
                        if (!selected && !useGlass) {
                            Modifier.border(
                                width = 0.75.dp,
                                color = MiuixTheme.colorScheme.outline.copy(alpha = 0.35f),
                                shape = CircleShape,
                            )
                        } else Modifier
                    )
                    .clickable(role = Role.Tab) { onSelect(index) }
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center,
            ) {
                top.yukonga.miuix.kmp.basic.Text(
                    text = label,
                    color = contentColor,
                    fontSize = 14.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun Tab(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    text: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    selectedContentColor: Color = MaterialTheme.colorScheme.primary,
    unselectedContentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) = androidx.compose.material3.Tab(
    selected, onClick, modifier, enabled, text, icon,
    selectedContentColor = selectedContentColor, unselectedContentColor = unselectedContentColor,
)
