package com.example.c001apk.compose.ui.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.InvertColors
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.c001apk.compose.BlurScope
import com.example.c001apk.compose.ThemeMode
import com.example.c001apk.compose.ThemeType
import com.example.c001apk.compose.UiStyle
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.component.design.MiuixSymbols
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
import com.example.c001apk.compose.ui.theme.isMiuix
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.squircle.squircleBorder
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.roundToInt

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun ThemeSettingsScreen(onBack: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    val prefs = LocalUserPreferences.current
    val miuix = isMiuix()
    val behavior = MiuixScrollBehavior()
    val md3ScrollBehavior = androidx.compose.material3.TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val scroll = rememberScrollState()
    var customColor by rememberSaveable { mutableStateOf(false) }
    val systemDark = isSystemInDarkTheme()
    val effectiveDark = when (prefs.themeMode) {
        ThemeMode.ALWAYS_ON -> true
        ThemeMode.ALWAYS_OFF -> false
        else -> systemDark
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("theme-settings-page")
            .nestedScroll(if (miuix) behavior.nestedScrollConnection else md3ScrollBehavior.nestedScrollConnection),
        topBar = { PreferenceTopBar("主题设置", behavior, onBack = onBack, md3ScrollBehavior = md3ScrollBehavior) },
    ) { padding ->
        ReportHeaderScroll(scroll.value > 0)
        Column(Modifier.fillMaxSize().pageScroll(scroll, padding)) {
            ThemeModePreviewRow(
                isDark = effectiveDark,
                pureBlack = prefs.pureBlack,
                miuix = miuix,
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
                                if (value == ThemeType.Custom) customColor = true
                                viewModel.setThemeType(value)
                            },
                        )
                    },
                    {
                        StateDropdownListItem(
                            isEnable = !prefs.materialYou,
                            value = prefs.paletteStyle,
                            headlineText = "色彩风格",
                            selections = PaletteStyle.entries.mapIndexed { index, value ->
                                SelectionItem(stringResource(paletteStyleLabelRes(value)), index)
                            },
                            onValueChanged = { index, _ -> viewModel.setPaletteStyle(index) },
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
                items = buildList {
                    add {
                        DropdownListItem(
                            value = prefs.uiStyle,
                            headlineText = "界面风格",
                            selections = listOf(
                                SelectionItem("MD3E", UiStyle.MD3),
                                SelectionItem("miuix", UiStyle.MIUIX),
                            ),
                            onValueChanged = { _, value -> viewModel.setUiStyle(value) },
                        )
                    }
                    if (miuix) {
                        add {
                            SwitchListItem(
                                value = prefs.blurEnabled,
                                leadingImageVector = Icons.Outlined.Palette,
                                headlineText = "模糊",
                                supportingText = "启用顶栏和底栏的模糊效果",
                                onValueChanged = viewModel::setBlurEnabled,
                            )
                        }
                        add {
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
                        }
                    }
                },
            )

            PreferenceGroup("显示") {
                ScalePreference("字体大小", prefs.fontScale, viewModel::setFontScale)
                ScalePreference("界面缩放", prefs.contentScale, viewModel::setContentScale)
            }
            Spacer(Modifier.height(24.dp))
        }
        if (customColor) EditTextDialog(
            title = "自定义主题颜色",
            hint = "6650A4",
            maxLength = 6,
            data = prefs.seedColor,
            onDismiss = { customColor = false },
            setData = viewModel::setSeedColor,
        )
    }
}

