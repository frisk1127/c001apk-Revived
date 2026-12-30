package com.example.c001apk.compose.ui.settings

import com.example.c001apk.compose.ui.component.design.pageScroll
import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Tune
import com.example.c001apk.compose.ui.component.design.AlertDialog
import androidx.compose.material3.CardDefaults
import com.example.c001apk.compose.ui.component.design.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import com.example.c001apk.compose.ui.component.design.OutlinedTextField
import com.example.c001apk.compose.ui.component.design.RadioButton
import com.example.c001apk.compose.ui.component.design.Scaffold
import com.example.c001apk.compose.ui.component.design.Slider
import com.example.c001apk.compose.ui.component.design.Text
import com.example.c001apk.compose.ui.component.design.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import top.yukonga.miuix.kmp.squircle.squircleClip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.c001apk.compose.BuildConfig
import com.example.c001apk.compose.FollowType
import com.example.c001apk.compose.R
import com.example.c001apk.compose.ThemeMode
import com.example.c001apk.compose.ThemeType
import com.example.c001apk.compose.constant.Constants.URL_SOURCE_CODE
import com.example.c001apk.compose.constant.Constants.URL_SOURCE_CODE_FORK
import com.example.c001apk.compose.logic.model.HapticStrength
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.blacklist.BlackListType
import com.example.c001apk.compose.ui.component.HtmlText
import com.example.c001apk.compose.ui.component.LauncherIconImage
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.component.icons.Swatch
import com.example.c001apk.compose.ui.component.settings.BasicListItem
import com.example.c001apk.compose.ui.component.settings.DropdownListItem
import com.example.c001apk.compose.ui.component.settings.SelectionItem
import com.example.c001apk.compose.ui.component.settings.StateDropdownListItem
import com.example.c001apk.compose.ui.component.settings.SwitchListItem
import com.example.c001apk.compose.ui.component.settings.PreferenceTopBar
import com.example.c001apk.compose.ui.theme.isMiuix
import androidx.compose.ui.input.nestedscroll.nestedScroll
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import com.example.c001apk.compose.util.CacheDataManager.clearAllCache
import com.example.c001apk.compose.util.CacheDataManager.getTotalCacheSize
import com.example.c001apk.compose.util.TokenDeviceUtils.encode
import com.example.c001apk.compose.util.Utils.randomMacAddress
import com.example.c001apk.compose.util.openInBrowser
import com.example.c001apk.compose.util.makeToast
import com.example.c001apk.compose.ui.theme.PaletteStyle
import java.util.Formatter

