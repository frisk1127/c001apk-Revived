package com.example.c001apk.compose.ui.collection

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.ui.component.design.*
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.theme.isMiuix
import com.example.c001apk.compose.ui.theme.isMiuixOs4
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.IconButtonDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.TextFieldDefaults
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.overlay.OverlayBottomSheet
import top.yukonga.miuix.kmp.preference.CheckboxLocation
import top.yukonga.miuix.kmp.preference.CheckboxPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedCollectionSheet(
    show: Boolean,
    state: FeedCollectionState,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
    onToggle: (String) -> Unit,
    onSave: () -> Unit,
    onCreate: (String, Boolean) -> Unit,
) {
    val miuix = isMiuix()
    val os4 = isMiuixOs4()
    val keyboard = LocalSoftwareKeyboardController.current
    val compactForm = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val performHaptic = rememberHapticClick {}
    var creating by rememberSaveable { mutableStateOf(false) }
    var title by rememberSaveable { mutableStateOf("") }
    var isPublic by rememberSaveable { mutableStateOf(false) }
    val canSave = state.loaded && !state.saving && if (creating) title.isNotBlank()
        else state.selectedIds.isNotEmpty() || state.originalIds.isNotEmpty()
    val confirm = {
        if (canSave) {
            keyboard?.hide()
            if (creating) onCreate(title.trim(), isPublic) else onSave()
        }
    }
    LaunchedEffect(state.createdId) {
        if (state.createdId != null) {
            creating = false
            title = ""
        }
    }
    fun resetForm() {
        creating = false
        title = ""
        isPublic = false
    }
    val cancel = {
        keyboard?.hide()
        if (creating) resetForm() else onDismiss()
    }
    if (miuix) {
        GlobalPopupBlur(show)
        val sheetTitle = if (creating) "新建收藏夹" else "收藏到云端"
        val startBtn: @Composable () -> Unit = {
            CollectionSheetAction(enabled = !state.saving, compact = compactForm, os4 = os4, onClick = cancel) {
                top.yukonga.miuix.kmp.basic.Icon(
                    MiuixSymbols.Close,
                    if (creating) "取消新建" else "关闭",
                    tint = MiuixTheme.colorScheme.onBackground,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        val endBtn: @Composable () -> Unit = {
            CollectionSheetAction(enabled = canSave, compact = compactForm, os4 = os4, onClick = confirm) {
                top.yukonga.miuix.kmp.basic.Icon(
                    MiuixSymbols.Ok,
                    if (creating) "新建并收藏" else "确认收藏",
                    modifier = Modifier.size(22.dp),
                    tint = if (canSave) MiuixTheme.colorScheme.primary
                    else MiuixTheme.colorScheme.disabledOnSecondaryVariant,
                )
            }
        }
        val sheetContent: @Composable (PaddingValues) -> Unit = { innerPadding ->
            val bottomSpacer = if (compactForm) 16.dp else 28.dp
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .padding(bottom = bottomSpacer),
            ) {
                LazyColumn(
                    Modifier.weight(1f, fill = false),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (state.loading || state.saving) {
                        item(key = "progress") {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.defaultColors(color = MiuixTheme.colorScheme.surfaceContainer),
                            ) {
                                Row(
                                    Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    top.yukonga.miuix.kmp.basic.CircularProgressIndicator(Modifier.size(22.dp))
                                    top.yukonga.miuix.kmp.basic.Text(
                                        if (state.saving) "正在保存…" else "正在加载收藏夹",
                                        style = MiuixTheme.textStyles.body2,
                                    )
                                }
                            }
                        }
                    }
                    state.error?.let { error ->
                        item(key = "error") {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.defaultColors(color = MiuixTheme.colorScheme.surfaceContainer),
                            ) {
                                top.yukonga.miuix.kmp.basic.Text(
                                    error,
                                    color = MiuixTheme.colorScheme.error,
                                    style = MiuixTheme.textStyles.body2,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                )
                            }
                        }
                    }
                    if (!state.loading && !state.loaded) {
                        item(key = "retry") {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.defaultColors(color = MiuixTheme.colorScheme.surfaceContainer),
                            ) {
                                BasicComponent(
                                    title = "重新加载",
                                    modifier = Modifier.collectionSheetRow(),
                                    onClick = rememberHapticClick(onClick = onRetry),
                                )
                            }
                        }
                    }
                    if (state.loaded) {
                        if (creating) {
                            item(key = "create-form") {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    top.yukonga.miuix.kmp.basic.TextField(
                                        value = title,
                                        onValueChange = { title = it },
                                        label = "收藏夹名称",
                                        singleLine = true,
                                        enabled = !state.saving,
                                        useLabelAsPlaceholder = true,
                                        insideMargin = DpSize(
                                            TextFieldDefaults.InsideMargin.width,
                                            if (compactForm) 10.dp else 14.dp,
                                        ),
                                        modifier = Modifier.fillMaxWidth(),
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                        keyboardActions = KeyboardActions(onDone = { confirm() }),
                                    )
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.defaultColors(
                                            color = MiuixTheme.colorScheme.surfaceContainer,
                                        ),
                                    ) {
                                        val switchHaptics =
                                            com.example.c001apk.compose.ui.component.rememberSwitchHapticController()
                                        CompositionLocalProvider(LocalHapticFeedback provides switchHaptics.hapticFeedback) {
                                            SwitchPreference(
                                                title = "公开收藏夹",
                                                summary = "关闭后仅自己可见",
                                                checked = isPublic,
                                                onCheckedChange = {
                                                    switchHaptics.triggerIfNotHandledBySwitch()
                                                    isPublic = it
                                                },
                                                enabled = !state.saving,
                                                modifier = Modifier.collectionSheetRow(enabled = !state.saving),
                                                insideMargin = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        } else if (state.collections.isEmpty()) {
                            item(key = "empty") {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.defaultColors(color = MiuixTheme.colorScheme.surfaceContainer),
                                ) {
                                    top.yukonga.miuix.kmp.basic.Text(
                                        "暂无收藏夹，点击下方新建一个",
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                                        style = MiuixTheme.textStyles.body2,
                                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                    )
                                }
                            }
                        } else {
                            item(key = "collections-group") {
                                Column {
                                    SmallTitle(
                                        text = "选择收藏夹",
                                        insideMargin = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                                    )
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.defaultColors(
                                            color = MiuixTheme.colorScheme.surfaceContainer,
                                        ),
                                    ) {
                                        state.collections.forEach { collection ->
                                            val id = collection.id ?: return@forEach
                                            CompositionLocalProvider(LocalHapticFeedback provides NoNativeHaptics) {
                                                CheckboxPreference(
                                                    title = collection.title?.takeIf { it.isNotBlank() } ?: "默认收藏夹",
                                                    checked = id in state.selectedIds,
                                                    onCheckedChange = { performHaptic(); onToggle(id) },
                                                    checkboxLocation = CheckboxLocation.End,
                                                    enabled = !state.saving,
                                                    insideMargin = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                                    modifier = Modifier.collectionSheetRow(enabled = !state.saving),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (state.loaded && !creating) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        colors = CardDefaults.defaultColors(color = MiuixTheme.colorScheme.surfaceContainer),
                    ) {
                        BasicComponent(
                            title = "新建收藏夹",
                            onClick = rememberHapticClick { creating = true },
                            enabled = !state.saving,
                            modifier = Modifier.collectionSheetRow(enabled = !state.saving),
                            insideMargin = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            startAction = {
                                top.yukonga.miuix.kmp.basic.Icon(
                                    MiuixSymbols.Add,
                                    null,
                                    tint = MiuixTheme.colorScheme.primary,
                                    modifier = Modifier.padding(end = 10.dp).size(22.dp),
                                )
                            },
                        )
                    }
                }
            }
        }
        if (os4) {
            var backdropHeld by remember { mutableStateOf(false) }
            var sheetVisible by remember { mutableStateOf(false) }
            LaunchedEffect(show) {
                if (show) {
                    backdropHeld = true
                    androidx.compose.runtime.withFrameNanos {}
                    sheetVisible = true
                } else {
                    sheetVisible = false
                }
            }
            GlassBottomSheet(
                show = sheetVisible,
                title = sheetTitle,
                backdrop = activeWindowGlassBackdrop(active = backdropHeld),
                insideMargin = DpSize(16.dp, 0.dp),
                allowDismiss = !state.saving,
                onDismissRequest = onDismiss,
                onDismissFinished = {
                    backdropHeld = false
                    resetForm()
                },
                startAction = startBtn,
                endAction = endBtn,
                content = sheetContent,
            )
        } else {
            OverlayBottomSheet(
                show = show,
                title = sheetTitle,
                allowDismiss = !state.saving,
                onDismissRequest = onDismiss,
                onDismissFinished = { resetForm() },
                startAction = startBtn,
                endAction = endBtn,
            ) {
                sheetContent(PaddingValues(horizontal = 16.dp))
            }
        }
    } else if (show) {
        MaterialCollectionSheet(
            state = state, creating = creating, title = title, isPublic = isPublic, canSave = canSave,
            onTitleChange = { title = it }, onPublicChange = { isPublic = it },
            onCreateMode = { creating = true }, onBack = cancel,
            onDismiss = { onDismiss(); resetForm() }, onRetry = onRetry,
            onToggle = onToggle, onConfirm = confirm,
        )
    }
}

@Composable
private fun Modifier.collectionSheetRow(enabled: Boolean = true): Modifier =
    contentPress(enabled = enabled).squircleClip(CardDefaults.CornerRadius)

@Composable
private fun CollectionSheetAction(
    enabled: Boolean,
    compact: Boolean,
    os4: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    if (os4) {
        val hapticClick = rememberHapticClick(onClick = onClick)
        GlassIconButton(
            onClick = { if (enabled) hapticClick() },
            backdrop = activeWindowGlassBackdrop(active = false),
            material = GlassPopupDefaults.material(),
            modifier = Modifier.semantics(mergeDescendants = true) { if (!enabled) disabled() },
            content = content,
        )
    } else {
        top.yukonga.miuix.kmp.basic.IconButton(
            onClick = rememberHapticClick(onClick = onClick), enabled = enabled,
            minWidth = 44.dp, minHeight = if (compact) IconButtonDefaults.MinHeight else 44.dp,
            modifier = Modifier.contentPress(enabled = enabled, pressedScale = .92f)
                .semantics(mergeDescendants = true) { if (!enabled) disabled() },
            content = content,
        )
    }
}
