package com.example.c001apk.compose.ui.component.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.dialog
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.theme.isMiuix
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassScrollableTabRow
import top.yukonga.miuix.kmp.glass.GlassTabRow
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
    colors: TopAppBarColors? = null,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    pinnedBottomContent: (@Composable () -> Unit)? = null,
    showPinnedBottom: Boolean = false,
    snapBand: Boolean = false,
) {
    if (isMiuix()) {
        SideEffect {
            scrollBehavior?.state?.let {
                it.heightOffsetLimit = 0f
                it.heightOffset = 0f
            }
        }
        val os4 = com.example.c001apk.compose.ui.theme.isMiuixOs4()
        val scrolled = (LocalHeaderScrollState.current?.effectiveScrolled ?: false) || showPinnedBottom
        val surfaceColor = colors?.containerColor ?: MiuixTheme.colorScheme.surface
        if (!os4) {
            Column(modifier = modifier.fillMaxWidth().background(barBackground(surfaceColor))) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(windowInsets)
                        .height(64.dp)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    navigationIcon()
                    Box(Modifier.weight(1f).padding(horizontal = 10.dp), contentAlignment = Alignment.CenterStart) {
                        CompositionLocalProvider(
                            LocalContentColor provides MiuixTheme.colorScheme.onSurface,
                            top.yukonga.miuix.kmp.theme.LocalContentColor provides MiuixTheme.colorScheme.onSurface,
                            LocalTextStyle provides MiuixTheme.textStyles.title3.copy(color = MiuixTheme.colorScheme.onSurface),
                            content = title,
                        )
                    }
                    actions()
                }
                if (showPinnedBottom && pinnedBottomContent != null) {
                    Box(Modifier.fillMaxWidth()) {
                        pinnedBottomContent()
                    }
                }
            }
            return
        }
        val overhangPx = with(LocalDensity.current) { GlassTopAppBarDefaults.BandOverhang.roundToPx() }
        val backdropActive = activeGlassBackdrop() != null
        CompositionLocalProvider(
            LocalBlurredBar provides backdropActive,
            LocalCustomTopBarScrolled provides scrolled,
        ) {
            Layout(
                modifier = modifier,
                content = {
                    ProgressiveHeaderBand(
                        scrolled = scrolled,
                        surfaceColor = surfaceColor,
                        snapBand = snapBand,
                    )
                    val railInsets = LocalGlassRailInsets.current
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(windowInsets)
                            .then(if (railInsets != null) Modifier.windowInsetsPadding(railInsets) else Modifier)
                            .height(64.dp)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        navigationIcon()
                        Box(Modifier.weight(1f).padding(horizontal = 10.dp), contentAlignment = Alignment.CenterStart) {
                            CompositionLocalProvider(
                                LocalContentColor provides MiuixTheme.colorScheme.onSurface,
                                top.yukonga.miuix.kmp.theme.LocalContentColor provides MiuixTheme.colorScheme.onSurface,
                                LocalTextStyle provides MiuixTheme.textStyles.title3.copy(color = MiuixTheme.colorScheme.onSurface),
                                content = title,
                            )
                        }
                        actions()
                    }
                    if (pinnedBottomContent != null) {
                        Box(Modifier.fillMaxWidth()) {
                            pinnedBottomContent()
                        }
                    }
                },
            ) { measurables, constraints ->
                val loose = constraints.copy(minHeight = 0)
                val mainBar = measurables[1].measure(loose)
                val pinnedBar = if (measurables.size > 2) measurables[2].measure(loose) else null
                val showPinned = showPinnedBottom && pinnedBar != null
                val headerHeight = mainBar.height + if (showPinned) pinnedBar!!.height else 0
                val bandHeight = headerHeight + overhangPx
                val band = measurables[0].measure(
                    Constraints.fixed(constraints.maxWidth, bandHeight.coerceAtLeast(0)),
                )
                layout(constraints.maxWidth, headerHeight) {
                    band.place(0, 0)
                    mainBar.place(0, 0)
                    if (showPinned) {
                        pinnedBar!!.place(0, mainBar.height)
                    }
                }
            }
        }
    } else {
        val barColors = colors ?: TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        )
        if (pinnedBottomContent != null) {
            Column(modifier = modifier.fillMaxWidth().background(barColors.containerColor)) {
                androidx.compose.material3.TopAppBar(
                    title = title,
                    navigationIcon = navigationIcon,
                    actions = actions,
                    windowInsets = windowInsets,
                    colors = barColors,
                    scrollBehavior = scrollBehavior,
                )
                if (showPinnedBottom) {
                    pinnedBottomContent()
                }
            }
        } else {
            androidx.compose.material3.TopAppBar(
                title = title,
                modifier = modifier,
                navigationIcon = navigationIcon,
                actions = actions,
                windowInsets = windowInsets,
                colors = barColors,
                scrollBehavior = scrollBehavior,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
    colors: TopAppBarColors? = null,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    fadeTitleWithRail: Boolean = false,
) {
    if (isMiuix()) {
        SideEffect { scrollBehavior?.state?.let { it.heightOffsetLimit = 0f; it.heightOffset = 0f } }
        val surfaceColor = colors?.containerColor ?: MiuixTheme.colorScheme.surface
        val scrolled = LocalHeaderScrollState.current?.effectiveScrolled ?: false
        if (com.example.c001apk.compose.ui.theme.isMiuixOs4()) {
            val railInsets = LocalGlassRailInsets.current
            val railState = if (fadeTitleWithRail) LocalGlassRailState.current else null
            GlassTopAppBar(
                title = title,
                isContentScrolled = scrolled,
                expandable = false,
                progressiveBlur = isMiuixBlurEnabled(),
                backdrop = activeGlassBackdrop(),
                bandBrush = GlassTopAppBarDefaults.bandBrush(surfaceColor),
                modifier = modifier,
                contentModifier = if (railInsets != null) Modifier.windowInsetsPadding(railInsets) else Modifier,
                titleAlpha = { railState?.progress ?: 1f },
                navigationIcon = navigationIcon,
                actions = actions,
            )
        } else {
            top.yukonga.miuix.kmp.basic.SmallTopAppBar(
                title = title,
                color = barBackground(surfaceColor),
                modifier = modifier,
                navigationIcon = navigationIcon,
                actions = actions,
            )
        }
    } else androidx.compose.material3.TopAppBar(
        title = { androidx.compose.material3.Text(title, style = MaterialTheme.typography.titleLarge) },
        modifier = modifier,
        navigationIcon = navigationIcon,
        actions = actions,
        windowInsets = windowInsets,
        colors = colors ?: TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        scrollBehavior = scrollBehavior,
    )
}

@Composable
fun MiuixTabTopAppBar(
    title: String,
    subtitle: String? = null,
    tabs: List<String> = emptyList(),
    selectedTabIndex: Int = 0,
    onTabSelected: (Int) -> Unit = {},
    scrollableTabs: Boolean = tabs.size > 4,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    modifier: Modifier = Modifier,
    fadeTitleWithRail: Boolean = false,
) {
    val haptic = rememberHapticClick {}
    val backdrop = activeGlassBackdrop()
    val scrolled = LocalHeaderScrollState.current?.effectiveScrolled ?: false
    val surfaceColor = MiuixTheme.colorScheme.surface
    if (!com.example.c001apk.compose.ui.theme.isMiuixOs4()) {
        Column(modifier = modifier.fillMaxWidth().background(barBackground(surfaceColor))) {
            top.yukonga.miuix.kmp.basic.SmallTopAppBar(
                title = title,
                subtitle = subtitle.orEmpty(),
                color = Color.Transparent,
                navigationIcon = navigationIcon,
                actions = actions,
            )
            if (tabs.isNotEmpty()) {
                val safeIndex = selectedTabIndex.coerceIn(tabs.indices)
                BoxWithConstraints(
                    Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Horizontal))
                        .padding(start = 8.dp, end = 8.dp, bottom = 8.dp)
                ) {
                    top.yukonga.miuix.kmp.basic.TabRowWithContour(
                        tabs = tabs,
                        selectedTabIndex = safeIndex,
                        onTabSelected = { haptic(); onTabSelected(it) },
                        minWidth = 56.dp,
                        maxWidth = maxWidth.coerceAtLeast(56.dp),
                        colors = top.yukonga.miuix.kmp.basic.TabRowDefaults.tabRowColors(
                            backgroundColor = Color.Transparent,
                            selectedBackgroundColor = MiuixTheme.colorScheme.surfaceContainer,
                            contentColor = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            selectedContentColor = MiuixTheme.colorScheme.onSurface,
                        ),
                    )
                }
            }
        }
        return
    }
    val railInsets = LocalGlassRailInsets.current
    val railState = if (fadeTitleWithRail) LocalGlassRailState.current else null
    GlassTopAppBar(
        title = title,
        subtitle = subtitle.orEmpty(),
        isContentScrolled = scrolled,
        expandable = false,
        progressiveBlur = isMiuixBlurEnabled(),
        backdrop = backdrop,
        bandBrush = GlassTopAppBarDefaults.bandBrush(surfaceColor),
        modifier = modifier,
        contentModifier = if (railInsets != null) Modifier.windowInsetsPadding(railInsets) else Modifier,
        titleAlpha = { railState?.progress ?: 1f },
        navigationIcon = navigationIcon,
        actions = actions,
        bottomContent = {
            if (tabs.isNotEmpty()) {
                val safeIndex = selectedTabIndex.coerceIn(tabs.indices)
                val tabModifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 8.dp)
                val tabSurfaceAlpha = if (scrolled) 1f else 0f
                if (scrollableTabs) {
                    AutoTrackingScrollableTabs(
                        tabs = tabs,
                        selectedIndex = safeIndex,
                        onSelect = { haptic(); onTabSelected(it) },
                        backdrop = backdrop,
                        surfaceAlpha = tabSurfaceAlpha,
                        modifier = tabModifier,
                    )
                } else {
                    GlassTabRow(
                        tabs = tabs,
                        selectedIndex = safeIndex,
                        onSelect = { haptic(); onTabSelected(it) },
                        backdrop = backdrop,
                        surfaceAlpha = tabSurfaceAlpha,
                        modifier = tabModifier,
                    )
                }
            }
        },
    )
}

