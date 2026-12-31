package com.example.c001apk.compose.ui.topic

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowRight
import androidx.compose.material.icons.filled.Search
import com.example.c001apk.compose.ui.component.design.DropdownMenu
import com.example.c001apk.compose.ui.component.design.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import com.example.c001apk.compose.ui.component.design.FloatingActionButton
import com.example.c001apk.compose.ui.component.design.HorizontalDivider
import com.example.c001apk.compose.ui.component.design.Icon
import com.example.c001apk.compose.ui.component.design.IconButton
import androidx.compose.material3.MaterialTheme
import com.example.c001apk.compose.ui.component.design.RadioButton
import com.example.c001apk.compose.ui.component.design.Scaffold
import com.example.c001apk.compose.ui.component.design.SecondaryScrollableTabRow
import com.example.c001apk.compose.ui.component.design.Tab
import androidx.compose.material3.TabRowDefaults
import com.example.c001apk.compose.ui.component.design.Text
import com.example.c001apk.compose.ui.component.design.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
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
import com.example.c001apk.compose.ui.component.cards.LoadingCard
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.feed.reply.ReplyActivity
import com.example.c001apk.compose.util.CookieUtil.isLogin
import com.example.c001apk.compose.util.ReportType
import com.example.c001apk.compose.util.makeToast
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import kotlinx.coroutines.launch
import com.example.c001apk.compose.ui.component.MoreMenuButton
import com.example.c001apk.compose.ui.component.design.LocalHeaderScrollActive
import com.example.c001apk.compose.ui.component.design.MiuixCascadingMenuButton
import com.example.c001apk.compose.ui.component.design.MiuixSymbols
import com.example.c001apk.compose.ui.component.design.MiuixTabTopAppBar
import com.example.c001apk.compose.ui.theme.isMiuix
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Created by bggRGjQaUbCoE on 2024/6/9
 */

