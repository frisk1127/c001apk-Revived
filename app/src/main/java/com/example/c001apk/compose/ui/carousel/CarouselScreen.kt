package com.example.c001apk.compose.ui.carousel

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import com.example.c001apk.compose.ui.component.design.HorizontalDivider
import com.example.c001apk.compose.ui.component.design.LocalHeaderScrollActive
import com.example.c001apk.compose.ui.component.design.MiuixTabTopAppBar
import com.example.c001apk.compose.ui.component.design.Scaffold
import com.example.c001apk.compose.ui.component.design.SecondaryScrollableTabRow
import com.example.c001apk.compose.ui.component.design.Tab
import androidx.compose.material3.TabRowDefaults
import com.example.c001apk.compose.ui.component.design.Text
import com.example.c001apk.compose.ui.component.design.TopAppBar
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.theme.isMiuix
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.logic.model.TopicBean
import com.example.c001apk.compose.logic.state.LoadingState
import com.example.c001apk.compose.ui.component.BackButton
import com.example.c001apk.compose.ui.component.CommonScreen
import com.example.c001apk.compose.ui.component.cards.LoadingCard
import com.example.c001apk.compose.util.ReportType
import com.example.c001apk.compose.util.decode
import com.example.c001apk.compose.util.makeToast
import kotlinx.coroutines.launch

/**
 * Created by bggRGjQaUbCoE on 2024/6/11
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarouselScreen(
    onBackClick: () -> Unit,
    url: String,
    title: String,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
    onReport: (String, ReportType) -> Unit,
) {

    val viewModel =
        hiltViewModel<CarouselViewModel, CarouselViewModel.ViewModelFactory>(key = url + title) { factory ->
            factory.create(isInit = true, url = url.decode, title = title)
        }

    val layoutDirection = LocalLayoutDirection.current
    val scope = rememberCoroutineScope()
    val miuix = isMiuix()
    var refreshState by remember { mutableStateOf(false) }

    val successList = (viewModel.loadingState as? LoadingState.Success<List<HomeFeedResponse.Data>>)?.response
    val iconTabCard = successList?.find { it.entityTemplate == "iconTabLinkGridCard" }
    val tabList = remember(iconTabCard) {
        iconTabCard?.entities?.map { TopicBean(it.url.orEmpty(), it.title.orEmpty()) }.orEmpty()
    }
    val pagerState = rememberPagerState(pageCount = { tabList.size })
    val onTabSelected: (Int) -> Unit = { index ->
        if (pagerState.currentPage == index) {
            refreshState = true
        }
        scope.launch { pagerState.animateScrollToPage(index) }
    }

    val context = LocalContext.current
    viewModel.toastText?.let {
        viewModel.resetToastText()
        context.makeToast(it)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            if (miuix) {
                MiuixTabTopAppBar(
                    title = viewModel.pageTitle,
                    tabs = tabList.map { it.title },
                    selectedTabIndex = pagerState.currentPage,
                    onTabSelected = onTabSelected,
                    scrollableTabs = true,
                    navigationIcon = { BackButton { onBackClick() } },
                )
            } else TopAppBar(
                windowInsets = WindowInsets.systemBars
                    .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
                navigationIcon = {
                    BackButton { onBackClick() }
                },
                title = viewModel.pageTitle
            )
        }
    ) { paddingValues ->

        Column(modifier = Modifier.padding(top = if (miuix) 0.dp else paddingValues.calculateTopPadding())) {
            when (viewModel.loadingState) {
                LoadingState.Loading, LoadingState.Empty, is LoadingState.Error -> {
                    Box(modifier = Modifier.fillMaxSize().padding(top = if (miuix) paddingValues.calculateTopPadding() else 0.dp)) {
                        LoadingCard(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = 10.dp),
                            state = viewModel.loadingState,
                            onClick = if (viewModel.loadingState is LoadingState.Loading) null
                            else viewModel::loadMore
                        )
                    }
                }

                is LoadingState.Success -> {
                    if (tabList.isEmpty()) {
                        CommonScreen(
                            viewModel = viewModel,
                            refreshState = null,
                            resetRefreshState = {},
                            needTopPadding = miuix,
                            paddingValues = PaddingValues(
                                top = if (miuix) paddingValues.calculateTopPadding() else 0.dp,
                                start = paddingValues.calculateLeftPadding(layoutDirection),
                                end = paddingValues.calculateRightPadding(layoutDirection),
                                bottom = paddingValues.calculateBottomPadding(),
                            ),
                            onViewUser = onViewUser,
                            onViewFeed = onViewFeed,
                            onOpenLink = onOpenLink,
                            onCopyText = onCopyText,
                            onReport = onReport,
                        )
                    } else {
                        if (!miuix) {
                            SecondaryScrollableTabRow(
                                labels = tabList.map { it.title },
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
                                            .clip(
                                                RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)
                                            )
                                    )
                                },
                                divider = {}
                            ) {
                                tabList.forEachIndexed { index, tab ->
                                    Tab(
                                        selected = pagerState.currentPage == index,
                                        onClick = rememberHapticClick { onTabSelected(index) },
                                        text = { Text(text = tab.title) }
                                    )
                                }
                            }
                        }

                        HorizontalPager(
                            state = pagerState,
                        ) { index ->
                            CompositionLocalProvider(LocalHeaderScrollActive provides (pagerState.currentPage == index)) {
                                CarouselContentScreen(
                                    url = tabList[index].url,
                                    title = tabList[index].title,
                                    paddingValues = PaddingValues(
                                        top = if (miuix) paddingValues.calculateTopPadding() else 0.dp,
                                        start = paddingValues.calculateLeftPadding(layoutDirection),
                                        end = paddingValues.calculateRightPadding(layoutDirection),
                                        bottom = paddingValues.calculateBottomPadding(),
                                    ),
                                    needTopPadding = miuix,
                                    refreshState = refreshState,
                                    resetRefreshState = { refreshState = false },
                                    onViewUser = onViewUser,
                                    onViewFeed = onViewFeed,
                                    onOpenLink = onOpenLink,
                                    onCopyText = onCopyText,
                                    onReport = onReport,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

}
