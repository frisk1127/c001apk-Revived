package com.example.c001apk.compose.ui.app

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import com.example.c001apk.compose.ui.component.design.DropdownMenu
import com.example.c001apk.compose.ui.component.design.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import com.example.c001apk.compose.ui.component.design.FloatingActionButton
import com.example.c001apk.compose.ui.component.design.HorizontalDivider
import com.example.c001apk.compose.ui.component.design.Icon
import com.example.c001apk.compose.ui.component.design.IconButton
import com.example.c001apk.compose.ui.component.design.LocalCustomTopBarScrolled
import com.example.c001apk.compose.ui.component.design.LocalHeaderScrollActive
import com.example.c001apk.compose.ui.component.design.MiuixTabTopAppBar
import com.example.c001apk.compose.ui.component.design.ReportHeaderScroll
import com.example.c001apk.compose.ui.component.design.Scaffold
import com.example.c001apk.compose.ui.component.design.SecondaryTabRow
import com.example.c001apk.compose.ui.component.design.Tab
import androidx.compose.material3.TabRowDefaults
import com.example.c001apk.compose.ui.component.design.Text
import com.example.c001apk.compose.ui.component.design.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityOptionsCompat
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.c001apk.compose.R
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.logic.state.LoadingState
import com.example.c001apk.compose.ui.component.BackButton
import com.example.c001apk.compose.ui.component.cards.AppInfoCard
import com.example.c001apk.compose.ui.component.cards.LoadingCard
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.feed.reply.ReplyActivity
import com.example.c001apk.compose.util.CookieUtil.isLogin
import com.example.c001apk.compose.util.ReportType
import com.example.c001apk.compose.util.downloadApk
import com.example.c001apk.compose.util.makeToast
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import kotlinx.coroutines.launch
import me.onebone.toolbar.CollapsingToolbarScaffold
import me.onebone.toolbar.ExperimentalToolbarApi
import me.onebone.toolbar.ScrollStrategy
import me.onebone.toolbar.rememberCollapsingToolbarScaffoldState
import com.example.c001apk.compose.ui.component.MoreMenuButton

