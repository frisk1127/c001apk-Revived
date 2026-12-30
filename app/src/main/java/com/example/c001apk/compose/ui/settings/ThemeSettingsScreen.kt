package com.example.c001apk.compose.ui.settings

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import com.example.c001apk.compose.C001Application
import com.example.c001apk.compose.util.CookieUtil
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brightness1
import androidx.compose.material.icons.filled.Brightness3
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Colorize
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.InvertColors
import androidx.compose.material.icons.outlined.Palette
import com.example.c001apk.compose.ui.component.LauncherIconImage
import com.example.c001apk.compose.util.makeToast
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonColors
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.c001apk.compose.BlurScope
import com.example.c001apk.compose.R
import com.example.c001apk.compose.ThemeMode
import com.example.c001apk.compose.ThemeType
import com.example.c001apk.compose.UiStyle
import com.example.c001apk.compose.constant.Constants.seedColors
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.component.design.ReportHeaderScroll
import com.example.c001apk.compose.ui.component.design.Scaffold
import com.example.c001apk.compose.ui.component.design.Text
import com.example.c001apk.compose.ui.component.design.TextButton
import com.example.c001apk.compose.ui.component.design.pageScroll
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.component.settings.BasicListItem
import com.example.c001apk.compose.ui.component.settings.DropdownListItem
import com.example.c001apk.compose.ui.component.settings.PreferenceGroup
import com.example.c001apk.compose.ui.component.settings.PreferenceTopBar
import com.example.c001apk.compose.ui.component.settings.SegmentedPreferenceGroup
import com.example.c001apk.compose.ui.component.settings.SelectionItem
import com.example.c001apk.compose.ui.component.settings.StateDropdownListItem
import com.example.c001apk.compose.ui.component.settings.SwitchListItem
import com.example.c001apk.compose.ui.theme.PaletteStyle
import com.example.c001apk.compose.ui.theme.computeDynamicColorScheme
import com.example.c001apk.compose.ui.theme.isMiuix
import com.example.c001apk.compose.ui.theme.toAmoled
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.squircle.squircleBorder
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.roundToInt

private data class SwatchPalette(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val tertiaryContainer: Color,
    val surfaceContainer: Color,
)

private fun ColorScheme.toSwatchPalette() = SwatchPalette(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primaryContainer,
    tertiaryContainer = tertiaryContainer,
    surfaceContainer = surfaceContainer,
)

