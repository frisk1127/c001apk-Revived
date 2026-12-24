package com.example.c001apk.compose.ui.component.design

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import com.example.c001apk.compose.ui.theme.isMiuix
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.GlassNavigationRail
import top.yukonga.miuix.kmp.glass.GlassNavigationRailDefaults
import top.yukonga.miuix.kmp.glass.rememberGlassNavigationRailState
import kotlin.math.roundToInt

data class NavigationDestination(val label: String, val icon: ImageVector, val selectedIcon: ImageVector)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppNavigationScaffold(
    selected: Int,
    destinations: List<NavigationDestination>,
    compact: Boolean,
    badge: Int,
    onSelect: (Int) -> Unit,
    content: @Composable () -> Unit,
) {
    val miuix = isMiuix()
    val os4 = com.example.c001apk.compose.ui.theme.isMiuixOs4()
    val glassItems = if (os4) destinations.mapIndexed { index, destination ->
        GlassNavigationItem(
            icon = miuixIcon(if (selected == index) destination.selectedIcon else destination.icon),
            label = destination.label,
            badge = if (index == 1 && badge > 0) ({ NativeBadge(badge) }) else null,
        )
    } else emptyList()

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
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
                                badge = if (index == 1 && badge > 0) ({ NativeBadge(badge) }) else null,
                            )
                        }
                    }
                } else {
                    ShortNavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                        destinations.forEachIndexed { index, destination ->
                            ShortNavigationBarItem(
                                selected = selected == index,
                                onClick = { onSelect(index) },
                                icon = { DestinationIcon(destination, selected == index, if (index == 1) badge else 0) },
                                label = { Text(destination.label) },
                            )
                        }
                    }
                }
            }
        },
    ) { padding ->
        // Only navigation controls change implementation; the page keeps its composition position.
        if (!compact && os4) {
            val railState = rememberGlassNavigationRailState(initialExpanded = true)
            val expandedWidth = GlassNavigationRailDefaults.ExpandedWidth
            val collapsedBarHeight = 56.dp
            Box(Modifier.fillMaxSize()) {
                Box(
                    Modifier.fillMaxSize().layout { measurable, constraints ->
                        val startInset = ((GlassNavigationRailDefaults.Margin + expandedWidth).toPx() *
                            railState.progress).roundToInt()
                        // When GlassNavigationRail collapses into its floating top pill, clear its height so topbar buttons never collide.
                        val topInset = (collapsedBarHeight.toPx() * (1f - railState.progress)).roundToInt()
                        val placeable = measurable.measure(
                            constraints.offset(horizontal = -startInset, vertical = -topInset),
                        )
                        layout(constraints.maxWidth, placeable.height + topInset) {
                            placeable.placeRelative(startInset, topInset)
                        }
                    },
                ) {
                    CompositionLocalProvider(LocalNavigationPadding provides 0.dp) {
                        content()
                    }
                }
                GlassNavigationRail(
                    items = glassItems,
                    selectedIndex = selected,
                    onSelect = onSelect,
                    backdrop = activeGlassBackdrop(),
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
                        top.yukonga.miuix.kmp.basic.NavigationRail {
                            destinations.forEachIndexed { index, destination ->
                                top.yukonga.miuix.kmp.basic.NavigationRailItem(
                                    selected = selected == index,
                                    onClick = { onSelect(index) },
                                    icon = miuixIcon(if (selected == index) destination.selectedIcon else destination.icon),
                                    label = destination.label,
                                    badge = if (index == 1 && badge > 0) ({ NativeBadge(badge) }) else null,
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
                                    icon = { DestinationIcon(destination, selected == index, if (index == 1) badge else 0) },
                                    label = { Text(destination.label) },
                                )
                            }
                        }
                    }
                }
                CompositionLocalProvider(LocalNavigationPadding provides if (floatBottom) padding.calculateBottomPadding() else 0.dp) {
                    Box(Modifier.weight(1f).fillMaxHeight()) { content() }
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
