package com.example.c001apk.compose.ui.main

import androidx.compose.runtime.remember

import android.content.Context
import android.net.Uri
import android.os.Build.VERSION.SDK_INT
import android.os.Bundle
import android.os.Parcelable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavOptions
import androidx.navigation.NavType
import androidx.navigation.Navigator
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.example.c001apk.compose.constant.Constants.CHANNEL
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.constant.Constants.PREFIX_APP
import com.example.c001apk.compose.constant.Constants.PREFIX_CAROUSEL
import com.example.c001apk.compose.constant.Constants.PREFIX_CAROUSEL1
import com.example.c001apk.compose.constant.Constants.PREFIX_COLLECTION
import com.example.c001apk.compose.constant.Constants.PREFIX_COOLMARKET
import com.example.c001apk.compose.constant.Constants.PREFIX_DYH
import com.example.c001apk.compose.constant.Constants.PREFIX_EVENT
import com.example.c001apk.compose.constant.Constants.PREFIX_FEED
import com.example.c001apk.compose.constant.Constants.PREFIX_GAME
import com.example.c001apk.compose.constant.Constants.PREFIX_HTTP
import com.example.c001apk.compose.constant.Constants.PREFIX_PRODUCT
import com.example.c001apk.compose.constant.Constants.PREFIX_SEARCH
import com.example.c001apk.compose.constant.Constants.PREFIX_TOPIC
import com.example.c001apk.compose.constant.Constants.PREFIX_USER
import com.example.c001apk.compose.constant.Constants.PREFIX_USER_LIST
import com.example.c001apk.compose.constant.Constants.URL_LOGIN
import com.example.c001apk.compose.logic.model.UpdateCheckItem
import com.example.c001apk.compose.ui.app.AppScreen
import com.example.c001apk.compose.ui.appupdate.AppUpdateScreen
import com.example.c001apk.compose.ui.blacklist.BlackListScreen
import com.example.c001apk.compose.ui.carousel.CarouselScreen
import com.example.c001apk.compose.ui.chat.ChatScreen
import com.example.c001apk.compose.ui.collection.CollectionScreen
import com.example.c001apk.compose.ui.settings.ThemeSettingsScreen
import com.example.c001apk.compose.ui.coolpic.CoolPicScreen
import com.example.c001apk.compose.ui.dyh.DyhScreen
import com.example.c001apk.compose.ui.event.EventScreen
import com.example.c001apk.compose.ui.feed.FeedScreen
import com.example.c001apk.compose.ui.ffflist.FFFListScreen
import com.example.c001apk.compose.ui.ffflist.FFFListType
import com.example.c001apk.compose.ui.history.HistoryScreen
import com.example.c001apk.compose.ui.login.LoginScreen
import com.example.c001apk.compose.ui.notification.NoticeScreen
import com.example.c001apk.compose.ui.others.CopyTextScreen
import com.example.c001apk.compose.ui.search.SearchResultScreen
import com.example.c001apk.compose.ui.search.SearchScreen
import com.example.c001apk.compose.ui.settings.AboutScreen
import com.example.c001apk.compose.ui.settings.LicenseScreen
import com.example.c001apk.compose.ui.settings.ParamsScreen
import com.example.c001apk.compose.ui.topic.TopicScreen
import com.example.c001apk.compose.ui.user.UserScreen
import com.example.c001apk.compose.ui.webview.WebViewScreen
import com.example.c001apk.compose.util.CookieUtil
import com.example.c001apk.compose.util.CookieUtil.openInBrowser
import com.example.c001apk.compose.util.ReportType
import com.example.c001apk.compose.util.copyText
import com.example.c001apk.compose.util.decode
import com.example.c001apk.compose.util.encode
import com.example.c001apk.compose.util.getReportUrl
import com.example.c001apk.compose.util.makeToast
import com.example.c001apk.compose.util.openInBrowser
import kotlin.math.max
import kotlin.math.min

/**
 * Created by bggRGjQaUbCoE on 2024/5/30
 */
