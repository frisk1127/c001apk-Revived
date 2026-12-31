package com.example.c001apk.compose.ui.message

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.component.BackButton
import com.example.c001apk.compose.ui.component.FooterCard
import com.example.c001apk.compose.ui.component.ItemCard
import com.example.c001apk.compose.ui.component.cards.MessageListCard
import com.example.c001apk.compose.ui.component.cards.backgroundList
import com.example.c001apk.compose.ui.component.cards.iconList
import com.example.c001apk.compose.ui.component.cards.titleList
import com.example.c001apk.compose.ui.component.design.AlertDialog
import androidx.compose.foundation.layout.windowInsetsPadding
import com.example.c001apk.compose.ui.component.design.LocalGlassRailState
import com.example.c001apk.compose.ui.component.design.LocalGlassRailInsets
import com.example.c001apk.compose.ui.component.design.LocalHeaderScrollState
import com.example.c001apk.compose.ui.component.design.RefreshContainer
import com.example.c001apk.compose.ui.component.design.ReportHeaderScroll
import com.example.c001apk.compose.ui.component.design.Scaffold
import com.example.c001apk.compose.ui.component.design.Text
import com.example.c001apk.compose.ui.component.design.TextButton
import com.example.c001apk.compose.ui.component.design.activeGlassBackdrop
import com.example.c001apk.compose.ui.component.design.barBackground
import com.example.c001apk.compose.ui.notification.NoticeType
import com.example.c001apk.compose.ui.theme.isMiuix
import com.example.c001apk.compose.ui.theme.isMiuixOs4
import com.example.c001apk.compose.util.ReportType
import com.example.c001apk.compose.util.makeToast
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NotificationsScreen(
    onBack: (() -> Unit)? = null,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
    onReport: (String, ReportType) -> Unit,
    onViewNotice: (String) -> Unit,
) {
    val context = LocalContext.current
    val layoutDirection = LocalLayoutDirection.current
    val prefs = LocalUserPreferences.current
    val viewModel =
        hiltViewModel<MessageViewModel, MessageViewModel.ViewModelFactory> { factory ->
            factory.create(url = "/v6/notification/list")
        }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(prefs.isLogin) {
        if (prefs.isLogin && viewModel.fffList.isEmpty()) {
            viewModel.refresh()
        }
    }

    val miuix = isMiuix()
    val os4 = isMiuixOs4()
    val lazyListState = rememberLazyListState()
    val pageScroll = MiuixScrollBehavior()
    val md3ScrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(if (miuix) pageScroll.nestedScrollConnection else md3ScrollBehavior.nestedScrollConnection),
        topBar = {
            val navIcon: @Composable () -> Unit = { onBack?.let { BackButton(it) } }
            if (miuix) {
                if (os4) {
                    val scrolled = LocalHeaderScrollState.current?.effectiveScrolled ?: false
                    val railState = if (onBack == null) LocalGlassRailState.current else null
                    val railInsets = if (onBack == null) LocalGlassRailInsets.current else null
                    GlassTopAppBar(
                        title = "消息",
                        isContentScrolled = scrolled,
                        expandable = railState == null,
                        progressiveBlur = true,
                        scrollBehavior = pageScroll,
                        backdrop = activeGlassBackdrop(),
                        bandBrush = GlassTopAppBarDefaults.bandBrush(MiuixTheme.colorScheme.surface),
                        contentModifier = if (railInsets != null) Modifier.windowInsetsPadding(railInsets) else Modifier,
                        titleAlpha = { railState?.progress ?: 1f },
                        navigationIcon = navIcon,
                    )
                } else {
                    top.yukonga.miuix.kmp.basic.TopAppBar(
                        title = "消息",
                        color = barBackground(MiuixTheme.colorScheme.surface),
                        scrollBehavior = pageScroll,
                        navigationIcon = navIcon,
                    )
                }
            } else {
                MediumFlexibleTopAppBar(
                    title = { Text("消息") },
                    navigationIcon = navIcon,
                    scrollBehavior = md3ScrollBehavior,
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ),
                )
            }
        },
    ) { paddingValues ->
        if (miuix) {
            ReportHeaderScroll(lazyListState.canScrollBackward)
        }
        val refreshPadding = remember(paddingValues, miuix) {
            com.example.c001apk.compose.ui.component.design.DerivedPaddingValues(
                base = paddingValues,
                includeTop = miuix,
                includeBottom = false,
            )
        }
        val listPadding = remember(paddingValues, miuix) {
            com.example.c001apk.compose.ui.component.design.DerivedPaddingValues(
                base = paddingValues,
                extraTop = 8.dp,
                extraBottom = 16.dp,
                includeTop = miuix,
            )
        }
        RefreshContainer(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = if (miuix) 0.dp else paddingValues.calculateTopPadding()),
            indicatorPadding = refreshPadding,
            topAppBarScrollBehavior = if (miuix) pageScroll else null,
            isRefreshing = viewModel.isRefreshing,
            onRefresh = viewModel::refresh,
        ) {
            LazyColumn(
                state = lazyListState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = listPadding,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (miuix) {
                    item(key = "notifications-miuix") {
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
                                        },
                                    )
                                }
                            }
                        }
                    }
                    if (prefs.isLogin) {
                        item(key = "messagesTitle-miuix") { SmallTitle("全部消息") }
                    }
                } else {
                    item(key = "notifications-md3e") {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "互动通知",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(start = 8.dp, bottom = 6.dp),
                            )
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
                                    },
                                )
                            }
                        }
                    }
                    if (prefs.isLogin) {
                        item(key = "messagesTitle-md3e") {
                            Text(
                                text = "消息记录",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(start = 20.dp, top = 6.dp),
                            )
                        }
                    }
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
                    },
                )

                FooterCard(
                    modifier = Modifier.padding(horizontal = if (miuix) 16.dp else 12.dp),
                    footerState = viewModel.footerState,
                    loadMore = viewModel::loadMore,
                    isFeed = false,
                )
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.onPostDelete()
                        showDeleteDialog = false
                    },
                ) {
                    Text(text = stringResource(id = android.R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(text = stringResource(id = android.R.string.cancel))
                }
            },
            title = {
                Text(text = "确定删除此条消息？", modifier = Modifier.fillMaxWidth())
            },
        )
    }

    viewModel.toastText?.let {
        context.makeToast(it)
        viewModel.resetToastText()
    }
}
