package com.example.c001apk.compose.ui.component.design

import androidx.compose.foundation.layout.*
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.ui.theme.isMiuix
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.theme.MiuixTheme

internal val LocalRefreshContentOffset = staticCompositionLocalOf { 0.dp }

/** Combines scaffold padding with animated rail insets lazily during layout (zero recomposition). */
private class RailScaffoldPaddingValues(
    private val base: PaddingValues,
    private val railInsets: WindowInsets?,
    private val minBottom: Dp,
    private val density: Density,
) : PaddingValues {
    override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp {
        val extra = railInsets?.let { with(density) { it.getLeft(this, layoutDirection).toDp() } } ?: 0.dp
        return base.calculateLeftPadding(layoutDirection) + extra
    }

    override fun calculateTopPadding(): Dp = base.calculateTopPadding()

    override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp {
        val extra = railInsets?.let { with(density) { it.getRight(this, layoutDirection).toDp() } } ?: 0.dp
        return base.calculateRightPadding(layoutDirection) + extra
    }

    override fun calculateBottomPadding(): Dp = maxOf(base.calculateBottomPadding(), minBottom)
}

internal class DerivedPaddingValues(
    private val base: PaddingValues,
    private val extraStart: Dp = 0.dp,
    private val extraTop: Dp = 0.dp,
    private val extraEnd: Dp = 0.dp,
    private val extraBottom: Dp = 0.dp,
    private val includeStart: Boolean = true,
    private val includeTop: Boolean = true,
    private val includeEnd: Boolean = true,
    private val includeBottom: Boolean = true,
    private val minBottom: Dp = 0.dp,
) : PaddingValues {
    override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp {
        val isLtr = layoutDirection == LayoutDirection.Ltr
        val baseVal = if (if (isLtr) includeStart else includeEnd) base.calculateLeftPadding(layoutDirection) else 0.dp
        return baseVal + if (isLtr) extraStart else extraEnd
    }

    override fun calculateTopPadding(): Dp =
        (if (includeTop) base.calculateTopPadding() else 0.dp) + extraTop

    override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp {
        val isLtr = layoutDirection == LayoutDirection.Ltr
        val baseVal = if (if (isLtr) includeEnd else includeStart) base.calculateRightPadding(layoutDirection) else 0.dp
        return baseVal + if (isLtr) extraEnd else extraStart
    }

    override fun calculateBottomPadding(): Dp {
        val baseVal = if (includeBottom) maxOf(base.calculateBottomPadding(), minBottom) else 0.dp
        return baseVal + extraBottom
    }
}

internal fun PaddingValues.withInsets(
    extraStart: Dp = 0.dp,
    extraTop: Dp = 0.dp,
    extraEnd: Dp = 0.dp,
    extraBottom: Dp = 0.dp,
    includeStart: Boolean = true,
    includeTop: Boolean = true,
    includeEnd: Boolean = true,
    includeBottom: Boolean = true,
    minBottom: Dp = 0.dp,
): PaddingValues = DerivedPaddingValues(
    base = this,
    extraStart = extraStart,
    extraTop = extraTop,
    extraEnd = extraEnd,
    extraBottom = extraBottom,
    includeStart = includeStart,
    includeTop = includeTop,
    includeEnd = includeEnd,
    includeBottom = includeBottom,
    minBottom = minBottom,
)