@Composable
fun ElevatedCard(
    modifier: Modifier = Modifier,
    shape: Shape = CardDefaults.elevatedShape,
    colors: CardColors? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (isMiuix()) {
        val nativeColors = colors?.let {
            top.yukonga.miuix.kmp.basic.CardColors(it.containerColor, it.contentColor)
        } ?: top.yukonga.miuix.kmp.basic.CardDefaults.defaultColors()
        top.yukonga.miuix.kmp.basic.Card(
            modifier = modifier,
            cornerRadius = top.yukonga.miuix.kmp.basic.CardDefaults.CornerRadius,
            colors = nativeColors,
        ) {
            CompositionLocalProvider(
                LocalContentColor provides nativeColors.contentColor,
                top.yukonga.miuix.kmp.theme.LocalContentColor provides nativeColors.contentColor,
            ) { content() }
        }
    } else {
        androidx.compose.material3.ElevatedCard(
            modifier = modifier,
            shape = if (shape == CardDefaults.elevatedShape) MaterialTheme.shapes.large else shape,
            colors = colors ?: CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceBright,
            ),
            content = content,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CircularProgressIndicator(
    modifier: Modifier = Modifier,
    strokeWidth: Dp = ProgressIndicatorDefaults.CircularStrokeWidth,
    strokeCap: StrokeCap = ProgressIndicatorDefaults.CircularIndeterminateStrokeCap,
) {
    if (isMiuix()) {
        top.yukonga.miuix.kmp.basic.CircularProgressIndicator(modifier = modifier, strokeWidth = strokeWidth)
    } else {
        androidx.compose.material3.LoadingIndicator(modifier = modifier)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LinearProgressIndicator(progress: () -> Float, modifier: Modifier = Modifier) {
    if (isMiuix()) {
        top.yukonga.miuix.kmp.basic.LinearProgressIndicator(progress = progress(), modifier = modifier)
    } else {
        androidx.compose.material3.LinearProgressIndicator(
            progress = progress,
            modifier = modifier,
            strokeCap = StrokeCap.Round,
            drawStopIndicator = {},
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LinearProgressIndicator(modifier: Modifier = Modifier) {
    if (isMiuix()) top.yukonga.miuix.kmp.basic.LinearProgressIndicator(modifier = modifier)
    else androidx.compose.material3.LinearWavyProgressIndicator(modifier = modifier)
}

@Composable
fun ListItem(
    headlineContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    overlineContent: (@Composable () -> Unit)? = null,
    supportingContent: (@Composable () -> Unit)? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    if (isMiuix()) {
        top.yukonga.miuix.kmp.basic.BasicComponent(
            modifier = modifier,
            startAction = leadingContent?.let { { Box(Modifier.padding(end = 12.dp)) { it() } } },
            endActions = { trailingContent?.invoke() },
        ) {
            overlineContent?.invoke()
            headlineContent()
            CompositionLocalProvider(
                LocalContentColor provides MiuixTheme.colorScheme.onSurfaceVariantSummary,
                top.yukonga.miuix.kmp.theme.LocalContentColor provides MiuixTheme.colorScheme.onSurfaceVariantSummary,
            ) {
                supportingContent?.invoke()
            }
        }
    } else {
        androidx.compose.material3.ListItem(headlineContent, modifier, overlineContent,
            supportingContent, leadingContent, trailingContent)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModalBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(),
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (isMiuix()) {
        var visible by rememberModalOverlayVisibility()
        val maxHeight = LocalConfiguration.current.screenHeightDp.dp * 0.88f
        GlobalPopupBlur(visible)
        val sheetBody: @Composable (PaddingValues) -> Unit = { innerPadding ->
            CompositionLocalProvider(
                LocalContentColor provides MiuixTheme.colorScheme.onSurface,
                top.yukonga.miuix.kmp.theme.LocalContentColor provides MiuixTheme.colorScheme.onSurface,
            ) {
                Column(Modifier.fillMaxWidth().padding(innerPadding).heightIn(max = maxHeight), content = content)
            }
        }
        val closeAction: @Composable () -> Unit = {
            top.yukonga.miuix.kmp.basic.IconButton(
                modifier = Modifier.padding(end = 12.dp),
                minWidth = 44.dp,
                minHeight = 44.dp,
                onClick = com.example.c001apk.compose.ui.component.rememberHapticClick { visible = false },
            ) {
                top.yukonga.miuix.kmp.basic.Icon(MiuixSymbols.Close, "关闭", modifier = Modifier.size(24.dp))
            }
        }
        if (com.example.c001apk.compose.ui.theme.isMiuixOs4()) {
            GlassBottomSheet(
                show = visible,
                title = title,
                backdrop = activeWindowGlassBackdrop(),
                onDismissRequest = { visible = false },
                onDismissFinished = onDismissRequest,
                modifier = modifier.testTag("miuix-sheet").semantics { dialog() },
                insideMargin = DpSize(0.dp, 8.dp),
                endAction = closeAction,
                content = sheetBody,
            )
        } else {
            top.yukonga.miuix.kmp.overlay.OverlayBottomSheet(
                show = visible,
                title = title,
                onDismissRequest = { visible = false },
                onDismissFinished = onDismissRequest,
                modifier = modifier.testTag("miuix-sheet").semantics { dialog() },
                insideMargin = DpSize(0.dp, 8.dp),
                endAction = closeAction,
            ) {
                sheetBody(PaddingValues())
            }
        }
        return
    }
    androidx.compose.material3.ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        content = content,
    )
}
