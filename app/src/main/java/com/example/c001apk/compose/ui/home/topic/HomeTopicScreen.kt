package com.example.c001apk.compose.ui.home.topic

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import com.example.c001apk.compose.ui.component.design.LocalNavigationPadding
import com.example.c001apk.compose.ui.component.design.Text
import com.example.c001apk.compose.ui.component.design.contentPress
import com.example.c001apk.compose.ui.component.design.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.logic.model.TopicBean
import com.example.c001apk.compose.logic.state.LoadingState
import com.example.c001apk.compose.ui.carousel.CarouselContentScreen
import com.example.c001apk.compose.ui.component.cards.LoadingCard
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.home.TabType
import com.example.c001apk.compose.ui.theme.cardBg
import com.example.c001apk.compose.ui.theme.isMiuix
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Created by bggRGjQaUbCoE on 2024/6/11
 */
@Composable
fun HomeTopicScreen(
    type: TabType,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
) {

    val viewModel =
        hiltViewModel<HomeTopicViewModel, HomeTopicViewModel.ViewModelFactory>(key = type.name) { factory ->
            factory.create(
                url = when (type) {
                    TabType.TOPIC -> "/v6/page/dataList?url=V11_VERTICAL_TOPIC&title=话题&page=1"
                    TabType.PRODUCT -> "/v6/product/categoryList"
                    else -> throw IllegalArgumentException("invalid type: $type")
                }
            )
        }
    val scope = rememberCoroutineScope()
    val miuix = isMiuix()
    val navPadding = LocalNavigationPadding.current
    val currentIndex = when (type) {
        TabType.TOPIC -> 1
        TabType.PRODUCT -> 0
        else -> throw IllegalArgumentException("invalid type: $type")
    }
    val listState = rememberLazyListState()
    val layoutDirection = androidx.compose.ui.platform.LocalLayoutDirection.current
    val homePadding = com.example.c001apk.compose.ui.component.design.LocalHomePadding.current
    val homeTopPadding = if (miuix) homePadding.calculateTopPadding() else 0.dp
    val homeStartPadding = homePadding.calculateStartPadding(layoutDirection)
    val homeEndPadding = homePadding.calculateEndPadding(layoutDirection)
    if (viewModel.loadingState !is LoadingState.Success) {
        com.example.c001apk.compose.ui.component.design.ReportHeaderScroll(false)
    }
    var pageState: PagerState
    var tabList: List<TopicBean>?

    Box(modifier = Modifier.fillMaxSize()) {
        when (viewModel.loadingState) {
            LoadingState.Loading, LoadingState.Empty, is LoadingState.Error -> {
                Box(modifier = Modifier.fillMaxSize()) {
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

                tabList = when (type) {
                    TabType.TOPIC -> (viewModel.loadingState as LoadingState.Success<List<HomeFeedResponse.Data>>)
                        .response.getOrNull(0)?.entities?.map {
                            TopicBean(it.url.orEmpty(), it.title.orEmpty())
                        }

                    TabType.PRODUCT -> (viewModel.loadingState as LoadingState.Success<List<HomeFeedResponse.Data>>)
                        .response.map {
                            TopicBean(it.url.orEmpty(), it.title.orEmpty())
                        }

                    else -> throw IllegalArgumentException("invalid type: $type")
                }

                tabList?.let {
                    pageState = rememberPagerState(
                        initialPage = currentIndex,
                        pageCount = {
                            it.size
                        }
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(if (miuix) MiuixTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceContainer)
                    ) {

                        LazyColumn(
                            state = listState,
                            contentPadding = if (miuix) {
                                PaddingValues(
                                    start = 8.dp + homeStartPadding,
                                    end = 4.dp,
                                    top = homeTopPadding + 6.dp,
                                    bottom = navPadding + 16.dp,
                                )
                            } else {
                                PaddingValues(start = homeStartPadding, bottom = navPadding)
                            },
                            verticalArrangement = if (miuix) Arrangement.spacedBy(4.dp) else Arrangement.Top,
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(if (miuix) 0.24f else 0.22f)
                        ) {
                            itemsIndexed(it, key = { _, item -> item.title }) { index, item ->
                                val selected = index == pageState.currentPage
                                if (miuix) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .contentPress(pressedScale = 0.95f)
                                            .squircleClip(12.dp)
                                            .background(
                                                if (selected) MiuixTheme.colorScheme.primaryContainer
                                                else Color.Transparent
                                            )
                                            .clickable(
                                                onClick = rememberHapticClick {
                                                    scope.launch { pageState.scrollToPage(index) }
                                                }
                                            )
                                            .padding(horizontal = 6.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        top.yukonga.miuix.kmp.basic.Text(
                                            text = item.title,
                                            textAlign = TextAlign.Center,
                                            fontSize = 13.sp,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (selected) MiuixTheme.colorScheme.onPrimaryContainer
                                            else MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier
                                            .height(IntrinsicSize.Min)
                                            .fillMaxWidth()
                                            .clickable {
                                                scope.launch {
                                                    pageState.scrollToPage(index)
                                                }
                                            }
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .width(3.dp)
                                                .background(
                                                    if (selected) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.surface
                                                )
                                        )
                                        Text(
                                            text = item.title,
                                            modifier = Modifier
                                                .weight(1f)
                                                .background(
                                                    if (selected)
                                                        MaterialTheme.colorScheme.surfaceColorAtElevation(
                                                            3.dp
                                                        )
                                                    else MaterialTheme.colorScheme.surface
                                                )
                                                .padding(8.dp)
                                                .align(Alignment.CenterVertically),
                                            textAlign = TextAlign.Center,
                                            fontSize = 14.sp,
                                            color = if (selected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        VerticalPager(
                            state = pageState,
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(if (miuix) 0.76f else 0.78f),
                            userScrollEnabled = false,
                        ) { index ->
                            androidx.compose.runtime.CompositionLocalProvider(
                                com.example.c001apk.compose.ui.component.design.LocalHeaderScrollActive provides
                                    (com.example.c001apk.compose.ui.component.design.LocalHeaderScrollActive.current && pageState.currentPage == index)
                            ) {
                                CarouselContentScreen(
                                    url = it[index].url,
                                    title = it[index].title,
                                    paddingValues = PaddingValues(
                                        top = if (miuix) homeTopPadding + 6.dp else 0.dp,
                                        end = homeEndPadding,
                                        bottom = navPadding + 16.dp,
                                    ),
                                    needTopPadding = miuix,
                                    refreshState = null,
                                    resetRefreshState = {},
                                    onViewUser = onViewUser,
                                    onViewFeed = onViewFeed,
                                    onOpenLink = onOpenLink,
                                    onCopyText = onCopyText,
                                    isHomeFeed = true,
                                )
                            }
                        }

                    }
                }
            }
        }
    }

}
