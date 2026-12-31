package com.example.c001apk.compose.ui.settings

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.BuildConfig
import com.example.c001apk.compose.R
import com.example.c001apk.compose.constant.Constants.URL_SOURCE_CODE
import com.example.c001apk.compose.constant.Constants.URL_SOURCE_CODE_FORK
import com.example.c001apk.compose.ui.component.LauncherIconImage
import com.example.c001apk.compose.ui.component.BackButton
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.component.design.isMiuixBlurEnabled
import com.example.c001apk.compose.util.openInBrowser
import com.example.c001apk.compose.ui.update.AboutClientUpdates
import androidx.compose.ui.graphics.RectangleShape
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurBlendMode
import top.yukonga.miuix.kmp.blur.BlurDefaults
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur

@Composable
internal fun MiuixAboutScreen(onBack: () -> Unit, onLicense: () -> Unit, scroll: ScrollState) {
    val context = LocalContext.current
    val layoutDirection = androidx.compose.ui.platform.LocalLayoutDirection.current
    BoxWithConstraints(Modifier.fillMaxSize().testTag("miuix-about-page")) {
        val heroHeight = (maxHeight * .46f).coerceIn(if (maxWidth > maxHeight) 260.dp else 300.dp, 480.dp)
        val heroPixels = with(LocalDensity.current) { heroHeight.toPx() }
        val collapsed by remember(scroll, heroPixels) { derivedStateOf { scroll.value > heroPixels * .65f } }
        val scrolled by remember(scroll) { derivedStateOf { scroll.value > 0 } }
        val dark = LocalUserPreferences.current.isDarkMode()
        val os4 = com.example.c001apk.compose.ui.theme.isMiuixOs4()
        val blurEnabled = isMiuixBlurEnabled()
        val surfaceColor = MiuixTheme.colorScheme.surface
        val cardSurface = MiuixTheme.colorScheme.surfaceContainer
        val bgBackdrop = if (blurEnabled) rememberLayerBackdrop(backgroundColor = surfaceColor) else null
        val barBackdrop = if (blurEnabled) rememberLayerBackdrop(backgroundColor = surfaceColor) else null
        val barGlassColors = BlurDefaults.blurColors(
            blendColors = listOf(BlendColorEntry(surfaceColor.copy(alpha = if (dark) 0.78f else 0.80f))),
        )
        val cardGlassColors = if (dark) {
            BlurDefaults.blurColors(
                blendColors = listOf(BlendColorEntry(cardSurface.copy(alpha = 0.52f))),
            )
        } else {
            BlurDefaults.blurColors(
                blendColors = listOf(
                    BlendColorEntry(Color(0x240034F9), BlurBlendMode.Overlay),
                    BlendColorEntry(Color(0x99FFFFFF), BlurBlendMode.HardLight),
                ),
            )
        }
        Scaffold(containerColor = surfaceColor,
            topBar = {
                if (os4) {
                    androidx.compose.runtime.CompositionLocalProvider(
                        com.example.c001apk.compose.ui.component.design.LocalCustomTopBarScrolled provides scrolled,
                    ) {
                        GlassTopAppBar(
                            title = if (collapsed) "关于" else "",
                            isContentScrolled = scrolled,
                            expandable = false,
                            progressiveBlur = blurEnabled,
                            backdrop = barBackdrop,
                            bandBrush = GlassTopAppBarDefaults.bandBrush(surfaceColor),
                            navigationIcon = { BackButton(onBack) },
                        )
                    }
                } else {
                    top.yukonga.miuix.kmp.basic.SmallTopAppBar(
                        title = if (collapsed) "关于" else "",
                        color = if (scrolled && barBackdrop == null) surfaceColor else Color.Transparent,
                        modifier = if (scrolled && barBackdrop != null) {
                            Modifier.textureBlur(
                                backdrop = barBackdrop,
                                shape = RectangleShape,
                                blurRadius = 25f,
                                colors = barGlassColors,
                            )
                        } else Modifier,
                        navigationIcon = { BackButton(onBack) },
                    )
                }
            },
        ) { padding ->
            // Record both the animated backdrop and scrolling content for top-bar blur;
            // keep the glass card outside bgBackdrop so it only blurs the background layer.
            Box(
                Modifier
                    .fillMaxSize()
                    .then(if (barBackdrop != null) Modifier.layerBackdrop(barBackdrop) else Modifier),
            ) {
                AboutAnimatedBackground(
                    Modifier
                        .matchParentSize()
                        .then(if (bgBackdrop != null) Modifier.layerBackdrop(bgBackdrop) else Modifier),
                ) {
                    (1f - scroll.value / heroPixels).coerceIn(0f, 1f)
                }
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(scroll)
                        .padding(
                            start = padding.calculateStartPadding(layoutDirection),
                            top = padding.calculateTopPadding(),
                            end = padding.calculateEndPadding(layoutDirection),
                            bottom = padding.calculateBottomPadding(),
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Column(Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(horizontal = 16.dp)) {
                        AboutHeader(compact = false, modifier = Modifier.heightIn(min = heroHeight))
                        SmallTitle("关于", textColor = MiuixTheme.colorScheme.primary,
                            insideMargin = PaddingValues(horizontal = 12.dp, vertical = 8.dp))
                        val cardColor = if (bgBackdrop != null) {
                            if (dark) cardSurface.copy(alpha = 0.34f) else Color.White.copy(alpha = 0.65f)
                        } else {
                            cardSurface.copy(alpha = 0.88f)
                        }
                        Card(
                            Modifier.fillMaxWidth().testTag("about-links").then(
                                if (bgBackdrop != null) {
                                    Modifier.textureBlur(
                                        backdrop = bgBackdrop,
                                        shape = RoundedCornerShape(CardDefaults.CornerRadius),
                                        blurRadius = if (os4) 36f else 25f,
                                        colors = cardGlassColors,
                                    )
                                } else Modifier,
                            ),
                            colors = CardDefaults.defaultColors(cardColor),
                        ) {
                            AboutClientUpdates()
                            ProjectLinks()
                            ArrowPreference(title = "开源许可证", onClick = onLicense)
                            ArrowPreference(title = "反馈", summary = "报告问题或提出建议",
                                onClick = { context.openInBrowser("$URL_SOURCE_CODE_FORK/issues") })
                        }
                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
internal fun MiuixAboutDialog(onDismiss: () -> Unit) {
    var visible by com.example.c001apk.compose.ui.component.design.rememberModalOverlayVisibility()
    com.example.c001apk.compose.ui.component.design.GlobalPopupBlur(visible)
    val body: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)) {
                AboutHeader(compact = true)
                Column { ProjectLinks() }
            }
            if (com.example.c001apk.compose.ui.theme.isMiuixOs4()) {
                GlassDialogButton(
                    onClick = { visible = false },
                    role = GlassDialogButtonRole.Primary,
                    modifier = Modifier.fillMaxWidth().testTag("about-dialog-close"),
                ) {
                    Text("关闭", style = MiuixTheme.textStyles.button)
                }
            } else {
                top.yukonga.miuix.kmp.basic.TextButton(
                    text = "关闭",
                    onClick = { visible = false },
                    colors = top.yukonga.miuix.kmp.basic.ButtonDefaults.textButtonColorsPrimary(),
                    modifier = Modifier.fillMaxWidth().testTag("about-dialog-close"),
                )
            }
        }
    }
    if (com.example.c001apk.compose.ui.theme.isMiuixOs4()) {
        GlassDialog(
            show = visible,
            backdrop = com.example.c001apk.compose.ui.component.design.activeWindowGlassBackdrop(),
            modifier = Modifier.testTag("miuix-about-dialog"),
            onDismissRequest = { visible = false },
            onDismissFinished = onDismiss,
            content = body,
        )
    } else {
        top.yukonga.miuix.kmp.overlay.OverlayDialog(
            show = visible,
            modifier = Modifier.testTag("miuix-about-dialog"),
            onDismissRequest = { visible = false },
            onDismissFinished = onDismiss,
            content = body,
        )
    }
}

@Composable
private fun AboutHeader(compact: Boolean, modifier: Modifier = Modifier) {
    val name = stringResource(R.string.app_name)
    val version = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
    if (compact) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically) {
            LauncherIconImage(Modifier.size(56.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(name, style = MiuixTheme.textStyles.title4, color = MiuixTheme.colorScheme.onSurface)
                Text(version, style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
            }
        }
    } else {
        Column(modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)) {
            LauncherIconImage(Modifier.size(96.dp))
            Text(name, style = MiuixTheme.textStyles.title2,
                color = MiuixTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
            Text("持续维护的酷安第三方客户端", style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary, textAlign = TextAlign.Center)
            Text(version, style = MiuixTheme.textStyles.footnote1,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun ProjectLinks() {
    val context = LocalContext.current
    ArrowPreference(title = "本项目地址", summary = URL_SOURCE_CODE_FORK.removePrefix("https://github.com/"),
        onClick = { context.openInBrowser(URL_SOURCE_CODE_FORK) })
    ArrowPreference(title = "原项目地址", summary = URL_SOURCE_CODE.removePrefix("https://github.com/"),
        onClick = { context.openInBrowser(URL_SOURCE_CODE) })
}
