package com.example.c001apk.compose.ui.main

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.c001apk.compose.ui.component.design.AppGlyphs
import com.example.c001apk.compose.ui.component.design.GlobalPopupBlur
import com.example.c001apk.compose.ui.component.design.Icon
import com.example.c001apk.compose.ui.component.design.IconButton
import com.example.c001apk.compose.ui.component.design.MiuixSymbols
import com.example.c001apk.compose.ui.component.design.NavigationDestination
import com.example.c001apk.compose.ui.component.design.Switch
import com.example.c001apk.compose.ui.component.design.Text
import com.example.c001apk.compose.ui.component.design.activeWindowGlassBackdrop
import com.example.c001apk.compose.ui.component.design.rememberModalOverlayVisibility
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.component.rememberSwitchHapticController
import com.example.c001apk.compose.ui.theme.isMiuix
import com.example.c001apk.compose.ui.theme.isMiuixOs4
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.theme.MiuixTheme

enum class CustomNavItem(
    val id: String,
    val label: String,
    val unselectedIcon: ImageVector,
    val selectedIcon: ImageVector,
    val isActionOnly: Boolean = false,
) {
    NOTIFICATIONS(
        id = "NOTIFICATIONS",
        label = "消息",
        unselectedIcon = Icons.Outlined.Notifications,
        selectedIcon = Icons.Filled.Notifications,
    ),
    PUBLISH(
        id = "PUBLISH",
        label = "发布",
        unselectedIcon = Icons.Rounded.Add,
        selectedIcon = Icons.Rounded.Add,
        isActionOnly = true,
    ),
    FAVORITES(
        id = "FAVORITES",
        label = "收藏",
        unselectedIcon = Icons.Outlined.Bookmarks,
        selectedIcon = Icons.Filled.Bookmarks,
    ),
    CLOUD_COLLECTION(
        id = "CLOUD_COLLECTION",
        label = "云端收藏",
        unselectedIcon = Icons.Outlined.CollectionsBookmark,
        selectedIcon = Icons.Filled.CollectionsBookmark,
    ),
    HISTORY(
        id = "HISTORY",
        label = "历史",
        unselectedIcon = Icons.Outlined.History,
        selectedIcon = Icons.Filled.History,
    ),
    SETTINGS(
        id = "SETTINGS",
        label = "设置",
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
        pinned.filterNot { it.isActionOnly }.forEach { add(MainTab.Custom(it)) }
        add(MainTab.Mine)
    }
}

fun findPublishBarSlotIndex(rawNavBarItems: String): Int? {
    val pinned = CustomNavItem.parseNavBarItems(rawNavBarItems)
    val idx = pinned.indexOf(CustomNavItem.PUBLISH)
    return if (idx >= 0) idx + 1 else null
}

fun hasPublishInNavBar(rawNavBarItems: String): Boolean =
    findPublishBarSlotIndex(rawNavBarItems) != null

fun removePublishFromNavBarItems(rawNavBarItems: String): String {
    val pinned = CustomNavItem.parseNavBarItems(rawNavBarItems)
    if (CustomNavItem.PUBLISH !in pinned) return rawNavBarItems
    return CustomNavItem.encodeNavBarItems(pinned.filterNot { it == CustomNavItem.PUBLISH })
}

fun resolveShowCreateFeedFabForNavBar(
    currentShowCreateFeedFab: Boolean,
    newNavBarItems: String,
): Boolean = if (hasPublishInNavBar(newNavBarItems)) false else currentShowCreateFeedFab

