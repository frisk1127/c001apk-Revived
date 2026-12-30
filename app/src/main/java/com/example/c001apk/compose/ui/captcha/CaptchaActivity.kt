package com.example.c001apk.compose.ui.captcha

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.c001apk.compose.logic.network.CaptchaCoordinator
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.logic.repository.UserPreferencesRepository
import com.example.c001apk.compose.ui.component.BackButton
import com.example.c001apk.compose.ui.component.design.AlertDialog
import com.example.c001apk.compose.ui.component.design.Icon
import com.example.c001apk.compose.ui.component.design.IconButton
import com.example.c001apk.compose.ui.component.design.MiuixSymbols
import com.example.c001apk.compose.ui.component.design.MiuixTopBarIconButton
import com.example.c001apk.compose.ui.component.design.Scaffold
import com.example.c001apk.compose.ui.component.design.Text
import com.example.c001apk.compose.ui.component.design.TextButton
import com.example.c001apk.compose.ui.component.design.TopAppBar
import com.example.c001apk.compose.ui.theme.C001apkComposeTheme
import com.example.c001apk.compose.ui.theme.isMiuix
import dagger.hilt.android.AndroidEntryPoint
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

/**
 * Visible user-facing NetEase Yidun (NEC) captcha verification screen rendered in the active UI theme.
 */
@AndroidEntryPoint
class CaptchaActivity : ComponentActivity() {

    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository

    @Inject
    lateinit var captchaCoordinator: CaptchaCoordinator

    private var requestToken: String = ""
    private var captchaId: String = ""
    private val delivered = AtomicBoolean(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestToken = intent.getStringExtra(EXTRA_REQUEST_TOKEN).orEmpty()
        captchaId = intent.getStringExtra(EXTRA_CAPTCHA_ID).orEmpty()
        if (requestToken.isBlank() || captchaId.isBlank()) {
            finish()
            return
        }

        setContent {
            val prefs by userPreferencesRepository.data.collectAsStateWithLifecycle(initialValue = null)
            val current = prefs ?: return@setContent
            CompositionLocalProvider(LocalUserPreferences provides current) {
                C001apkComposeTheme(
                    darkTheme = current.isDarkMode(),
                    themeType = current.themeType,
                    seedColor = current.seedColor,
                    materialYou = current.materialYou,
                    pureBlack = current.pureBlack,
                    paletteStyle = current.paletteStyle,
                    fontScale = current.fontScale,
                    contentScale = current.contentScale,
                    uiStyle = current.uiStyle,
                ) {
                    CaptchaScreen(
                        captchaId = captchaId,
                        userAgent = current.userAgent,
                        isDark = current.isDarkMode(),
                        onBack = { finishWithValidate(null) },
                        onVerified = { validate -> finishWithValidate(validate) },
                    )
                }
            }
        }
    }

    private fun finishWithValidate(validate: String?) {
        if (delivered.compareAndSet(false, true) && requestToken.isNotBlank()) {
            captchaCoordinator.deliverValidate(requestToken, validate)
        }
        if (!isFinishing) {
            finish()
        }
    }

    override fun onDestroy() {
        if (delivered.compareAndSet(false, true) && requestToken.isNotBlank()) {
            captchaCoordinator.deliverValidate(requestToken, null)
        }
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_REQUEST_TOKEN = "request_token"
        private const val EXTRA_CAPTCHA_ID = "captcha_id"
        private const val CAPTCHA_BASE_URL = "https://captcha.c001apk.invalid/"

        fun createIntent(context: Context, requestToken: String, captchaId: String): Intent =
            Intent(context, CaptchaActivity::class.java).apply {
                putExtra(EXTRA_REQUEST_TOKEN, requestToken)
                putExtra(EXTRA_CAPTCHA_ID, captchaId)
            }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CaptchaScreen(
    captchaId: String,
    userAgent: String,
    isDark: Boolean,
    onBack: () -> Unit,
    onVerified: (String) -> Unit,
) {
    val miuix = isMiuix()
    val layoutDirection = LocalLayoutDirection.current
    var reloadKey by remember { mutableIntStateOf(0) }
    var showHelpDialog by remember { mutableStateOf(false) }

    val bgColor = if (miuix) MiuixTheme.colorScheme.surface else MaterialTheme.colorScheme.surface
    val textColor = if (miuix) MiuixTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface
    val html = remember(captchaId, bgColor, textColor, isDark) {
        buildCaptchaHtml(
            captchaId = captchaId,
            bgHex = String.format("#%06X", bgColor.toArgb() and 0xFFFFFF),
            fgHex = String.format("#%06X", textColor.toArgb() and 0xFFFFFF),
            isDark = isDark,
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets.systemBars
                    .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
                navigationIcon = { BackButton(onBackClick = onBack) },
                title = "人机验证",
                actions = {
                    if (miuix) {
                        Row {
                            MiuixTopBarIconButton(onClick = { showHelpDialog = true }) {
                                top.yukonga.miuix.kmp.basic.Icon(
                                    MiuixSymbols.Info,
                                    contentDescription = "验证说明",
                                    modifier = Modifier.size(22.dp),
                                    tint = MiuixTheme.colorScheme.onSurface,
                                )
                            }
                            MiuixTopBarIconButton(onClick = { reloadKey++ }) {
                                top.yukonga.miuix.kmp.basic.Icon(
                                    MiuixSymbols.Reset,
                                    contentDescription = "重新加载",
                                    modifier = Modifier.size(22.dp),
                                    tint = MiuixTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    } else {
                        Row {
                            IconButton(onClick = { showHelpDialog = true }) {
                                Icon(Icons.Outlined.HelpOutline, contentDescription = "验证说明")
                            }
                            IconButton(onClick = { reloadKey++ }) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "重新加载")
                            }
                        }
                    }
                },
            )
        },
    ) { paddingValues ->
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
            CaptchaWebView(
                html = html,
                userAgent = userAgent,
                bgColorInt = bgColor.toArgb(),
                reloadKey = reloadKey,
                onVerified = onVerified,
            )
        }
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("关于人机验证") },
            text = {
                Text(
                    "游客模式访问部分接口（如帖子详情与评论）或触发服务端风控时，酷安会要求完成人机验证。" +
                        "验证通过后，凭证会自动缓存在当前会话中。\n\n" +
                        "若频繁出现验证，可在「设置 → 数据与高级 → 数字联盟 ID」中重新自动获取或手动导入官方设备标识。"
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) { Text("知道了") }
            },
        )
    }
}

