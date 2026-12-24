package com.example.c001apk.compose.ui.main

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.ui.component.design.GlobalPopupBlur
import com.example.c001apk.compose.ui.component.design.Icon
import com.example.c001apk.compose.ui.component.design.IconButton
import com.example.c001apk.compose.ui.component.design.MiuixSymbols
import com.example.c001apk.compose.ui.component.design.NavigationDestination
import com.example.c001apk.compose.ui.component.design.Switch
import com.example.c001apk.compose.ui.component.design.Text
import com.example.c001apk.compose.ui.component.design.activeWindowGlassBackdrop
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.component.rememberSwitchHapticController
import com.example.c001apk.compose.ui.theme.isMiuix
import com.example.c001apk.compose.ui.theme.isMiuixOs4
import top.yukonga.miuix.kmp.theme.MiuixTheme

enum class CustomNavItem(
    val id: String,
    val label: String,
    val summary: String,
    val unselectedIcon: ImageVector,
    val selectedIcon: ImageVector,
) {
    NOTIFICATIONS(
        id = "NOTIFICATIONS",
        label = "消息",
        summary = "互动通知与私信消息流",
        unselectedIcon = Icons.Outlined.Notifications,
        selectedIcon = Icons.Filled.Notifications,
    ),
    FAVORITES(
        id = "FAVORITES",
        label = "收藏",
        summary = "本地收藏与备份恢复",
        unselectedIcon = Icons.Outlined.Bookmarks,
        selectedIcon = Icons.Filled.Bookmarks,
    ),
    CLOUD_COLLECTION(
        id = "CLOUD_COLLECTION",
        label = "云端收藏",
        summary = "酷安云端收藏夹列表",
        unselectedIcon = Icons.Outlined.CollectionsBookmark,
        selectedIcon = Icons.Filled.CollectionsBookmark,
    ),
    HISTORY(
        id = "HISTORY",
        label = "历史",
        summary = "本地浏览历史记录",
        unselectedIcon = Icons.Outlined.History,
        selectedIcon = Icons.Filled.History,
    ),
    SETTINGS(
        id = "SETTINGS",
        label = "设置",
        summary = "应用外观、浏览与高级选项",
        unselectedIcon = Icons.Outlined.Settings,
        selectedIcon = Icons.Filled.Settings,
    );

    companion object {
        const val MAX_PINNED_COUNT = 3
        const val NONE_SENTINEL = "NONE"
        val DEFAULT_PINNED: List<CustomNavItem> = listOf(NOTIFICATIONS)

        fun parseNavBarItems(raw: String): List<CustomNavItem> {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return DEFAULT_PINNED
            if (trimmed == NONE_SENTINEL) return emptyList()
            val byId = entries.associateBy { it.id }
            return trimmed.split(",")
                .mapNotNull { byId[it.trim()] }
                .distinct()
                .take(MAX_PINNED_COUNT)
        }

        fun encodeNavBarItems(items: List<CustomNavItem>): String {
            val clean = items.distinct().take(MAX_PINNED_COUNT)
            return if (clean.isEmpty()) NONE_SENTINEL else clean.joinToString(",") { it.id }
        }
    }
}

sealed interface MainTab {
    val key: String
    val destination: NavigationDestination

    data object Home : MainTab {
        override val key: String = "HOME"
        override val destination = NavigationDestination("首页", Icons.Outlined.Home, Icons.Filled.Home)
    }

    data class Custom(val item: CustomNavItem) : MainTab {
        override val key: String = item.id
        override val destination = NavigationDestination(item.label, item.unselectedIcon, item.selectedIcon)
    }

    data object Mine : MainTab {
        override val key: String = "MINE"
        override val destination = NavigationDestination("我的", Icons.Outlined.Person, Icons.Filled.Person)
    }
}

