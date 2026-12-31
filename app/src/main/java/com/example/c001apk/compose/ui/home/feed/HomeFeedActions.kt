package com.example.c001apk.compose.ui.home.feed

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import com.example.c001apk.compose.ui.component.design.FloatingActionButton
import com.example.c001apk.compose.ui.component.design.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.util.isScrollingUp
import kotlinx.coroutines.launch

@OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun HomeFeedActions(
    listState: LazyListState,
    isActive: Boolean,
    canPublish: Boolean,
    showBackToTop: Boolean = true,
    onPublish: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val scrollingUp = listState.isScrollingUp()
    val canScrollToTop = showBackToTop && rememberBackToTopVisible(listState)
    var returningToTop by remember { mutableStateOf(false) }
    val miuix = com.example.c001apk.compose.ui.theme.isMiuix()
    val buttonColor = if (miuix) top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer
    val iconColor = if (miuix) top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer

    val spatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<androidx.compose.ui.unit.IntOffset>()
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    AnimatedVisibility(
        visible = isActive && scrollingUp && (canPublish || canScrollToTop),
        enter = fadeIn(if (miuix) tween(180) else effectsSpec) + slideInVertically(
            animationSpec = if (miuix) spring(dampingRatio = 0.9f, stiffness = 500f) else spatialSpec,
            initialOffsetY = { it },
        ),
        exit = fadeOut(if (miuix) tween(140) else effectsSpec) + slideOutVertically(
            animationSpec = if (miuix) tween(200, easing = FastOutLinearInEasing) else spatialSpec,
            targetOffsetY = { it },
        ),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AnimatedVisibility(
                visible = canScrollToTop,
                enter = fadeIn(tween(160)) + scaleIn(initialScale = 0.8f) +
                    expandVertically(expandFrom = Alignment.Bottom),
                exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.8f) +
                    shrinkVertically(shrinkTowards = Alignment.Bottom),
            ) {
                val onScrollTop = rememberHapticClick {
                    if (!returningToTop) {
                        returningToTop = true
                        scope.launch {
                            try {
                                listState.animateScrollToItem(0)
                            } finally {
                                returningToTop = false
                            }
                        }
                    }
                }
                if (miuix) {
                    FloatingActionButton(
                        modifier = Modifier.padding(bottom = if (canPublish) 12.dp else 0.dp),
                        containerColor = buttonColor,
                        contentColor = iconColor,
                        onClick = onScrollTop,
                    ) {
                        Icon(Icons.Rounded.ArrowUpward, contentDescription = "回到顶部")
                    }
                } else {
                    androidx.compose.material3.SmallFloatingActionButton(
                        modifier = Modifier.padding(bottom = if (canPublish) 12.dp else 0.dp),
                        shape = MaterialTheme.shapes.medium,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        onClick = onScrollTop,
                    ) {
                        Icon(Icons.Rounded.ArrowUpward, contentDescription = "回到顶部")
                    }
                }
            }
            if (canPublish) {
                FloatingActionButton(
                    containerColor = buttonColor,
                    contentColor = iconColor,
                    onClick = rememberHapticClick(onClick = onPublish),
                ) {
                    Icon(Icons.Default.Add, contentDescription = "发布动态")
                }
            }
        }
    }
}

@Composable
internal fun rememberBackToTopVisible(listState: LazyListState): Boolean {
    var visible by remember(listState) { mutableStateOf(false) }
    LaunchedEffect(listState) {
        val heights = mutableMapOf<Int, Int>()
        snapshotFlow { listState.layoutInfo }.collect { layout ->
            layout.visibleItemsInfo.forEach { heights[it.index] = it.size + layout.mainAxisItemSpacing }
            val first = listState.firstVisibleItemIndex
            val viewport = layout.viewportEndOffset - layout.viewportStartOffset
            // Count measured pixels, including header items and unusually tall posts.
            val distance = (0 until first).sumOf { heights[it]?.toLong() ?: viewport.toLong() } +
                listState.firstVisibleItemScrollOffset
            visible = viewport > 0 && distance >= viewport * 2L
        }
    }
    return visible
}
