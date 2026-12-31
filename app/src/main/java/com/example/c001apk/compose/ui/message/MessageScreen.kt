package com.example.c001apk.compose.ui.message

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwitchAccount
import androidx.compose.material.icons.outlined.ThumbUp
import com.example.c001apk.compose.BuildConfig
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.component.CoilLoader
import com.example.c001apk.compose.ui.component.cards.MessageFFFCard
import com.example.c001apk.compose.ui.component.cards.MessageHeaderCard
import com.example.c001apk.compose.ui.component.design.Badge
import com.example.c001apk.compose.ui.component.design.Icon
import com.example.c001apk.compose.ui.component.design.IconButton
import androidx.compose.foundation.layout.windowInsetsPadding
import com.example.c001apk.compose.ui.component.design.LocalGlassRailState
import com.example.c001apk.compose.ui.component.design.LocalGlassRailInsets
import com.example.c001apk.compose.ui.component.design.rememberSplitActionsForCollapsedRail
import com.example.c001apk.compose.ui.component.design.LocalHeaderScrollState
import com.example.c001apk.compose.ui.component.design.MiuixSymbols
import com.example.c001apk.compose.ui.component.design.MiuixTopBarIconButton
import com.example.c001apk.compose.ui.component.design.RefreshContainer
import com.example.c001apk.compose.ui.component.design.ReportHeaderScroll
import com.example.c001apk.compose.ui.component.design.Scaffold
import com.example.c001apk.compose.ui.component.design.Text
import com.example.c001apk.compose.ui.component.design.activeGlassBackdrop
import com.example.c001apk.compose.ui.component.design.barBackground
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.ffflist.FFFListType
import com.example.c001apk.compose.ui.history.HistoryType
import com.example.c001apk.compose.ui.main.CustomNavItem
import com.example.c001apk.compose.ui.theme.isMiuix
import com.example.c001apk.compose.ui.theme.isMiuixOs4
import com.example.c001apk.compose.util.CookieUtil
import com.example.c001apk.compose.util.decode
import com.example.c001apk.compose.util.makeToast
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