fun buildMainTabs(rawNavBarItems: String): List<MainTab> {
    val pinned = CustomNavItem.parseNavBarItems(rawNavBarItems)
    return buildList {
        add(MainTab.Home)
        pinned.forEach { add(MainTab.Custom(it)) }
        add(MainTab.Mine)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NavLayoutEditorSheet(
    currentRaw: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val miuix = isMiuix()
    val initialPinned = remember(currentRaw) { CustomNavItem.parseNavBarItems(currentRaw) }
    val pinnedOrder = remember(currentRaw) { mutableStateListOf<CustomNavItem>().apply { addAll(initialPinned) } }
    val allOrdered by remember {
        derivedStateOf {
            pinnedOrder.toList() + CustomNavItem.entries.filter { it !in pinnedOrder }
        }
    }

    fun toggleItem(item: CustomNavItem, checked: Boolean) {
        if (checked) {
            if (item !in pinnedOrder && pinnedOrder.size < CustomNavItem.MAX_PINNED_COUNT) {
                pinnedOrder.add(item)
            }
        } else {
            pinnedOrder.remove(item)
        }
    }

    fun movePinned(item: CustomNavItem, delta: Int) {
        val from = pinnedOrder.indexOf(item)
        if (from < 0) return
        val to = (from + delta).coerceIn(0, pinnedOrder.lastIndex)
        if (from != to) {
            pinnedOrder.add(to, pinnedOrder.removeAt(from))
        }
    }

    val saveAndClose: () -> Unit = {
        onConfirm(CustomNavItem.encodeNavBarItems(pinnedOrder.toList()))
    }

    val body: @Composable (Modifier) -> Unit = { modifier ->
        val switchHaptics = rememberSwitchHapticController()
        val atLimit = pinnedOrder.size >= CustomNavItem.MAX_PINNED_COUNT
        LazyColumn(
            modifier = modifier,
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(if (miuix) 8.dp else 2.dp),
        ) {
            item(key = "hint") {
                val hintText = "首页与我的固定在首尾，最多可再固定 ${CustomNavItem.MAX_PINNED_COUNT} 项到底栏（当前 ${pinnedOrder.size}/${CustomNavItem.MAX_PINNED_COUNT}）；未勾选功能自动收纳至「我的」页。"
                if (miuix) {
                    top.yukonga.miuix.kmp.basic.Text(
                        text = hintText,
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                    )
                } else {
                    Text(
                        text = hintText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    )
                }
            }
            itemsIndexed(allOrdered, key = { _, item -> item.id }) { index, item ->
                val pinned = item in pinnedOrder
                val pinnedIdx = pinnedOrder.indexOf(item)
                val canToggle = pinned || !atLimit
                if (miuix) {
                    top.yukonga.miuix.kmp.basic.Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    ) {
                        CompositionLocalProvider(
                            androidx.compose.ui.platform.LocalHapticFeedback provides switchHaptics.hapticFeedback,
                        ) {
                            top.yukonga.miuix.kmp.preference.SwitchPreference(
                                title = item.label,
                                summary = if (pinned) "显示在底栏第 ${pinnedIdx + 2} 位" else "收纳在「我的」页",
                                checked = pinned,
                                enabled = canToggle,
                                startAction = if (pinned && pinnedOrder.size > 1) {
                                    {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                enabled = pinnedIdx > 0,
                                                onClick = rememberHapticClick { movePinned(item, -1) },
                                            ) {
                                                Icon(Icons.Rounded.ArrowUpward, "上移", modifier = Modifier.size(18.dp))
                                            }
                                            IconButton(
                                                enabled = pinnedIdx < pinnedOrder.lastIndex,
                                                onClick = rememberHapticClick { movePinned(item, 1) },
                                            ) {
                                                Icon(Icons.Rounded.ArrowDownward, "下移", modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                } else null,
                                onCheckedChange = { checked ->
                                    switchHaptics.triggerIfNotHandledBySwitch()
                                    toggleItem(item, checked)
                                },
                            )
                        }
                    }
                } else {
                    val outer = 18.dp
                    val inner = 4.dp
                    val shape = when {
                        allOrdered.size <= 1 -> RoundedCornerShape(outer)
                        index == 0 -> RoundedCornerShape(topStart = outer, topEnd = outer, bottomStart = inner, bottomEnd = inner)
                        index == allOrdered.lastIndex -> RoundedCornerShape(topStart = inner, topEnd = inner, bottomStart = outer, bottomEnd = outer)
                        else -> RoundedCornerShape(inner)
                    }
                    androidx.compose.material3.Surface(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        shape = shape,
                        color = MaterialTheme.colorScheme.surfaceBright,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = if (pinned) item.selectedIcon else item.unselectedIcon,
                                contentDescription = null,
                                tint = if (pinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Medium,
                                )
                                Text(
                                    text = if (pinned) "固定在底栏第 ${pinnedIdx + 2} 位 · ${item.summary}" else "放在「我的」页 · ${item.summary}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (pinned && pinnedOrder.size > 1) {
                                IconButton(
                                    enabled = pinnedIdx > 0,
                                    onClick = rememberHapticClick { movePinned(item, -1) },
                                ) {
                                    Icon(Icons.Rounded.ArrowUpward, "上移", modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    enabled = pinnedIdx < pinnedOrder.lastIndex,
                                    onClick = rememberHapticClick { movePinned(item, 1) },
                                ) {
                                    Icon(Icons.Rounded.ArrowDownward, "下移", modifier = Modifier.size(18.dp))
                                }
                            }
                            Switch(
                                checked = pinned,
                                enabled = canToggle,
                                onCheckedChange = { toggleItem(item, it) },
                            )
                        }
                    }
                }
            }
            item(key = "reset") {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    if (miuix) {
                        top.yukonga.miuix.kmp.basic.TextButton(
                            text = "恢复默认（首页 + 消息 + 我的）",
                            onClick = rememberHapticClick {
                                pinnedOrder.clear()
                                pinnedOrder.addAll(CustomNavItem.DEFAULT_PINNED)
                            },
                        )
                    } else {
                        androidx.compose.material3.TextButton(
                            onClick = rememberHapticClick {
                                pinnedOrder.clear()
                                pinnedOrder.addAll(CustomNavItem.DEFAULT_PINNED)
                            },
                            shapes = ButtonDefaults.shapes(),
                        ) {
                            Text("恢复默认（首页 + 消息 + 我的）")
                        }
                    }
                }
            }
        }
    }

    if (miuix) {
        var visible by remember { mutableStateOf(true) }
        var save by remember { mutableStateOf(false) }
        val maxHeight = LocalConfiguration.current.screenHeightDp.dp * 0.80f
        GlobalPopupBlur(visible)
        val startAction: @Composable () -> Unit = {
            IconButton(
                modifier = Modifier.padding(start = 12.dp),
                onClick = rememberHapticClick { visible = false },
            ) {
                Icon(MiuixSymbols.Close, "关闭", tint = MiuixTheme.colorScheme.onSurface)
            }
        }
        val endAction: @Composable () -> Unit = {
            IconButton(
                modifier = Modifier.padding(end = 12.dp),
                onClick = rememberHapticClick { save = true; visible = false },
            ) {
                Icon(MiuixSymbols.Ok, "完成", tint = MiuixTheme.colorScheme.primary)
            }
        }
        if (isMiuixOs4()) {
            top.yukonga.miuix.kmp.glass.GlassBottomSheet(
                show = visible,
                title = "导航与我的页布局",
                backdrop = activeWindowGlassBackdrop(),
                onDismissRequest = { visible = false },
                onDismissFinished = { if (save) saveAndClose() else onDismiss() },
                insideMargin = DpSize(0.dp, 0.dp),
                startAction = startAction,
                endAction = endAction,
            ) { innerPadding ->
                body(Modifier.fillMaxWidth().padding(innerPadding).heightIn(max = maxHeight))
            }
        } else {
            top.yukonga.miuix.kmp.overlay.OverlayBottomSheet(
                show = visible,
                title = "导航与我的页布局",
                onDismissRequest = { visible = false },
                onDismissFinished = { if (save) saveAndClose() else onDismiss() },
                insideMargin = DpSize(0.dp, 0.dp),
                startAction = startAction,
                endAction = endAction,
            ) {
                body(Modifier.fillMaxWidth().heightIn(max = maxHeight))
            }
        }
    } else {
        val sheetState = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val maxHeight = LocalConfiguration.current.screenHeightDp.dp * 0.82f
        androidx.compose.material3.ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column(Modifier.fillMaxWidth().heightIn(max = maxHeight)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 16.dp, top = 4.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "导航与我的页布局",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    androidx.compose.material3.FilledTonalButton(
                        onClick = rememberHapticClick(onClick = saveAndClose),
                        shapes = ButtonDefaults.shapes(),
                    ) {
                        Text("完成")
                    }
                }
                body(Modifier.fillMaxWidth().weight(1f, fill = false))
            }
        }
    }
}