@Composable
fun MainNavigation(
    navController: NavHostController,
    badge: Int,
    resetBadge: () -> Unit,
    onSaveNavBarItems: (String) -> Unit,
    widthSizeClass: WindowWidthSizeClass,
) {

    val context = LocalContext.current
    val prefs = com.example.c001apk.compose.logic.providable.LocalUserPreferences.current
    val mainTabs = remember(prefs.navBarItems) { buildMainTabs(prefs.navBarItems) }
    var initialPage = 0
    var selectIndex by rememberSaveable { mutableIntStateOf(0) }
    val safeSelectIndex = selectIndex.coerceIn(0, (mainTabs.size - 1).coerceAtLeast(0))
    val isSettingsTab = mainTabs.getOrNull(safeSelectIndex) == MainTab.Custom(CustomNavItem.SETTINGS)
    val isCompact = widthSizeClass == WindowWidthSizeClass.Compact
    var selectedFeedId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedFeedReply by rememberSaveable { mutableStateOf(false) }
    var isFeedPaneOpen by rememberSaveable { mutableStateOf(false) }
    var feedPaneOwnerId by rememberSaveable { mutableStateOf<String?>(null) }
    val activeEntry by navController.currentBackStackEntryAsState()
    val showFeedPane = !isCompact && isFeedPaneOpen

    fun onReport(id: String, type: ReportType) {
        navController.navigateToWebView(getReportUrl(id, type))
    }

    fun onViewFeed(viewId: String, isViewReply: Boolean) {
        if (!isSettingsTab && !isCompact) {
            selectedFeedId = viewId
            selectedFeedReply = isViewReply
            feedPaneOwnerId = navController.currentBackStackEntry?.id
            isFeedPaneOpen = true
        } else {
            navController.navigateToFeed(viewId, isViewReply)
        }
    }

    fun onOpenLink(url:String, title: String?){
        navController.onOpenLink(
            context,
            url,
            title
        ) { viewId, isViewReply ->
            onViewFeed(viewId, isViewReply)
        }
    }

    val mainPage: @Composable (Boolean) -> Unit = { isActive ->
        MainScreen(
            isActive = isActive,
            selectIndex = selectIndex,
            setSelectIndex = {
                selectIndex = it
            },
            badge = badge,
            resetBadge = resetBadge,
            widthSizeClass = widthSizeClass,
            onParamsClick = {
                navController.navigate(Router.PARAMS.name)
            },
            onAboutClick = {
                navController.navigate(Router.ABOUT.name)
            },
            onThemeSettingsClick = { navController.navigate(Router.THEME_SETTINGS.name) },
            onBrowsingSettingsClick = { navController.navigate(Router.SETTINGS_BROWSING.name) },
            onInteractionSettingsClick = { navController.navigate(Router.SETTINGS_INTERACTION.name) },
            onAdvancedSettingsClick = { navController.navigate(Router.SETTINGS_ADVANCED.name) },
            onOpenSettings = {
                val settingsTabIdx = mainTabs.indexOfFirst { it == MainTab.Custom(CustomNavItem.SETTINGS) }
                if (settingsTabIdx >= 0) selectIndex = settingsTabIdx
                else navController.navigate(Router.SETTINGS.name)
            },
            onOpenNotifications = {
                val noticeTabIdx = mainTabs.indexOfFirst { it == MainTab.Custom(CustomNavItem.NOTIFICATIONS) }
                if (noticeTabIdx >= 0) selectIndex = noticeTabIdx
                else navController.navigate(Router.NOTIFICATIONS.name)
            },
            onSaveNavBarItems = onSaveNavBarItems,
            onViewUser = navController::navigateToUser,
            onViewFeed = ::onViewFeed,
            onSearch = {
                initialPage = 0
                navController.navigateToSearch(null, null, null)
            },
            onOpenLink = ::onOpenLink,
            onCopyText = navController::navigateToCopyText,
            onViewApp = navController::navigateToApp,
            onLogin = {
                navController.navigate(Router.LOGIN.name)
            },
            onCheckUpdate = { data ->
                val bundle = Bundle()
                bundle.putParcelableArrayList("list", ArrayList(data))
                navController.navigate(route = Router.UPDATE.name, args = bundle)
            },
            onViewFFFList = { viewUid, viewType ->
                navController.navigateToFFFList(viewUid, viewType, null, null)
            },
            onViewFFFListFull = { viewUid, viewType, viewId, viewTitle ->
                navController.navigateToFFFList(viewUid, viewType, viewId, viewTitle)
            },
            onReport = ::onReport,
            onViewNotice = navController::navigateToNotice,
            onViewBlackList = navController::navigateToBlackList,
            onViewHistory = navController::navigateToHistory,
        )
    }

    FeedSplitLayout(
        showDetail = showFeedPane,
        canHandleBack = activeEntry?.id == feedPaneOwnerId,
        onClose = { isFeedPaneOpen = false },
        detailContent = {
            FeedScreen(
                isCompat = false,
                onBackClick = { isFeedPaneOpen = false },
                id = selectedFeedId.orEmpty(),
                isViewReply = selectedFeedReply,
                onViewUser = navController::navigateToUser,
                onViewFeed = { viewId, viewReply ->
                    selectedFeedId = viewId
                    selectedFeedReply = viewReply
                },
                onOpenLink = ::onOpenLink,
                onCopyText = navController::navigateToCopyText,
                onReport = ::onReport,
            )
        },
    ) {
        AppNavHost(
            modifier = Modifier.fillMaxSize(),
            navController = navController,
            startDestination = Router.MAIN.name,
            isPane = showFeedPane,
            backEnabled = !(showFeedPane && activeEntry?.id == feedPaneOwnerId),
        ) {
            appComposable(route = Router.MAIN.name) { entry ->
                val activeEntry by navController.currentBackStackEntryAsState()
                mainPage(activeEntry?.id == entry.id)
            }

            appComposable(route = Router.PARAMS.name) {
                ParamsScreen(
                    onBackClick = navController::popBackStack
                )
            }

            appComposable(route = Router.THEME_SETTINGS.name) {
                ThemeSettingsScreen(onBack = { navController.popBackStack() })
            }

            appComposable(route = Router.SETTINGS_BROWSING.name) {
                com.example.c001apk.compose.ui.settings.BrowsingSettingsScreen(
                    onBack = navController::popBackStack,
                    onViewBlackList = navController::navigateToBlackList,
                )
            }

            appComposable(route = Router.SETTINGS_INTERACTION.name) {
                com.example.c001apk.compose.ui.settings.InteractionSettingsScreen(
                    onBack = navController::popBackStack,
                )
            }

            appComposable(route = Router.SETTINGS_ADVANCED.name) {
                com.example.c001apk.compose.ui.settings.AdvancedSettingsScreen(
                    onBack = navController::popBackStack,
                    onParamsClick = { navController.navigate(Router.PARAMS.name) },
                )
            }

            appComposable(route = Router.SETTINGS.name) {
                com.example.c001apk.compose.ui.settings.SettingsScreen(
                    onBack = navController::popBackStack,
                    onAboutClick = { navController.navigate(Router.ABOUT.name) },
                    onThemeSettingsClick = { navController.navigate(Router.THEME_SETTINGS.name) },
                    onBrowsingSettingsClick = { navController.navigate(Router.SETTINGS_BROWSING.name) },
                    onInteractionSettingsClick = { navController.navigate(Router.SETTINGS_INTERACTION.name) },
                    onAdvancedSettingsClick = { navController.navigate(Router.SETTINGS_ADVANCED.name) },
                )
            }

            appComposable(route = Router.NOTIFICATIONS.name) {
                com.example.c001apk.compose.ui.message.NotificationsScreen(
                    onBack = navController::popBackStack,
                    onViewUser = navController::navigateToUser,
                    onViewFeed = ::onViewFeed,
                    onOpenLink = ::onOpenLink,
                    onCopyText = navController::navigateToCopyText,
                    onReport = ::onReport,
                    onViewNotice = navController::navigateToNotice,
                )
            }

            appComposable(route = Router.ABOUT.name) {
                AboutScreen(
                    onBackClick = navController::popBackStack,
                    onLicenseClick = {
                        navController.navigate(Router.LICENSE.name)
                    }
                )
            }

            appComposable(route = Router.LICENSE.name) {
                LicenseScreen(
                    onBackClick = navController::popBackStack
                )
            }

            appComposable(
                route = "${Router.FEED.name}/{id}/{isViewReply}",
                arguments = listOf(
                    navArgument("id") {
                        type = NavType.StringType
                    },
                    navArgument("isViewReply") {
                        type = NavType.BoolType
                    },
                )
            ) {
                val id = it.arguments?.getString("id").orEmpty()
                val isViewReply = it.arguments?.getBoolean("isViewReply") ?: false
                FeedScreen(
                    onBackClick = navController::popBackStack,
                    id = id,
                    isViewReply = isViewReply,
                    onViewUser = navController::navigateToUser,
                    onViewFeed = ::onViewFeed,
                    onOpenLink = ::onOpenLink,
                    onCopyText = navController::navigateToCopyText,
                    onReport = ::onReport,
                )
            }

            appComposable(
                route = "${Router.USER.name}/{uid}",
                arguments = listOf(
                    navArgument("uid") {
                        type = NavType.StringType
                    }
                )
            ) {
                val uid = it.arguments?.getString("uid").orEmpty()
                UserScreen(
                    uid = uid,
                    onBackClick = navController::popBackStack,
                    onViewUser = navController::navigateToUser,
                    onViewFeed = ::onViewFeed,
                    onOpenLink = ::onOpenLink,
                    onCopyText = navController::navigateToCopyText,
                    onSearch = { title, pageType, pageParam ->
                        initialPage = 0
                        navController.navigateToSearch(title, pageType, pageParam)
                    },
                    onViewFFFList = { viewUid, viewType ->
                        navController.navigateToFFFList(viewUid, viewType, null, null)
                    },
                    onReport = ::onReport,
                    onPMUser = { viewUid, viewUsername ->
                        navController.navigateToChat(
                            "${
                                min(
                                    viewUid.toLongOrNull() ?: 0,
                                    CookieUtil.uid.toLongOrNull() ?: 0
                                )
                            }_${
                                max(
                                    viewUid.toLongOrNull() ?: 0,
                                    CookieUtil.uid.toLongOrNull() ?: 0
                                )
                            }",
                            viewUid,
                            viewUsername
                        )
                    }
                )
            }

            appComposable(
                route = "${Router.SEARCH.name}/{title}/{pageType}/{pageParam}",
                arguments = listOf(
                    navArgument("title") {
                        type = NavType.StringType
                        nullable = true
                    },
                    navArgument("pageType") {
                        type = NavType.StringType
                        nullable = true
                    },
                    navArgument("pageParam") {
                        type = NavType.StringType
                        nullable = true
                    },
                )
            ) {
                val title = it.arguments?.getString("title")
                val pageType = it.arguments?.getString("pageType")
                val pageParam = it.arguments?.getString("pageParam")
                SearchScreen(
                    onBackClick = navController::popBackStack,
                    title = title,
                    onSearch = { keyword ->
                        navController.navigateToSearchResult(keyword, title, pageType, pageParam)
                    }
                )
            }

            appComposable(
                route = "${Router.SEARCHRESULT.name}/{keyword}/{title}/{pageType}/{pageParam}",
                arguments = listOf(
                    navArgument("keyword") {
                        type = NavType.StringType
                    },
                    navArgument("title") {
                        type = NavType.StringType
                        nullable = true
                    },
                    navArgument("pageType") {
                        type = NavType.StringType
                        nullable = true
                    },
                    navArgument("pageParam") {
                        type = NavType.StringType
                        nullable = true
                    },
                )
            ) {
                val keyword = it.arguments?.getString("keyword").orEmpty()
                val title = it.arguments?.getString("title")
                val pageType = it.arguments?.getString("pageType")
                val pageParam = it.arguments?.getString("pageParam")
                SearchResultScreen(
                    onBackClick = navController::popBackStack,
                    keyword = keyword,
                    title = title,
                    pageType = pageType,
                    pageParam = pageParam,
                    onViewUser = navController::navigateToUser,
                    onViewFeed = ::onViewFeed,
                    onOpenLink = ::onOpenLink,
                    onCopyText = navController::navigateToCopyText,
                    initialPage = initialPage,
                    updateInitPage = { index ->
                        initialPage = index
                    },
                    onReport = ::onReport
                )
            }

            appComposable(
                route = "${Router.COPY.name}/{text}",
                arguments = listOf(
                    navArgument("text") {
                        type = NavType.StringType
                        nullable = true
                    }
                )
            ) {
                val text = it.arguments?.getString("text").orEmpty()
                CopyTextScreen(text = text)
            }

            appComposable(
                route = "${Router.TOPIC}/{tag}/{id}",
                arguments = listOf(
                    navArgument("tag") {
                        type = NavType.StringType
                        nullable = true
                    },
                    navArgument("id") {
                        type = NavType.StringType
                        nullable = true
                    },
                )
            ) {
                val tag = it.arguments?.getString("tag")
                val id = it.arguments?.getString("id")
                TopicScreen(
                    onBackClick = navController::popBackStack,
                    tag = tag,
                    id = id,
                    onViewUser = navController::navigateToUser,
                    onViewFeed = ::onViewFeed,
                    onOpenLink = ::onOpenLink,
                    onCopyText = navController::navigateToCopyText,
                    onSearch = { title, pageType, pageParam ->
                        initialPage = 0
                        navController.navigateToSearch(title, pageType, pageParam)
                    },
                    onReport = ::onReport
                )
            }

            appComposable(
                route = "${Router.WEBVIEW.name}/{url}/{isLogin}",
                arguments = listOf(
                    navArgument("url") {
                        type = NavType.StringType
                    },
                    navArgument("isLogin") {
                        type = NavType.BoolType
                    }
                )
            ) {
                val url = it.arguments?.getString("url").orEmpty()
                val isLogin = it.arguments?.getBoolean("isLogin") ?: false
                WebViewScreen(
                    onBackClick = {
                        if (navController.currentDestination?.route?.contains(Router.WEBVIEW.name) == true) {
                            navController.popBackStack()
                        }
                    },
                    url = url,
                    isLogin = isLogin,
                )
            }

            appComposable(
                route = "${Router.APP.name}/{packageName}",
                arguments = listOf(
                    navArgument("packageName") {
                    },
                )
            ) {
                val packageName = it.arguments?.getString("packageName").orEmpty()
                AppScreen(
                    onBackClick = navController::popBackStack,
                    packageName = packageName,
                    onViewUser = navController::navigateToUser,
                    onViewFeed = ::onViewFeed,
                    onOpenLink = ::onOpenLink,
                    onCopyText = navController::navigateToCopyText,
                    onSearch = { title, pageType, pageParam ->
                        initialPage = 0
                        navController.navigateToSearch(title, pageType, pageParam)
                    },
                    onReport = ::onReport
                )
            }

            appComposable(route = Router.LOGIN.name) {
                LoginScreen(
                    onBackClick = {
                        if (navController.currentDestination?.route == Router.LOGIN.name) {
                            navController.popBackStack()
                        }
                    },
                    onWebLogin = {
                        navController.navigateToWebView(url = URL_LOGIN, isLogin = true)
                    }
                )
            }

            appComposable(
                route = "${Router.CAROUSEL.name}/{url}/{title}",
                arguments = listOf(
                    navArgument("url") {
                        type = NavType.StringType
                    },
                    navArgument("title") {
                        type = NavType.StringType
                    },
                )
            ) {
                val url = it.arguments?.getString("url").orEmpty()
                val title = it.arguments?.getString("title").orEmpty()
                CarouselScreen(
                    onBackClick = navController::popBackStack,
                    url = url,
                    title = title,
                    onViewUser = navController::navigateToUser,
                    onViewFeed = ::onViewFeed,
                    onOpenLink = ::onOpenLink,
                    onCopyText = navController::navigateToCopyText,
                    onReport = ::onReport
                )
            }

            appComposable(
                route = "${Router.EVENT.name}/{id}",
                arguments = listOf(
                    navArgument("id") { type = NavType.StringType },
                ),
            ) {
                val id = it.arguments?.getString("id").orEmpty()
                EventScreen(
                    id = id,
                    onBackClick = navController::popBackStack,
                    onViewUser = navController::navigateToUser,
                    onOpenTab = ::onOpenLink,
                    onRegister = context::openInBrowser,
                )
            }

            appComposable(
                route = Router.UPDATE.name,
            ) {
                val bundle = it.arguments
                val data = bundle?.getParcelableArrayListCompat<UpdateCheckItem>("list")
                AppUpdateScreen(
                    onBackClick = navController::popBackStack,
                    data = data,
                    onViewApp = navController::navigateToApp,
                )
            }

            appComposable(
                route = "${Router.FFFLIST.name}/{uid}/{type}/{id}/{title}",
                arguments = listOf(
                    navArgument("uid") {
                        type = NavType.StringType
                        nullable = true
                    },
                    navArgument("type") {
                        type = NavType.StringType
                    },
                    navArgument("id") {
                        type = NavType.StringType
                        nullable = true
                    },
                    navArgument("title") {
                        type = NavType.StringType
                        nullable = true
                    },
                )
            ) {
                val uid = it.arguments?.getString("uid")
                val type = it.arguments?.getString("type").orEmpty()
                val id = it.arguments?.getString("id")
                val title = it.arguments?.getString("title")
                FFFListScreen(
                    onBackClick = navController::popBackStack,
                    id = id,
                    title = title,
                    uid = uid,
                    type = type,
                    onViewUser = navController::navigateToUser,
                    onViewFeed = ::onViewFeed,
                    onOpenLink = ::onOpenLink,
                    onCopyText = navController::navigateToCopyText,
                    onReport = ::onReport,
                    onViewFFFList = navController::navigateToFFFList,
                )
            }

            appComposable(
                route = "${Router.DYH.name}/{id}/{title}",
                arguments = listOf(
                    navArgument("id") {
                        type = NavType.StringType
                    },
                    navArgument("title") {
                        type = NavType.StringType
                    },
                )
            ) {
                val id = it.arguments?.getString("id").orEmpty()
                val title = it.arguments?.getString("title").orEmpty()
                DyhScreen(
                    onBackClick = navController::popBackStack,
                    id = id,
                    title = title,
                    onViewUser = navController::navigateToUser,
                    onViewFeed = ::onViewFeed,
                    onOpenLink = ::onOpenLink,
                    onCopyText = navController::navigateToCopyText,
                    onReport = ::onReport
                )
            }

            appComposable(
                route = "${Router.COOLPIC.name}/{title}",
                arguments = listOf(
                    navArgument("title") {
                        type = NavType.StringType
                    },
                )
            ) {
                val title = it.arguments?.getString("title").orEmpty()
                CoolPicScreen(
                    onBackClick = navController::popBackStack,
                    title = title,
                    onViewUser = navController::navigateToUser,
                    onViewFeed = ::onViewFeed,
                    onOpenLink = ::onOpenLink,
                    onCopyText = navController::navigateToCopyText,
                    onReport = ::onReport
                )
            }

            appComposable(
                route = "${Router.NOTICE.name}/{type}",
                arguments = listOf(
                    navArgument("type") {
                        type = NavType.StringType
                    },
                )
            ) {
                val type = it.arguments?.getString("type").orEmpty()
                NoticeScreen(
                    onBackClick = navController::popBackStack,
                    type = type,
                    onViewUser = navController::navigateToUser,
                    onViewFeed = ::onViewFeed,
                    onOpenLink = ::onOpenLink,
                    onCopyText = navController::navigateToCopyText,
                    onReport = ::onReport,
                    onViewChat = navController::navigateToChat,
                )
            }

            appComposable(
                route = "${Router.BLACKLIST.name}/{type}",
                arguments = listOf(
                    navArgument("type") {
                        type = NavType.StringType
                    },
                )
            ) {
                val type = it.arguments?.getString("type").orEmpty()
                BlackListScreen(
                    onBackClick = navController::popBackStack,
                    type = type,
                    onViewUser = navController::navigateToUser,
                    onViewTopic = { tag ->
                        navController.navigateToTopic(tag, null)
                    }
                )
            }

            appComposable(
                route = "${Router.HISTORY.name}/{type}",
                arguments = listOf(
                    navArgument("type") {
                        type = NavType.StringType
                    },
                )
            ) {
                val type = it.arguments?.getString("type").orEmpty()
                HistoryScreen(
                    onBackClick = navController::popBackStack,
                    type = type,
                    onViewUser = navController::navigateToUser,
                    onReport = ::onReport,
                    onOpenLink = ::onOpenLink,
                    onViewFeed = ::onViewFeed,
                    onCopyText = navController::navigateToCopyText,
                )
            }

            appComposable(
                route = "${Router.CHAT.name}/{ukey}/{uid}/{username}",
                arguments = listOf(
                    navArgument("ukey") {
                        type = NavType.StringType
                    },
                    navArgument("uid") {
                        type = NavType.StringType
                    },
                    navArgument("username") {
                        type = NavType.StringType
                    },
                )
            ) {
                val ukey = it.arguments?.getString("ukey").orEmpty()
                val uid = it.arguments?.getString("uid").orEmpty()
                val username = it.arguments?.getString("username").orEmpty()
                ChatScreen(
                    onBackClick = navController::popBackStack,
                    ukey = ukey,
                    uid = uid,
                    username = username,
                    onViewUser = navController::navigateToUser,
                    onReport = ::onReport,
                    onOpenLink = ::onOpenLink,
                )
            }

            appComposable(
                route = "${Router.COLLECTION.name}/{id}",
                arguments = listOf(
                    navArgument("id") {
                        type = NavType.StringType
                    },
                )
            ) {
                val id = it.arguments?.getString("id").orEmpty()
                CollectionScreen(
                    onBackClick = navController::popBackStack,
                    id = id,
                    onViewUser = navController::navigateToUser,
                    onViewFeed = ::onViewFeed,
                    onOpenLink = ::onOpenLink,
                    onCopyText = navController::navigateToCopyText,
                    onReport = ::onReport,
                )
            }

        }
    }

}

