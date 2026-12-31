package com.example.c001apk.compose.ui.component.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.ui.theme.isMiuix
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.GlassNavigationRail
import top.yukonga.miuix.kmp.glass.GlassNavigationRailDefaults
import top.yukonga.miuix.kmp.glass.GlassNavigationRailState
import top.yukonga.miuix.kmp.glass.rememberGlassNavigationRailState

data class NavigationDestination(val label: String, val icon: ImageVector, val selectedIcon: ImageVector)

internal val LocalGlassRailState = staticCompositionLocalOf<GlassNavigationRailState?> { null }
internal val LocalGlassRailInsets = androidx.compose.runtime.compositionLocalOf<WindowInsets?> { null }

/**
 * Splits two-action root headers (1 leading + 1 trailing) when `GlassNavigationRail` collapses
 * inside a narrow landscape or split-screen pane where the centered capsule would collide with
 * two trailing actions. Stays `false` on full-width tablets (`collapsedStart >= 136.dp`) so
 * expanding/collapsing the rail causes zero recompositions.
 */
@Composable
internal fun rememberSplitActionsForCollapsedRail(enabled: Boolean = true): Boolean {
    val railState = if (enabled) LocalGlassRailState.current else null
    return remember(railState) {
        derivedStateOf {
            railState != null &&
                !railState.expanded &&
                railState.collapsedWidth > 0.dp &&
                railState.collapsedStart < 136.dp
        }
    }.value
}

