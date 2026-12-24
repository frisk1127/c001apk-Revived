package com.example.c001apk.compose.ui.component.design

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.graphics.Color

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.ui.component.rememberHapticClick
import top.yukonga.miuix.kmp.basic.DropdownDefaults
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.GlassPopupItem
import top.yukonga.miuix.kmp.glass.GlassPopupSizing
import top.yukonga.miuix.kmp.glass.GlassSecondaryPopup
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.glass.GlassTransformPopup
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchorContent
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.popup.OverlayDropdownPopup
import top.yukonga.miuix.kmp.theme.MiuixTheme

data class MenuAction(
    val title: String,
    val icon: ImageVector? = null,
    val enabled: Boolean = true,
    val onClick: () -> Unit,
)

internal class GlassOverlayEntry(
    val locals: State<CompositionLocalContext>,
    val content: State<@Composable BoxScope.() -> Unit>,
)

internal class GlassOverlayHost {
    val entries = mutableStateListOf<GlassOverlayEntry>()
}

internal val LocalGlassOverlayHost = staticCompositionLocalOf<GlassOverlayHost?> { null }

@Composable
internal fun GlassOverlayHostLayer(host: GlassOverlayHost, modifier: Modifier = Modifier) {
    if (host.entries.isEmpty()) return
    Box(modifier) {
        host.entries.forEach { entry ->
            key(entry) {
                // 不重放来自 GlassTopAppBar 的局部 CompositionLocal，避免弹窗继承顶栏未滚动时的 0f 透明上下文。
                entry.content.value(this)
            }
        }
    }
}

@Composable
internal fun RegisterGlassOverlay(content: @Composable BoxScope.() -> Unit) {
    val host = LocalGlassOverlayHost.current ?: return
    val latestContent = rememberUpdatedState(content)
    val locals = rememberUpdatedState(currentCompositionLocalContext)
    val entry = remember(host) { GlassOverlayEntry(locals, latestContent) }
    DisposableEffect(host, entry) {
        host.entries.add(entry)
        onDispose { host.entries.remove(entry) }
    }
}

