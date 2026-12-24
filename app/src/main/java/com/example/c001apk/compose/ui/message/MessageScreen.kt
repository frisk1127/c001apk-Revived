package com.example.c001apk.compose.ui.message

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import com.example.c001apk.compose.ui.component.design.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import com.example.c001apk.compose.ui.component.design.HorizontalDivider
import com.example.c001apk.compose.ui.component.design.MiuixSymbols
import com.example.c001apk.compose.ui.component.design.ReportHeaderScroll
import com.example.c001apk.compose.ui.component.design.Scaffold
import com.example.c001apk.compose.ui.component.design.Text
import com.example.c001apk.compose.ui.component.design.TextButton
import com.example.c001apk.compose.ui.component.design.RefreshContainer
import com.example.c001apk.compose.ui.component.design.activeGlassBackdrop
import com.example.c001apk.compose.ui.component.rememberHapticClick
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.component.FooterCard
import com.example.c001apk.compose.ui.component.ItemCard
import com.example.c001apk.compose.ui.component.cards.MessageFFFCard
import com.example.c001apk.compose.ui.component.cards.MessageHeaderCard
import com.example.c001apk.compose.ui.component.cards.MessageListCard
import com.example.c001apk.compose.ui.component.cards.MessageWidgetCard
import com.example.c001apk.compose.ui.component.cards.backgroundList
import com.example.c001apk.compose.ui.component.cards.iconList
import com.example.c001apk.compose.ui.component.cards.titleList
import com.example.c001apk.compose.ui.notification.NoticeType
import com.example.c001apk.compose.util.ReportType
import com.example.c001apk.compose.util.decode
import com.example.c001apk.compose.util.makeToast
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Created by bggRGjQaUbCoE on 2024/6/2
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageScreen(
    onLogin: () -> Unit,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
    onViewFFFList: (String?, String) -> Unit,
    onReport: (String, ReportType) -> Unit,
    onViewNotice: (String) -> Unit,
    onViewHistory: (String) -> Unit,
) {

    val context = LocalContext.current
    val layoutDirection = LocalLayoutDirection.current
    val prefs = LocalUserPreferences.current
    val viewModel =
        hiltViewModel<MessageViewModel, MessageViewModel.ViewModelFactory> { factory ->
            factory.create(url = "/v6/notification/list")
        }
    var showAccounts by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(prefs.isLogin) {
        if (prefs.isLogin && viewModel.fffList.isEmpty()) {
            viewModel.refresh()
        }
    }

    val miuix = com.example.c001apk.compose.ui.theme.isMiuix()
    val lazyListState = rememberLazyListState()
    val pageScroll = MiuixScrollBehavior()
    val accountTitle = if (prefs.isLogin) {
        runCatching { prefs.username.decode }.getOrDefault(prefs.username).ifBlank { "我的" }
    } else {
        "我的"
    }
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .then(if (miuix) Modifier.nestedScroll(pageScroll.nestedScrollConnection) else Modifier),
        topBar = {
            if (miuix) {
                val accountAction: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
                    com.example.c001apk.compose.ui.component.design.MiuixTopBarIconButton(
                        onClick = rememberHapticClick { showAccounts = true },
                    ) {
                        Icon(
                            MiuixSymbols.Contacts,
                            contentDescription = "账号管理",
                            modifier = Modifier.size(22.dp),
                            tint = MiuixTheme.colorScheme.onSurface,
                        )
                    }
                }
                if (com.example.c001apk.compose.ui.theme.isMiuixOs4()) {
                    val scrolled = com.example.c001apk.compose.ui.component.design.LocalHeaderScrollState.current?.effectiveScrolled ?: false
                    val railCollapsed = com.example.c001apk.compose.ui.component.design.LocalGlassRailCollapsed.current
                    GlassTopAppBar(
                        title = if (railCollapsed) "" else accountTitle,
                        isContentScrolled = scrolled,
                        expandable = !railCollapsed,
                        progressiveBlur = true,
                        scrollBehavior = pageScroll,
                        backdrop = activeGlassBackdrop(),
                        bandBrush = GlassTopAppBarDefaults.bandBrush(MiuixTheme.colorScheme.surface),
                        actions = accountAction,
                    )
                } else {
                    top.yukonga.miuix.kmp.basic.TopAppBar(
                        title = accountTitle,
                        color = com.example.c001apk.compose.ui.component.design.barBackground(MiuixTheme.colorScheme.surface),
                        scrollBehavior = pageScroll,
                        actions = accountAction,
                    )
                }
            }
        },
    ) { paddingValues ->
        if (miuix) {
            ReportHeaderScroll(lazyListState.canScrollBackward)
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = if (miuix) 0.dp else paddingValues.calculateTopPadding())
        ) {
            if (!miuix) {
                MessageHeaderCard(
                    modifier = Modifier.padding(
                        start = paddingValues.calculateLeftPadding(layoutDirection),
                    ),
                    isLogin = prefs.isLogin,
                    userAvatar = prefs.userAvatar,
                    userName = prefs.username,
                    level = prefs.level,
                    experience = prefs.experience,
                    nextLevelExperience = prefs.nextLevelExperience,
                    onLogin = { showAccounts = true },
                    onAccounts = {
                        showAccounts = true
                    },
                    onViewUser = onViewUser
                )
            }

            RefreshContainer(
                modifier = Modifier.padding(
                    start = paddingValues.calculateLeftPadding(layoutDirection),
                ),
                indicatorTopInset = if (miuix) paddingValues.calculateTopPadding() else 0.dp,
                topAppBarScrollBehavior = if (miuix) pageScroll else null,
                isRefreshing = viewModel.isRefreshing,
                onRefresh = viewModel::refresh,

            ) {
                LazyColumn(
                    state = lazyListState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        top = (if (miuix) paddingValues.calculateTopPadding() else 0.dp) + 8.dp,
                        bottom = 10.dp + paddingValues.calculateBottomPadding(),
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (miuix) {
                        item(key = "accountHeader") {
                            MessageHeaderCard(
                                modifier = Modifier,
                                isLogin = prefs.isLogin,
                                userAvatar = prefs.userAvatar,
                                userName = prefs.username,
                                level = prefs.level,
                                experience = prefs.experience,
                                nextLevelExperience = prefs.nextLevelExperience,
                                onLogin = { showAccounts = true },
                                onAccounts = { showAccounts = true },
                                onViewUser = onViewUser,
                            )
                        }
                    }
                    item(key = "fff") {
                        Column {
                            if (miuix) SmallTitle("账号概览")
                            MessageFFFCard(
                                modifier = Modifier.padding(horizontal = if (miuix) 16.dp else 10.dp),
                                fffList = viewModel.fffList,
                                onViewFFFList = onViewFFFList,
                            )
                        }
                    }

                    item(key = "widget") {
                        Column {
                            if (miuix) SmallTitle("常用功能")
                            MessageWidgetCard(
                                modifier = Modifier.padding(horizontal = if (miuix) 16.dp else 10.dp),
                                onViewFFFList = onViewFFFList,
                                onViewHistory = onViewHistory,
                            )
                        }
                    }

                    if (miuix) {
                        item(key = "notifications") {
                            Column {
                                SmallTitle("互动通知")
                                top.yukonga.miuix.kmp.basic.Card(Modifier.padding(horizontal = 16.dp)) {
                                    repeat(5) { index ->
                                        MessageListCard(
                                            modifier = Modifier,
                                            background = backgroundList[index],
                                            imageVector = iconList[index],
                                            title = titleList[index],
                                            count = viewModel.badgeList.getOrNull(index),
                                            onViewNotice = {
                                                viewModel.clearBadge(index)
                                                onViewNotice(NoticeType.entries[index].name)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        item(key = "notifications-md3e") {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                repeat(5) { index ->
                                    MessageListCard(
                                        modifier = Modifier,
                                        background = backgroundList[index],
                                        imageVector = iconList[index],
                                        title = titleList[index],
                                        count = viewModel.badgeList.getOrNull(index),
                                        segmentedIndex = index,
                                        segmentedCount = 5,
                                        onViewNotice = {
                                            viewModel.clearBadge(index)
                                            onViewNotice(NoticeType.entries[index].name)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (miuix && prefs.isLogin) {
                        item(key = "messagesTitle") { SmallTitle("消息") }
                    }

                    ItemCard(
                        loadingState = viewModel.loadingState,
                        loadMore = viewModel::loadMore,
                        isEnd = viewModel.isEnd,
                        onViewUser = onViewUser,
                        onViewFeed = onViewFeed,
                        onOpenLink = onOpenLink,
                        onCopyText = onCopyText,
                        onReport = onReport,
                        onBlockUser = { uid, _ ->
                            viewModel.onBlockUser(uid)
                        },
                        onDeleteNotice = { id ->
                            viewModel.deleteId = id
                            showDeleteDialog = true
                        }
                    )

                    FooterCard(
                        modifier = Modifier.padding(horizontal = if (miuix) 16.dp else 10.dp),
                        footerState = viewModel.footerState,
                        loadMore = viewModel::loadMore,
                        isFeed = false
                    )

                }
            }

        }

    }

    if (showAccounts) AccountSheet(onDismiss = { showAccounts = false }, onLogin = onLogin)

    when {
        showDeleteDialog -> {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.onPostDelete()
                            showDeleteDialog = false
                        })
                    {
                        Text(text = stringResource(id = android.R.string.ok))
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showDeleteDialog = false })
                    {
                        Text(text = stringResource(id = android.R.string.cancel))
                    }
                },
                title = {
                    Text(text = "确定删除此条消息？", modifier = Modifier.fillMaxWidth())
                }
            )
        }
    }

    viewModel.toastText?.let {
        context.makeToast(it)
        viewModel.resetToastText()
    }

}