private enum class KsuThemeModeOption(val label: String, val icon: ImageVector) {
    SYSTEM("跟随系统", Icons.Filled.Brightness4),
    LIGHT("浅色", Icons.Filled.Brightness7),
    DARK("深色", Icons.Filled.Brightness3),
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ThemeSettingsScreen(onBack: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    val prefs = LocalUserPreferences.current
    val context = LocalContext.current
    val miuix = isMiuix()
    val behavior = MiuixScrollBehavior()
    val md3ScrollBehavior = androidx.compose.material3.TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val scroll = rememberScrollState()
    var customColor by rememberSaveable { mutableStateOf(false) }
    var showLauncherIconDialog by rememberSaveable { mutableStateOf(false) }
    val iconChangedMessage = stringResource(R.string.icon_changed)
    val iconChangeFailedMessage = stringResource(R.string.icon_change_failed)
    val systemDark = isSystemInDarkTheme()
    val effectiveDark = when (prefs.themeMode) {
        ThemeMode.ALWAYS_ON -> true
        ThemeMode.ALWAYS_OFF -> false
        else -> systemDark
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("theme-settings-page")
            .nestedScroll(if (miuix) behavior.nestedScrollConnection else md3ScrollBehavior.nestedScrollConnection),
        topBar = {
            PreferenceTopBar(
                title = "外观与显示",
                scrollBehavior = behavior,
                onBack = onBack,
                md3ScrollBehavior = md3ScrollBehavior,
            )
        },
    ) { padding ->
        ReportHeaderScroll(scroll.value > 0)
        if (miuix) {
            MiuixThemeSettingsContent(
                scroll = scroll,
                padding = padding,
                effectiveDark = effectiveDark,
                viewModel = viewModel,
                onOpenCustomColor = { customColor = true },
                onOpenLauncherIcon = { showLauncherIconDialog = true },
            )
        } else {
            Md3eThemeSettingsContent(
                scroll = scroll,
                padding = padding,
                effectiveDark = effectiveDark,
                viewModel = viewModel,
                onOpenCustomColor = { customColor = true },
                onOpenLauncherIcon = { showLauncherIconDialog = true },
            )
        }
        if (customColor) EditTextDialog(
            title = "自定义主题颜色",
            hint = "6650A4",
            maxLength = 6,
            data = prefs.seedColor,
            onDismiss = { customColor = false },
            setData = viewModel::setSeedColor,
        )
        if (showLauncherIconDialog) LauncherIconDialog(
            current = viewModel.launcherIcon,
            isApplying = viewModel.isChangingIcon,
            onDismiss = { showLauncherIconDialog = false },
            onConfirm = { icon ->
                if (icon == viewModel.launcherIcon) {
                    showLauncherIconDialog = false
                } else {
                    viewModel.setLauncherIcon(icon) { success ->
                        if (success) showLauncherIconDialog = false
                        context.makeToast(if (success) iconChangedMessage else iconChangeFailedMessage)
                    }
                }
            },
        )
    }
}

@Composable
private fun MiuixThemeSettingsContent(
    scroll: androidx.compose.foundation.ScrollState,
    padding: PaddingValues,
    effectiveDark: Boolean,
    viewModel: SettingsViewModel,
    onOpenCustomColor: () -> Unit,
    onOpenLauncherIcon: () -> Unit,
) {
    val prefs = LocalUserPreferences.current
    Column(Modifier.fillMaxSize().pageScroll(scroll, padding)) {
        MiuixThemeModePreviewRow(
            isDark = effectiveDark,
            pureBlack = prefs.pureBlack,
            onSelectDark = { dark ->
                viewModel.setDarkTheme(if (dark) ThemeMode.ALWAYS_ON else ThemeMode.ALWAYS_OFF)
            },
        )

        SegmentedPreferenceGroup(
            title = "",
            items = listOf(
                {
                    SwitchListItem(
                        value = prefs.themeMode == ThemeMode.FOLLOW_SYSTEM,
                        leadingImageVector = Icons.Outlined.Palette,
                        headlineText = "跟随系统",
                        onValueChanged = { followSystem ->
                            viewModel.setDarkTheme(
                                if (followSystem) ThemeMode.FOLLOW_SYSTEM
                                else if (effectiveDark) ThemeMode.ALWAYS_ON else ThemeMode.ALWAYS_OFF
                            )
                        },
                    )
                },
                {
                    SwitchListItem(
                        value = prefs.materialYou,
                        leadingImageVector = Icons.Outlined.Palette,
                        headlineText = "启用 Monet 颜色",
                        supportingText = "使用系统壁纸配色",
                        onValueChanged = viewModel::setMaterialYou,
                    )
                },
                {
                    StateDropdownListItem(
                        isEnable = !prefs.materialYou,
                        value = prefs.themeType,
                        headlineText = "强调色",
                        selections = ThemeType.entries.filter { it != ThemeType.UNRECOGNIZED }
                            .map { SelectionItem(stringResource(themeTypeLabelRes(it)), it) },
                        onValueChanged = { _, value ->
                            if (value == ThemeType.Custom) onOpenCustomColor()
                            viewModel.setThemeType(value)
                        },
                    )
                },
                {
                    DropdownListItem(
                        value = prefs.paletteStyle,
                        headlineText = "色彩风格",
                        selections = PaletteStyle.entries.mapIndexed { index, value ->
                            SelectionItem(value.name, index)
                        },
                        onValueChanged = { index, _ -> viewModel.setPaletteStyle(index) },
                    )
                },
                {
                    DropdownListItem(
                        value = prefs.colorSpec,
                        headlineText = "色彩标准",
                        selections = com.example.c001apk.compose.ui.theme.ColorSpecOption.entries.mapIndexed { index, value ->
                            SelectionItem(value.label, index)
                        },
                        onValueChanged = { index, _ -> viewModel.setColorSpec(index) },
                    )
                },
                {
                    SwitchListItem(
                        value = prefs.pureBlack,
                        leadingImageVector = Icons.Outlined.InvertColors,
                        headlineText = "纯黑背景",
                        supportingText = "深色模式下使用纯黑背景",
                        onValueChanged = viewModel::setPureBlack,
                    )
                },
            ),
        )

        SegmentedPreferenceGroup(
            title = "界面",
            items = listOf(
                {
                    DropdownListItem(
                        value = prefs.uiStyle,
                        headlineText = "界面风格",
                        selections = listOf(
                            SelectionItem("MD3E", UiStyle.MD3),
                            SelectionItem("miuix", UiStyle.MIUIX),
                        ),
                        onValueChanged = { _, value -> viewModel.setUiStyle(value) },
                    )
                },
                {
                    DropdownListItem(
                        value = prefs.miuixClassicStyle,
                        headlineText = "Miuix 风格",
                        selections = listOf(
                            SelectionItem("OS4", false),
                            SelectionItem("OS3", true),
                        ),
                        onValueChanged = { _, classic -> viewModel.setMiuixClassicStyle(classic) },
                    )
                },
                {
                    SwitchListItem(
                        value = prefs.blurEnabled,
                        leadingImageVector = Icons.Outlined.Palette,
                        headlineText = "模糊",
                        supportingText = "启用顶栏和底栏的模糊效果",
                        onValueChanged = viewModel::setBlurEnabled,
                    )
                },
                {
                    StateDropdownListItem(
                        isEnable = prefs.blurEnabled,
                        value = prefs.blurScope,
                        headlineText = "模糊范围",
                        selections = listOf(
                            SelectionItem("全局（包含弹窗）", BlurScope.GLOBAL),
                            SelectionItem("仅顶栏、底栏和标签栏", BlurScope.BARS_ONLY),
                        ),
                        onValueChanged = { _, value -> viewModel.setBlurScope(value) },
                    )
                },
            ),
        )

        PreferenceGroup("显示与图标") {
            PreferenceLink(
                title = stringResource(R.string.app_icon),
                summary = stringResource(viewModel.launcherIcon.labelRes),
                onClick = onOpenLauncherIcon,
                trailing = { LauncherIconImage(Modifier.size(32.dp), viewModel.launcherIcon) },
            )
            ScalePreference("字体大小", prefs.fontScale, viewModel::setFontScale)
            ScalePreference("界面缩放", prefs.contentScale, viewModel::setContentScale)
        }
        Spacer(Modifier.height(24.dp))
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Md3eThemeSettingsContent(
    scroll: androidx.compose.foundation.ScrollState,
    padding: PaddingValues,
    effectiveDark: Boolean,
    viewModel: SettingsViewModel,
    onOpenCustomColor: () -> Unit,
    onOpenLauncherIcon: () -> Unit,
) {
    val prefs = LocalUserPreferences.current
    val context = LocalContext.current
    val resolvedStyle = PaletteStyle.entries.getOrElse(prefs.paletteStyle) { PaletteStyle.TonalSpot }
    val resolvedSpec = com.example.c001apk.compose.ui.theme.ColorSpecOption.entries.getOrElse(prefs.colorSpec) {
        com.example.c001apk.compose.ui.theme.ColorSpecOption.SPEC_2025
    }.spec
    val currentModeOption = when (prefs.themeMode) {
        ThemeMode.ALWAYS_OFF -> KsuThemeModeOption.LIGHT
        ThemeMode.ALWAYS_ON -> KsuThemeModeOption.DARK
        else -> KsuThemeModeOption.SYSTEM
    }

    val presetThemeTypes = remember {
        ThemeType.entries.filter { it != ThemeType.Custom && it != ThemeType.UNRECOGNIZED }
    }
    var swatches by remember { mutableStateOf<Map<String, SwatchPalette>>(emptyMap()) }
    LaunchedEffect(effectiveDark, prefs.pureBlack, resolvedStyle, resolvedSpec, prefs.seedColor) {
        swatches = withContext(Dispatchers.Default) {
            coroutineScope {
                val jobs = buildList {
                    add(async {
                        val monetSeed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            Color(androidx.core.content.ContextCompat.getColor(context, android.R.color.system_accent1_500))
                        } else Color(seedColors[0])
                        val base = computeDynamicColorScheme(monetSeed, effectiveDark, resolvedStyle, colorSpec = resolvedSpec)
                        val scheme = if (effectiveDark && prefs.pureBlack) base.toAmoled() else base
                        "monet" to scheme.toSwatchPalette()
                    })
                    presetThemeTypes.forEach { type ->
                        add(async {
                            val seed = Color(seedColors.getOrNull(ThemeType.entries.indexOf(type)) ?: seedColors[0])
                            val base = computeDynamicColorScheme(seed, effectiveDark, resolvedStyle, colorSpec = resolvedSpec)
                            val finalScheme = if (effectiveDark && prefs.pureBlack) base.toAmoled() else base
                            type.name to finalScheme.toSwatchPalette()
                        })
                    }
                    add(async {
                        val customSeed = Color("FF${prefs.seedColor}".toLongOrNull(16) ?: seedColors[0])
                        val base = computeDynamicColorScheme(customSeed, effectiveDark, resolvedStyle, colorSpec = resolvedSpec)
                        val finalScheme = if (effectiveDark && prefs.pureBlack) base.toAmoled() else base
                        ThemeType.Custom.name to finalScheme.toSwatchPalette()
                    })
                }
                jobs.awaitAll().toMap()
            }
        }
    }

    val swatchRowState = rememberLazyListState()
    LaunchedEffect(Unit) {
        val selectedIndex = when {
            prefs.materialYou -> 0
            prefs.themeType == ThemeType.Custom -> presetThemeTypes.size + 1
            else -> (presetThemeTypes.indexOf(prefs.themeType) + 1).coerceAtLeast(0)
        }
        if (selectedIndex > 0) swatchRowState.scrollToItem((selectedIndex - 1).coerceAtLeast(0))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .pageScroll(scroll, padding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Spacer(Modifier.height(4.dp))
        KsuThemePreviewCard()

        LazyRow(
            state = swatchRowState,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "monet") {
                KsuColorSwatchButton(
                    palette = swatches["monet"],
                    isSelected = prefs.materialYou,
                    onClick = { viewModel.setMaterialYou(true) },
                )
            }
            items(presetThemeTypes, key = { it.name }) { type ->
                KsuColorSwatchButton(
                    palette = swatches[type.name],
                    isSelected = !prefs.materialYou && prefs.themeType == type,
                    onClick = {
                        if (prefs.materialYou) viewModel.setMaterialYou(false)
                        viewModel.setThemeType(type)
                    },
                )
            }
            item(key = ThemeType.Custom.name) {
                KsuColorSwatchButton(
                    palette = swatches[ThemeType.Custom.name],
                    isSelected = !prefs.materialYou && prefs.themeType == ThemeType.Custom,
                    onClick = {
                        if (prefs.materialYou) viewModel.setMaterialYou(false)
                        viewModel.setThemeType(ThemeType.Custom)
                        onOpenCustomColor()
                    },
                )
            }
        }

        KsuThemeModeToggleBar(
            selected = currentModeOption,
            onSelect = { mode ->
                when (mode) {
                    KsuThemeModeOption.SYSTEM -> viewModel.setDarkTheme(ThemeMode.FOLLOW_SYSTEM)
                    KsuThemeModeOption.LIGHT -> viewModel.setDarkTheme(ThemeMode.ALWAYS_OFF)
                    KsuThemeModeOption.DARK -> viewModel.setDarkTheme(ThemeMode.ALWAYS_ON)
                }
            },
        )

        SegmentedPreferenceGroup(
            title = "配色",
            items = listOf(
                {
                    SwitchListItem(
                        value = prefs.pureBlack,
                        leadingImageVector = Icons.Outlined.InvertColors,
                        headlineText = "纯黑背景",
                        supportingText = "深色模式下使用纯黑背景",
                        onValueChanged = viewModel::setPureBlack,
                    )
                },
                {
                    SwitchListItem(
                        value = prefs.materialYou,
                        leadingImageVector = Icons.Outlined.Palette,
                        headlineText = "启用 Monet 颜色",
                        supportingText = "使用系统壁纸配色",
                        onValueChanged = viewModel::setMaterialYou,
                    )
                },
                {
                    DropdownListItem(
                        value = prefs.paletteStyle,
                        leadingImageVector = Icons.Rounded.Style,
                        headlineText = "色彩风格",
                        selections = PaletteStyle.entries.mapIndexed { index, value ->
                            SelectionItem(value.name, index)
                        },
                        onValueChanged = { index, _ -> viewModel.setPaletteStyle(index) },
                    )
                },
                {
                    DropdownListItem(
                        value = prefs.colorSpec,
                        leadingImageVector = Icons.Rounded.DesignServices,
                        headlineText = "色彩标准",
                        selections = com.example.c001apk.compose.ui.theme.ColorSpecOption.entries.mapIndexed { index, value ->
                            SelectionItem(value.label, index)
                        },
                        onValueChanged = { index, _ -> viewModel.setColorSpec(index) },
                    )
                },
                {
                    BasicListItem(
                        leadingImageVector = Icons.Outlined.Colorize,
                        headlineText = "自定义种子色",
                        supportingText = "#${prefs.seedColor.ifBlank { "6650A4" }}",
                        onClick = {
                            if (prefs.materialYou) viewModel.setMaterialYou(false)
                            viewModel.setThemeType(ThemeType.Custom)
                            onOpenCustomColor()
                        },
                    )
                },
            ),
        )

        SegmentedPreferenceGroup(
            title = "界面与图标",
            items = listOf(
                {
                    DropdownListItem(
                        value = prefs.uiStyle,
                        leadingImageVector = Icons.Rounded.DesignServices,
                        headlineText = "界面风格",
                        selections = listOf(
                            SelectionItem("MD3E", UiStyle.MD3),
                            SelectionItem("miuix", UiStyle.MIUIX),
                        ),
                        onValueChanged = { _, value -> viewModel.setUiStyle(value) },
                    )
                },
                {
                    BasicListItem(
                        leadingImageVector = Icons.Outlined.Image,
                        headlineText = stringResource(R.string.app_icon),
                        supportingText = stringResource(viewModel.launcherIcon.labelRes),
                        trailingContent = {
                            LauncherIconImage(Modifier.size(36.dp), viewModel.launcherIcon)
                        },
                        onClick = onOpenLauncherIcon,
                    )
                },
            ),
        )

        PreferenceGroup("显示") {
            ScalePreference("字体大小", prefs.fontScale, viewModel::setFontScale)
            ScalePreference("界面缩放", prefs.contentScale, viewModel::setContentScale)
        }
        Spacer(Modifier.height(24.dp))
    }
}

@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
private fun KsuThemePreviewCard() {
    val configuration = LocalConfiguration.current
    val screenRatio = (configuration.screenWidthDp.toFloat() / configuration.screenHeightDp.toFloat())
        .coerceIn(0.45f, 0.62f)
    val colorScheme = MaterialTheme.colorScheme

    val previewWidth = (configuration.screenWidthDp * 0.42f).dp.coerceIn(156.dp, 210.dp)

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Surface(
            modifier = Modifier
                .width(previewWidth)
                .aspectRatio(screenRatio),
            color = colorScheme.surfaceContainer,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, color = colorScheme.outlineVariant),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .height(44.dp)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = stringResource(id = R.string.app_name),
                        style = MaterialTheme.typography.labelLarge,
                        color = colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                }

                BoxWithConstraints(modifier = Modifier.weight(1f)) {
                    val showInfoCard = maxHeight >= 72.dp
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            color = colorScheme.secondaryContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp),
                            shape = RoundedCornerShape(10.dp),
                            content = {},
                        )
                        if (showInfoCard) {
                            Surface(
                                color = colorScheme.surfaceBright,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                content = {},
                            )
                        }
                    }
                }

                Surface(
                    color = colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .height(38.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Home,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KsuColorSwatchButton(
    palette: SwatchPalette?,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val haptic = rememberHapticClick(onClick = onClick)
    val resolvedPalette = palette ?: if (isSelected) MaterialTheme.colorScheme.toSwatchPalette() else null
    val rawContainer = resolvedPalette?.surfaceContainer ?: MaterialTheme.colorScheme.surfaceContainer
    val containerColor = if (rawContainer == Color.Black) MaterialTheme.colorScheme.surfaceBright else rawContainer
    val contentAlpha by animateFloatAsState(targetValue = if (resolvedPalette != null) 1f else 0f, label = "swatchAlpha")
    val selectedProgress by animateFloatAsState(targetValue = if (isSelected) 1f else 0f, label = "swatchSelected")
    val showCheck by remember { derivedStateOf { selectedProgress > 0f } }

    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(containerColor)
            .clickable(onClick = haptic),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val colors = resolvedPalette ?: return@Canvas
            if (contentAlpha <= 0f) return@Canvas

            val arcSize = 48.dp.toPx()
            val arcOffset = Offset((size.width - arcSize) / 2f, (size.height - arcSize) / 2f)
            val arcDim = Size(arcSize, arcSize)
            drawArc(
                color = colors.primaryContainer,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = arcOffset,
                size = arcDim,
                alpha = contentAlpha,
            )
            drawArc(
                color = colors.tertiaryContainer,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = arcOffset,
                size = arcDim,
                alpha = contentAlpha,
            )

            val progress = selectedProgress.coerceIn(0f, 1f)
            val outerScale = 1f + 0.1f * progress

            val unselectedAlpha = (1f - progress) * contentAlpha
            if (unselectedAlpha > 0f) {
                val unselectedScale = outerScale * (0.8f + 0.2f * (1f - progress))
                drawCircle(
                    color = colors.primary,
                    radius = 10.dp.toPx() * unselectedScale,
                    alpha = unselectedAlpha,
                )
            }

            val selectedAlpha = progress * contentAlpha
            if (selectedAlpha > 0f) {
                val selectedScale = outerScale * (0.8f + 0.2f * progress)
                drawCircle(
                    color = colors.primary,
                    radius = 27.dp.toPx() * selectedScale,
                    style = Stroke(width = 2.dp.toPx() * selectedScale),
                    alpha = selectedAlpha,
                )
                drawCircle(
                    color = colors.primary,
                    radius = 12.dp.toPx() * selectedScale,
                    alpha = selectedAlpha,
                )
            }
        }

        if (resolvedPalette != null && showCheck) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = resolvedPalette.onPrimary,
                modifier = Modifier
                    .size(16.dp)
                    .graphicsLayer {
                        val progress = selectedProgress.coerceIn(0f, 1f)
                        val s = (1f + 0.1f * progress) * (0.8f + 0.2f * progress)
                        scaleX = s
                        scaleY = s
                        alpha = progress * contentAlpha
                    },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun KsuThemeModeToggleBar(
    selected: KsuThemeModeOption,
    onSelect: (KsuThemeModeOption) -> Unit,
) {
    val options = KsuThemeModeOption.entries
    val haptic = rememberHapticClick {}
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        options.forEachIndexed { index, option ->
            val isSelected = selected == option
            val shapes = when (index) {
                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
            }
            ToggleButton(
                checked = isSelected,
                onCheckedChange = {
                    if (it) {
                        haptic()
                        onSelect(option)
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .semantics { role = Role.RadioButton },
                shapes = shapes,
                colors = ToggleButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceBright,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceBright.copy(alpha = 0.38f),
                    disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                    checkedContainerColor = MaterialTheme.colorScheme.primary,
                    checkedContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = option.icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun MiuixThemeModePreviewRow(
    isDark: Boolean,
    pureBlack: Boolean,
    onSelectDark: (Boolean) -> Unit,
) {
    val selectLight = rememberHapticClick { onSelectDark(false) }
    val selectDark = rememberHapticClick { onSelectDark(true) }
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .selectableGroup()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MiuixThemeModePreview(
                title = "浅色",
                dark = false,
                pureBlack = false,
                selected = !isDark,
                onClick = selectLight,
                modifier = Modifier.weight(1f),
            )
            MiuixThemeModePreview(
                title = "深色",
                dark = true,
                pureBlack = pureBlack,
                selected = isDark,
                onClick = selectDark,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun MiuixThemeModePreview(
    title: String,
    dark: Boolean,
    pureBlack: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor = if (selected) MiuixTheme.colorScheme.primary else Color.Transparent
    val labelColor = if (selected) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurfaceVariantSummary
    val bgColor = when {
        !dark -> Color(0xFFF7F7F7)
        pureBlack -> Color(0xFF000000)
        else -> Color(0xFF141816)
    }
    val topCardColor = if (dark) MiuixTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    else MiuixTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
    val cardColor = if (dark) Color(0xFF202523) else Color(0xFFECEFEF)
    val barColor = if (dark) Color(0xFF8B9490) else Color(0xFF4A524E)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.95f)
                .squircleClip(20.dp)
                .background(bgColor)
                .squircleBorder(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) borderColor else MiuixTheme.colorScheme.outline.copy(alpha = 0.25f),
                    cornerRadius = 20.dp,
                )
                .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
                .padding(14.dp),
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val r = CornerRadius(12.dp.toPx())
                val gap = 10.dp.toPx()
                val h = (size.height - gap) / 2f
                drawRoundRect(topCardColor, Offset.Zero, Size(size.width, h), r)
                drawRoundRect(barColor, Offset(12.dp.toPx(), h * 0.34f), Size(size.width * 0.56f, 5.dp.toPx()), CornerRadius(3.dp.toPx()))
                drawRoundRect(barColor.copy(alpha = 0.55f), Offset(12.dp.toPx(), h * 0.62f), Size(size.width * 0.36f, 4.dp.toPx()), CornerRadius(3.dp.toPx()))
                drawRoundRect(cardColor, Offset(0f, h + gap), Size(size.width, h), r)
                drawRoundRect(barColor, Offset(12.dp.toPx(), h + gap + h * 0.34f), Size(size.width * 0.62f, 5.dp.toPx()), CornerRadius(3.dp.toPx()))
                drawRoundRect(barColor.copy(alpha = 0.55f), Offset(12.dp.toPx(), h + gap + h * 0.62f), Size(size.width * 0.42f, 4.dp.toPx()), CornerRadius(3.dp.toPx()))
            }
        }
        Text(
            text = title,
            color = labelColor,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ScalePreference(title: String, value: Float, onCommit: (Float) -> Unit) {
    var draft by remember(value) { mutableFloatStateOf(value) }
    val miuix = isMiuix()
    val reset = rememberHapticClick { draft = 1f; onCommit(1f) }
    val percent = "${(draft * 100).roundToInt()}%"
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = if (miuix) MiuixTheme.textStyles.headline1 else MaterialTheme.typography.titleMedium,
                color = if (miuix) MiuixTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = percent,
                    style = if (miuix) MiuixTheme.textStyles.body2 else MaterialTheme.typography.bodyMedium,
                    color = if (miuix) MiuixTheme.colorScheme.onSurfaceVariantSummary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if ((draft * 100).roundToInt() != 100) {
                    TextButton(onClick = reset) { Text("重置") }
                }
            }
        }
        if (miuix) {
            top.yukonga.miuix.kmp.basic.Slider(
                value = draft,
                onValueChange = { draft = it },
                valueRange = 0.8f..1.3f,
                onValueChangeFinished = { onCommit(draft) },
                hapticEffect = top.yukonga.miuix.kmp.basic.SliderDefaults.SliderHapticEffect.None,
            )
        } else {
            androidx.compose.material3.Slider(
                value = draft,
                onValueChange = { draft = it },
                valueRange = 0.8f..1.3f,
                onValueChangeFinished = { onCommit(draft) },
            )
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
