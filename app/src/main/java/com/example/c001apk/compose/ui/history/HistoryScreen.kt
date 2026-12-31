package com.example.c001apk.compose.ui.history

import androidx.compose.ui.input.nestedscroll.nestedScroll

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Search
import com.example.c001apk.compose.ui.component.design.AlertDialog
import com.example.c001apk.compose.ui.component.design.CircularProgressIndicator
import com.example.c001apk.compose.ui.component.design.DropdownMenu
import com.example.c001apk.compose.ui.component.design.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import com.example.c001apk.compose.ui.component.design.Icon
import com.example.c001apk.compose.ui.component.design.IconButton
import com.example.c001apk.compose.ui.component.design.Scaffold
import com.example.c001apk.compose.ui.component.design.Text
import com.example.c001apk.compose.ui.component.design.TextButton
import com.example.c001apk.compose.ui.component.design.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.c001apk.compose.logic.state.LoadingState
import com.example.c001apk.compose.ui.component.BackButton
import com.example.c001apk.compose.ui.component.cards.HistoryCard
import com.example.c001apk.compose.ui.component.cards.LoadingCard
import com.example.c001apk.compose.ui.component.design.FavoriteSearchHeader
import com.example.c001apk.compose.ui.component.design.MenuAction
import com.example.c001apk.compose.ui.component.design.MiuixActionMenuButton
import com.example.c001apk.compose.ui.component.design.MiuixSymbols
import com.example.c001apk.compose.ui.component.design.ReportHeaderScroll
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.theme.isMiuix
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.c001apk.compose.util.ReportType
import com.example.c001apk.compose.util.makeToast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Created by bggRGjQaUbCoE on 2024/6/17
 */