fun NavHostController.onOpenLink(
    context: Context,
    url: String,
    title: String? = null,
    needConvert: Boolean = false,
    onSearch: ((String) -> Unit)? = null,
    onViewFeed: ((String, Boolean) -> Unit)? = null,
) {
    if (url.isEmpty())
        return
    val path = with(url.decode) {
        if (needConvert) {
            if (this.startsWith(PREFIX_COOLMARKET))
                this.replaceFirst(PREFIX_COOLMARKET, "/")
            else {
                val uri = Uri.parse(this)
                if (uri.host?.contains(CHANNEL) == true)
                    uri.path ?: url
                else url
            }
        } else this
    }
    when {
        path.startsWith(PREFIX_USER) -> {
            navigateToUser(path.replaceFirst(PREFIX_USER, EMPTY_STRING))
        }

        path.startsWith(PREFIX_FEED) -> {
            val id = path.replaceFirst(PREFIX_FEED, EMPTY_STRING).replace("?", "&")
            if (onViewFeed == null) {
                navigateToFeed(id, id.contains("rid"))
            } else {
                onViewFeed(id, id.contains("rid"))
            }
        }

        path.startsWith(PREFIX_TOPIC) -> {
            val tag = path.replaceFirst(PREFIX_TOPIC, EMPTY_STRING)
                .replace("\\?type=[A-Za-z0-9]+".toRegex(), EMPTY_STRING)
            if (path.contains("type=8"))
                navigateToCoolPic(tag)
            else
                navigateToTopic(id = null, tag = tag)
        }

        path.startsWith(PREFIX_PRODUCT) -> {
            navigateToTopic(
                id = path.replaceFirst(PREFIX_PRODUCT, EMPTY_STRING),
                tag = null,
            )
        }

        path.startsWith(PREFIX_APP) -> {
            navigateToApp(packageName = path.replaceFirst(PREFIX_APP, EMPTY_STRING))
        }

        path.startsWith(PREFIX_GAME) -> {
            navigateToApp(packageName = path.replaceFirst(PREFIX_GAME, EMPTY_STRING))
        }

        path.startsWith(PREFIX_CAROUSEL) -> {
            navigateToCarousel(
                path.replaceFirst(PREFIX_CAROUSEL, EMPTY_STRING),
                title.orEmpty()
            )
        }

        path.startsWith(PREFIX_CAROUSEL1) -> {
            navigateToCarousel(path.replaceFirst("#", EMPTY_STRING), title.orEmpty())
        }

        path.startsWith(PREFIX_USER_LIST) -> {
            val type = when {
                path.contains("myFollowList") -> FFFListType.USER_FOLLOW.name
                else -> EMPTY_STRING
            }
            navigateToFFFList(CookieUtil.uid, type, null, null)
        }

        path.startsWith(PREFIX_DYH) -> {
            navigateToDyh(path.replaceFirst(PREFIX_DYH, EMPTY_STRING), title.orEmpty())
        }

        path.startsWith(PREFIX_COLLECTION) -> {
            navigateToCollection(path.replaceFirst(PREFIX_COLLECTION, EMPTY_STRING))
        }

        path.startsWith(PREFIX_EVENT) -> {
            val id = path.removePrefix(PREFIX_EVENT)
                .substringBefore('?')
                .substringBefore('/')
            if (id.isNotEmpty()) navigateToEvent(id)
        }

        path.startsWith(PREFIX_SEARCH) -> {
            val sourceUri = Uri.parse(url)
                .takeIf { it.scheme.equals(PREFIX_COOLMARKET.removeSuffix("://"), ignoreCase = true) }
                ?: Uri.parse(path)
            val keyword = sourceUri.getQueryParameter("searchValue").orEmpty()
            if (keyword.isEmpty()) {
                navigateToSearch(null, null, null)
            } else {
                onSearch?.invoke(keyword)
                navigateToSearchResult(keyword, null, null, null)
            }
        }

        else -> {
            if (!needConvert)
                onOpenLink(context, url, title, true)
            else {
                if (url.startsWith(PREFIX_HTTP)) {
                    if (openInBrowser)
                        context.openInBrowser(url)
                    else
                        navigateToWebView(url)
                } else {
                    context.makeToast("unsupported url: $url")
                    context.copyText(url, false)
                }
            }
        }
    }
}

