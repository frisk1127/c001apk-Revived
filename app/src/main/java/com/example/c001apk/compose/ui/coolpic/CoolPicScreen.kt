package com.example.c001apk.compose.ui.coolpic

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import com.example.c001apk.compose.ui.component.design.HorizontalDivider
import com.example.c001apk.compose.ui.component.design.LocalHeaderScrollActive
import com.example.c001apk.compose.ui.component.design.MiuixTabTopAppBar
import com.example.c001apk.compose.ui.component.design.Scaffold
import com.example.c001apk.compose.ui.theme.isMiuix
import androidx.compose.runtime.CompositionLocalProvider
import com.example.c001apk.compose.ui.component.design.SecondaryTabRow
import com.example.c001apk.compose.ui.component.design.Tab
import androidx.compose.material3.TabRowDefaults
import com.example.c001apk.compose.ui.component.design.Text
import com.example.c001apk.compose.ui.component.design.TopAppBar
import com.example.c001apk.compose.ui.component.rememberHapticClick
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.ui.component.BackButton
import com.example.c001apk.compose.util.ReportType
import kotlinx.coroutines.launch

/**
 * Created by bggRGjQaUbCoE on 2024/6/12
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoolPicScreen(
    onBackClick: () -> Unit,
    title: String,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
    onReport: (String, ReportType) -> Unit,
) {

    val tabList = listOf("精选", "热门", "最新")
    val typeList = listOf("recommend", "hot", "newest")
    val pagerState = rememberPagerState(
        pageCount = { tabList.size }
    )
    val layoutDirection = LocalLayoutDirection.current
    val scope = rememberCoroutineScope()
    var refreshState by remember { mutableStateOf(false) }

    val miuix = isMiuix()
    val onTabSelected: (Int) -> Unit = { index ->
        if (pagerState.currentPage == index) {
            refreshState = true
        }
        scope.launch { pagerState.animateScrollToPage(index) }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            if (miuix) {
                MiuixTabTopAppBar(
                    title = title,
                    tabs = tabList,
                    selectedTabIndex = pagerState.currentPage,
                    onTabSelected = onTabSelected,
                    scrollableTabs = false,
                    navigationIcon = { BackButton { onBackClick() } },
                )
            } else TopAppBar(
                windowInsets = WindowInsets.systemBars
                    .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
                navigationIcon = {
                    BackButton { onBackClick() }
                },
                title = title,
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = if (miuix) 0.dp else paddingValues.calculateTopPadding())
        ) {
            if (!miuix) {
                SecondaryTabRow(
                    labels = tabList,
                    onTabSelected = onTabSelected,
                    modifier = Modifier
                        .padding(
                            start = paddingValues.calculateLeftPadding(layoutDirection),
                            end = paddingValues.calculateRightPadding(layoutDirection),
                        ),
                    selectedTabIndex = pagerState.currentPage,
                    indicator = {
                        TabRowDefaults.SecondaryIndicator(
                            Modifier
                                .tabIndicatorOffset(pagerState.currentPage, matchContentSize = true)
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
            }

            HorizontalPager(state = pagerState) { index ->
                CompositionLocalProvider(LocalHeaderScrollActive provides (pagerState.currentPage == index)) {
                    CoolPicContentScreen(
                        title = title,
                        type = typeList[index],
                        refreshState = refreshState,
                        resetRefreshState = { refreshState = false },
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
                }
            }
        }

    }

}
