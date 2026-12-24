package com.example.c001apk.compose.ui.main

import com.example.c001apk.compose.ui.component.design.PageBackAction
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.animation.SizeTransform
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.res.stringResource
import com.example.c001apk.compose.logic.model.UpdateCheckItem
import com.example.c001apk.compose.ui.component.design.AppNavigationScaffold
import com.example.c001apk.compose.ui.component.design.NavigationDestination
import com.example.c001apk.compose.ui.component.EmphasizedDecelerateEasing
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.theme.isMiuix
import com.example.c001apk.compose.ui.home.HomeScreen
import com.example.c001apk.compose.ui.message.MessageScreen
import com.example.c001apk.compose.ui.settings.SettingsScreen
import com.example.c001apk.compose.util.ReportType

/**
 * Created by bggRGjQaUbCoE on 2024/5/30
 */
@Composable
fun MainScreen(
    selectIndex: Int,
    setSelectIndex: (Int) -> Unit,
    badge: Int,
    resetBadge: () -> Unit,
    onParamsClick: () -> Unit,
    onAboutClick: () -> Unit,
    onThemeSettingsClick: () -> Unit,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onSearch: () -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
    onViewApp: (String) -> Unit,
    onLogin: () -> Unit,
    onCheckUpdate: (List<UpdateCheckItem>) -> Unit,
    onViewFFFList: (String?, String) -> Unit,
    onReport: (String, ReportType) -> Unit,
    onViewNotice: (String) -> Unit,
    onViewBlackList: (String) -> Unit,
    onViewHistory: (String) -> Unit,
    widthSizeClass: WindowWidthSizeClass,
    isActive: Boolean = true,
) {

    val screens = listOf(
        Router.HOME,
        Router.MESSAGE,
        Router.SETTINGS
    )

    val savableStateHolder = rememberSaveableStateHolder()
    val performHapticClick = rememberHapticClick {}
    var refreshState by remember { mutableStateOf(false) }
    val miuix = isMiuix()
    val renderPage: @Composable (Int) -> Unit = { page ->
        savableStateHolder.SaveableStateProvider(key = page) {
            when (page) {
                0 -> HomeScreen(
                    refreshState = refreshState,
                    onRefresh = { refreshState = true },
                    resetRefreshState = { refreshState = false },
                    onViewUser = onViewUser,
                    onViewFeed = onViewFeed,
                    onSearch = onSearch,
                    onOpenLink = onOpenLink,
                    onCopyText = onCopyText,
                    onViewApp = onViewApp,
                    onCheckUpdate = onCheckUpdate,
                    onReport = onReport,
                )

                1 -> MessageScreen(
                    onLogin = onLogin,
                    onViewUser = onViewUser,
                    onViewFeed = onViewFeed,
                    onOpenLink = onOpenLink,
                    onCopyText = onCopyText,
                    onViewFFFList = onViewFFFList,
                    onReport = onReport,
                    onViewNotice = onViewNotice,
                    onViewHistory = onViewHistory,
                )

                2 -> SettingsScreen(
                    onParamsClick = onParamsClick,
                    onAboutClick = onAboutClick,
                    onThemeSettingsClick = onThemeSettingsClick,
                    onViewBlackList = onViewBlackList,
                )
            }
        }
    }

    AppNavigationScaffold(
        selected = selectIndex,
        destinations = screens.map {
            NavigationDestination(stringResource(it.stringId!!), it.unselectedIcon!!, it.selectedIcon!!)
        },
        compact = widthSizeClass == WindowWidthSizeClass.Compact,
        badge = badge,
        onSelect = { index ->
            performHapticClick()
            if (selectIndex == 0 && index == 0) refreshState = true
            else if (index == 1 && badge != 0) resetBadge()
            setSelectIndex(index)
        },
    ) {
        if (miuix) {
            val pagerState = rememberPagerState(initialPage = selectIndex, pageCount = { screens.size })
            LaunchedEffect(selectIndex) {
                if (pagerState.currentPage != selectIndex ||
                    pagerState.isScrollInProgress ||
                    kotlin.math.abs(pagerState.currentPageOffsetFraction) > 0.001f
                ) {
                    pagerState.animateScrollToPage(
                        page = selectIndex,
                        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
                    )
                }
            }
            // If a split-screen width change leaves the pager settled at a fractional offset, snap cleanly to selectIndex.
            LaunchedEffect(pagerState.isScrollInProgress, pagerState.currentPage, selectIndex) {
                if (!pagerState.isScrollInProgress &&
                    (pagerState.currentPage != selectIndex || kotlin.math.abs(pagerState.currentPageOffsetFraction) > 0.001f)
                ) {
                    pagerState.scrollToPage(selectIndex)
                }
            }
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize().clipToBounds(),
                userScrollEnabled = false,
                beyondViewportPageCount = 1,
                key = { it },
            ) { page -> renderPage(page) }
        } else {
            AnimatedContent(
                targetState = selectIndex,
                modifier = Modifier.fillMaxSize().clipToBounds(),
                transitionSpec = {
                    (fadeIn(tween(durationMillis = 210, delayMillis = 90, easing = LinearEasing)) +
                        scaleIn(tween(durationMillis = 210, delayMillis = 90, easing = EmphasizedDecelerateEasing), initialScale = 0.92f))
                        .togetherWith(fadeOut(tween(durationMillis = 90, easing = LinearEasing)))
                        .using(SizeTransform(clip = true))
                },
                label = "main-navigation-fade-through",
            ) { page -> renderPage(page) }
        }
    }

    PageBackAction(enabled = isActive && selectIndex != 0) {
        setSelectIndex(0)
    }

}