fun NavHostController.navigateToCopyText(text: String?) {
    navigate("${Router.COPY.name}/${text.encode}")
}

fun NavHostController.navigateToFeed(id: String, isViewReply: Boolean = false) {
    navigate("${Router.FEED.name}/$id/$isViewReply")
}

fun NavHostController.navigateToUser(uid: String) {
    navigate("${Router.USER.name}/$uid")
}

fun NavHostController.navigateToTopic(tag: String?, id: String?) {
    navigate("${Router.TOPIC.name}/$tag/$id")
}

fun NavHostController.navigateToWebView(url: String, isLogin: Boolean = false) {
    navigate("${Router.WEBVIEW.name}/${url.encode}/$isLogin")
}

fun NavHostController.navigateToSearch(title: String?, pageType: String?, pageParam: String?) {
    navigate("${Router.SEARCH.name}/$title/$pageType/$pageParam")
}

fun NavHostController.navigateToSearchResult(
    keyword: String,
    title: String?,
    pageType: String?,
    pageParam: String?
) {
    navigate("${Router.SEARCHRESULT.name}/${keyword.encode}/$title/$pageType/$pageParam")
}

fun NavHostController.navigateToApp(packageName: String) {
    navigate("${Router.APP.name}/$packageName")
}

fun NavHostController.navigateToCarousel(url: String, title: String) {
    navigate("${Router.CAROUSEL.name}/${url.encode}/$title")
}

