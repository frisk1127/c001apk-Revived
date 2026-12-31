package com.example.c001apk.compose.ui.component.design

import android.app.Activity
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.view.Window
import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import top.yukonga.miuix.kmp.blur.layerBackdrop
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.theme.isMiuix
import java.util.WeakHashMap
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.ProgressiveBlur
import top.yukonga.miuix.kmp.blur.progressiveTextureBlur
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme

internal class ModalBlurState {
    val overlays = mutableStateMapOf<Any, Unit>()
}

internal class WindowBackdropState {
    val consumers = mutableStateMapOf<Any, Unit>()
}

private val activityBlurStates = WeakHashMap<Activity, ModalBlurState>()
internal val LocalModalBlur = staticCompositionLocalOf<ModalBlurState?> { null }
internal val LocalWindowBackdropState = staticCompositionLocalOf<WindowBackdropState?> { null }
internal val LocalBlurredBar = compositionLocalOf { false }
internal val LocalNavigationPadding = compositionLocalOf { 0.dp }
internal val LocalPageBackdrop = compositionLocalOf<PageBackdrop?> { null }
internal val LocalInsidePageBackdrop = compositionLocalOf { false }
internal val LocalWindowBackdrop = compositionLocalOf<LayerBackdrop?> { null }
internal val LocalHomePadding = compositionLocalOf { PaddingValues() }

internal class HeaderScrollState {
    var hasReporter by mutableStateOf(false)
    var isScrolled by mutableStateOf(false)
    val effectiveScrolled: Boolean
        get() = isScrolled
}

internal val LocalHeaderScrollState = compositionLocalOf<HeaderScrollState?> { null }
internal val LocalHeaderScrollActive = compositionLocalOf { true }
internal val LocalCustomTopBarScrolled = compositionLocalOf<Boolean?> { null }

@Composable
internal fun ReportHeaderScroll(scrolled: Boolean) {
    val state = LocalHeaderScrollState.current ?: return
    val active = LocalHeaderScrollActive.current
    LaunchedEffect(state, active, scrolled) {
        if (active) {
            state.hasReporter = true
            state.isScrolled = scrolled
        }
    }
}

@Composable
internal fun rememberTopBarButtonSurfaceAlpha(): Float {
    val scrolled = LocalCustomTopBarScrolled.current
        ?: LocalHeaderScrollState.current?.effectiveScrolled
        ?: false
    val alpha by animateFloatAsState(
        targetValue = if (scrolled) 1f else 0f,
        animationSpec = tween(180),
        label = "topbar-button-surface-alpha",
    )
    return alpha
}

@Composable
internal fun activeGlassBackdrop(): LayerBackdrop? =
    if (isMiuixBlurEnabled() && !LocalInsidePageBackdrop.current) {
        LocalPageBackdrop.current?.layer
    } else null

@Composable
internal fun activeWindowGlassBackdrop(active: Boolean = true): LayerBackdrop? {
    val enabled = isMiuixWindowBlurEnabled()
    val state = LocalWindowBackdropState.current
    val token = remember { Any() }
    val hold = active && enabled
    DisposableEffect(state, hold) {
        if (state != null && hold) {
            state.consumers[token] = Unit
        }
        onDispose {
            state?.consumers?.remove(token)
        }
    }
    return if (enabled) LocalWindowBackdrop.current ?: LocalPageBackdrop.current?.layer else null
}

/**
 * Delays OS4 modal entry by one frame so `WindowBackdropBox` attaches `layerBackdrop`
 * and records a live frame before the glass dialog or sheet starts sampling it.
 */
@Composable
internal fun rememberModalOverlayVisibility(): MutableState<Boolean> {
    val waitForBackdrop = com.example.c001apk.compose.ui.theme.isMiuixOs4() && isMiuixWindowBlurEnabled()
    val visible = remember { mutableStateOf(!waitForBackdrop) }
    LaunchedEffect(waitForBackdrop) {
        if (waitForBackdrop) {
            withFrameNanos {}
            visible.value = true
        }
    }
    return visible
}

@Composable
fun isMiuixBlurEnabled(): Boolean = isMiuix() && LocalUserPreferences.current.blurEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

@Composable
fun isMiuixWindowBlurEnabled(): Boolean = isMiuixBlurEnabled() &&
    LocalUserPreferences.current.blurScope != com.example.c001apk.compose.BlurScope.BARS_ONLY

@Composable
internal fun rememberModalBlurState(): ModalBlurState {
    val activity = LocalActivity.current
    return remember(activity) {
        if (activity == null) ModalBlurState() else activityBlurStates.getOrPut(activity) { ModalBlurState() }
    }
}

@Composable
fun GlobalPopupBlur(visible: Boolean) {
    val state = LocalModalBlur.current ?: rememberModalBlurState()
    val token = remember { Any() }
    val active = visible && isMiuixWindowBlurEnabled()
    DisposableEffect(state, active) {
        if (active) state.overlays[token] = Unit
        onDispose { state.overlays.remove(token) }
    }
}

@Composable
internal fun Modifier.modalBackgroundBlur(state: ModalBlurState): Modifier {
    val enabled = isMiuixWindowBlurEnabled()
    val radius by animateFloatAsState(if (enabled && state.overlays.isNotEmpty()) 18f else 0f,
        animationSpec = tween(200), label = "modal-background-blur")
    if (!enabled || radius <= .1f) return this
    return graphicsLayer {
        renderEffect = if (enabled && Build.VERSION.SDK_INT >= 33 && radius > .1f) {
            RenderEffect.createBlurEffect(radius * density, radius * density, Shader.TileMode.CLAMP).asComposeRenderEffect()
        } else null
    }
}