/**
 * Created by bggRGjQaUbCoE on 2024/5/30
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
    onBack: (() -> Unit)? = null,
    onAboutClick: () -> Unit,
    onThemeSettingsClick: () -> Unit,
    onBrowsingSettingsClick: () -> Unit,
    onInteractionSettingsClick: () -> Unit,
    onAdvancedSettingsClick: () -> Unit,
) {
    val prefs = LocalUserPreferences.current
    val miuix = isMiuix()
    val headerBehavior = MiuixScrollBehavior()
    val rememberScrollState = rememberScrollState()
    val context = LocalContext.current
    var showNavLayoutEditor by rememberSaveable { mutableStateOf(false) }
    var cacheSize by remember(context) { mutableStateOf(getTotalCacheSize(context)) }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(lifecycleOwner, context) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                cacheSize = getTotalCacheSize(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val summaries = rememberSettingsHubSummaries(cacheSize)
    val md3ScrollBehavior = androidx.compose.material3.TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.fillMaxSize()
            .nestedScroll(if (miuix) headerBehavior.nestedScrollConnection else md3ScrollBehavior.nestedScrollConnection),
        topBar = {
            PreferenceTopBar(
                title = "设置",
                scrollBehavior = headerBehavior,
                onBack = onBack,
                md3ScrollBehavior = md3ScrollBehavior,
            )
        },
    ) { paddingValues ->
        com.example.c001apk.compose.ui.component.design.ReportHeaderScroll(rememberScrollState.value > 0)
        Column(
            Modifier
                .fillMaxSize()
                .pageScroll(rememberScrollState, paddingValues),
        ) {
            if (miuix) {
                MiuixSettingsContent(
                    summaries = summaries,
                    onThemeSettings = onThemeSettingsClick,
                    onNavLayout = { showNavLayoutEditor = true },
                    onBrowsing = onBrowsingSettingsClick,
                    onInteraction = onInteractionSettingsClick,
                    onAdvanced = onAdvancedSettingsClick,
                    onAbout = onAboutClick,
                )
            } else {
                com.example.c001apk.compose.ui.component.settings.SegmentedPreferenceGroup(
                    title = "个性化",
                    items = listOf(
                        {
                            BasicListItem(
                                leadingImageVector = Icons.Outlined.Palette,
                                headlineText = "外观与显示",
                                supportingText = summaries.appearance,
                                onClick = onThemeSettingsClick,
                            )
                        },
                        {
                            BasicListItem(
                                leadingImageVector = Icons.Outlined.DashboardCustomize,
                                headlineText = "导航与底栏",
                                supportingText = summaries.navigation,
                                onClick = { showNavLayoutEditor = true },
                            )
                        },
                    ),
                )

                com.example.c001apk.compose.ui.component.settings.SegmentedPreferenceGroup(
                    title = "功能与系统",
                    items = listOf(
                        {
                            BasicListItem(
                                leadingImageVector = Icons.Outlined.Tune,
                                headlineText = "浏览与过滤",
                                supportingText = summaries.browsing,
                                onClick = onBrowsingSettingsClick,
                            )
                        },
                        {
                            BasicListItem(
                                leadingImageVector = Icons.Outlined.TouchApp,
                                headlineText = "交互与触感",
                                supportingText = summaries.interaction,
                                onClick = onInteractionSettingsClick,
                            )
                        },
                        {
                            BasicListItem(
                                leadingImageVector = Icons.Outlined.Storage,
                                headlineText = "数据与高级",
                                supportingText = summaries.advanced,
                                onClick = onAdvancedSettingsClick,
                            )
                        },
                        {
                            BasicListItem(
                                leadingImageVector = Icons.Outlined.Info,
                                headlineText = "关于",
                                supportingText = summaries.about,
                                onClick = onAboutClick,
                            )
                        },
                    ),
                )
                androidx.compose.foundation.layout.Spacer(Modifier.padding(bottom = 24.dp))
            }
        }

        if (showNavLayoutEditor) {
            com.example.c001apk.compose.ui.main.NavLayoutEditorSheet(
                currentRaw = prefs.navBarItems,
                onConfirm = { encoded ->
                    viewModel.setNavBarItems(encoded)
                    showNavLayoutEditor = false
                },
                onDismiss = { showNavLayoutEditor = false },
            )
        }
    }
}

@Composable
fun CleanCacheDialog(
    cacheSize: String,
    onDismiss: () -> Unit,
    onClean: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { onDismiss() },
        dismissButton = {
            TextButton(
                onClick = {
                    onDismiss()
                }) {
                Text(text = stringResource(id = android.R.string.cancel))
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onDismiss()
                    onClean()
                }
            ) {
                Text(text = stringResource(id = android.R.string.ok))
            }
        },
        text = {
            Text(text = "当前缓存大小: " + cacheSize)
        },
        title = {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = "清理缓存",
                textAlign = TextAlign.Center
            )
        }
    )
}

@Composable
fun ListItemDialog(
    title: String,
    list: List<String>,
    selected: Int,
    onDismiss: () -> Unit,
    hapticStrengthForIndex: ((Int) -> HapticStrength)? = null,
    setData: (Int) -> Unit
) {
    AlertDialog(
        onDismissRequest = { onDismiss() },
        confirmButton = {},
        title = {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = title,
                textAlign = TextAlign.Center
            )
        },
        text = {
            LazyColumn {
                itemsIndexed(list) { index, title ->
                    ListItemDialogItem(
                        title = title,
                        selected = selected == index,
                        hapticStrength = hapticStrengthForIndex?.invoke(index),
                    ) {
                        setData(index)
                    }
                }
            }
        },
    )
}

@Composable
fun ListItemDialogItem(
    title: String,
    selected: Boolean,
    hapticStrength: HapticStrength? = null,
    onClick: () -> Unit
) {
    val hapticClick = rememberHapticClick(strength = hapticStrength) {
        onClick()
    }
    if (isMiuix()) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.ui.platform.LocalHapticFeedback provides com.example.c001apk.compose.ui.component.design.NoNativeHaptics
        ) {
            top.yukonga.miuix.kmp.basic.BasicComponent(
                title = title,
                modifier = Modifier
                    .squircleClip(12.dp)
                    .semantics { this.selected = selected; role = androidx.compose.ui.semantics.Role.RadioButton },
                onClick = hapticClick,
                endActions = { com.example.c001apk.compose.ui.component.design.ChoiceIndicator(selected) },
            )
        }
        return
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { hapticClick() }
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = { hapticClick() })
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 8.dp),
            text = title,
        )
    }
}

@Composable
fun EditTextDialog(
    data: String,
    title: String,
    onDismiss: () -> Unit,
    setData: (String) -> Unit,
    hint: String? = null,
    maxLength: Int? = null,
) {
    var text by rememberSaveable(stateSaver = androidx.compose.ui.text.input.TextFieldValue.Saver) {
        mutableStateOf(
            TextFieldValue(
                text = data,
                selection = TextRange(data.length)
            )
        )
    }
    val focusRequest = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        try {
            focusRequest.requestFocus()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    AlertDialog(
        onDismissRequest = { onDismiss() },
        dismissButton = {
            TextButton(
                onClick = {
                    onDismiss()
                }) {
                Text(text = stringResource(id = android.R.string.cancel))
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onDismiss()
                    setData(text.text)
                }) {
                Text(text = stringResource(id = android.R.string.ok))
            }
        },
        title = {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = title,
                textAlign = TextAlign.Center
            )
        },
        text = {
            OutlinedTextField(
                modifier = Modifier.focusRequester(focusRequest),
                value = text,
                onValueChange = {
                    if (maxLength != null) {
                        if (it.text.matches(Regex("^[0-9a-fA-F]{0,6}$")))
                            text = it
                    } else {
                        text = it
                    }
                },
                placeholderText = hint
            )
        },
    )
}

@Composable
fun SliderDialog(
    data: Float,
    title: String,
    hint: String,
    onDismiss: () -> Unit,
    setData: (Float) -> Unit
) {
    var progress by rememberSaveable { mutableFloatStateOf(data) }
    AlertDialog(
        onDismissRequest = {
            onDismiss()
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onDismiss()
                    setData(1.0f)
                }) {
                Text(text = stringResource(id = R.string.menu_reset))
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onDismiss()
                    setData(progress)
                }) {
                Text(text = stringResource(id = android.R.string.ok))
            }
        },
        title = {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = title,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                Modifier.fillMaxWidth()
            ) {
                Slider(
                    value = progress,
                    onValueChange = {
                        progress = it
                    },
                    valueRange = 0.8f..1.3f
                )
                Text(
                    text = "$hint: ${Formatter().format("%.2f", progress)}",
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 15.sp * progress,
                    textAlign = TextAlign.Center
                )
            }
        }
    )
}

@Composable
fun AboutDialog(onDismiss: () -> Unit) {
    if (isMiuix()) {
        MiuixAboutDialog(onDismiss)
        return
    }
    val context = LocalContext.current
    Dialog(onDismissRequest = { onDismiss() }) {
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.elevatedCardColors()
                .copy(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                LauncherIconImage(Modifier.size(40.dp))

                Spacer(modifier = Modifier.width(12.dp))

                Column {

                    Text(
                        stringResource(id = R.string.app_name),
                        style = MaterialTheme.typography.titleSmall,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "${BuildConfig.VERSION_NAME}(${BuildConfig.VERSION_CODE})",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    HtmlText(
                        html = stringResource(
                            id = R.string.about_source_code,
                            "<b><a href=\"${URL_SOURCE_CODE}\">GitHub</a></b>"
                        )
                    )
                    HtmlText(
                        html = stringResource(
                            id = R.string.about_source_code_fork,
                            "<b><a href=\"${URL_SOURCE_CODE_FORK}\">GitHub</a></b>"
                        )
                    )
                }
            }
        }
    }
}

internal fun themeTypeLabelRes(themeType: ThemeType): Int = when (themeType) {
    ThemeType.Default -> R.string.theme_type_default
    ThemeType.Red -> R.string.theme_type_red
    ThemeType.Pink -> R.string.theme_type_pink
    ThemeType.Purple -> R.string.theme_type_purple
    ThemeType.Indigo -> R.string.theme_type_indigo
    ThemeType.Blue -> R.string.theme_type_blue
    ThemeType.LightBlue -> R.string.theme_type_light_blue
    ThemeType.Cyan -> R.string.theme_type_cyan
    ThemeType.Teal -> R.string.theme_type_teal
    ThemeType.Green -> R.string.theme_type_green
    ThemeType.LightGreen -> R.string.theme_type_light_green
    ThemeType.Lime -> R.string.theme_type_lime
    ThemeType.Yellow -> R.string.theme_type_yellow
    ThemeType.Amber -> R.string.theme_type_amber
    ThemeType.Orange -> R.string.theme_type_orange
    ThemeType.DeepOrange -> R.string.theme_type_deep_orange
    ThemeType.Brown -> R.string.theme_type_brown
    ThemeType.BlueGrey -> R.string.theme_type_blue_grey
    ThemeType.Sakura -> R.string.theme_type_sakura
    ThemeType.Custom -> R.string.theme_type_custom
    ThemeType.UNRECOGNIZED -> R.string.theme_type_default
}

internal fun paletteStyleLabelRes(style: PaletteStyle): Int = when (style) {
    PaletteStyle.TonalSpot -> R.string.palette_style_tonal_spot
    PaletteStyle.Neutral -> R.string.palette_style_neutral
    PaletteStyle.Vibrant -> R.string.palette_style_vibrant
    PaletteStyle.Expressive -> R.string.palette_style_expressive
    PaletteStyle.Rainbow -> R.string.palette_style_rainbow
    PaletteStyle.FruitSalad -> R.string.palette_style_fruit_salad
    PaletteStyle.Monochrome -> R.string.palette_style_monochrome
    PaletteStyle.Fidelity -> R.string.palette_style_fidelity
    PaletteStyle.Content -> R.string.palette_style_content
}