@Composable
fun MiuixCascadingMenuButton(
    entry: DropdownEntry,
    modifier: Modifier = Modifier,
    contentDescription: String = "更多选项",
    icon: ImageVector = MiuixSymbols.More,
    inTopBar: Boolean = true,
) {
    var expanded by remember { mutableStateOf(false) }
    var activeChild by remember { mutableStateOf<DropdownItem?>(null) }
    var showSecondary by remember { mutableStateOf(false) }
    var stacked by remember { mutableStateOf(false) }
    var frozenBounds by remember { mutableStateOf(Rect.Zero) }
    var primaryWidth by remember { mutableStateOf(GlassPopupDefaults.MinWidth) }
    val rowBoundsMap = remember { mutableStateMapOf<Int, Rect>() }
    val anchor = rememberGlassPopupAnchor()
    val backdrop = activeWindowGlassBackdrop()
    val density = LocalDensity.current
    val haptic = rememberHapticClick {}
    val iconTint = MiuixTheme.colorScheme.onSurface

    LaunchedEffect(expanded, entry) {
        if (!expanded) {
            showSecondary = false
            stacked = false
            activeChild = null
            rowBoundsMap.clear()
        } else if (activeChild != null && entry.items.none { it == activeChild }) {
            showSecondary = false
            stacked = false
            activeChild = null
            rowBoundsMap.clear()
        }
    }

    if (!com.example.c001apk.compose.ui.theme.isMiuixOs4()) {
        Box(modifier = modifier) {
            top.yukonga.miuix.kmp.basic.IconButton(
                onClick = { haptic(); expanded = true },
                minWidth = 44.dp,
                minHeight = 44.dp,
            ) {
                Icon(icon, contentDescription, modifier = Modifier.size(22.dp), tint = iconTint)
            }
            GlobalPopupBlur(expanded)
            ConfiguredMenuHaptics {
                top.yukonga.miuix.kmp.overlay.OverlayListPopup(
                    show = expanded,
                    onDismissRequest = {
                        expanded = false
                        activeChild = null
                    },
                    alignment = top.yukonga.miuix.kmp.basic.PopupPositionProvider.Align.End,
                    renderInRootScaffold = true,
                ) {
                    top.yukonga.miuix.kmp.basic.ListPopupColumn {
                        androidx.compose.animation.AnimatedContent(
                            targetState = activeChild,
                            transitionSpec = {
                                val enteringSub = targetState != null
                                val spec = androidx.compose.animation.core.tween<androidx.compose.ui.unit.IntOffset>(
                                    durationMillis = 220,
                                    easing = androidx.compose.animation.core.FastOutSlowInEasing,
                                )
                                val fadeSpec = androidx.compose.animation.core.tween<Float>(durationMillis = 180)
                                val enter = androidx.compose.animation.slideInHorizontally(spec) {
                                    if (enteringSub) it / 3 else -it / 3
                                } + androidx.compose.animation.fadeIn(fadeSpec)
                                val exit = androidx.compose.animation.slideOutHorizontally(spec) {
                                    if (enteringSub) -it / 3 else it / 3
                                } + androidx.compose.animation.fadeOut(fadeSpec)
                                androidx.compose.animation.ContentTransform(
                                    targetContentEnter = enter,
                                    initialContentExit = exit,
                                    sizeTransform = androidx.compose.animation.SizeTransform(clip = true),
                                )
                            },
                            label = "os3-cascading-menu",
                        ) { currentParent ->
                            androidx.compose.foundation.layout.Column {
                                if (currentParent == null) {
                                    entry.items.forEach { item ->
                                        val hasChildren = !item.children.isNullOrEmpty()
                                        val itemEnabled = entry.enabled && item.enabled
                                        val fg = if (itemEnabled) MiuixTheme.colorScheme.onSurface else MiuixTheme.colorScheme.disabledOnSurface
                                        top.yukonga.miuix.kmp.basic.Surface(
                                            onClick = {
                                                haptic()
                                                if (hasChildren) {
                                                    activeChild = item
                                                } else {
                                                    expanded = false
                                                    item.onClick?.invoke()
                                                }
                                            },
                                            enabled = itemEnabled,
                                            color = Color.Transparent,
                                            contentColor = fg,
                                        ) {
                                            androidx.compose.foundation.layout.Row(
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .padding(horizontal = 20.dp, vertical = 12.dp),
                                                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
                                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                            ) {
                                                androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
                                                    top.yukonga.miuix.kmp.basic.Text(
                                                        text = item.text,
                                                        style = MiuixTheme.textStyles.main,
                                                        color = if (item.selected) MiuixTheme.colorScheme.primary else fg,
                                                    )
                                                    item.summary?.takeIf { it.isNotBlank() }?.let { summary ->
                                                        top.yukonga.miuix.kmp.basic.Text(
                                                            text = summary,
                                                            style = MiuixTheme.textStyles.footnote1,
                                                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                                        )
                                                    }
                                                }
                                                if (hasChildren) {
                                                    Icon(
                                                        MiuixSymbols.ChevronForward,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp),
                                                        tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
                                                    )
                                                } else if (item.selected) {
                                                    Icon(
                                                        MiuixSymbols.Ok,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(18.dp),
                                                        tint = MiuixTheme.colorScheme.primary,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    top.yukonga.miuix.kmp.basic.Surface(
                                        onClick = {
                                            haptic()
                                            activeChild = null
                                        },
                                        color = Color.Transparent,
                                        contentColor = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                    ) {
                                        androidx.compose.foundation.layout.Row(
                                            modifier = Modifier
                                                .heightIn(min = 44.dp)
                                                .padding(horizontal = 16.dp, vertical = 10.dp),
                                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                MiuixSymbols.Back,
                                                contentDescription = "返回",
                                                modifier = Modifier.size(16.dp),
                                                tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                            )
                                            top.yukonga.miuix.kmp.basic.Text(
                                                text = currentParent.text,
                                                style = MiuixTheme.textStyles.footnote1,
                                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                            )
                                        }
                                    }
                                    currentParent.children.orEmpty().forEach { subItem ->
                                        val fg = if (subItem.enabled) MiuixTheme.colorScheme.onSurface else MiuixTheme.colorScheme.disabledOnSurface
                                        top.yukonga.miuix.kmp.basic.Surface(
                                            onClick = {
                                                haptic()
                                                expanded = false
                                                activeChild = null
                                                subItem.onClick?.invoke()
                                            },
                                            enabled = subItem.enabled,
                                            color = Color.Transparent,
                                            contentColor = fg,
                                        ) {
                                            androidx.compose.foundation.layout.Row(
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .padding(horizontal = 20.dp, vertical = 12.dp),
                                                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
                                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                            ) {
                                                top.yukonga.miuix.kmp.basic.Text(
                                                    text = subItem.text,
                                                    style = MiuixTheme.textStyles.main,
                                                    color = if (subItem.selected) MiuixTheme.colorScheme.primary else fg,
                                                    modifier = Modifier.weight(1f),
                                                )
                                                if (subItem.selected) {
                                                    Icon(
                                                        MiuixSymbols.Ok,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(18.dp),
                                                        tint = MiuixTheme.colorScheme.primary,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return
    }
    GlobalPopupBlur(expanded)
    if (inTopBar) {
        Box(modifier = modifier.glassPopupAnchor(anchor, cornerRadius = GlassTopAppBarDefaults.ButtonSize / 2)) {
            GlassIconButton(
                onClick = { haptic(); expanded = true },
                inheritTopBarMaterial = false,
                backdrop = activeGlassBackdrop(),
                material = top.yukonga.miuix.kmp.glass.GlassPopupDefaults.material(),
                surfaceAlpha = rememberTopBarButtonSurfaceAlpha(),
            ) {
                Icon(
                    icon,
                    contentDescription,
                    modifier = Modifier.size(24.dp).glassPopupAnchorContent(anchor),
                    tint = iconTint,
                )
            }
        }
    } else {
        top.yukonga.miuix.kmp.basic.IconButton(
            onClick = { haptic(); expanded = true },
            modifier = modifier.glassPopupAnchor(anchor, cornerRadius = 16.dp),
            minWidth = 44.dp,
            minHeight = 44.dp,
        ) {
            Icon(
                icon,
                contentDescription,
                modifier = Modifier.size(22.dp).glassPopupAnchorContent(anchor),
                tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
            )
        }
    }

    RegisterGlassOverlay {
        GlassTransformPopup(
            show = expanded,
            onDismissRequest = {
                showSecondary = false
                stacked = false
                activeChild = null
                expanded = false
            },
            anchor = anchor,
            backdrop = backdrop,
            anchorContent = {
                Icon(icon, contentDescription, modifier = Modifier.size(24.dp), tint = iconTint)
            },
            stacked = stacked,
            onMeasured = { primaryWidth = with(density) { it.width.toDp() } },
        ) {
            entry.items.forEachIndexed { index, item ->
                val hasChildren = !item.children.isNullOrEmpty()
                GlassPopupItem(
                    text = item.text,
                    summary = item.summary,
                    enabled = entry.enabled && item.enabled,
                    selected = item.selected,
                    showArrow = hasChildren,
                    arrowRotation = { if (stacked && activeChild == item) 90f * (1f - anchor.secondaryBackProgress) else 0f },
                    modifier = Modifier.onGloballyPositioned {
                        if (!stacked) rowBoundsMap[index] = it.boundsInWindow()
                    },
                    onClick = {
                        haptic()
                        if (hasChildren) {
                            frozenBounds = rowBoundsMap[index] ?: Rect.Zero
                            activeChild = item
                            stacked = true
                            showSecondary = true
                        } else {
                            expanded = false
                            item.onClick?.invoke()
                        }
                    },
                )
            }
        }
        GlassSecondaryPopup(
            show = showSecondary,
            onDismissRequest = { showSecondary = false },
            anchorBounds = frozenBounds,
            backdrop = backdrop,
            materialAnchor = anchor,
            sizing = GlassPopupSizing(minWidth = primaryWidth),
            onDismissFinished = { stacked = false },
        ) {
            activeChild?.children.orEmpty().forEach { subItem ->
                GlassPopupItem(
                    text = subItem.text,
                    summary = subItem.summary,
                    enabled = subItem.enabled,
                    selected = subItem.selected,
                    onClick = {
                        haptic()
                        showSecondary = false
                        stacked = false
                        activeChild = null
                        expanded = false
                        subItem.onClick?.invoke()
                    },
                )
            }
        }
    }
}

@Composable
fun MiuixActionMenuButton(
    actions: List<MenuAction>,
    modifier: Modifier = Modifier,
    contentDescription: String = "更多选项",
    icon: ImageVector = MiuixSymbols.More,
    enabled: Boolean = true,
    inTopBar: Boolean = false,
) {
    var expanded by remember { mutableStateOf(false) }
    val anchor = rememberGlassPopupAnchor()
    val backdrop = activeWindowGlassBackdrop()
    val haptic = rememberHapticClick {}
    val iconTint = if (inTopBar) MiuixTheme.colorScheme.onSurface else MiuixTheme.colorScheme.onSurfaceVariantActions

    if (!com.example.c001apk.compose.ui.theme.isMiuixOs4()) {
        Box(modifier = modifier) {
            top.yukonga.miuix.kmp.basic.IconButton(
                onClick = { if (enabled) { haptic(); expanded = true } },
                enabled = enabled,
                minWidth = 44.dp,
                minHeight = 44.dp,
            ) {
                Icon(
                    icon,
                    contentDescription,
                    modifier = Modifier.size(22.dp),
                    tint = if (enabled) iconTint else MiuixTheme.colorScheme.disabledOnSurface,
                )
            }
            MiuixActionMenu(expanded = expanded, onDismiss = { expanded = false }, actions = actions)
        }
        return
    }
    GlobalPopupBlur(expanded)
    if (inTopBar) {
        Box(modifier = modifier.glassPopupAnchor(anchor, cornerRadius = GlassTopAppBarDefaults.ButtonSize / 2)) {
            GlassIconButton(
                onClick = { if (enabled) { haptic(); expanded = true } },
                inheritTopBarMaterial = false,
                backdrop = activeGlassBackdrop(),
                material = top.yukonga.miuix.kmp.glass.GlassPopupDefaults.material(),
                surfaceAlpha = rememberTopBarButtonSurfaceAlpha(),
            ) {
                Icon(
                    icon,
                    contentDescription,
                    modifier = Modifier.size(24.dp).glassPopupAnchorContent(anchor),
                    tint = if (enabled) iconTint else MiuixTheme.colorScheme.disabledOnSurface,
                )
            }
        }
    } else {
        top.yukonga.miuix.kmp.basic.IconButton(
            onClick = { if (enabled) { haptic(); expanded = true } },
            enabled = enabled,
            minWidth = 44.dp,
            minHeight = 44.dp,
            modifier = modifier.contentPress(pressedScale = 0.92f).glassPopupAnchor(anchor, cornerRadius = 16.dp),
        ) {
            Icon(
                icon,
                contentDescription,
                modifier = Modifier.size(22.dp).glassPopupAnchorContent(anchor),
                tint = if (enabled) iconTint else MiuixTheme.colorScheme.disabledOnSurface,
            )
        }
    }

    RegisterGlassOverlay {
        GlassTransformPopup(
            show = expanded,
            onDismissRequest = { expanded = false },
            anchor = anchor,
            backdrop = backdrop,
            anchorContent = {
                Icon(icon, contentDescription, modifier = Modifier.size(24.dp), tint = iconTint)
            },
        ) {
            actions.forEach { action ->
                GlassPopupItem(
                    text = action.title,
                    icon = action.icon,
                    enabled = action.enabled,
                    onClick = {
                        haptic()
                        expanded = false
                        action.onClick()
                    },
                )
            }
        }
    }
}

@Composable
fun MiuixActionMenu(expanded: Boolean, onDismiss: () -> Unit, actions: List<MenuAction>) {
    GlobalPopupBlur(expanded)
    ConfiguredMenuHaptics {
        OverlayDropdownPopup(entry = actionEntry(actions), show = expanded, onDismiss = onDismiss,
            onDismissFinished = {}, maxHeight = null,
            dropdownColors = DropdownDefaults.dropdownColors(), renderInRootScaffold = true)
    }
}

@Composable
private fun actionEntry(actions: List<MenuAction>): DropdownEntry {
    val foreground = MiuixTheme.colorScheme.onSurface
    return DropdownEntry(actions.map { action ->
        DropdownItem(text = action.title, enabled = action.enabled, onClick = action.onClick,
            icon = action.icon?.let { vector ->
                { modifier ->
                    Icon(vector, null, modifier.testTag("action-menu-icon-${action.title}"), tint = foreground)
                }
            })
    })
}

@Composable
private fun ConfiguredMenuHaptics(content: @Composable () -> Unit) {
    val click = rememberHapticClick {}
    val haptics = remember(click) {
        object : HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = click()
        }
    }
    CompositionLocalProvider(LocalHapticFeedback provides haptics, content = content)
}