private data class MineFeatureEntry(
    val title: String,
    val summary: String,
    val icon: ImageVector,
    val enabled: Boolean,
    val onClick: () -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MessageScreen(
    badge: Int = 0,
    onLogin: () -> Unit,
    onViewUser: (String) -> Unit,
    onViewFFFList: (String?, String) -> Unit,
    onViewHistory: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSettings: () -> Unit,
    onAboutClick: () -> Unit,
) {
    val context = LocalContext.current
    val layoutDirection = LocalLayoutDirection.current
    val prefs = LocalUserPreferences.current
    val viewModel =
        hiltViewModel<MessageViewModel, MessageViewModel.ViewModelFactory> { factory ->
            factory.create(url = "/v6/notification/list")
        }
    var showAccounts by remember { mutableStateOf(false) }

    LaunchedEffect(prefs.isLogin) {
        if (prefs.isLogin && viewModel.fffList.isEmpty()) {
            viewModel.refresh()
        }
    }

    val miuix = isMiuix()
    val os4 = isMiuixOs4()
    val pinnedItems = remember(prefs.navBarItems) { CustomNavItem.parseNavBarItems(prefs.navBarItems).toSet() }
    val lazyListState = rememberLazyListState()
    val pageScroll = MiuixScrollBehavior()
    val md3ScrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val accountTitle = if (prefs.isLogin) {
        runCatching { prefs.username.decode }.getOrDefault(prefs.username).ifBlank { "我的" }
    } else {
        "我的"
    }

    val contentEntries = buildList {
        if (CustomNavItem.FAVORITES !in pinnedItems) {
            add(
                MineFeatureEntry(
                    title = "本地收藏",
                    summary = "已保存的离线动态与备份",
                    icon = Icons.Outlined.Bookmarks,
                    enabled = true,
                    onClick = { onViewHistory(HistoryType.FAV.name) },
                ),
            )
        }
        if (CustomNavItem.CLOUD_COLLECTION !in pinnedItems) {
            add(
                MineFeatureEntry(
                    title = "云端收藏",
                    summary = if (prefs.isLogin) "酷安云端收藏夹" else "登录后查看",
                    icon = Icons.Outlined.CollectionsBookmark,
                    enabled = prefs.isLogin,
                    onClick = { onViewFFFList(null, FFFListType.COLLECTION.name) },
                ),
            )
        }
        if (CustomNavItem.HISTORY !in pinnedItems) {
            add(
                MineFeatureEntry(
                    title = "浏览历史",
                    summary = "最近查看过的动态记录",
                    icon = Icons.Outlined.History,
                    enabled = true,
                    onClick = { onViewHistory(HistoryType.HISTORY.name) },
                ),
            )
        }
    }

    val activityEntries = listOf(
        MineFeatureEntry(
            title = "我的常去",
            summary = if (prefs.isLogin) "常逛话题与应用板块" else "登录后查看",
            icon = Icons.Outlined.PushPin,
            enabled = prefs.isLogin,
            onClick = { onViewFFFList(CookieUtil.uid, FFFListType.RECENT.name) },
        ),
        MineFeatureEntry(
            title = "我的赞",
            summary = if (prefs.isLogin) "点赞过的动态与回复" else "登录后查看",
            icon = Icons.Outlined.ThumbUp,
            enabled = prefs.isLogin,
            onClick = { onViewFFFList(CookieUtil.uid, FFFListType.LIKE.name) },
        ),
        MineFeatureEntry(
            title = "我的回复",
            summary = if (prefs.isLogin) "发布过的评论与互动" else "登录后查看",
            icon = Icons.Outlined.ChatBubbleOutline,
            enabled = prefs.isLogin,
            onClick = { onViewFFFList(CookieUtil.uid, FFFListType.REPLY.name) },
        ),
    )

    val appEntries = buildList {
        if (CustomNavItem.SETTINGS !in pinnedItems) {
            add(
                MineFeatureEntry(
                    title = "设置",
                    summary = "外观、底栏、浏览、交互与高级",
                    icon = Icons.Outlined.Settings,
                    enabled = true,
                    onClick = onOpenSettings,
                ),
            )
        }
        add(
            MineFeatureEntry(
                title = "关于",
                summary = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                icon = Icons.Outlined.Info,
                enabled = true,
                onClick = onAboutClick,
            ),
        )
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(if (miuix) pageScroll.nestedScrollConnection else md3ScrollBehavior.nestedScrollConnection),
        topBar = {
            if (miuix) {
                val accountButton: @Composable () -> Unit = {
                    MiuixTopBarIconButton(onClick = rememberHapticClick { showAccounts = true }) {
                        top.yukonga.miuix.kmp.basic.Icon(
                            MiuixSymbols.Contacts,
                            contentDescription = "账号管理",
                            modifier = Modifier.size(22.dp),
                            tint = MiuixTheme.colorScheme.onSurface,
                        )
                    }
                }
                val settingsButton: @Composable () -> Unit = {
                    MiuixTopBarIconButton(onClick = rememberHapticClick(onClick = onOpenSettings)) {
                        top.yukonga.miuix.kmp.basic.Icon(
                            MiuixSymbols.Settings,
                            contentDescription = "设置",
                            modifier = Modifier.size(22.dp),
                            tint = MiuixTheme.colorScheme.onSurface,
                        )
                    }
                }
                val splitActions = os4 && rememberSplitActionsForCollapsedRail()
                val topActions: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!splitActions) accountButton()
                        settingsButton()
                    }
                }
                if (os4) {
                    val scrolled = LocalHeaderScrollState.current?.effectiveScrolled ?: false
                    val railState = LocalGlassRailState.current
                    val railInsets = LocalGlassRailInsets.current
                    GlassTopAppBar(
                        title = accountTitle,
                        isContentScrolled = scrolled,
                        expandable = railState == null,
                        progressiveBlur = true,
                        scrollBehavior = pageScroll,
                        backdrop = activeGlassBackdrop(),
                        bandBrush = GlassTopAppBarDefaults.bandBrush(MiuixTheme.colorScheme.surface),
                        contentModifier = if (railInsets != null) Modifier.windowInsetsPadding(railInsets) else Modifier,
                        titleAlpha = { railState?.progress ?: 1f },
                        navigationIcon = {
                            if (splitActions) accountButton()
                        },
                        actions = topActions,
                    )
                } else {
                    top.yukonga.miuix.kmp.basic.TopAppBar(
                        title = accountTitle,
                        color = barBackground(MiuixTheme.colorScheme.surface),
                        scrollBehavior = pageScroll,
                        actions = topActions,
                    )
                }
            } else {
                MediumFlexibleTopAppBar(
                    title = { Text("我的") },
                    scrollBehavior = md3ScrollBehavior,
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ),
                    actions = {
                        IconButton(onClick = rememberHapticClick { showAccounts = true }) {
                            Icon(Icons.Outlined.SwitchAccount, contentDescription = "账号管理")
                        }
                        IconButton(onClick = rememberHapticClick(onClick = onOpenSettings)) {
                            Icon(Icons.Outlined.Settings, contentDescription = "设置")
                        }
                    },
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
                extraBottom = 24.dp,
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
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (miuix) {
                    item(key = "miuix-account-header") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                            MessageFFFCard(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                fffList = viewModel.fffList,
                                onViewFFFList = onViewFFFList,
                            )
                        }
                    }
                    if (CustomNavItem.NOTIFICATIONS !in pinnedItems) {
                        item(key = "miuix-notifications-entry") {
                            Column {
                                SmallTitle("互动与消息")
                                top.yukonga.miuix.kmp.basic.Card(Modifier.padding(horizontal = 16.dp)) {
                                    ArrowPreference(
                                        title = "消息与互动通知",
                                        summary = if (badge > 0) "$badge 条未读" else "互动通知与私信",
                                        startAction = {
                                            top.yukonga.miuix.kmp.basic.Icon(
                                                MiuixSymbols.Notifications,
                                                contentDescription = null,
                                                modifier = Modifier.padding(end = 12.dp).size(22.dp),
                                                tint = MiuixTheme.colorScheme.primary,
                                            )
                                        },
                                        endActions = {
                                            if (badge > 0) {
                                                Badge(modifier = Modifier.padding(end = 6.dp)) {
                                                    Text(if (badge > 99) "99+" else badge.toString())
                                                }
                                            }
                                        },
                                        onClick = rememberHapticClick(onClick = onOpenNotifications),
                                    )
                                }
                            }
                        }
                    }
                    if (contentEntries.isNotEmpty()) {
                        item(key = "miuix-content") {
                            Column {
                                SmallTitle("我的内容")
                                top.yukonga.miuix.kmp.basic.Card(Modifier.padding(horizontal = 16.dp)) {
                                    contentEntries.forEach { entry ->
                                        ArrowPreference(
                                            title = entry.title,
                                            summary = entry.summary,
                                            enabled = entry.enabled,
                                            startAction = {
                                                Icon(
                                                    entry.icon,
                                                    contentDescription = null,
                                                    modifier = Modifier.padding(end = 12.dp).size(22.dp),
                                                    tint = if (entry.enabled) MiuixTheme.colorScheme.primary
                                                    else MiuixTheme.colorScheme.disabledOnSecondaryVariant,
                                                )
                                            },
                                            onClick = rememberHapticClick(onClick = entry.onClick),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item(key = "miuix-activity") {
                        Column {
                            SmallTitle("我的互动")
                            top.yukonga.miuix.kmp.basic.Card(Modifier.padding(horizontal = 16.dp)) {
                                activityEntries.forEach { entry ->
                                    ArrowPreference(
                                        title = entry.title,
                                        summary = entry.summary,
                                        enabled = entry.enabled,
                                        startAction = {
                                            Icon(
                                                entry.icon,
                                                contentDescription = null,
                                                modifier = Modifier.padding(end = 12.dp).size(22.dp),
                                                tint = if (entry.enabled) MiuixTheme.colorScheme.primary
                                                else MiuixTheme.colorScheme.disabledOnSecondaryVariant,
                                            )
                                        },
                                        onClick = rememberHapticClick(onClick = entry.onClick),
                                    )
                                }
                            }
                        }
                    }
                    item(key = "miuix-app") {
                        Column {
                            SmallTitle("应用")
                            top.yukonga.miuix.kmp.basic.Card(Modifier.padding(horizontal = 16.dp)) {
                                appEntries.forEach { entry ->
                                    ArrowPreference(
                                        title = entry.title,
                                        summary = entry.summary,
                                        startAction = {
                                            Icon(
                                                entry.icon,
                                                contentDescription = null,
                                                modifier = Modifier.padding(end = 12.dp).size(22.dp),
                                                tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
                                            )
                                        },
                                        onClick = rememberHapticClick(onClick = entry.onClick),
                                    )
                                }
                            }
                        }
                    }
                } else {
                    item(key = "md3e-profile-hero") {
                        Md3eAccountHeroCard(
                            isLogin = prefs.isLogin,
                            avatar = prefs.userAvatar,
                            name = accountTitle,
                            level = prefs.level,
                            experience = prefs.experience,
                            nextLevelExperience = prefs.nextLevelExperience,
                            fffList = viewModel.fffList,
                            onLogin = { showAccounts = true },
                            onViewUser = onViewUser,
                            onViewFFFList = onViewFFFList,
                        )
                    }
                    if (CustomNavItem.NOTIFICATIONS !in pinnedItems) {
                        item(key = "md3e-notifications-entry") {
                            Surface(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(onClick = rememberHapticClick(onClick = onOpenNotifications))
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            Icons.Outlined.Notifications,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            text = "消息与互动通知",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        )
                                        Text(
                                            text = if (badge > 0) "有 $badge 条未读消息" else "@我、收到的赞、关注与私信",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                                        )
                                    }
                                    if (badge > 0) {
                                        Badge { Text(if (badge > 99) "99+" else badge.toString()) }
                                    }
                                    Icon(
                                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                }
                            }
                        }
                    }
                    if (contentEntries.isNotEmpty()) {
                        item(key = "md3e-content") {
                            Md3eSegmentedEntryGroup(
                                title = "我的内容",
                                entries = contentEntries,
                            )
                        }
                    }
                    item(key = "md3e-activity") {
                        Md3eSegmentedEntryGroup(
                            title = "我的互动",
                            entries = activityEntries,
                        )
                    }
                    item(key = "md3e-app") {
                        Md3eSegmentedEntryGroup(
                            title = "应用",
                            entries = appEntries,
                        )
                    }
                }
            }
        }
    }

    if (showAccounts) {
        AccountSheet(onDismiss = { showAccounts = false }, onLogin = onLogin)
    }

    viewModel.toastText?.let {
        context.makeToast(it)
        viewModel.resetToastText()
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Md3eAccountHeroCard(
    isLogin: Boolean,
    avatar: String,
    name: String,
    level: String,
    experience: String,
    nextLevelExperience: String,
    fffList: List<String>,
    onLogin: () -> Unit,
    onViewUser: (String) -> Unit,
    onViewFFFList: (String?, String) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceBright,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (!isLogin) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Outlined.SwitchAccount,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "登录酷安账号",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "同步关注、收藏、私信与互动通知",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    androidx.compose.material3.Button(
                        onClick = rememberHapticClick(onClick = onLogin),
                        shapes = ButtonDefaults.shapes(),
                    ) {
                        Text("登录")
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = rememberHapticClick { onViewUser(CookieUtil.uid) })
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    CoilLoader(
                        url = avatar,
                        modifier = Modifier.size(58.dp).clip(CircleShape),
                    )
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Text(
                                    text = "Lv.$level",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                        val total = nextLevelExperience.toFloatOrNull()?.takeIf { it > 0f } ?: 1f
                        val current = experience.toFloatOrNull() ?: 0f
                        androidx.compose.material3.LinearProgressIndicator(
                            progress = { (current / total).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(6.dp),
                            strokeCap = StrokeCap.Round,
                            drawStopIndicator = {},
                        )
                        Text(
                            text = "经验 $experience / $nextLevelExperience",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "个人主页",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            val stats = listOf(
                Triple("动态", fffList.getOrNull(0) ?: "—", FFFListType.FEED),
                Triple("关注", fffList.getOrNull(1) ?: "—", FFFListType.FOLLOW),
                Triple("粉丝", fffList.getOrNull(2) ?: "—", FFFListType.FAN),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                stats.forEach { (label, count, type) ->
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = isLogin) {
                                    onViewFFFList(CookieUtil.uid, type.name)
                                }
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = count,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Md3eSegmentedEntryGroup(
    title: String,
    entries: List<MineFeatureEntry>,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmallEmphasized,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 12.dp, bottom = 6.dp),
        )
        entries.forEachIndexed { index, entry ->
            val alpha = if (entry.enabled) 1f else 0.45f
            androidx.compose.material3.SegmentedListItem(
                onClick = rememberHapticClick(onClick = entry.onClick),
                enabled = entry.enabled,
                shapes = androidx.compose.material3.ListItemDefaults.segmentedShapes(
                    index = index,
                    count = entries.size,
                ),
                colors = androidx.compose.material3.ListItemDefaults.segmentedColors(
                    containerColor = MaterialTheme.colorScheme.surfaceBright,
                ),
                leadingContent = {
                    Icon(
                        imageVector = entry.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha),
                        modifier = Modifier.size(22.dp),
                    )
                },
                supportingContent = if (entry.summary.isNotBlank()) ({
                    Text(
                        text = entry.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }) else null,
                trailingContent = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha),
                    )
                },
            ) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
                )
            }
        }
    }
}
