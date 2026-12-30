package com.example.c001apk.compose.ui.main

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.nav.gesture.PredictiveBackHandler
import kotlin.math.roundToInt

@Composable
internal fun FeedSplitLayout(
    showDetail: Boolean,
    detailContent: @Composable () -> Unit,
    mainBackground: @Composable () -> Unit = {},
    canHandleBack: Boolean = false,
    onClose: () -> Unit = {},
    mainContent: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val progress = remember { Animatable(if (showDetail) 1f else 0f) }
    LaunchedEffect(showDetail) {
        progress.animateTo(
            if (showDetail) 1f else 0f,
            spring(dampingRatio = 1f, stiffness = 350f),
        )
    }
    val keepDetail = showDetail || progress.value > 0f
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val safeHorizontalInsets = WindowInsets.systemBars
        .union(WindowInsets.captionBar)
        .union(WindowInsets.displayCutout)
        .only(WindowInsetsSides.Horizontal)
    val startInsetPx = if (layoutDirection == LayoutDirection.Ltr) {
        safeHorizontalInsets.getLeft(density, layoutDirection)
    } else {
        safeHorizontalInsets.getRight(density, layoutDirection)
    }
    val endInsetPx = if (layoutDirection == LayoutDirection.Ltr) {
        safeHorizontalInsets.getRight(density, layoutDirection)
    } else {
        safeHorizontalInsets.getLeft(density, layoutDirection)
    }

    Layout(
        modifier = Modifier.fillMaxSize().clipToBounds(),
        content = {
            // Isolate interior seam insets so camera cutouts are never applied twice across the split seam.
            val mainInsetModifier = if (keepDetail) {
                Modifier.consumeWindowInsets(safeHorizontalInsets.only(WindowInsetsSides.End))
            } else {
                Modifier
            }
            Box(modifier = Modifier.fillMaxSize().clipToBounds().then(mainInsetModifier)) {
                mainBackground()
                mainContent()
            }
            if (keepDetail) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds()
                        .consumeWindowInsets(safeHorizontalInsets.only(WindowInsetsSides.Start)),
                ) {
                    detailContent()
                }
            }
        },
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val usableWidth = (width - startInsetPx - endInsetPx).coerceAtLeast(0)
        // Reserve each side's physical safe inset on its outer edge so both panes share identical usable width.
        val detailWidth = (endInsetPx + usableWidth / 2).coerceIn(0, width)
        val mainWidth = (width - (detailWidth * progress.value.coerceIn(0f, 1f)).roundToInt()).coerceIn(0, width)
        val main = measurables[0].measure(
            constraints.copy(minWidth = mainWidth, maxWidth = mainWidth),
        )
        val detail = measurables.getOrNull(1)?.measure(
            constraints.copy(minWidth = detailWidth, maxWidth = detailWidth),
        )
        layout(width, constraints.maxHeight) {
            main.placeRelative(0, 0)
            detail?.placeRelative(mainWidth, 0)
        }
    }
    PredictiveBackHandler(
        enabled = showDetail && canHandleBack,
        onProgress = { events -> events.collect { progress.snapTo(1f - it.progress) } },
        onCommit = { scope.launch { progress.animateTo(0f); onClose() } },
        onCancel = { scope.launch { progress.animateTo(1f) } },
    )
}