@Composable
fun Scaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    containerColor: Color = Color.Unspecified,
    contentColor: Color = MaterialTheme.colorScheme.onBackground,
    contentWindowInsets: WindowInsets = ScaffoldDefaults.contentWindowInsets,
    topBarSurfaceAlpha: Float = .82f,
    recordBackdrop: Boolean = true,
    content: @Composable (PaddingValues) -> Unit,
) {
    val miuix = isMiuix()
    val os4 = com.example.c001apk.compose.ui.theme.isMiuixOs4()
    val backdrop = if (recordBackdrop) rememberPageBackdrop() else null
    val headerScroll = remember { HeaderScrollState() }
    val navigationPadding = LocalNavigationPadding.current
    val railInsets = LocalGlassRailInsets.current
    val density = LocalDensity.current
    val view = androidx.compose.ui.platform.LocalView.current
    val tabBarHost = remember(backdrop, view) { TabBarHost(view, backdrop) }
    val currentTopBar by rememberUpdatedState(topBar)
    val currentBottomBar by rememberUpdatedState(bottomBar)
    val stableTopBar = remember { movableContentOf { currentTopBar() } }
    val stableBottomBar = remember { movableContentOf { currentBottomBar() } }
    CompositionLocalProvider(
        androidx.compose.material3.LocalContentColor provides contentColor,
        top.yukonga.miuix.kmp.theme.LocalContentColor provides contentColor,
        LocalPageBackdrop provides backdrop,
        LocalInsidePageBackdrop provides false,
        LocalHeaderScrollState provides headerScroll,
    ) {
        top.yukonga.miuix.kmp.basic.Scaffold(
            modifier = modifier,
            topBar = {
                if (os4) stableTopBar()
                else BlurredBar(backdrop, surfaceAlpha = topBarSurfaceAlpha) { stableTopBar() }
            },
            bottomBar = {
                if (os4) stableBottomBar()
                else BlurredBar(backdrop) { stableBottomBar() }
            },
            snackbarHost = snackbarHost,
            floatingActionButton = { Box(Modifier.padding(bottom = navigationPadding)) { floatingActionButton() } },
            contentWindowInsets = contentWindowInsets,
            containerColor = if (containerColor != Color.Unspecified) containerColor
                else if (miuix) MiuixTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceContainer,
        ) { padding ->
            val bodyPadding = remember(padding, railInsets, navigationPadding, density) {
                RailScaffoldPaddingValues(padding, railInsets, navigationPadding, density)
            }
            Box(Modifier.consumeWindowInsets(padding)) {
                Box(Modifier.pageBackdrop(backdrop, trackPosition = !os4)) {
                    CompositionLocalProvider(
                        LocalInsidePageBackdrop provides true,
                        LocalTabBarHost provides tabBarHost,
                    ) {
                        content(bodyPadding)
                    }
                }
                TabBarOverlayHost(tabBarHost, Modifier.matchParentSize())
            }
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RefreshContainer(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    indicatorTopInset: Dp = 0.dp,
    indicatorPadding: PaddingValues? = null,
    onPullProgress: ((Float) -> Unit)? = null,
    topAppBarScrollBehavior: ScrollBehavior? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val miuix = isMiuix()
    val density = LocalDensity.current
    var contentOffset by remember(miuix) { mutableStateOf(0.dp) }
    val currentOffset by rememberUpdatedState(if (miuix) contentOffset else 0.dp)
    val resolvedTopInset = indicatorPadding?.calculateTopPadding() ?: indicatorTopInset
    val currentInset by rememberUpdatedState(if (miuix) resolvedTopInset else 0.dp)
    val updateOffset by rememberUpdatedState<(Float) -> Unit> { y ->
        contentOffset = if (miuix) with(density) { y.coerceAtLeast(0f).toDp() } else 0.dp
    }
    val currentContent by rememberUpdatedState(content)
    val body = remember { movableContentOf {
        // Pinned overlays must share the displacement introduced by the native refresh header.
        Box(Modifier.fillMaxSize()
            .onGloballyPositioned { updateOffset(it.positionInParent().y) }
            .drawWithContent {
                val top = if (currentOffset > 0.dp) currentInset.toPx() else 0f
                clipRect(top = top.coerceIn(0f, size.height)) { this@drawWithContent.drawContent() }
            }) {
            CompositionLocalProvider(LocalRefreshContentOffset provides currentOffset) { currentContent() }
        }
    } }
    if (miuix) {
        val state = top.yukonga.miuix.kmp.basic.rememberPullToRefreshState()
        val effectivePadding = indicatorPadding ?: PaddingValues(top = indicatorTopInset)
        top.yukonga.miuix.kmp.basic.PullToRefresh(
            isRefreshing = isRefreshing, onRefresh = onRefresh, modifier = modifier,
            pullToRefreshState = state,
            contentPadding = effectivePadding,
            topAppBarScrollBehavior = topAppBarScrollBehavior,
            onPullProgress = onPullProgress,
            color = MiuixTheme.colorScheme.primary,
            refreshTexts = listOf("下拉刷新", "松开刷新", "正在刷新", "刷新完成"),
            refreshTextStyle = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceVariantSummary),
        ) { body() }
    } else {
        val pullState = rememberPullToRefreshState()
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            state = pullState,
            modifier = modifier,
            indicator = {
                val pad = indicatorPadding?.withInsets(includeTop = false, includeBottom = false) ?: PaddingValues()
                PullToRefreshDefaults.LoadingIndicator(
                    state = pullState,
                    isRefreshing = isRefreshing,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(pad),
                )
            },
        ) { body() }
    }
}