internal class PageBackdrop(val layer: LayerBackdrop) {
    var position by mutableStateOf(Offset.Zero)
}

internal fun Modifier.pageBackdrop(backdrop: PageBackdrop?, trackPosition: Boolean = true): Modifier =
    if (backdrop == null) this
    else if (trackPosition) onGloballyPositioned { backdrop.position = it.positionInWindow() }.layerBackdrop(backdrop.layer)
    else layerBackdrop(backdrop.layer)

@Composable
internal fun rememberPageBackdrop(): PageBackdrop? {
    if (!isMiuixBlurEnabled()) return null
    val background = MiuixTheme.colorScheme.surface
    val layer = rememberLayerBackdrop(backgroundColor = background)
    return remember(layer) { PageBackdrop(layer) }
}

@Composable
internal fun ProgressiveHeaderBand(
    scrolled: Boolean,
    surfaceColor: Color = MiuixTheme.colorScheme.surface,
    modifier: Modifier = Modifier,
    snapBand: Boolean = false,
) {
    val backdrop = activeGlassBackdrop()
    val bandAlpha by animateFloatAsState(
        targetValue = if (scrolled) 1f else 0f,
        animationSpec = if (snapBand && scrolled) androidx.compose.animation.core.snap() else tween(180),
        label = "progressive-header-band-alpha",
    )
    val bandBrush = remember(surfaceColor) {
        GlassTopAppBarDefaults.bandBrush(surfaceColor)
    }
    val progressive = remember {
        ProgressiveBlur.Top.copy(startFraction = 0.25f, curve = 0.6f)
    }
    val blurModifier = if (backdrop != null && Build.VERSION.SDK_INT >= 33 && bandAlpha > 0.001f) {
        Modifier.progressiveTextureBlur(
            backdrop = backdrop,
            shape = androidx.compose.ui.graphics.RectangleShape,
            blurRadius = GlassTopAppBarDefaults.ProgressiveBlurRadius.value,
            gradient = progressive,
            enabled = true,
        )
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .graphicsLayer { alpha = bandAlpha }
            .then(blurModifier)
            .drawWithContent {
                drawContent()
                if (bandAlpha > 0.001f) {
                    drawRect(brush = bandBrush)
                }
            },
    )
}

@Composable
internal fun BlurredBar(
    backdrop: PageBackdrop?,
    modifier: Modifier = Modifier,
    surfaceAlpha: Float = .82f,
    bottomFadeHeight: Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier) {
        if (backdrop != null && Build.VERSION.SDK_INT >= 33) {
            val layer = rememberGraphicsLayer()
            val density = LocalDensity.current
            val radius = with(density) { 32.dp.toPx() }
            val effect = remember(radius) {
                RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP).asComposeRenderEffect()
            }
            val surface = MiuixTheme.colorScheme.surface
            val tint = surface.copy(alpha = surfaceAlpha.coerceIn(0f, 1f))
            val fadePx = with(density) { bottomFadeHeight.toPx() }
            var position by remember { mutableStateOf(Offset.Zero) }
            Box(
                Modifier
                    .matchParentSize()
                    .then(
                        if (fadePx > 0f) Modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                        else Modifier
                    )
                    .onGloballyPositioned { position = it.positionInWindow() }
                    .drawWithContent {
                        val margin = (radius * 3).toInt()
                        val offset = backdrop.position - position
                        // Capture only the bar and its blur margin; foreground controls stay sharp.
                        layer.record(IntSize(size.width.toInt() + margin * 2, size.height.toInt() + margin * 2)) {
                            drawRect(surface)
                            translate(margin + offset.x, margin + offset.y) { drawLayer(backdrop.layer.graphicsLayer) }
                        }
                        layer.renderEffect = effect
                        clipRect {
                            drawRect(surface)
                            translate(-margin.toFloat(), -margin.toFloat()) { drawLayer(layer) }
                            drawRect(tint)
                        }
                        if (fadePx > 0f && size.height > 1f) {
                            val fadeStart = ((size.height - fadePx) / size.height).coerceIn(0f, 0.98f)
                            drawRect(
                                brush = Brush.verticalGradient(
                                    0f to Color.Black,
                                    fadeStart to Color.Black,
                                    1f to Color.Transparent,
                                ),
                                blendMode = BlendMode.DstIn,
                            )
                        }
                    }
            )
        }
        CompositionLocalProvider(LocalBlurredBar provides (backdrop != null)) { content() }
    }
}

@Composable
internal fun barBackground(color: Color): Color = if (LocalBlurredBar.current) Color.Transparent else color

/** Translucent native activities do not share the Compose popup host. */
internal fun Window.setMiuixBlurBehind(enabled: Boolean) {
    if (Build.VERSION.SDK_INT < 31) return
    val radius = if (enabled) (24 * context.resources.displayMetrics.density).toInt() else 0
    val current = attributes
    val active = current.flags and WindowManager.LayoutParams.FLAG_BLUR_BEHIND != 0
    if (active == enabled && current.blurBehindRadius == radius) return
    attributes = current.apply {
        flags = if (enabled) flags or WindowManager.LayoutParams.FLAG_BLUR_BEHIND
            else flags and WindowManager.LayoutParams.FLAG_BLUR_BEHIND.inv()
        blurBehindRadius = radius
    }
}

@Composable
internal fun Modifier.pageScroll(state: ScrollState, padding: PaddingValues): Modifier =
    if (isMiuixBlurEnabled()) verticalScroll(state).padding(padding)
    else padding(padding).verticalScroll(state)
