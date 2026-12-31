package com.example.c001apk.compose.ui.main

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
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
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityOptionsCompat
import androidx.core.content.ContextCompat
import com.example.c001apk.compose.R
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.utils.springAnimateToPage
import com.example.c001apk.compose.logic.model.UpdateCheckItem
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.component.EmphasizedDecelerateEasing
import com.example.c001apk.compose.ui.component.design.AppNavigationScaffold
import com.example.c001apk.compose.ui.component.design.PageBackAction
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.feed.reply.ReplyActivity
import com.example.c001apk.compose.ui.ffflist.FFFListScreen
import com.example.c001apk.compose.ui.ffflist.FFFListType
import com.example.c001apk.compose.ui.history.HistoryScreen
import com.example.c001apk.compose.ui.history.HistoryType
import com.example.c001apk.compose.ui.home.HomeScreen
import com.example.c001apk.compose.ui.message.MessageScreen
import com.example.c001apk.compose.ui.message.NotificationsScreen
import com.example.c001apk.compose.ui.settings.SettingsScreen
import com.example.c001apk.compose.ui.theme.isMiuix
import com.example.c001apk.compose.util.CookieUtil.isLogin
import com.example.c001apk.compose.util.ReportType
import com.example.c001apk.compose.util.makeToast

@Composable
fun MainScreen(
    selectIndex: Int,
    setSelectIndex: (Int) -> Unit,
    badge: Int,
    resetBadge: () -> Unit,
    onParamsClick: () -> Unit,
    onAboutClick: () -> Unit,
    onThemeSettingsClick: () -> Unit,
    onBrowsingSettingsClick: () -> Unit,
    onInteractionSettingsClick: () -> Unit,
    onAdvancedSettingsClick: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenNotifications: () -> Unit,
    onSaveNavBarItems: (String) -> Unit,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onSearch: () -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
    onViewApp: (String) -> Unit,
    onLogin: () -> Unit,
    onCheckUpdate: (List<UpdateCheckItem>) -> Unit,
    onViewFFFList: (String?, String) -> Unit,
    onViewFFFListFull: (String?, String, String?, String?) -> Unit,
    onReport: (String, ReportType) -> Unit,
    onViewNotice: (String) -> Unit,
    onViewBlackList: (String) -> Unit,
    onViewHistory: (String) -> Unit,
    widthSizeClass: WindowWidthSizeClass,
    isActive: Boolean = true,
) {
    val context = LocalContext.current
    val prefs = LocalUserPreferences.current
    val tabs = remember(prefs.navBarItems) { buildMainTabs(prefs.navBarItems) }
    val publishSlotIndex = remember(prefs.navBarItems) { findPublishBarSlotIndex(prefs.navBarItems) }
    val safeIndex = selectIndex.coerceIn(0, (tabs.size - 1).coerceAtLeast(0))
    LaunchedEffect(tabs.size, selectIndex) {
        if (selectIndex != safeIndex) setSelectIndex(safeIndex)
    }

    val notificationsTabIndex = remember(tabs) {
        tabs.indexOfFirst { it == MainTab.Custom(CustomNavItem.NOTIFICATIONS) }
    }
    val badgeIndex = if (notificationsTabIndex >= 0) notificationsTabIndex else tabs.lastIndex

    val savableStateHolder = rememberSaveableStateHolder()
    val performHapticClick = rememberHapticClick {}
    val scope = rememberCoroutineScope()
    var refreshState by remember { mutableStateOf(false) }
    val miuix = isMiuix()
    val pagerState = rememberPagerState(initialPage = safeIndex, pageCount = { tabs.size })
    var navJob by remember { mutableStateOf<Job?>(null) }

    fun navigateToTab(targetIndex: Int) {
        val clamped = targetIndex.coerceIn(0, (tabs.size - 1).coerceAtLeast(0))
        setSelectIndex(clamped)
        if (miuix) {
            navJob?.cancel()
            navJob = scope.launch {
                pagerState.springAnimateToPage(clamped)
            }
        }
    }

    LaunchedEffect(safeIndex, tabs.size, miuix) {
        if (miuix && pagerState.currentPage != safeIndex && navJob?.isActive != true) {
            navJob = scope.launch {
                pagerState.springAnimateToPage(safeIndex)
            }
        }
    }

    val renderTab: @Composable (MainTab) -> Unit = { tab ->
        savableStateHolder.SaveableStateProvider(key = tab.key) {
            when (tab) {
                MainTab.Home -> HomeScreen(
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

                MainTab.Mine -> MessageScreen(
                    badge = badge,
                    onLogin = onLogin,
                    onViewUser = onViewUser,
                    onViewFFFList = onViewFFFList,
                    onViewHistory = onViewHistory,
                    onOpenNotifications = {
                        if (badge != 0) resetBadge()
                        onOpenNotifications()
                    },
                    onOpenSettings = onOpenSettings,
                    onAboutClick = onAboutClick,
                )

                is MainTab.Custom -> when (tab.item) {
                    CustomNavItem.NOTIFICATIONS -> NotificationsScreen(
                        onBack = null,
                        onViewUser = onViewUser,
                        onViewFeed = onViewFeed,
                        onOpenLink = onOpenLink,
                        onCopyText = onCopyText,
                        onReport = onReport,
                        onViewNotice = onViewNotice,
                    )

                    CustomNavItem.FAVORITES -> HistoryScreen(
                        onBackClick = null,
                        type = HistoryType.FAV.name,
                        onViewUser = onViewUser,
                        onReport = onReport,
                        onOpenLink = onOpenLink,
                        onViewFeed = onViewFeed,
                        onCopyText = onCopyText,
                    )

                    CustomNavItem.HISTORY -> HistoryScreen(
                        onBackClick = null,
                        type = HistoryType.HISTORY.name,
                        onViewUser = onViewUser,
                        onReport = onReport,
                        onOpenLink = onOpenLink,
                        onViewFeed = onViewFeed,
                        onCopyText = onCopyText,
                    )

                    CustomNavItem.CLOUD_COLLECTION -> FFFListScreen(
                        onBackClick = null,
                        uid = null,
                        type = FFFListType.COLLECTION.name,
                        id = null,
                        title = null,
                        onViewUser = onViewUser,
                        onViewFeed = onViewFeed,
                        onOpenLink = onOpenLink,
                        onCopyText = onCopyText,
                        onReport = onReport,
                        onViewFFFList = onViewFFFListFull,
                    )

                    CustomNavItem.SETTINGS -> SettingsScreen(
                        onBack = null,
                        onAboutClick = onAboutClick,
                        onThemeSettingsClick = onThemeSettingsClick,
                        onBrowsingSettingsClick = onBrowsingSettingsClick,
                        onInteractionSettingsClick = onInteractionSettingsClick,
                        onAdvancedSettingsClick = onAdvancedSettingsClick,
                    )

                    CustomNavItem.PUBLISH -> Unit
                }
            }
        }
    }

    val latestRenderTab by rememberUpdatedState(renderTab)
    val movableTabs = remember { mutableMapOf<String, @Composable () -> Unit>() }
    SideEffect {
        val activeKeys = tabs.mapTo(mutableSetOf()) { it.key }
        movableTabs.keys.retainAll(activeKeys)
    }
    val renderMovableTab: @Composable (MainTab) -> Unit = { tab ->
        movableTabs.getOrPut(tab.key) {
            movableContentOf {
                latestRenderTab(tab)
            }
        }.invoke()
    }

    val launchPublish: () -> Unit = {
        if (isLogin) {
            val intent = Intent(context, ReplyActivity::class.java).apply {
                putExtra("type", "createFeed")
            }
            val options = ActivityOptionsCompat.makeCustomAnimation(
                context,
                R.anim.anim_bottom_sheet_slide_up,
                R.anim.anim_bottom_sheet_slide_down,
            ).toBundle()
            ContextCompat.startActivity(context, intent, options)
        } else {
            context.makeToast("请先登录")
            onLogin()
        }
    }

    AppNavigationScaffold(
        selected = safeIndex,
        destinations = tabs.map { it.destination },
        compact = widthSizeClass == WindowWidthSizeClass.Compact,
        badge = badge,
        badgeIndex = badgeIndex,
        publishSlotIndex = publishSlotIndex,
        onPublish = if (publishSlotIndex != null) launchPublish else null,
        onSelect = { index ->
            performHapticClick()
            val targetTab = tabs.getOrNull(index)
            if (safeIndex == 0 && index == 0) refreshState = true
            else if (targetTab == MainTab.Custom(CustomNavItem.NOTIFICATIONS) && badge != 0) resetBadge()
            navigateToTab(index)
        },
    ) {
        if (miuix) {
            LaunchedEffect(pagerState.isScrollInProgress, tabs.size) {
                if (!pagerState.isScrollInProgress &&
                    navJob?.isActive != true &&
                    kotlin.math.abs(pagerState.currentPageOffsetFraction) > 0.001f
                ) {
                    pagerState.scrollToPage(safeIndex)
                }
            }
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize().clipToBounds(),
                pageSpacing = 16.dp,
                userScrollEnabled = false,
                beyondViewportPageCount = 0,
                key = { tabs.getOrNull(it)?.key ?: it },
            ) { page ->
                tabs.getOrNull(page)?.let { renderMovableTab(it) }
            }
        } else {
            val activeTab = tabs[safeIndex]
            AnimatedContent(
                targetState = activeTab,
                modifier = Modifier.fillMaxSize().clipToBounds(),
                transitionSpec = {
                    (fadeIn(tween(durationMillis = 210, delayMillis = 90, easing = LinearEasing)) +
                        scaleIn(tween(durationMillis = 210, delayMillis = 90, easing = EmphasizedDecelerateEasing), initialScale = 0.92f))
                        .togetherWith(fadeOut(tween(durationMillis = 90, easing = LinearEasing)))
                        .using(SizeTransform(clip = true))
                },
                label = "main-navigation-fade-through",
            ) { tab -> renderMovableTab(tab) }
        }
    }

    PageBackAction(enabled = isActive && safeIndex != 0) {
        navigateToTab(0)
    }
}