fun resolveNavBarItemsForCreateFeedFab(
    currentNavBarItems: String,
    showCreateFeedFab: Boolean,
): String = if (showCreateFeedFab) removePublishFromNavBarItems(currentNavBarItems) else currentNavBarItems

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NavLayoutEditorSheet(
    currentRaw: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val miuix = isMiuix()
    val initialPinned = remember(currentRaw) { CustomNavItem.parseNavBarItems(currentRaw) }
    val items = remember(currentRaw) {
        mutableStateListOf<CustomNavItem>().apply {
            addAll(initialPinned)
            addAll(CustomNavItem.entries.filter { it !in initialPinned })
        }
    }
    var selectedItems by remember(currentRaw) { mutableStateOf(initialPinned.toSet()) }
    var draggedItemIndex by remember { mutableIntStateOf(-1) }
    var draggedItemOffset by remember { mutableFloatStateOf(0f) }
    var returningItem by remember { mutableStateOf<CustomNavItem?>(null) }
    val returnOffset = remember { Animatable(0f) }
    var returnJob by remember { mutableStateOf<Job?>(null) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    fun finishNativeDrag() {
        val item = items.getOrNull(draggedItemIndex)
        val start = draggedItemOffset
        draggedItemIndex = -1
        draggedItemOffset = 0f
        if (item == null || kotlin.math.abs(start) < 1f) {
            returningItem = null
            return
        }
        returnJob?.cancel()
        returningItem = item
        returnJob = scope.launch {
            returnOffset.snapTo(start)
            returnOffset.animateTo(0f, spring(dampingRatio = .9f, stiffness = 450f))
            if (returningItem == item) returningItem = null
        }
    }

    fun moveDraggedItem(change: PointerInputChange, amount: Offset) {
        val currentIndex = draggedItemIndex
        if (currentIndex == -1) return
        change.consume()
        draggedItemOffset += amount.y
        val currentItem = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == currentIndex } ?: return
        val center = currentItem.offset + draggedItemOffset + currentItem.size / 2f
        val target = listState.layoutInfo.visibleItemsInfo.firstOrNull {
            it.index != currentIndex && center.toInt() in it.offset..(it.offset + it.size)
        } ?: return
        items.add(target.index, items.removeAt(currentIndex))
        draggedItemIndex = target.index
        draggedItemOffset += currentItem.offset - target.offset
    }

    val saveAndClose: () -> Unit = {
        onConfirm(CustomNavItem.encodeNavBarItems(items.filter { it in selectedItems }))
    }

    val resetDefault: () -> Unit = {
        items.clear()
        items.addAll(CustomNavItem.DEFAULT_PINNED)
        items.addAll(CustomNavItem.entries.filter { it !in CustomNavItem.DEFAULT_PINNED })
        selectedItems = CustomNavItem.DEFAULT_PINNED.toSet()
    }

    val listBody: @Composable (Modifier) -> Unit = { contentModifier ->
        Column(modifier = contentModifier) {
            if (miuix) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.weight(1f)) {
                        top.yukonga.miuix.kmp.basic.SmallTitle("底栏已固定 ${selectedItems.size} / ${CustomNavItem.MAX_PINNED_COUNT} · 长按拖动排序")
                    }
                    top.yukonga.miuix.kmp.basic.Text(
                        text = "恢复默认",
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable(onClick = rememberHapticClick(onClick = resetDefault))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "底栏已固定 ${selectedItems.size} / ${CustomNavItem.MAX_PINNED_COUNT} · 长按拖动排序",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    androidx.compose.material3.TextButton(
                        onClick = rememberHapticClick(onClick = resetDefault),
                        shapes = ButtonDefaults.shapes(),
                    ) {
                        Text("恢复默认")
                    }
                }
            }

            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(1.dp),
                contentPadding = PaddingValues(bottom = 20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .padding(top = 4.dp)
                    .pointerInput(miuix, items) {
                        if (!miuix) detectDragGesturesAfterLongPress(
                            onDragStart = { offset ->
                                draggedItemIndex = listState.layoutInfo.visibleItemsInfo
                                    .firstOrNull { item ->
                                        offset.y.toInt() in item.offset..(item.offset + item.size)
                                    }
                                    ?.index
                                    ?: -1
                                draggedItemOffset = 0f
                            },
                            onDragCancel = {
                                draggedItemIndex = -1
                                draggedItemOffset = 0f
                            },
                            onDragEnd = {
                                draggedItemIndex = -1
                                draggedItemOffset = 0f
                            },
                            onDrag = ::moveDraggedItem,
                        )
                    },
            ) {
                itemsIndexed(items, key = { _, item -> item.id }) { index, item ->
                    val checked = item in selectedItems
                    val canToggle = checked || selectedItems.size < CustomNavItem.MAX_PINNED_COUNT
                    if (miuix) {
                        val feedback = rememberHapticClick {}
                        val switchHaptics = rememberSwitchHapticController()
                        val dragging = index == draggedItemIndex
                        val settling = returningItem == item
                        val scale by animateFloatAsState(
                            targetValue = if (dragging) 1.02f else 1f,
                            animationSpec = spring(dampingRatio = .85f, stiffness = 400f, visibilityThreshold = .0001f),
                            label = "nav-drag-scale",
                        )
                        val cardModifier = Modifier
                            .animateItem(
                                placementSpec = if (dragging || settling) null else spring(dampingRatio = 1f, stiffness = 450f),
                            )
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .fillMaxWidth()
                            .zIndex(if (dragging || settling) 1f else 0f)
                            .graphicsLayer {
                                translationY = if (dragging) draggedItemOffset else if (settling) returnOffset.value else 0f
                                scaleX = scale
                                scaleY = scale
                            }
                        val cardContent: @Composable ColumnScope.() -> Unit = {
                            CompositionLocalProvider(
                                androidx.compose.ui.platform.LocalHapticFeedback provides switchHaptics.hapticFeedback,
                            ) {
                                top.yukonga.miuix.kmp.preference.SwitchPreference(
                                    title = item.label,
                                    summary = when {
                                        item.isActionOnly && checked && isMiuixOs4() -> "底栏右侧玻璃按钮 · 自动隐藏悬浮发帖"
                                        item.isActionOnly && checked -> "底栏快捷发布 · 自动隐藏悬浮发帖"
                                        item.isActionOnly -> "未固定"
                                        checked -> "底栏"
                                        else -> "我的页"
                                    },
                                    checked = checked,
                                    enabled = canToggle,
                                    startAction = {
                                        Box(
                                            Modifier.size(40.dp).pointerInput(item) {
                                                detectDragGesturesAfterLongPress(
                                                    onDragStart = {
                                                        returnJob?.cancel()
                                                        returningItem = null
                                                        feedback()
                                                        draggedItemIndex = items.indexOf(item)
                                                        draggedItemOffset = 0f
                                                    },
                                                    onDragCancel = ::finishNativeDrag,
                                                    onDragEnd = ::finishNativeDrag,
                                                    onDrag = ::moveDraggedItem,
                                                )
                                            },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                AppGlyphs.DragGrip,
                                                "长按拖动排序",
                                                tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
                                            )
                                        }
                                    },
                                    onCheckedChange = { enabled ->
                                        switchHaptics.triggerIfNotHandledBySwitch()
                                        selectedItems = if (enabled) selectedItems + item else selectedItems - item
                                    },
                                )
                            }
                        }
                        if (isMiuixOs4()) {
                            top.yukonga.miuix.kmp.glass.GlassCard(
                                modifier = cardModifier,
                                pressFeedbackType = top.yukonga.miuix.kmp.utils.PressFeedbackType.None,
                                content = cardContent,
                            )
                        } else {
                            top.yukonga.miuix.kmp.basic.Card(
                                modifier = cardModifier,
                                content = cardContent,
                            )
                        }
                    } else {
                        val dragging = index == draggedItemIndex
                        val dragScale by animateFloatAsState(
                            targetValue = if (dragging) 1.03f else 1f,
                            animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
                            label = "md3-nav-drag-scale",
                        )
                        val outer = 18.dp
                        val inner = 4.dp
                        val segShape = when {
                            items.size <= 1 -> RoundedCornerShape(outer)
                            index == 0 -> RoundedCornerShape(topStart = outer, topEnd = outer, bottomStart = inner, bottomEnd = inner)
                            index == items.lastIndex -> RoundedCornerShape(topStart = inner, topEnd = inner, bottomStart = outer, bottomEnd = outer)
                            else -> RoundedCornerShape(inner)
                        }
                        androidx.compose.material3.Surface(
                            modifier = Modifier
                                .animateItem(
                                    placementSpec = if (dragging) null else spring(dampingRatio = 0.9f, stiffness = 450f),
                                )
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 1.dp)
                                .zIndex(if (dragging) 1f else 0f)
                                .graphicsLayer {
                                    translationY = if (dragging) draggedItemOffset else 0f
                                    scaleX = dragScale
                                    scaleY = dragScale
                                },
                            shape = if (dragging) RoundedCornerShape(outer) else segShape,
                            color = if (dragging) MaterialTheme.colorScheme.secondaryContainer
                            else MaterialTheme.colorScheme.surfaceBright,
                            shadowElevation = if (dragging) 8.dp else 0.dp,
                        ) {
                            androidx.compose.material3.ListItem(
                                colors = androidx.compose.material3.ListItemDefaults.colors(
                                    containerColor = Color.Transparent,
                                ),
                                leadingContent = {
                                    Icon(
                                        imageVector = Icons.Default.DragHandle,
                                        contentDescription = "长按拖动排序",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = canToggle) {
                                        selectedItems = if (checked) selectedItems - item else selectedItems + item
                                    },
                                headlineContent = {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Medium,
                                    )
                                },
                                supportingContent = {
                                    Text(
                                        text = when {
                                            item.isActionOnly && checked -> "底栏快捷发布 · 自动隐藏悬浮发帖"
                                            item.isActionOnly -> "未固定"
                                            checked -> "底栏"
                                            else -> "我的页"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                trailingContent = {
                                    Switch(
                                        checked = checked,
                                        enabled = canToggle,
                                        onCheckedChange = { enabled ->
                                            selectedItems = if (enabled) selectedItems + item else selectedItems - item
                                        },
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (miuix) {
        var visible by rememberModalOverlayVisibility()
        var save by remember { mutableStateOf(false) }
        val maxHeight = LocalConfiguration.current.screenHeightDp.dp * 0.78f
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
                title = "导航布局",
                backdrop = activeWindowGlassBackdrop(),
                onDismissRequest = { visible = false },
                onDismissFinished = { if (save) saveAndClose() else onDismiss() },
                insideMargin = DpSize(0.dp, 0.dp),
                allowDismiss = draggedItemIndex == -1,
                enableNestedScroll = draggedItemIndex == -1,
                startAction = startAction,
                endAction = endAction,
            ) { innerPadding ->
                listBody(Modifier.fillMaxWidth().padding(innerPadding).heightIn(max = maxHeight))
            }
        } else {
            top.yukonga.miuix.kmp.overlay.OverlayBottomSheet(
                show = visible,
                title = "导航布局",
                onDismissRequest = { visible = false },
                onDismissFinished = { if (save) saveAndClose() else onDismiss() },
                insideMargin = DpSize(0.dp, 0.dp),
                allowDismiss = draggedItemIndex == -1,
                enableNestedScroll = draggedItemIndex == -1,
                startAction = startAction,
                endAction = endAction,
            ) {
                listBody(Modifier.fillMaxWidth().heightIn(max = maxHeight))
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
                        .padding(start = 20.dp, end = 16.dp, top = 4.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "导航布局",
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
                listBody(Modifier.fillMaxWidth().weight(1f, fill = false))
            }
        }
    }
}