fun NavHostController.navigateToEvent(id: String) {
    navigate("${Router.EVENT.name}/$id")
}

fun NavHostController.navigate(
    route: String,
    args: Bundle,
    navOptions: NavOptions? = null,
    navigatorExtras: Navigator.Extras? = null
) {
    val nodeId = graph.findNode(route = route)?.id
    if (nodeId != null) {
        navigate(nodeId, args, navOptions, navigatorExtras)
    }
}

fun NavHostController.navigateToFFFList(uid: String?, type: String, id: String?, title: String?) {
    navigate("${Router.FFFLIST.name}/$uid/$type/$id/$title")
}

fun NavHostController.navigateToDyh(id: String, title: String) {
    navigate("${Router.DYH.name}/$id/$title")
}

fun NavHostController.navigateToCoolPic(title: String) {
    navigate("${Router.COOLPIC.name}/$title")
}

fun NavHostController.navigateToNotice(type: String) {
    navigate("${Router.NOTICE.name}/$type")
}

fun NavHostController.navigateToBlackList(type: String) {
    navigate("${Router.BLACKLIST.name}/$type")
}

fun NavHostController.navigateToHistory(type: String) {
    navigate("${Router.HISTORY.name}/$type")
}

fun NavHostController.navigateToChat(ukey: String, uid: String, username: String) {
    navigate("${Router.CHAT.name}/$ukey/$uid/$username")
}

fun NavHostController.navigateToCollection(id: String) {
    navigate("${Router.COLLECTION.name}/$id")
}

private inline fun <reified T : Parcelable> Bundle.getParcelableArrayListCompat(
    key: String,
): ArrayList<T>? {
    return if (SDK_INT >= 33) {
        getParcelableArrayList(key, T::class.java)
    } else {
        @Suppress("DEPRECATION")
        getParcelableArrayList(key)
    }
}