enum class ProductSortType {
    REPLY, HOT, DATELINE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicScreen(
    onBackClick: () -> Unit,
    tag: String?,
    id: String?,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
    onSearch: (String, String, String) -> Unit,
    onReport: (String, ReportType) -> Unit,
) {

    val viewModel =
        hiltViewModel<TopicViewModel, TopicViewModel.ViewModelFactory>(key = id) { factory ->
            factory.create(
                url = when {
                    !tag.isNullOrEmpty() -> "/v6/topic/newTagDetail"
                    !id.isNullOrEmpty() -> "/v6/product/detail"
                    else -> throw IllegalArgumentException("empty param")
                },
                tag = tag, id = id
            )
        }

    val context = LocalContext.current
    val miuix = isMiuix()
    val layoutDirection = LocalLayoutDirection.current
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var dropdownMenuExpanded by remember { mutableStateOf(false) }
    var sortMenuExpanded by remember { mutableStateOf(false) }
    val tabList = (viewModel.topicState as? LoadingState.Success)?.let { viewModel.tabList }.orEmpty()
    val initialPage = remember(tabList, viewModel.selectedTab) {
        tabList.map { it.pageName }.indexOf(viewModel.selectedTab).coerceAtLeast(0)
    }
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { tabList.size })
    var initializedTab by remember(id, tag) { mutableStateOf(false) }
    LaunchedEffect(tabList, initialPage) {
        if (tabList.isNotEmpty() && !initializedTab) {
            initializedTab = true
            if (pagerState.currentPage != initialPage) {
                pagerState.scrollToPage(initialPage)
            }
        }
    }
    val scope = rememberCoroutineScope()
    var refreshState by remember { mutableStateOf(false) }
    var sortType by rememberSaveable { mutableStateOf(ProductSortType.REPLY) }
    var isScrollingUp by remember { mutableStateOf(false) }
    val onTabSelected: (Int) -> Unit = { index ->
        if (pagerState.currentPage == index) {
            refreshState = true
        }
        scope.launch { pagerState.animateScrollToPage(index) }
    }
    val topTitle = (viewModel.topicState as? LoadingState.Success)?.response?.title ?: EMPTY_STRING

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .then(if (!miuix) Modifier.nestedScroll(scrollBehavior.nestedScrollConnection) else Modifier),
        topBar = {
            if (miuix) {
                MiuixTabTopAppBar(
                    title = topTitle,
                    tabs = tabList.map { it.title.orEmpty() },
                    selectedTabIndex = pagerState.currentPage,
                    onTabSelected = onTabSelected,
                    scrollableTabs = true,
                    navigationIcon = { BackButton { onBackClick() } },
                    actions = {
                        if (viewModel.topicState is LoadingState.Success) {
                            val menuEntry = remember(
                                viewModel.entityType,
                                tabList,
                                pagerState.currentPage,
                                sortType,
                                viewModel.isFollowed,
                                viewModel.isBlocked,
                                isLogin,
                            ) {
                                DropdownEntry(buildList {
                                    val currentTab = tabList.getOrNull(pagerState.currentPage)
                                    val supportsSort = (viewModel.entityType == "product" && currentTab?.title == "讨论") ||
                                        currentTab?.url?.contains("/topic/tagFeedList") == true
                                    if (supportsSort) {
                                        add(
                                            DropdownItem(
                                                text = context.getString(R.string.menu_sort),
                                                summary = context.getString(
                                                    when (sortType) {
                                                        ProductSortType.REPLY -> R.string.sort_reply
                                                        ProductSortType.HOT -> R.string.sort_hot
                                                        ProductSortType.DATELINE -> R.string.sort_dateline
                                                    }
                                                ),
                                                children = ProductSortType.entries.map { sort ->
                                                    DropdownItem(
                                                        text = context.getString(
                                                            when (sort) {
                                                                ProductSortType.REPLY -> R.string.sort_reply
                                                                ProductSortType.HOT -> R.string.sort_hot
                                                                ProductSortType.DATELINE -> R.string.sort_dateline
                                                            }
                                                        ),
                                                        selected = sort == sortType,
                                                        onClick = { sortType = sort },
                                                    )
                                                },
                                            )
                                        )
                                    }
                                    if (isLogin) {
                                        add(
                                            DropdownItem(
                                                text = context.getString(
                                                    if (viewModel.isFollowed) R.string.menu_unfollow else R.string.menu_follow
                                                ),
                                                onClick = {
                                                    if (viewModel.entityType == "topic") viewModel.onGetFollow()
                                                    else viewModel.onPostFollow()
                                                },
                                            )
                                        )
                                    }
                                    add(
                                        DropdownItem(
                                            text = context.getString(
                                                if (viewModel.isBlocked) R.string.menu_unblock else R.string.menu_block
                                            ),
                                            onClick = { viewModel.blockTopic() },
                                        )
                                    )
                                })
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                com.example.c001apk.compose.ui.component.design.MiuixTopBarIconButton(
                                    onClick = rememberHapticClick {
                                        onSearch(
                                            viewModel.title,
                                            if (viewModel.entityType == "topic") "tag" else "product_phone",
                                            if (viewModel.entityType == "topic") viewModel.title else viewModel.id.orEmpty()
                                        )
                                    },
                                ) {
                                    top.yukonga.miuix.kmp.basic.Icon(
                                        MiuixSymbols.Search,
                                        contentDescription = "搜索",
                                        modifier = Modifier.size(24.dp),
                                        tint = MiuixTheme.colorScheme.onSurface,
                                    )
                                }
                                MiuixCascadingMenuButton(
                                    entry = menuEntry,
                                    contentDescription = "更多操作",
                                )
                            }
                        }
                    },
                )
            } else TopAppBar(
                windowInsets = WindowInsets.systemBars
                    .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
                navigationIcon = {
                    BackButton { onBackClick() }
                },
                title = topTitle,
                actions = {
                    if (viewModel.topicState is LoadingState.Success) {
                        Row(Modifier.wrapContentSize(Alignment.TopEnd)) {
                            IconButton(
                                onClick = {
                                    onSearch(
                                        viewModel.title,
                                        if (viewModel.entityType == "topic") "tag" else "product_phone",
                                        if (viewModel.entityType == "topic") viewModel.title else viewModel.id.orEmpty()
                                    )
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
                                    val currentTab = viewModel.tabList?.getOrNull(pagerState.currentPage)
                                    val supportsSort = (viewModel.entityType == "product" && currentTab?.title == "讨论") ||
                                        currentTab?.url?.contains("/topic/tagFeedList") == true
                                    if (supportsSort) {
                                        DropdownMenuItem(
                                            text = { Text(stringResource(id = R.string.menu_sort)) },
                                            onClick = {
                                                dropdownMenuExpanded = false
                                                sortMenuExpanded = true
                                            },
                                            trailingIcon = {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.ArrowRight,
                                                    contentDescription = null
                                                )
                                            }
                                        )
                                    }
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
                                                if (viewModel.entityType == "topic")
                                                    viewModel.onGetFollow()
                                                else
                                                    viewModel.onPostFollow()
                                            }
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                if (viewModel.isBlocked) {
                                                    stringResource(id = R.string.menu_unblock)
                                                } else {
                                                    stringResource(id = R.string.menu_block)
                                                }
                                            )
                                        },
                                        onClick = {
                                            dropdownMenuExpanded = false
                                            viewModel.blockTopic()
                                        }
                                    )
                                }
                                DropdownMenu(
                                    expanded = sortMenuExpanded,
                                    onDismissRequest = { sortMenuExpanded = false }
                                ) {
                                    ProductSortType.entries.forEach { sort ->
                                        Row(
                                            modifier = Modifier
                                                .clickable {
                                                    sortMenuExpanded = false
                                                    sortType = sort
                                                },
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(
                                                selected = sort == sortType,
                                                onClick = {
                                                    sortMenuExpanded = false
                                                    sortType = sort
                                                }
                                            )
                                            Text(
                                                text = stringResource(
                                                    id = when (sort) {
                                                        ProductSortType.REPLY -> R.string.sort_reply
                                                        ProductSortType.HOT -> R.string.sort_hot
                                                        ProductSortType.DATELINE -> R.string.sort_dateline
                                                    }
                                                ),
                                                style = MaterialTheme.typography.bodyMedium,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(end = 16.dp)
                                            )
                                        }
                                    }
                                }
                            }

                        }
                    }
                },
                scrollBehavior = scrollBehavior
            )
        },
        floatingActionButton = {
            val prefs = com.example.c001apk.compose.logic.providable.LocalUserPreferences.current
            if (isLogin && prefs.showCreateFeedFab) {
                AnimatedVisibility(
                    visible = isScrollingUp,
                    enter = slideInVertically { it * 2 },
                    exit = slideOutVertically { it * 2 }
                ) {
                    FloatingActionButton(
                        onClick = rememberHapticClick {
                            val intent = Intent(context, ReplyActivity::class.java)
                            intent.putExtra("type", "createFeed")
                            intent.putExtra(
                                "targetType",
                                if (viewModel.entityType == "topic") "tag" else "product_phone"
                            )
                            intent.putExtra("targetId", viewModel.id)
                            if (viewModel.entityType == "topic")
                                intent.putExtra("title", viewModel.title)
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
        }
    ) { paddingValues ->

        Column(modifier = Modifier.padding(top = if (miuix) 0.dp else paddingValues.calculateTopPadding())) {
            when (viewModel.topicState) {
                LoadingState.Loading, LoadingState.Empty, is LoadingState.Error -> {
                    Box(modifier = Modifier.fillMaxSize().padding(top = if (miuix) paddingValues.calculateTopPadding() else 0.dp)) {
                        LoadingCard(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = 10.dp),
                            state = viewModel.topicState,
                            onClick = if (viewModel.topicState is LoadingState.Loading) null
                            else viewModel::refresh
                        )
                    }
                }

                is LoadingState.Success -> {
                    if (tabList.isNotEmpty()) {
                        if (!miuix) {
                            SecondaryScrollableTabRow(
                                labels = tabList.map { it.title.orEmpty() },
                                onTabSelected = onTabSelected,
                                modifier = Modifier.padding(
                                    start = paddingValues.calculateLeftPadding(layoutDirection),
                                    end = paddingValues.calculateRightPadding(layoutDirection),
                                ),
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
                                        text = { Text(text = tab.title.orEmpty()) }
                                    )
                                }
                            }
                        }

                        HorizontalPager(
                            state = pagerState
                        ) { index ->
                            CompositionLocalProvider(LocalHeaderScrollActive provides (pagerState.currentPage == index)) {
                                TopicContentScreen(
                                    refreshState = refreshState,
                                    resetRefreshState = {
                                        refreshState = false
                                    },
                                    paddingValues = PaddingValues(
                                        top = if (miuix) paddingValues.calculateTopPadding() else 0.dp,
                                        start = paddingValues.calculateLeftPadding(layoutDirection),
                                        end = paddingValues.calculateRightPadding(layoutDirection),
                                        bottom = paddingValues.calculateBottomPadding(),
                                    ),
                                    entityType = viewModel.entityType,
                                    id = viewModel.id,
                                    url = tabList[index].url.orEmpty(),
                                    title = tabList[index].title.orEmpty(),
                                    productTitle = viewModel.title,
                                    productLogo = viewModel.productLogo,
                                    productConfigRows = viewModel.productConfigRows,
                                    productSheetTopPadding = paddingValues.calculateTopPadding(),
                                    sortType = sortType,
                                    onViewUser = onViewUser,
                                    onViewFeed = onViewFeed,
                                    onOpenLink = onOpenLink,
                                    onCopyText = onCopyText,
                                    onReport = onReport,
                                    isScrollingUp = {
                                        isScrollingUp = it
                                    }
                                )
                            }
                        }

                    }

                }
            }
        }

    }

    viewModel.toastText?.let {
        context.makeToast(it)
        viewModel.resetToastText()
    }

}
