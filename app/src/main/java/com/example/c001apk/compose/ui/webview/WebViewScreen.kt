package com.example.c001apk.compose.ui.webview

import com.example.c001apk.compose.ui.component.design.PageBackAction
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import com.example.c001apk.compose.ui.component.design.DropdownMenu
import com.example.c001apk.compose.ui.component.design.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import com.example.c001apk.compose.ui.component.design.LinearProgressIndicator
import com.example.c001apk.compose.ui.component.design.LocalCustomTopBarScrolled
import com.example.c001apk.compose.ui.component.design.ReportHeaderScroll
import com.example.c001apk.compose.ui.component.design.Scaffold
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.runtime.CompositionLocalProvider
import com.example.c001apk.compose.ui.component.design.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import com.example.c001apk.compose.ui.component.design.Text
import com.example.c001apk.compose.ui.component.design.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import com.example.c001apk.compose.R
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.constant.Constants.WEB_LOGIN_FAILED
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.component.BackButton
import com.example.c001apk.compose.ui.component.WebView
import com.example.c001apk.compose.util.decode
import com.example.c001apk.compose.util.makeToast
import com.example.c001apk.compose.util.openInBrowser
import com.example.c001apk.compose.ui.component.MoreMenuButton
import kotlinx.coroutines.launch

/**
 * Created by bggRGjQaUbCoE on 2024/6/9
 */

enum class ActionType {
    REFRESH, COPY, OPEN, CLEAN, NONE
}

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WebViewScreen(
    onBackClick: () -> Unit,
    url: String,
    isLogin: Boolean = false,
) {

    val viewModel = hiltViewModel<WebViewViewModel>(key = url)
    val prefs = LocalUserPreferences.current
    val context = LocalContext.current
    val layoutDirection = LocalLayoutDirection.current
    var title by remember { mutableStateOf(EMPTY_STRING) }
    var dropdownMenuExpanded by remember { mutableStateOf(false) }

    var progress by remember { mutableFloatStateOf(0.0f) }
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec, label = EMPTY_STRING
    )
    val snackbarHostState = remember(::SnackbarHostState)
    val scope = rememberCoroutineScope()

    var actionType by remember { mutableStateOf(ActionType.NONE) }
    var onBack by remember { mutableStateOf(false) }
    var hasWebHistory by remember { mutableStateOf(false) }
    var webScrolled by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CompositionLocalProvider(LocalCustomTopBarScrolled provides webScrolled) {
                TopAppBar(
                    windowInsets = WindowInsets.systemBars
                        .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
                    navigationIcon = {
                        BackButton { onBackClick() }
                    },
                    title = title,
                    actions = {
                        if (com.example.c001apk.compose.ui.theme.isMiuix()) {
                            val ctx = androidx.compose.ui.platform.LocalContext.current
                            com.example.c001apk.compose.ui.component.design.MiuixActionMenuButton(
                                inTopBar = true,
                                actions = listOf(
                                    com.example.c001apk.compose.ui.component.design.MenuAction(
                                        ctx.getString(R.string.menu_refresh), com.example.c001apk.compose.ui.component.design.MiuixSymbols.Reset
                                    ) { actionType = ActionType.REFRESH },
                                    com.example.c001apk.compose.ui.component.design.MenuAction(
                                        "复制", com.example.c001apk.compose.ui.component.design.MiuixSymbols.Copy
                                    ) { actionType = ActionType.COPY },
                                    com.example.c001apk.compose.ui.component.design.MenuAction(
                                        ctx.getString(R.string.menu_open_in_browser), com.example.c001apk.compose.ui.component.design.AppGlyphs.Globe
                                    ) { actionType = ActionType.OPEN },
                                    com.example.c001apk.compose.ui.component.design.MenuAction(
                                        ctx.getString(R.string.menu_clean_caches), com.example.c001apk.compose.ui.component.design.MiuixSymbols.Clear
                                    ) { actionType = ActionType.CLEAN },
                                ),
                            )
                        } else Box {
                            MoreMenuButton { dropdownMenuExpanded = true }
                            DropdownMenu(
                                expanded = dropdownMenuExpanded,
                                onDismissRequest = { dropdownMenuExpanded = false }
                            ) {
                                listOf(
                                    stringResource(id = R.string.menu_refresh),
                                    "复制",
                                    stringResource(id = R.string.menu_open_in_browser),
                                    stringResource(id = R.string.menu_clean_caches)
                                )
                                    .forEachIndexed { index, menu ->
                                        DropdownMenuItem(
                                            text = { Text(menu) },
                                            onClick = {
                                                dropdownMenuExpanded = false
                                                actionType = when (index) {
                                                    0 -> ActionType.REFRESH
                                                    1 -> ActionType.COPY
                                                    2 -> ActionType.OPEN
                                                    3 -> ActionType.CLEAN
                                                    else -> ActionType.NONE
                                                }
                                            }
                                        )
                                    }

                            }
                        }
                    },
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { paddingValues ->
        ReportHeaderScroll(webScrolled)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = paddingValues.calculateTopPadding(),
                    bottom = paddingValues.calculateBottomPadding(),
                    start = paddingValues.calculateLeftPadding(layoutDirection),
                    end = paddingValues.calculateRightPadding(layoutDirection),
                )
        ) {
            WebView(
                url = url.decode,
                isLogin = isLogin,
                onScrollChanged = { webScrolled = it },
                onFinishLogin = { cookie ->
                    if (cookie.isNotEmpty()) {
                        val values = cookie.split(';').map { it.trim() }
                            .filter { '=' in it }.associate { it.substringBefore('=') to it.substringAfter('=') }
                        val uid = values["uid"]
                        val username = values["username"]
                        val token = values["token"]
                        if (!uid.isNullOrEmpty() && !username.isNullOrEmpty() && !token.isNullOrEmpty()) {

                            viewModel.setIsLogin(uid, username, token) { context.makeToast("保存登录信息失败，请重试") }

                        } else {
                            context.makeToast(WEB_LOGIN_FAILED)
                        }
                    } else {
                        context.makeToast(WEB_LOGIN_FAILED)
                    }
                },
                actionType = actionType,
                resetActionType = {
                    actionType = ActionType.NONE
                },
                onFinish = onBackClick,
                onBack = onBack,
                onHistoryChanged = { hasWebHistory = it },
                onBackReset = {
                    onBack = false
                },
                onUpdateProgress = { progress = it },
                onUpdateTitle = { title = it },
                onShowSnackbar = { requestUrl ->
                    scope.launch {
                        val result = snackbarHostState.showSnackbar(
                            message = "当前网页将要打开外部链接，是否打开",
                            actionLabel = "打开",
                            withDismissAction = true
                        )
                        when (result) {
                            SnackbarResult.ActionPerformed -> {
                                context.openInBrowser(requestUrl)
                            }

                            SnackbarResult.Dismissed -> {}
                        }
                    }
                }
            )

            // Keep the Chromium viewport fixed while page loading progresses.
            if (progress < 1f) {
                if (com.example.c001apk.compose.ui.theme.isMiuix()) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                        progress = { animatedProgress }
                    )
                } else {
                    androidx.compose.material3.LinearWavyProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                    )
                }
            }

        }

    }

    PageBackAction(enabled = hasWebHistory) {
        onBack = true
    }

}