/**
 * Created by bggRGjQaUbCoE on 2024/6/10
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalToolbarApi::class)
@Composable
fun AppScreen(
    onBackClick: () -> Unit,
    packageName: String,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
    onSearch: (String, String, String) -> Unit,
    onReport: (String, ReportType) -> Unit,
) {

    val viewModel =
        hiltViewModel<AppViewModel, AppViewModel.ViewModelFactory>(key = packageName) { factory ->
            factory.create(packageName)
        }

    val context = LocalContext.current

    val tabList by lazy { listOf("最近回复", "最新发布", "热度排序") }
    var dropdownMenuExpanded by remember { mutableStateOf(false) }

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = {
            tabList.size
        }
    )
    val scope = rememberCoroutineScope()
    var refreshState by remember { mutableStateOf(false) }
    var isPulling by remember { mutableStateOf(false) }
    LaunchedEffect(pagerState.currentPage) { isPulling = false }

    val state = rememberCollapsingToolbarScaffoldState()
    val expandBeforeRefresh = remember(state) {
        object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                // 列表到顶后，先把应用栏展开，剩余拖动距离再交给刷新层。
                return if (available.y > 0f) Offset(0f, state.toolbarState.dispatchRawDelta(available.y))
                    else Offset.Zero
            }
        }
    }

    val windowInsets = WindowInsets.systemBars
    var isScrollingUp by remember { mutableStateOf(false) }
    val miuix = com.example.c001apk.compose.ui.theme.isMiuix()
    val headerScrolled = state.toolbarState.progress < 0.98f
    val onTabSelected: (Int) -> Unit = { index ->
        if (pagerState.currentPage == index) {
            refreshState = true
        }
        scope.launch { pagerState.animateScrollToPage(index) }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            if (miuix) {
                MiuixTabTopAppBar(
                    title = viewModel.title,
                    tabs = if (viewModel.appState is LoadingState.Success && viewModel.commentStatus == 1) tabList else emptyList(),
                    selectedTabIndex = pagerState.currentPage,
                    onTabSelected = onTabSelected,
                    scrollableTabs = false,
                    navigationIcon = {
                        BackButton { onBackClick() }
                    },
                    actions = {
                        if (viewModel.appState is LoadingState.Success) {
                            val ctx = androidx.compose.ui.platform.LocalContext.current
                            androidx.compose.foundation.layout.Row(
                                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                            ) {
                                com.example.c001apk.compose.ui.component.design.MiuixTopBarIconButton(
                                    onClick = rememberHapticClick { onSearch(viewModel.title, "apk", viewModel.id) },
                                ) {
                                    top.yukonga.miuix.kmp.basic.Icon(
                                        com.example.c001apk.compose.ui.component.design.MiuixSymbols.Search,
                                        contentDescription = "搜索",
                                    )
                                }
                                com.example.c001apk.compose.ui.component.design.MiuixActionMenuButton(
                                    inTopBar = true,
                                    actions = buildList {
                                        if (isLogin) {
                                            add(com.example.c001apk.compose.ui.component.design.MenuAction(
                                                if (viewModel.isFollowed) ctx.getString(R.string.menu_unfollow) else ctx.getString(R.string.menu_follow),
                                                com.example.c001apk.compose.ui.component.design.MiuixSymbols.Favorites,
                                            ) { viewModel.onGetFollowApk() })
                                        }
                                        add(com.example.c001apk.compose.ui.component.design.MenuAction(
                                            if (viewModel.isBlocked) ctx.getString(R.string.menu_unblock) else "拉黑",
                                            com.example.c001apk.compose.ui.component.design.MiuixSymbols.Blocklist,
                                        ) { viewModel.blockApp() })
                                    },
                                )
                            }
                        }
                    },
                )
            } else {
                CompositionLocalProvider(LocalCustomTopBarScrolled provides headerScrolled) {
                    TopAppBar(
                        windowInsets = WindowInsets.systemBars
                            .only(WindowInsetsSides.Start + WindowInsetsSides.Top),
                        navigationIcon = {
                            BackButton { onBackClick() }
                        },
                        title = if (state.toolbarState.progress == 0f) viewModel.title else "",
                        actions = {
                            if (viewModel.appState is LoadingState.Success) {
                                Row(Modifier.wrapContentSize(Alignment.TopEnd)) {
                                    IconButton(
                                        onClick = {
                                            onSearch(viewModel.title, "apk", viewModel.id)
                                        }
                                    ) {
                                        Icon(Icons.Default.Search, contentDescription = "搜索")
                                    }
                                    Box {
                                        MoreMenuButton { dropdownMenuExpanded = true }
                                        DropdownMenu(
                                            expanded = dropdownMenuExpanded,
                                            onDismissRequest = { dropdownMenuExpanded = false }
                                        ) {
                                            if (isLogin) {
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            if (viewModel.isFollowed) {
                                                                stringResource(id = R.string.menu_unfollow)
                                                            } else {
                                                                stringResource(id = R.string.menu_follow)
                                                            }
                                                        )
                                                    },
                                                    onClick = {
                                                        dropdownMenuExpanded = false
                                                        viewModel.onGetFollowApk()
                                                    }
                                                )
                                            }
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        if (viewModel.isBlocked) {
                                                            stringResource(id = R.string.menu_unblock)
                                                        } else {
                                                            "拉黑"
                                                        }
                                                    )
                                                },
                                                onClick = {
                                                    dropdownMenuExpanded = false
                                                    viewModel.blockApp()
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                        ),
                    )
                }
            }
        },
        floatingActionButton = {
            if (isLogin) {
                AnimatedVisibility(
                    visible = isScrollingUp,
                    enter = slideInVertically { it * 2 },
                    exit = slideOutVertically { it * 2 },
                    modifier = Modifier.navigationBarsPadding(),
                ) {
                    FloatingActionButton(
                        onClick = rememberHapticClick {
                            val intent = Intent(context, ReplyActivity::class.java)
                            intent.putExtra("type", "createFeed")
                            intent.putExtra("targetType", "apk")
                            intent.putExtra(
                                "targetId",
                                "${1000000000 + (viewModel.id.toIntOrNull() ?: 4599)}"
                            )
                            val animationBundle = ActivityOptionsCompat.makeCustomAnimation(
                                context,
                                R.anim.anim_bottom_sheet_slide_up,
                                R.anim.anim_bottom_sheet_slide_down
                            ).toBundle()
                            ContextCompat.startActivity(context, intent, animationBundle)
                        }
                    ) {
                        Icon(
                            painter = rememberDrawablePainter(
                                ResourcesCompat.getDrawable(
                                    context.resources,
                                    R.drawable.outline_note_alt_24,
                                    context.theme
                                )
                            ),
                            contentDescription = null
                        )
                    }
                }
            }
        },
    ) { bodyPadding ->
        val topBarHeight = bodyPadding.calculateTopPadding()
        if (miuix) {
            val navPadding = WindowInsets.navigationBars
                .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
                .asPaddingValues()
            val contentPadding = PaddingValues(
                top = topBarHeight,
                bottom = navPadding.calculateBottomPadding(),
            )
            when (viewModel.appState) {
                LoadingState.Loading, LoadingState.Empty, is LoadingState.Error -> {
                    ReportHeaderScroll(false)
                    Box(modifier = Modifier.fillMaxSize().padding(top = topBarHeight)) {
                        LoadingCard(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = 10.dp),
                            state = viewModel.appState,
                            onClick = if (viewModel.appState is LoadingState.Loading) null
                            else viewModel::refresh
                        )
                    }
                }

                is LoadingState.Success -> {
                    val appData = (viewModel.appState as? LoadingState.Success)?.response
                    if (viewModel.commentStatus == 1) {
                        ReportHeaderScroll(headerScrolled)
                        CollapsingToolbarScaffold(
                            state = state,
                            scrollStrategy = ScrollStrategy.ExitUntilCollapsed,
                            enabled = !isPulling,
                            modifier = Modifier.fillMaxSize(),
                            toolbar = {
                                Spacer(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(topBarHeight)
                                )
                                top.yukonga.miuix.kmp.basic.Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = topBarHeight + 6.dp, start = 10.dp, end = 10.dp, bottom = 6.dp)
                                        .parallax(0.5f)
                                        .graphicsLayer {
                                            alpha = state.toolbarState.progress
                                        },
                                ) {
                                    AppInfoCard(
                                        data = appData,
                                        onDownloadApk = viewModel::onGetDownloadLink,
                                    )
                                }
                            },
                        ) {
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier.fillMaxSize(),
                            ) { index ->
                                AppContentScreen(
                                    refreshState = refreshState,
                                    resetRefreshState = {
                                        refreshState = false
                                    },
                                    id = viewModel.id,
                                    appCommentSort = when (index) {
                                        0 -> EMPTY_STRING
                                        1 -> "&sort=dateline_desc"
                                        2 -> "&sort=popular"
                                        else -> EMPTY_STRING
                                    },
                                    appCommentTitle = when (index) {
                                        0 -> "最近回复"
                                        1 -> "最新发布"
                                        2 -> "热度排序"
                                        else -> "最近回复"
                                    },
                                    onViewUser = onViewUser,
                                    onViewFeed = onViewFeed,
                                    onOpenLink = onOpenLink,
                                    onCopyText = onCopyText,
                                    onReport = onReport,
                                    beforeRefreshScrollConnection = expandBeforeRefresh,
                                    onPullProgress = { progress ->
                                        if (pagerState.currentPage == index) isPulling = progress > 0f
                                    },
                                    isScrollingUp = {
                                        isScrollingUp = it
                                    },
                                    paddingValues = PaddingValues(bottom = navPadding.calculateBottomPadding()),
                                    needTopPadding = false,
                                )
                            }
                        }
                    } else {
                        ReportHeaderScroll(false)
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = topBarHeight),
                        ) {
                            top.yukonga.miuix.kmp.basic.Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                            ) {
                                AppInfoCard(
                                    data = appData,
                                    onDownloadApk = viewModel::onGetDownloadLink,
                                )
                            }
                            Box(modifier = Modifier.fillMaxSize()) {
                                Text(
                                    modifier = Modifier
                                        .padding(16.dp)
                                        .align(Alignment.Center),
                                    text = viewModel.commentStatusText,
                                )
                            }
                        }
                    }
                }
            }
        } else {
            ReportHeaderScroll(headerScrolled)
            CollapsingToolbarScaffold(
                state = state,
                scrollStrategy = ScrollStrategy.ExitUntilCollapsed,
                enabled = !isPulling,
                modifier = Modifier.fillMaxSize(),
                toolbar = {
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(topBarHeight)
                    )
                    if (viewModel.appState !is LoadingState.Error) {
                        androidx.compose.material3.Surface(
                            modifier = Modifier
                                .padding(top = topBarHeight + 6.dp, start = 10.dp, end = 10.dp, bottom = 6.dp)
                                .windowInsetsPadding(windowInsets.only(WindowInsetsSides.Start))
                                .parallax(0.5f)
                                .graphicsLayer {
                                    alpha = state.toolbarState.progress
                                },
                            shape = androidx.compose.material3.MaterialTheme.shapes.large,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.surfaceBright,
                        ) {
                            AppInfoCard(
                                data = (viewModel.appState as? LoadingState.Success)?.response,
                                onDownloadApk = viewModel::onGetDownloadLink,
                            )
                        }
                    }
                }
            ) {

                Column(modifier = Modifier.fillMaxSize()) {
                    when (viewModel.appState) {
                        LoadingState.Loading, LoadingState.Empty, is LoadingState.Error -> {
                            Box(modifier = Modifier.fillMaxSize()) {
                                LoadingCard(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .padding(horizontal = 10.dp),
                                    state = viewModel.appState,
                                    onClick = if (viewModel.appState is LoadingState.Loading) null
                                    else viewModel::refresh
                                )
                            }
                        }

                        is LoadingState.Success -> {

                            if (viewModel.commentStatus == 1) {
                                SecondaryTabRow(
                                    labels = tabList,
                                    onTabSelected = onTabSelected,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .windowInsetsPadding(windowInsets.only(WindowInsetsSides.Start)),
                                    selectedTabIndex = pagerState.currentPage,
                                    indicator = {
                                        TabRowDefaults.SecondaryIndicator(
                                            Modifier
                                                .tabIndicatorOffset(
                                                    pagerState.currentPage,
                                                    matchContentSize = true
                                                )
                                                .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                        )
                                    },
                                    divider = {}
                                ) {
                                    tabList.forEachIndexed { index, tab ->
                                        Tab(
                                            selected = pagerState.currentPage == index,
                                            onClick = rememberHapticClick { onTabSelected(index) },
                                            text = { Text(text = tab) }
                                        )
                                    }
                                }

                                HorizontalPager(
                                    state = pagerState
                                ) { index ->
                                    AppContentScreen(
                                        refreshState = refreshState,
                                        resetRefreshState = {
                                            refreshState = false
                                        },
                                        id = viewModel.id,
                                        appCommentSort = when (index) {
                                            0 -> EMPTY_STRING
                                            1 -> "&sort=dateline_desc"
                                            2 -> "&sort=popular"
                                            else -> EMPTY_STRING

                                        },
                                        appCommentTitle = when (index) {
                                            0 -> "最近回复"
                                            1 -> "最新发布"
                                            2 -> "热度排序"
                                            else -> "最近回复"
                                        },
                                        onViewUser = onViewUser,
                                        onViewFeed = onViewFeed,
                                        onOpenLink = onOpenLink,
                                        onCopyText = onCopyText,
                                        onReport = onReport,
                                        beforeRefreshScrollConnection = expandBeforeRefresh,
                                        onPullProgress = { progress ->
                                            if (pagerState.currentPage == index) isPulling = progress > 0f
                                        },
                                        isScrollingUp = {
                                            isScrollingUp = it
                                        }
                                    )
                                }

                            } else {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    Text(
                                        modifier = Modifier
                                            .padding(16.dp)
                                            .align(Alignment.Center),
                                        text = viewModel.commentStatusText,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    when {
        viewModel.downloadApk -> {
            viewModel.reset()
            context.downloadApk(
                viewModel.downloadUrl,
                "${viewModel.title}-${viewModel.versionName}-${viewModel.versionCode}.apk"
            )
        }
    }

    viewModel.toastText?.let {
        context.makeToast(it)
        viewModel.resetToastText()
    }

}