private class AndroidCaptchaBridge(
    private val onVerified: (String) -> Unit,
) {
    @JavascriptInterface
    fun onVerified(validate: String?) {
        if (!validate.isNullOrBlank()) {
            onVerified.invoke(validate)
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun CaptchaWebView(
    html: String,
    userAgent: String,
    bgColorInt: Int,
    reloadKey: Int,
    onVerified: (String) -> Unit,
) {
    val lastReloadKey = remember { mutableIntStateOf(reloadKey) }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                )
                setBackgroundColor(bgColorInt.takeIf { it != 0 } ?: AndroidColor.TRANSPARENT)
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    allowFileAccess = false
                    allowContentAccess = false
                    javaScriptCanOpenWindowsAutomatically = false
                    cacheMode = WebSettings.LOAD_DEFAULT
                    defaultTextEncodingName = "UTF-8"
                    if (userAgent.isNotBlank()) {
                        userAgentString = userAgent
                    }
                }
                addJavascriptInterface(
                    AndroidCaptchaBridge { validate ->
                        post { onVerified(validate) }
                    },
                    "AndroidCaptchaBridge",
                )
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?,
                    ): Boolean {
                        return request?.isForMainFrame == true
                    }
                }
                loadDataWithBaseURL(
                    "https://captcha.c001apk.invalid/",
                    html,
                    "text/html",
                    "UTF-8",
                    null,
                )
            }
        },
        update = { webView ->
            webView.setBackgroundColor(bgColorInt.takeIf { it != 0 } ?: AndroidColor.TRANSPARENT)
            if (lastReloadKey.intValue != reloadKey) {
                lastReloadKey.intValue = reloadKey
                webView.loadDataWithBaseURL(
                    "https://captcha.c001apk.invalid/",
                    html,
                    "text/html",
                    "UTF-8",
                    null,
                )
            }
        },
        onRelease = { webView ->
            webView.removeJavascriptInterface("AndroidCaptchaBridge")
            webView.stopLoading()
            webView.destroy()
        },
    )
}

private fun buildCaptchaHtml(
    captchaId: String,
    bgHex: String,
    fgHex: String,
    isDark: Boolean,
): String {
    val safeId = captchaId.filter { it.isLetterOrDigit() }
    val scheme = if (isDark) "dark" else "light"
    return """<!doctype html>
<html lang="zh-CN">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<style>
:root{color-scheme:$scheme}
body{font:15px -apple-system,BlinkMacSystemFont,sans-serif;margin:24px;color:$fgHex;background:$bgHex}
#status{line-height:1.6;margin:0 0 20px 0;opacity:0.85}
#captcha{display:flex;justify-content:center}
</style>
</head>
<body>
<p id="status">正在加载验证组件…</p>
<div id="captcha"></div>
<script>
function setStatus(text){document.getElementById('status').textContent=text;}
(function startCaptcha(){
  var timer=setTimeout(function(){setStatus('验证组件加载超时，请点击右上角重新加载');},15000);
  var script=document.createElement('script');
  script.src='https://cstaticdun.126.net/load.min.js';
  script.onerror=function(){clearTimeout(timer);setStatus('验证组件加载失败，请检查网络后重新加载');};
  script.onload=function(){
    if(typeof initNECaptcha!=='function'){clearTimeout(timer);setStatus('验证组件不可用，请重新加载');return;}
    try{
      initNECaptcha({
        captchaId:'$safeId',
        element:'#captcha',
        protocol:'https',
        mode:'embed',
        apiVersion:2,
        width:Math.min(320,Math.max(240,window.innerWidth-48))+'px',
        lang:'zh-CN',
        onVerify:function(err,data){
          if(!err&&data&&data.validate&&window.AndroidCaptchaBridge){
            setStatus('验证通过，正在返回…');
            window.AndroidCaptchaBridge.onVerified(data.validate);
          }else{
            setStatus('验证未通过，请按提示重试');
          }
        }
      },function(){
        clearTimeout(timer);
        setStatus('请按下方提示完成人机验证');
      },function(){
        clearTimeout(timer);
        setStatus('无法初始化验证，请检查网络后重新加载');
      });
    }catch(e){
      clearTimeout(timer);
      setStatus('验证组件初始化失败，请重新加载');
    }
  };
  document.head.appendChild(script);
})();
</script>
</body>
</html>"""
}