@Composable
private fun ThemeModePreviewRow(
    isDark: Boolean,
    pureBlack: Boolean,
    miuix: Boolean,
    onSelectDark: (Boolean) -> Unit,
) {
    val selectLight = rememberHapticClick { onSelectDark(false) }
    val selectDark = rememberHapticClick { onSelectDark(true) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup()
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ThemeModePreview(
            title = "浅色",
            dark = false,
            pureBlack = false,
            miuix = miuix,
            selected = !isDark,
            onClick = selectLight,
            modifier = Modifier.weight(1f),
        )
        ThemeModePreview(
            title = "深色",
            dark = true,
            pureBlack = pureBlack,
            miuix = miuix,
            selected = isDark,
            onClick = selectDark,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ThemeModePreview(
    title: String,
    dark: Boolean,
    pureBlack: Boolean,
    miuix: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = if (miuix) MiuixTheme.colorScheme.primary else MaterialTheme.colorScheme.primary
    val inactiveText = if (miuix) MiuixTheme.colorScheme.onSurfaceVariantSummary else MaterialTheme.colorScheme.onSurfaceVariant
    val borderColor = if (selected) accent else Color.Transparent
    val illustrationModifier = Modifier
        .fillMaxWidth()
        .then(
            if (miuix) Modifier.squircleBorder(3.dp, borderColor, 26.dp)
            else Modifier.border(3.dp, borderColor, RoundedCornerShape(26.dp))
        )
        .padding(6.dp)

    val previewContent: @Composable () -> Unit = {
        Column(Modifier.padding(bottom = 6.dp)) {
            ThemeModeIllustration(
                dark = dark,
                pureBlack = pureBlack,
                miuix = miuix,
                accent = accent,
                modifier = illustrationModifier,
            )
            Text(
                text = title,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                color = if (selected) accent else inactiveText,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
            )
        }
    }

    if (miuix) {
        Card(
            modifier = modifier.selectable(
                selected = selected,
                interactionSource = null,
                indication = null,
                role = Role.RadioButton,
                onClick = onClick,
            ),
            cornerRadius = 26.dp,
            insideMargin = PaddingValues(0.dp),
            colors = CardDefaults.defaultColors(color = Color.Transparent),
        ) {
            previewContent()
        }
    } else {
        androidx.compose.material3.Surface(
            modifier = modifier.selectable(
                selected = selected,
                interactionSource = null,
                indication = null,
                role = Role.RadioButton,
                onClick = onClick,
            ),
            shape = RoundedCornerShape(26.dp),
            color = Color.Transparent,
            content = previewContent,
        )
    }
}

@Composable
private fun ThemeModeIllustration(
    dark: Boolean,
    pureBlack: Boolean,
    miuix: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val background = when {
        dark && pureBlack -> Color(0xFF000000)
        dark -> Color(0xFF101413)
        else -> Color(0xFFF7F9F8)
    }
    val topPanelColor = if (dark) accent.copy(alpha = 0.24f) else accent.copy(alpha = 0.20f)
    val bottomPanelColor = if (dark) Color(0xFF1E2422) else Color(0xFFEBEEEC)
    val topLineColor = if (dark) Color(0xFFD5E6DF).copy(alpha = 0.72f) else Color(0xFF283631).copy(alpha = 0.65f)
    val bottomLineColor = if (dark) Color(0xFFC5CFCB).copy(alpha = 0.62f) else Color(0xFF3E4945).copy(alpha = 0.55f)

    Canvas(
        modifier = modifier
            .aspectRatio(1f)
            .then(if (miuix) Modifier.squircleClip(20.dp) else Modifier.clip(RoundedCornerShape(20.dp))),
    ) {
        drawRect(color = background)
        val unitX = size.width / 680f
        val unitY = size.height / 680f
        val cornerUnit = minOf(unitX, unitY)
        repeat(2) { panel ->
            val top = 148f + 208f * panel
            val containerColor = if (panel == 0) topPanelColor else bottomPanelColor
            val contentColor = if (panel == 0) topLineColor else bottomLineColor
            drawRoundRect(
                color = containerColor,
                topLeft = Offset(48f * unitX, top * unitY),
                size = Size(584f * unitX, 176f * unitY),
                cornerRadius = CornerRadius(44f * cornerUnit),
            )
            repeat(2) { line ->
                drawRoundRect(
                    color = contentColor,
                    topLeft = Offset(112f * unitX, (top + 52f + 48f * line) * unitY),
                    size = Size((if (line == 0) 460f else 312f) * unitX, 24f * unitY),
                    cornerRadius = CornerRadius(12f * cornerUnit),
                )
            }
        }
    }
}

@Composable
private fun ScalePreference(title: String, value: Float, onCommit: (Float) -> Unit) {
    var preview by remember(value) { mutableFloatStateOf(value) }
    if (isMiuix()) {
        top.yukonga.miuix.kmp.preference.SliderPreference(
            title = title, summary = "${(preview * 100).roundToInt()}%",
            value = preview, onValueChange = { preview = it }, valueRange = 0.8f..1.3f,
            onValueChangeFinished = { onCommit(preview) },
            modifier = Modifier.testTag("scale-$title"),
            endActions = {
                top.yukonga.miuix.kmp.basic.IconButton(onClick = { preview = 1f; onCommit(1f) }) {
                    top.yukonga.miuix.kmp.basic.Icon(MiuixSymbols.Reset, "重置$title")
                }
            },
            hapticEffect = top.yukonga.miuix.kmp.basic.SliderDefaults.SliderHapticEffect.None,
        )
    } else {
        BasicListItem(
            headlineText = title,
            supportingText = "${(preview * 100).roundToInt()}%",
            trailingContent = {
                TextButton(onClick = { preview = 1f; onCommit(1f) }) {
                    androidx.compose.material3.Text("重置")
                }
            },
        )
        androidx.compose.material3.Slider(
            value = preview,
            onValueChange = { preview = it },
            valueRange = 0.8f..1.3f,
            onValueChangeFinished = { onCommit(preview) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).testTag("scale-$title"),
        )
    }
}