enum class HistoryType { FAV, HISTORY }

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HistoryScreen(
    onBackClick: (() -> Unit)?,
    type: String,
    onViewUser: (String) -> Unit,
    onReport: (String, ReportType) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onCopyText: (String?) -> Unit,
) {

    val viewModel =
        hiltViewModel<HistoryViewModel, HistoryViewModel.ViewModelFactory>(key = type) { factory ->
            factory.create(HistoryType.valueOf(type))
        }
    val dataList by viewModel.dataList.collectAsStateWithLifecycle(initialValue = emptyList())

    val layoutDirection = LocalLayoutDirection.current
    val context = LocalContext.current
    val miuix = isMiuix()
    val lazyListState = rememberLazyListState()
    var showClearDialog by remember { mutableStateOf(false) }
    var showBackupMenu by remember { mutableStateOf(false) }
    var searchMode by rememberSaveable(type) { mutableStateOf(false) }
    var searchQuery by rememberSaveable(type) { mutableStateOf("") }
    val pageTitle = when (type) {
        HistoryType.FAV.name -> "本地收藏"
        HistoryType.HISTORY.name -> "浏览历史"
        else -> type
    }
    val visibleData = remember(dataList, searchQuery) {
        if (searchQuery.isBlank()) dataList else dataList.filter {
            listOf(it.message, it.uname, it.device).joinToString(" ").contains(searchQuery, ignoreCase = true)
        }
    }
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let(viewModel::exportFavorites) }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(viewModel::importFavorites) }

    val splitActions = com.example.c001apk.compose.ui.component.design.rememberSplitActionsForCollapsedRail(
        enabled = onBackClick == null && type == HistoryType.FAV.name && dataList.isNotEmpty(),
    )
    val miuixDeleteButton: @Composable () -> Unit = {
        AnimatedVisibility(
            visible = dataList.isNotEmpty(),
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            com.example.c001apk.compose.ui.component.design.MiuixTopBarIconButton(
                onClick = rememberHapticClick {
                    if (!viewModel.isBackupBusy) showClearDialog = true
                },
            ) {
                top.yukonga.miuix.kmp.basic.Icon(
                    imageVector = MiuixSymbols.Delete,
                    contentDescription = "清空列表",
                    modifier = Modifier.size(22.dp),
                    tint = MiuixTheme.colorScheme.onSurface.copy(
                        alpha = if (viewModel.isBackupBusy) 0.38f else 1f,
                    ),
                )
            }
        }
    }
    val miuixHeaderActions: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!splitActions) {
                miuixDeleteButton()
            }
            if (type == HistoryType.FAV.name) {
                if (viewModel.isBackupBusy) {
                    Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp,
                        )
                    }
                } else {
                    MiuixActionMenuButton(
                        contentDescription = "收藏备份",
                        inTopBar = true,
                        actions = listOf(
                            MenuAction("导入收藏", MiuixSymbols.Folder) {
                                try {
                                    importLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream"))
                                } catch (e: Exception) {
                                    context.makeToast("无法打开文件选择器")
                                }
                            },
                            MenuAction("导出收藏", MiuixSymbols.Share, enabled = dataList.isNotEmpty()) {
                                val date = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.ROOT).format(Date())
                                try {
                                    exportLauncher.launch("c001apk_favorites_$date.json")
                                } catch (e: Exception) {
                                    context.makeToast("无法打开文件选择器")
                                }
                            },
                        ),
                    )
                }
            }
        }
    }

    val md3ScrollBehavior = androidx.compose.material3.TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (miuix) Modifier
                else Modifier.nestedScroll(md3ScrollBehavior.nestedScrollConnection),
            ),
        topBar = {
            FavoriteSearchHeader(
                enabled = type == HistoryType.FAV.name,
                query = searchQuery, onQueryChange = { searchQuery = it },
                expanded = searchMode, onExpandedChange = { searchMode = it },
                hint = "搜索本地收藏",
                miuixTitle = pageTitle,
                miuixOnBack = onBackClick,
                miuixNavigationIcon = if (splitActions) miuixDeleteButton else null,
                miuixActions = miuixHeaderActions,
            ) {
                val md3Actions: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
                    if (type == HistoryType.FAV.name) {
                        IconButton(onClick = { searchMode = true }) {
                            Icon(Icons.Default.Search, contentDescription = "搜索收藏")
                        }
                    }
                    AnimatedVisibility(
                        visible = dataList.isNotEmpty(),
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        IconButton(
                            enabled = !viewModel.isBackupBusy,
                            onClick = rememberHapticClick { showClearDialog = true }
                        ) {
                            Icon(imageVector = Icons.Default.ClearAll, contentDescription = "清空列表")
                        }
                    }
                    if (type == HistoryType.FAV.name) {
                        Box {
                            IconButton(
                                enabled = !viewModel.isBackupBusy,
                                onClick = rememberHapticClick { showBackupMenu = true }
                            ) {
                                if (viewModel.isBackupBusy) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.dp,
                                    )
                                } else {
                                    Icon(Icons.Default.MoreVert, contentDescription = "收藏备份")
                                }
                            }
                            DropdownMenu(
                                expanded = showBackupMenu,
                                onDismissRequest = { showBackupMenu = false },
                            ) {
                                DropdownMenuItem(
                                    text = { Text("导入收藏") },
                                    enabled = type == HistoryType.FAV.name,
                                    leadingIcon = { Icon(Icons.Default.Download, contentDescription = null) },
                                    onClick = rememberHapticClick {
                                        showBackupMenu = false
                                        try {
                                            importLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream"))
                                        } catch (e: Exception) {
                                            context.makeToast("无法打开文件选择器")
                                        }
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text("导出收藏") },
                                    leadingIcon = { Icon(Icons.Default.Upload, contentDescription = null) },
                                    enabled = type == HistoryType.FAV.name && dataList.isNotEmpty(),
                                    onClick = rememberHapticClick {
                                        showBackupMenu = false
                                        val date = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.ROOT).format(Date())
                                        try {
                                            exportLauncher.launch("c001apk_favorites_$date.json")
                                        } catch (e: Exception) {
                                            context.makeToast("无法打开文件选择器")
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
                if (miuix) {
                    TopAppBar(
                        windowInsets = WindowInsets.systemBars
                            .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
                        navigationIcon = {
                            onBackClick?.let { BackButton(it) }
                        },
                        title = pageTitle,
                        actions = { miuixHeaderActions() },
                        fadeTitleWithRail = onBackClick == null,
                    )
                } else {
                    androidx.compose.material3.MediumFlexibleTopAppBar(
                        title = { Text(pageTitle) },
                        navigationIcon = { onBackClick?.let { BackButton(it) } },
                        actions = md3Actions,
                        scrollBehavior = md3ScrollBehavior,
                        colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainer,
                            scrolledContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHigh,
                        ),
                    )
                }
            }
        },
    ) { paddingValues ->
        ReportHeaderScroll(lazyListState.canScrollBackward)

        val listPadding = remember(paddingValues, miuix) {
            com.example.c001apk.compose.ui.component.design.DerivedPaddingValues(
                base = paddingValues,
                extraStart = 10.dp,
                extraTop = 10.dp,
                extraEnd = 10.dp,
                extraBottom = 10.dp,
                includeTop = miuix,
            )
        }
        LazyColumn(
            state = lazyListState,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = if (miuix) 0.dp else paddingValues.calculateTopPadding()),
            contentPadding = listPadding,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            items(visibleData, key = { it.id }) {
                androidx.compose.runtime.LaunchedEffect(it.id, it.mediaJson) {
                    if (it.mediaJson == null) viewModel.loadMedia(it.id)
                }
                HistoryCard(
                    data = it,
                    onViewUser = onViewUser,
                    onReport = onReport,
                    onDelete = { id ->
                        viewModel.delete(id)
                    },
                    onBlockUser = { uid ->
                        viewModel.blockUser(uid)
                    },
                    onOpenLink = onOpenLink,
                    onViewFeed = onViewFeed,
                    onCopyText = onCopyText,
                )
            }

        }

        if (visibleData.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                LoadingCard(state = LoadingState.Empty)
            }
        }

    }

    when {
        showClearDialog -> {
            AlertDialog(
                onDismissRequest = { showClearDialog = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showClearDialog = false
                            viewModel.clearAll()
                        }) {
                        Text(text = stringResource(id = android.R.string.ok))
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showClearDialog = false
                        }) {
                        Text(text = stringResource(id = android.R.string.cancel))
                    }
                },
                title = {
                    Text(text = "确定清除全部？", modifier = Modifier.fillMaxWidth())
                }
            )
        }
    }

    LaunchedEffect(viewModel.toastText) {
        viewModel.toastText?.let {
            context.makeToast(it)
            viewModel.resetToastText()
        }
    }

}
