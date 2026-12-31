package com.example.c001apk.compose.ui.settings

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Feed
import androidx.compose.material.icons.automirrored.outlined.Reply
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Create
import androidx.compose.material.icons.outlined.DeveloperMode
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.TravelExplore
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.SwipeRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.c001apk.compose.C001Application
import com.example.c001apk.compose.FollowType
import com.example.c001apk.compose.logic.model.HapticStrength
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.blacklist.BlackListType
import com.example.c001apk.compose.ui.component.design.ReportHeaderScroll
import com.example.c001apk.compose.ui.component.design.Scaffold
import com.example.c001apk.compose.ui.component.design.pageScroll
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.component.settings.BasicListItem
import com.example.c001apk.compose.ui.component.settings.DropdownListItem
import com.example.c001apk.compose.ui.component.settings.PreferenceGroup
import com.example.c001apk.compose.ui.component.settings.PreferenceTopBar
import com.example.c001apk.compose.ui.component.settings.SegmentedPreferenceGroup
import com.example.c001apk.compose.ui.component.settings.SelectionItem
import com.example.c001apk.compose.ui.component.settings.SwitchListItem
import com.example.c001apk.compose.ui.theme.isMiuix
import com.example.c001apk.compose.util.CacheDataManager.clearAllCache
import com.example.c001apk.compose.util.CacheDataManager.getTotalCacheSize
import com.example.c001apk.compose.util.CookieUtil
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowsingSettingsScreen(
    onBack: () -> Unit,
    onViewBlackList: (String) -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val prefs = LocalUserPreferences.current
    val miuix = isMiuix()
    val behavior = MiuixScrollBehavior()
    val md3ScrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val scroll = rememberScrollState()
    val followLabels = remember { listOf("全部", "好友", "话题", "数码", "应用") }
    val imageQualityLabels = remember { listOf("网络自适应", "原图", "普清") }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(if (miuix) behavior.nestedScrollConnection else md3ScrollBehavior.nestedScrollConnection),
        topBar = {
            PreferenceTopBar(
                title = "浏览与过滤",
                scrollBehavior = behavior,
                onBack = onBack,
                md3ScrollBehavior = md3ScrollBehavior,
            )
        },
    ) { padding ->
        ReportHeaderScroll(scroll.value > 0)
        Column(Modifier.fillMaxSize().pageScroll(scroll, padding)) {
            if (miuix) {
                PreferenceGroup("信息流") {
                    DropdownListItem(
                        value = prefs.followType.name,
                        headlineText = "关注分组",
                        selections = followLabels.mapIndexed { index, label ->
                            SelectionItem(label, FollowType.entries[index].name)
                        },
                        onValueChanged = { index, _ -> viewModel.setFollowType(FollowType.forNumber(index)) },
                    )
                    SwitchListItem(
                        value = prefs.showSquare,
                        leadingImageVector = Icons.AutoMirrored.Outlined.Feed,
                        headlineText = "头条显示广场",
                        onValueChanged = viewModel::setShowSquare,
                    )
                    SwitchListItem(
                        value = prefs.showEmoji,
                        leadingImageVector = Icons.Outlined.EmojiEmotions,
                        headlineText = "显示表情",
                        onValueChanged = viewModel::setShowEmoji,
                    )
                }
                PreferenceGroup("图片与链接") {
                    DropdownListItem(
                        value = prefs.imageQuality,
                        headlineText = "图片画质",
                        selections = imageQualityLabels.mapIndexed { index, label -> SelectionItem(label, index) },
                        onValueChanged = { index, _ -> viewModel.setImageQuality(index) },
                    )
                    SwitchListItem(
                        value = prefs.imageFilter,
                        leadingImageVector = Icons.Outlined.PhotoLibrary,
                        headlineText = "压暗图片",
                        onValueChanged = viewModel::setImageFilter,
                    )
                    SwitchListItem(
                        value = prefs.openInBrowser,
                        leadingImageVector = Icons.Outlined.TravelExplore,
                        headlineText = "使用外部浏览器打开链接",
                        onValueChanged = viewModel::setOpenInBrowser,
                    )
                }
                PreferenceGroup("历史与屏蔽") {
                    SwitchListItem(
                        value = prefs.recordHistory,
                        leadingImageVector = Icons.Outlined.History,
                        headlineText = "记录浏览历史",
                        onValueChanged = viewModel::setRecordHistory,
                    )
                    PreferenceLink("用户黑名单", onClick = { onViewBlackList(BlackListType.USER.name) })
                    PreferenceLink("话题黑名单", onClick = { onViewBlackList(BlackListType.TOPIC.name) })
                }
            } else {
                SegmentedPreferenceGroup(
                    title = "信息流",
                    items = listOf(
                        {
                            DropdownListItem(
                                leadingImageVector = Icons.Outlined.AddCircleOutline,
                                headlineText = "关注分组",
                                value = prefs.followType.name,
                                selections = followLabels.mapIndexed { index, label ->
                                    SelectionItem(label, FollowType.entries[index].name)
                                },
                                onValueChanged = { index, _ -> viewModel.setFollowType(FollowType.forNumber(index)) },
                            )
                        },
                        {
                            SwitchListItem(
                                value = prefs.showSquare,
                                leadingImageVector = Icons.AutoMirrored.Outlined.Feed,
                                headlineText = "头条显示广场",
                                onValueChanged = viewModel::setShowSquare,
                            )
                        },
                        {
                            SwitchListItem(
                                value = prefs.showEmoji,
                                leadingImageVector = Icons.Outlined.EmojiEmotions,
                                headlineText = "显示表情",
                                onValueChanged = viewModel::setShowEmoji,
                            )
                        },
                    ),
                )
                SegmentedPreferenceGroup(
                    title = "图片与链接",
                    items = listOf(
                        {
                            DropdownListItem(
                                leadingImageVector = Icons.Outlined.Image,
                                headlineText = "图片画质",
                                value = prefs.imageQuality,
                                selections = imageQualityLabels.mapIndexed { index, label -> SelectionItem(label, index) },
                                onValueChanged = { index, _ -> viewModel.setImageQuality(index) },
                            )
                        },
                        {
                            SwitchListItem(
                                value = prefs.imageFilter,
                                leadingImageVector = Icons.Outlined.PhotoLibrary,
                                headlineText = "压暗图片",
                                onValueChanged = viewModel::setImageFilter,
                            )
                        },
                        {
                            SwitchListItem(
                                value = prefs.openInBrowser,
                                leadingImageVector = Icons.Outlined.TravelExplore,
                                headlineText = "使用外部浏览器打开链接",
                                onValueChanged = viewModel::setOpenInBrowser,
                            )
                        },
                    ),
                )
                SegmentedPreferenceGroup(
                    title = "历史与屏蔽",
                    items = listOf(
                        {
                            SwitchListItem(
                                value = prefs.recordHistory,
                                leadingImageVector = Icons.Outlined.History,
                                headlineText = "记录浏览历史",
                                onValueChanged = viewModel::setRecordHistory,
                            )
                        },
                        {
                            BasicListItem(
                                leadingImageVector = Icons.Outlined.Block,
                                headlineText = "用户黑名单",
                                onClick = { onViewBlackList(BlackListType.USER.name) },
                            )
                        },
                        {
                            BasicListItem(
                                leadingImageVector = Icons.Outlined.Block,
                                headlineText = "话题黑名单",
                                onClick = { onViewBlackList(BlackListType.TOPIC.name) },
                            )
                        },
                    ),
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InteractionSettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val prefs = LocalUserPreferences.current
    val context = LocalContext.current
    val miuix = isMiuix()
    val behavior = MiuixScrollBehavior()
    val md3ScrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val scroll = rememberScrollState()
    var showHapticStrengthDialog by rememberSaveable { mutableStateOf(false) }
    val openStrengthDialog = rememberHapticClick { showHapticStrengthDialog = true }
    val hapticStrengthLabels = remember { HapticStrength.options.map { it.label } }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(if (miuix) behavior.nestedScrollConnection else md3ScrollBehavior.nestedScrollConnection),
        topBar = {
            PreferenceTopBar(
                title = "交互与触感",
                scrollBehavior = behavior,
                onBack = onBack,
                md3ScrollBehavior = md3ScrollBehavior,
            )
        },
    ) { padding ->
        ReportHeaderScroll(scroll.value > 0)
        Column(Modifier.fillMaxSize().pageScroll(scroll, padding)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                val togglePredictiveBack: (Boolean) -> Unit = { enabled ->
                    viewModel.setPredictiveBack(enabled)
                    CookieUtil.predictiveBack = enabled
                    C001Application.setEnableOnBackInvokedCallback(context.applicationInfo, enabled)
                    context.findActivity()?.recreate()
                }
                if (miuix) {
                    PreferenceGroup("手势") {
                        SwitchListItem(
                            value = prefs.predictiveBack,
                            leadingImageVector = Icons.Rounded.SwipeRight,
                            headlineText = "预测性返回",
                            supportingText = "启用对系统预测性返回手势的支持",
                            onValueChanged = togglePredictiveBack,
                        )
                    }
                } else {
                    SegmentedPreferenceGroup(
                        title = "手势",
                        items = listOf(
                            {
                                SwitchListItem(
                                    value = prefs.predictiveBack,
                                    leadingImageVector = Icons.Rounded.SwipeRight,
                                    headlineText = "预测性返回",
                                    supportingText = "启用对系统预测性返回手势的支持",
                                    onValueChanged = togglePredictiveBack,
                                )
                            },
                        ),
                    )
                }
            }

            val publishInNavBar = com.example.c001apk.compose.ui.main.hasPublishInNavBar(prefs.navBarItems)
            val createFeedFabSummary = if (publishInNavBar) {
                "当前已固定到底栏，开启悬浮按钮将自动取消底栏固定"
            } else {
                "在首页、话题与应用页右下角显示发布动态按钮"
            }
            if (miuix) {
                PreferenceGroup("悬浮按钮") {
                    SwitchListItem(
                        value = prefs.showBackToTopFab,
                        leadingImageVector = Icons.Rounded.ArrowUpward,
                        headlineText = "回到顶部按钮",
                        supportingText = "在首页动态列表右下角显示回顶按钮",
                        onValueChanged = viewModel::setShowBackToTopFab,
                    )
                    SwitchListItem(
                        value = prefs.showCreateFeedFab && !publishInNavBar,
                        leadingImageVector = Icons.Outlined.Create,
                        headlineText = "发帖按钮",
                        supportingText = createFeedFabSummary,
                        onValueChanged = viewModel::setShowCreateFeedFab,
                    )
                    SwitchListItem(
                        value = prefs.showFeedReplyFab,
                        leadingImageVector = Icons.AutoMirrored.Outlined.Reply,
                        headlineText = "动态回复按钮",
                        supportingText = "在动态详情页右下角显示回复按钮，关闭后可在右上角菜单回复",
                        onValueChanged = viewModel::setShowFeedReplyFab,
                    )
                }
            } else {
                SegmentedPreferenceGroup(
                    title = "悬浮按钮",
                    items = listOf(
                        {
                            SwitchListItem(
                                value = prefs.showBackToTopFab,
                                leadingImageVector = Icons.Rounded.ArrowUpward,
                                headlineText = "回到顶部按钮",
                                supportingText = "在首页动态列表右下角显示回顶按钮",
                                onValueChanged = viewModel::setShowBackToTopFab,
                            )
                        },
                        {
                            SwitchListItem(
                                value = prefs.showCreateFeedFab && !publishInNavBar,
                                leadingImageVector = Icons.Outlined.Create,
                                headlineText = "发帖按钮",
                                supportingText = createFeedFabSummary,
                                onValueChanged = viewModel::setShowCreateFeedFab,
                            )
                        },
                        {
                            SwitchListItem(
                                value = prefs.showFeedReplyFab,
                                leadingImageVector = Icons.AutoMirrored.Outlined.Reply,
                                headlineText = "动态回复按钮",
                                supportingText = "在动态详情页右下角显示回复按钮，关闭后可在右上角菜单回复",
                                onValueChanged = viewModel::setShowFeedReplyFab,
                            )
                        },
                    ),
                )
            }

            if (miuix) {
                PreferenceGroup("触感反馈") {
                    SwitchListItem(
                        value = prefs.hapticFeedback,
                        leadingImageVector = Icons.Outlined.TouchApp,
                        headlineText = "触感反馈",
                        onValueChanged = viewModel::setHapticFeedback,
                    )
                    SwitchListItem(
                        value = prefs.customHaptics,
                        leadingImageVector = Icons.Outlined.TouchApp,
                        headlineText = "自定义触感",
                        supportingText = "关闭时跟随系统触感设置",
                        onValueChanged = viewModel::setCustomHaptics,
                    )
                    if (prefs.customHaptics) {
                        PreferenceLink("触感强度", prefs.hapticStrength.label, onClick = openStrengthDialog)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            SwitchListItem(
                                value = prefs.reverseHapticEffects,
                                leadingImageVector = Icons.Outlined.TouchApp,
                                headlineText = "触感兼容模式",
                                supportingText = "轻重反馈与预期相反时开启",
                                onValueChanged = viewModel::setReverseHapticEffects,
                            )
                        }
                    }
                }
            } else {
                SegmentedPreferenceGroup(
                    title = "触感反馈",
                    items = buildList {
                        add {
                            SwitchListItem(
                                value = prefs.hapticFeedback,
                                leadingImageVector = Icons.Outlined.TouchApp,
                                headlineText = "触感反馈",
                                onValueChanged = viewModel::setHapticFeedback,
                            )
                        }
                        add {
                            SwitchListItem(
                                value = prefs.customHaptics,
                                leadingImageVector = Icons.Outlined.TouchApp,
                                headlineText = "自定义触感",
                                supportingText = "关闭时跟随系统触感设置",
                                onValueChanged = viewModel::setCustomHaptics,
                            )
                        }
                        if (prefs.customHaptics) {
                            add {
                                BasicListItem(
                                    leadingImageVector = Icons.Outlined.TouchApp,
                                    headlineText = "触感强度",
                                    supportingText = prefs.hapticStrength.label,
                                    onClick = openStrengthDialog,
                                )
                            }
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                add {
                                    SwitchListItem(
                                        value = prefs.reverseHapticEffects,
                                        leadingImageVector = Icons.Outlined.TouchApp,
                                        headlineText = "触感兼容模式",
                                        supportingText = "轻重反馈与预期相反时开启",
                                        onValueChanged = viewModel::setReverseHapticEffects,
                                    )
                                }
                            }
                        }
                    },
                )
            }
            Spacer(Modifier.height(24.dp))
        }

        if (showHapticStrengthDialog) {
            ListItemDialog(
                title = "触感强度",
                list = hapticStrengthLabels,
                selected = HapticStrength.options.indexOf(prefs.hapticStrength),
                onDismiss = { showHapticStrengthDialog = false },
                hapticStrengthForIndex = { HapticStrength.options[it] },
                setData = {
                    showHapticStrengthDialog = false
                    viewModel.setHapticStrength(HapticStrength.options[it])
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedSettingsScreen(
    onBack: () -> Unit,
    onParamsClick: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val prefs = LocalUserPreferences.current
    val context = LocalContext.current
    val miuix = isMiuix()
    val behavior = MiuixScrollBehavior()
    val md3ScrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val scroll = rememberScrollState()
    var cacheSize by remember { mutableStateOf(getTotalCacheSize(context)) }
    var showCleanCacheDialog by rememberSaveable { mutableStateOf(false) }
    var showDeviceIdDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(if (miuix) behavior.nestedScrollConnection else md3ScrollBehavior.nestedScrollConnection),
        topBar = {
            PreferenceTopBar(
                title = "数据与高级",
                scrollBehavior = behavior,
                onBack = onBack,
                md3ScrollBehavior = md3ScrollBehavior,
            )
        },
    ) { padding ->
        ReportHeaderScroll(scroll.value > 0)
        Column(Modifier.fillMaxSize().pageScroll(scroll, padding)) {
            if (miuix) {
                PreferenceGroup("存储与更新") {
                    PreferenceLink(
                        title = "清理缓存",
                        summary = cacheSize,
                        onClick = {
                            cacheSize = getTotalCacheSize(context)
                            showCleanCacheDialog = true
                        },
                    )
                    SwitchListItem(
                        value = prefs.checkUpdate,
                        leadingImageVector = Icons.Outlined.SystemUpdate,
                        headlineText = "检查已安装应用更新",
                        supportingText = "检查酷安中的应用版本",
                        onValueChanged = viewModel::setCheckUpdate,
                    )
                }
                PreferenceGroup("接口与设备") {
                    PreferenceLink(
                        title = "数字联盟 ID",
                        summary = prefs.szlmId.takeIf { it.isNotBlank() },
                        onClick = { showDeviceIdDialog = true },
                    )
                    PreferenceLink(
                        title = "机型参数",
                        onClick = onParamsClick,
                    )
                }
            } else {
                SegmentedPreferenceGroup(
                    title = "存储与更新",
                    items = listOf(
                        {
                            BasicListItem(
                                leadingImageVector = Icons.Outlined.CleaningServices,
                                headlineText = "清理缓存",
                                supportingText = cacheSize,
                                onClick = {
                                    cacheSize = getTotalCacheSize(context)
                                    showCleanCacheDialog = true
                                },
                            )
                        },
                        {
                            SwitchListItem(
                                value = prefs.checkUpdate,
                                leadingImageVector = Icons.Outlined.SystemUpdate,
                                headlineText = "检查已安装应用更新",
                                supportingText = "检查酷安中的应用版本",
                                onValueChanged = viewModel::setCheckUpdate,
                            )
                        },
                    ),
                )
                SegmentedPreferenceGroup(
                    title = "接口与设备",
                    items = listOf(
                        {
                            BasicListItem(
                                leadingImageVector = Icons.Outlined.Smartphone,
                                headlineText = "数字联盟 ID",
                                supportingText = prefs.szlmId.ifEmpty { null },
                                onClick = { showDeviceIdDialog = true },
                            )
                        },
                        {
                            BasicListItem(
                                leadingImageVector = Icons.Outlined.DeveloperMode,
                                headlineText = "机型参数",
                                onClick = onParamsClick,
                            )
                        },
                    ),
                )
            }
            Spacer(Modifier.height(24.dp))
        }

        if (showCleanCacheDialog) {
            CleanCacheDialog(
                cacheSize = cacheSize,
                onDismiss = { showCleanCacheDialog = false },
                onClean = {
                    clearAllCache(context)
                    cacheSize = "0 B"
                },
            )
        }
        if (showDeviceIdDialog) {
            DeviceIdentityDialog(prefs.szlmId, viewModel) { showDeviceIdDialog = false }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
