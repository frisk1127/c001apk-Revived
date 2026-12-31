package com.example.c001apk.compose.ui.component.design

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.ui.component.rememberHapticClick
import kotlinx.coroutines.delay
import top.yukonga.miuix.kmp.basic.DropdownDefaults
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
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
import top.yukonga.miuix.kmp.layout.CascadingPopupDefaults
import top.yukonga.miuix.kmp.popup.OverlayDropdownPopup
import top.yukonga.miuix.kmp.theme.MiuixTheme

data class MenuAction(
    val title: String,
    val icon: ImageVector? = null,
    val enabled: Boolean = true,
    val dividerBefore: Boolean = false,
    val onClick: () -> Unit,
)

internal class GlassOverlayEntry(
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
    val entry = remember(host) { GlassOverlayEntry(latestContent) }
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
    var requestedOpen by remember { mutableStateOf(false) }
    var overlayMounted by remember(inTopBar) { mutableStateOf(inTopBar) }
    var backdropHeld by remember { mutableStateOf(false) }
    val anchor = rememberGlassPopupAnchor()
    val haptic = rememberHapticClick {}
    val iconTint = MiuixTheme.colorScheme.onSurface

    if (!com.example.c001apk.compose.ui.theme.isMiuixOs4()) {
        if (requestedOpen) GlobalPopupBlur(true)
        ConfiguredMenuHaptics {
            top.yukonga.miuix.kmp.menu.OverlayIconCascadingDropdownMenu(
                entry = entry,
                modifier = modifier.contentPress(pressedScale = .92f),
                minWidth = 44.dp,
                minHeight = 44.dp,
                onExpandedChange = { requestedOpen = it },
            ) {
                Icon(icon, contentDescription, modifier = Modifier.size(22.dp), tint = iconTint)
            }
        }
        return
    }
    if (inTopBar) {
        val topBarSurfaceAlpha = rememberTopBarButtonSurfaceAlpha()
        GlassIconButton(
            onClick = {
                haptic()
                backdropHeld = true
                overlayMounted = true
                requestedOpen = true
            },
            inheritTopBarMaterial = false,
            backdrop = activeGlassBackdrop(),
            material = GlassPopupDefaults.material(),
            surfaceAlpha = topBarSurfaceAlpha,
            modifier = modifier
                .focusProperties { canFocus = false }
                .glassPopupAnchor(
                    anchor = anchor,
                    cornerRadius = GlassTopAppBarDefaults.ButtonSize / 2,
                    floating = topBarSurfaceAlpha < 0.5f,
                ),
        ) {
            Icon(
                icon,
                contentDescription,
                modifier = Modifier.size(24.dp).glassPopupAnchorContent(anchor),
                tint = iconTint,
            )
        }
    } else {
        top.yukonga.miuix.kmp.basic.IconButton(
            onClick = {
                haptic()
                backdropHeld = true
                overlayMounted = true
                requestedOpen = true
            },
            modifier = modifier.glassPopupAnchor(anchor, cornerRadius = 16.dp, floating = true),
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

    if (!overlayMounted) return

    val backdrop = activeWindowGlassBackdrop(active = backdropHeld)
    if (backdropHeld) {
        GlobalPopupBlur(requestedOpen)
    }

    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    var frozenEntry by remember { mutableStateOf(entry) }
    var submenu by remember { mutableStateOf(false) }
    var submenuPresent by remember { mutableStateOf(false) }
    var submenuIndex by remember { mutableStateOf<Int?>(null) }
    var dismissAfterSecondary by remember { mutableStateOf(false) }
    var submenuAnchor by remember { mutableStateOf(Rect.Zero) }
    var primaryWidth by remember { mutableStateOf(GlassPopupDefaults.MinWidth) }
    val rowBoundsMap = remember { mutableStateMapOf<Int, Rect>() }

    // Always track latest entry while closed or open; only freeze during submenu-selection dismiss.
    val activeEntry = if (dismissAfterSecondary) frozenEntry else entry
    LaunchedEffect(requestedOpen, submenuPresent, inTopBar) {
        if (requestedOpen) {
            backdropHeld = true
        } else {
            submenu = false
            dismissAfterSecondary = false
            if (!submenuPresent) {
                delay(1000L)
                backdropHeld = false
                if (!inTopBar) {
                    overlayMounted = false
                }
            }
        }
    }

    val activeParent = submenuIndex?.let { activeEntry.items.getOrNull(it) }
    val submenuShown = requestedOpen && submenu && !activeParent?.children.isNullOrEmpty()
    val secondaryActive = submenuShown || submenuPresent
    val arrowTurn = CascadingPopupDefaults.arrowRotation(layoutDirection)
    val submenuArrow = animateFloatAsState(
        targetValue = if (submenuShown) arrowTurn else 0f,
        animationSpec = CascadingPopupDefaults.arrowSpring(submenuShown),
        label = "cascadingMenuArrow",
    )

    RegisterGlassOverlay {
        // Keep show state inside the overlay host so GlassTransformPopup always mounts with
        // show = false for one frame before transitioning false -> true (smooth enter every time).
        var popupShown by remember { mutableStateOf(false) }
        LaunchedEffect(requestedOpen) {
            if (requestedOpen) {
                withFrameNanos {}
                popupShown = true
            } else {
                popupShown = false
            }
        }
        val primaryPopupBackdrop = if (secondaryActive && backdrop != null) rememberLayerBackdrop() else null
        val secondaryBackdrop = if (primaryPopupBackdrop != null && backdrop != null) {
            remember(backdrop, primaryPopupBackdrop) {
                object : Backdrop {
                    override val isCoordinatesDependent = true
                    override val offsetResidualX: Float get() = backdrop.offsetResidualX
                    override val offsetResidualY: Float get() = backdrop.offsetResidualY

                    override fun DrawScope.drawBackdrop(
                        density: Density,
                        coordinates: LayoutCoordinates?,
                        layerBlock: (GraphicsLayerScope.() -> Unit)?,
                        downscaleFactor: Float,
                    ) {
                        with(backdrop) { drawBackdrop(density, coordinates, layerBlock, downscaleFactor) }
                        with(primaryPopupBackdrop) { drawBackdrop(density, coordinates, layerBlock, downscaleFactor) }
                    }
                }
            }
        } else {
            backdrop
        }

        // Record the primary menu outside the secondary popup so the secondary samples both page and primary.
        Box(
            if (primaryPopupBackdrop != null) {
                Modifier.matchParentSize().layerBackdrop(primaryPopupBackdrop)
            } else {
                Modifier.matchParentSize()
            },
        ) {
            GlassTransformPopup(
                show = popupShown,
                onDismissRequest = {
                    if (submenuPresent) {
                        dismissAfterSecondary = false
                        submenu = false
                    } else {
                        requestedOpen = false
                    }
                },
                anchor = anchor,
                backdrop = backdrop,
                anchorContent = {
                    Icon(icon, contentDescription, modifier = Modifier.size(24.dp), tint = iconTint)
                },
                stacked = submenuShown || (dismissAfterSecondary && submenuPresent),
                onMeasured = { primaryWidth = with(density) { it.width.toDp() } },
            ) {
                activeEntry.items.forEachIndexed { index, item ->
                    val hasChildren = !item.children.isNullOrEmpty()
                    GlassPopupItem(
                        text = item.text,
                        summary = item.summary,
                        enabled = activeEntry.enabled && item.enabled,
                        selected = item.selected,
                        showArrow = hasChildren,
                        arrowRotation = {
                            if (submenuIndex == index) {
                                submenuArrow.value * (1f - anchor.secondaryBackProgress)
                            } else {
                                0f
                            }
                        },
                        modifier = if (hasChildren) {
                            Modifier.onGloballyPositioned { coordinates ->
                                if (!submenuPresent) rowBoundsMap[index] = coordinates.boundsInWindow()
                            }
                        } else {
                            Modifier
                        },
                        onClick = {
                            haptic()
                            if (hasChildren) {
                                if (popupShown && !submenuPresent) {
                                    submenuAnchor = rowBoundsMap[index] ?: Rect.Zero
                                    submenuIndex = index
                                    dismissAfterSecondary = false
                                    submenuPresent = true
                                    submenu = true
                                }
                            } else {
                                requestedOpen = false
                                item.onClick?.invoke()
                            }
                        },
                    )
                }
            }
        }

        if (secondaryActive) {
            GlassSecondaryPopup(
                show = submenuShown,
                onDismissRequest = {
                    dismissAfterSecondary = false
                    submenu = false
                },
                anchorBounds = submenuAnchor,
                backdrop = secondaryBackdrop,
                materialAnchor = anchor,
                sizing = GlassPopupSizing(minWidth = primaryWidth),
                onDismissFinished = {
                    submenuPresent = false
                    submenuIndex = null
                    if (dismissAfterSecondary) {
                        dismissAfterSecondary = false
                        requestedOpen = false
                    }
                },
            ) {
                activeParent?.let { parent ->
                    GlassPopupItem(
                        text = parent.text,
                        summary = parent.summary,
                        selected = parent.selected,
                        showArrow = true,
                        arrowRotation = { submenuArrow.value * (1f - anchor.secondaryBackProgress) },
                        onClick = {
                            haptic()
                            dismissAfterSecondary = false
                            submenu = false
                        },
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(
                            horizontal = GlassPopupDefaults.DividerPaddingHorizontal,
                            vertical = GlassPopupDefaults.DividerPaddingVertical,
                        ),
                        thickness = GlassPopupDefaults.DividerThickness,
                    )
                    parent.children.orEmpty().forEach { subItem ->
                        GlassPopupItem(
                            text = subItem.text,
                            summary = subItem.summary,
                            enabled = activeEntry.enabled && parent.enabled && subItem.enabled,
                            selected = subItem.selected,
                            onClick = {
                                haptic()
                                // Freeze current entry snapshot and collapse secondary before dismissing primary.
                                frozenEntry = activeEntry
                                dismissAfterSecondary = true
                                submenu = false
                                subItem.onClick?.invoke()
                            },
                        )
                    }
                }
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
    var requestedOpen by remember { mutableStateOf(false) }
    var overlayMounted by remember(inTopBar) { mutableStateOf(inTopBar) }
    var backdropHeld by remember { mutableStateOf(false) }
    val anchor = rememberGlassPopupAnchor()
    val haptic = rememberHapticClick {}
    val iconTint = if (inTopBar) MiuixTheme.colorScheme.onSurface else MiuixTheme.colorScheme.onSurfaceVariantActions

    if (!com.example.c001apk.compose.ui.theme.isMiuixOs4()) {
        Box(modifier = modifier) {
            top.yukonga.miuix.kmp.basic.IconButton(
                onClick = {
                    if (enabled) {
                        haptic()
                        overlayMounted = true
                        requestedOpen = true
                    }
                },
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
            if (overlayMounted) {
                var os3Expanded by remember { mutableStateOf(false) }
                LaunchedEffect(requestedOpen) { os3Expanded = requestedOpen }
                MiuixActionMenu(
                    expanded = os3Expanded,
                    onDismiss = { requestedOpen = false },
                    onDismissFinished = { if (!requestedOpen && !inTopBar) overlayMounted = false },
                    actions = actions,
                )
            }
        }
        return
    }
    if (inTopBar) {
        val topBarSurfaceAlpha = rememberTopBarButtonSurfaceAlpha()
        GlassIconButton(
            onClick = {
                if (enabled) {
                    haptic()
                    backdropHeld = true
                    overlayMounted = true
                    requestedOpen = true
                }
            },
            inheritTopBarMaterial = false,
            backdrop = activeGlassBackdrop(),
            material = GlassPopupDefaults.material(),
            surfaceAlpha = topBarSurfaceAlpha,
            modifier = modifier
                .focusProperties { canFocus = false }
                .glassPopupAnchor(
                    anchor = anchor,
                    cornerRadius = GlassTopAppBarDefaults.ButtonSize / 2,
                    floating = topBarSurfaceAlpha < 0.5f,
                ),
        ) {
            Icon(
                icon,
                contentDescription,
                modifier = Modifier.size(24.dp).glassPopupAnchorContent(anchor),
                tint = if (enabled) iconTint else MiuixTheme.colorScheme.disabledOnSurface,
            )
        }
    } else {
        top.yukonga.miuix.kmp.basic.IconButton(
            onClick = {
                if (enabled) {
                    haptic()
                    backdropHeld = true
                    overlayMounted = true
                    requestedOpen = true
                }
            },
            enabled = enabled,
            minWidth = 44.dp,
            minHeight = 44.dp,
            modifier = modifier.contentPress(pressedScale = 0.92f).glassPopupAnchor(anchor, cornerRadius = 16.dp, floating = true),
        ) {
            Icon(
                icon,
                contentDescription,
                modifier = Modifier.size(22.dp).glassPopupAnchorContent(anchor),
                tint = if (enabled) iconTint else MiuixTheme.colorScheme.disabledOnSurface,
            )
        }
    }

    if (!overlayMounted) return

    val backdrop = activeWindowGlassBackdrop(active = backdropHeld)
    if (backdropHeld) {
        GlobalPopupBlur(requestedOpen)
    }
    LaunchedEffect(requestedOpen, inTopBar) {
        if (requestedOpen) {
            backdropHeld = true
        } else {
            delay(1000L)
            backdropHeld = false
            if (!inTopBar) {
                overlayMounted = false
            }
        }
    }

    RegisterGlassOverlay {
        var popupShown by remember { mutableStateOf(false) }
        LaunchedEffect(requestedOpen) {
            if (requestedOpen) {
                withFrameNanos {}
                popupShown = true
            } else {
                popupShown = false
            }
        }
        GlassTransformPopup(
            show = popupShown,
            onDismissRequest = { requestedOpen = false },
            anchor = anchor,
            backdrop = backdrop,
            anchorContent = {
                Icon(icon, contentDescription, modifier = Modifier.size(24.dp), tint = iconTint)
            },
        ) {
            actions.forEachIndexed { index, action ->
                if (action.dividerBefore && index > 0) {
                    HorizontalDivider(
                        modifier = Modifier.padding(
                            horizontal = GlassPopupDefaults.DividerPaddingHorizontal,
                            vertical = GlassPopupDefaults.DividerPaddingVertical,
                        ),
                        thickness = GlassPopupDefaults.DividerThickness,
                    )
                }
                GlassPopupItem(
                    text = action.title,
                    icon = action.icon,
                    enabled = action.enabled,
                    onClick = {
                        haptic()
                        requestedOpen = false
                        action.onClick()
                    },
                )
            }
        }
    }
}

@Composable
fun MiuixActionMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    actions: List<MenuAction>,
    onDismissFinished: () -> Unit = {},
) {
    GlobalPopupBlur(expanded)
    ConfiguredMenuHaptics {
        OverlayDropdownPopup(entry = actionEntry(actions), show = expanded, onDismiss = onDismiss,
            onDismissFinished = onDismissFinished, maxHeight = null,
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