/** Reads rail animation progress only during the layout pass so expanding/collapsing never triggers recomposition. */
private class GlassRailWindowInsets(
    private val rail: GlassNavigationRailState,
    private val expandedWidth: Dp,
) : WindowInsets {
    private val totalWidth = GlassNavigationRailDefaults.Margin + expandedWidth

    private fun widthPx(density: Density) = with(density) {
        (totalWidth * rail.progress).toPx().toInt().coerceAtLeast(0)
    }

    override fun getLeft(density: Density, layoutDirection: LayoutDirection) =
        if (layoutDirection == LayoutDirection.Ltr) widthPx(density) else 0

    override fun getRight(density: Density, layoutDirection: LayoutDirection) =
        if (layoutDirection == LayoutDirection.Rtl) widthPx(density) else 0

    override fun getTop(density: Density) = 0

    override fun getBottom(density: Density) = 0
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppNavigationScaffold(
    selected: Int,
    destinations: List<NavigationDestination>,
    compact: Boolean,
    badge: Int,
    badgeIndex: Int = 1,
    onSelect: (Int) -> Unit,
    content: @Composable () -> Unit,
) {
    val miuix = isMiuix()
    val os4 = com.example.c001apk.compose.ui.theme.isMiuixOs4()
    val currentContent by rememberUpdatedState(content)
    val stableContent = remember { movableContentOf { currentContent() } }
    val glassItems = remember(os4, destinations, selected, badge, badgeIndex) {
        if (os4) destinations.mapIndexed { index, destination ->
            GlassNavigationItem(
                icon = miuixIcon(if (selected == index) destination.selectedIcon else destination.icon),
                label = destination.label,
                badge = if (index == badgeIndex && badge > 0) ({ NativeBadge(badge) }) else null,
            )
        } else emptyList()
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        recordBackdrop = compact,
        bottomBar = {
            if (compact) {
                if (os4) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        GlassNavigationBar(
                            items = glassItems,
                            selectedIndex = selected,
                            onSelect = onSelect,
                            backdrop = activeGlassBackdrop(),
                            modifier = Modifier.padding(horizontal = 24.dp),
                        )
                    }
                } else if (miuix) {
                    top.yukonga.miuix.kmp.basic.NavigationBar(
                        color = barBackground(top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.surface),
                    ) {
                        destinations.forEachIndexed { index, destination ->
                            NavigationBarItem(
                                selected = selected == index,
                                onClick = { onSelect(index) },
                                icon = miuixIcon(if (selected == index) destination.selectedIcon else destination.icon),
                                label = destination.label,
                                badge = if (index == badgeIndex && badge > 0) ({ NativeBadge(badge) }) else null,
                            )
                        }
                    }
                } else {
                    androidx.compose.material3.Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                    ) {
                        ShortNavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            windowInsets = WindowInsets.navigationBars.only(
                                WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom,
                            ),
                            modifier = Modifier.padding(top = 4.dp, bottom = 4.dp),
                        ) {
                            destinations.forEachIndexed { index, destination ->
                                ShortNavigationBarItem(
                                    selected = selected == index,
                                    onClick = { onSelect(index) },
                                    icon = { DestinationIcon(destination, selected == index, if (index == badgeIndex) badge else 0) },
                                    label = { Text(destination.label) },
                                )
                            }
                        }
                    }
                }
            }
        },
    ) { padding ->
        // Keep page content movable across OS4/OS3/MD3E and compact/wide changes so state is preserved.
        if (!compact && os4) {
            val railState = rememberGlassNavigationRailState(initialExpanded = true)
            val expandedWidth = GlassNavigationRailDefaults.ExpandedWidth
            val railInsets = remember(railState, expandedWidth) {
                GlassRailWindowInsets(railState, expandedWidth)
            }
            val surfaceColor = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.surface
            val behindRail = if (isMiuixBlurEnabled()) rememberLayerBackdrop() else null
            Box(Modifier.fillMaxSize()) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(surfaceColor)
                        .then(if (behindRail != null) Modifier.layerBackdrop(behindRail) else Modifier),
                ) {
                    CompositionLocalProvider(
                        LocalNavigationPadding provides 0.dp,
                        LocalGlassRailState provides railState,
                        LocalGlassRailInsets provides railInsets,
                    ) {
                        stableContent()
                    }
                }
                GlassNavigationRail(
                    items = glassItems,
                    selectedIndex = selected,
                    onSelect = onSelect,
                    backdrop = behindRail,
                    state = railState,
                    expandedWidth = expandedWidth,
                    modifier = Modifier.windowInsetsPadding(
                        WindowInsets.systemBars.union(WindowInsets.captionBar).union(WindowInsets.displayCutout),
                    ),
                )
            }
        } else {
            val floatBottom = compact && (os4 || (miuix && isMiuixBlurEnabled()))
            Row(Modifier.fillMaxSize().padding(if (floatBottom) PaddingValues() else padding)) {
                if (!compact) {
                    if (miuix) {
                        top.yukonga.miuix.kmp.basic.NavigationRail(
                            color = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.surface,
                        ) {
                            destinations.forEachIndexed { index, destination ->
                                top.yukonga.miuix.kmp.basic.NavigationRailItem(
                                    selected = selected == index,
                                    onClick = { onSelect(index) },
                                    icon = miuixIcon(if (selected == index) destination.selectedIcon else destination.icon),
                                    label = destination.label,
                                    badge = if (index == badgeIndex && badge > 0) ({ NativeBadge(badge) }) else null,
                                )
                            }
                        }
                    } else {
                        WideNavigationRail(
                            colors = WideNavigationRailDefaults.colors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            ),
                        ) {
                            destinations.forEachIndexed { index, destination ->
                                WideNavigationRailItem(
                                    railExpanded = false,
                                    selected = selected == index,
                                    onClick = { onSelect(index) },
                                    icon = { DestinationIcon(destination, selected == index, if (index == badgeIndex) badge else 0) },
                                    label = { Text(destination.label) },
                                )
                            }
                        }
                    }
                }
                CompositionLocalProvider(LocalNavigationPadding provides if (floatBottom) padding.calculateBottomPadding() else 0.dp) {
                    val railConsumedStart = if (!compact) {
                        Modifier.consumeWindowInsets(
                            WindowInsets.systemBars.union(WindowInsets.displayCutout).only(WindowInsetsSides.Start),
                        )
                    } else Modifier
                    Box(Modifier.weight(1f).fillMaxHeight().then(railConsumedStart)) { stableContent() }
                }
            }
        }
    }
}

@Composable
private fun DestinationIcon(destination: NavigationDestination, selected: Boolean, badge: Int) {
    BadgedBox(badge = { if (badge > 0) Badge { Text(if (badge > 99) "99+" else badge.toString()) } }) {
        Icon(if (selected) destination.selectedIcon else destination.icon, contentDescription = null)
    }
}

@Composable
private fun NativeBadge(count: Int) {
    top.yukonga.miuix.kmp.basic.Badge {
        top.yukonga.miuix.kmp.basic.Text(if (count > 99) "99+" else count.toString())
    }
}
