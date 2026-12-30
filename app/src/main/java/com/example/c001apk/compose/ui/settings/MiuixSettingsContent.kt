package com.example.c001apk.compose.ui.settings

import android.os.Build
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.BuildConfig
import com.example.c001apk.compose.FollowType
import com.example.c001apk.compose.ThemeMode
import com.example.c001apk.compose.UiStyle
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.component.settings.PreferenceGroup
import com.example.c001apk.compose.ui.main.CustomNavItem
import top.yukonga.miuix.kmp.theme.MiuixTheme

internal data class SettingsHubSummaries(
    val appearance: String,
    val navigation: String,
    val browsing: String,
    val interaction: String,
    val advanced: String,
    val about: String,
)

@Composable
internal fun rememberSettingsHubSummaries(cacheSize: String): SettingsHubSummaries {
    val prefs = LocalUserPreferences.current
    val styleName = when {
        prefs.uiStyle == UiStyle.MD3 -> "MD3E"
        prefs.miuixClassicStyle -> "Miuix OS3"
        else -> "Miuix OS4"
    }
    val modeName = when (prefs.themeMode) {
        ThemeMode.ALWAYS_ON -> if (prefs.pureBlack) "纯黑" else "深色"
        ThemeMode.ALWAYS_OFF -> "浅色"
        else -> if (prefs.pureBlack) "跟随系统 · 纯黑" else "跟随系统"
    }
    val pinned = CustomNavItem.parseNavBarItems(prefs.navBarItems)
    val navSummary = if (pinned.isEmpty()) "仅首页与我的" else "已固定：${pinned.joinToString("、") { it.label }}"
    val qualityName = when (prefs.imageQuality) {
        1 -> "原图"
        2 -> "普清"
        else -> "网络自适应"
    }
    val followName = when (prefs.followType) {
        FollowType.USER -> "好友"
        FollowType.TOPIC -> "话题"
        FollowType.PRODUCT -> "数码"
        FollowType.APP -> "应用"
        else -> "全部"
    }
    val interactionSummary = buildList {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            add("预测性返回${if (prefs.predictiveBack) "开" else "关"}")
        }
        add("触感${if (prefs.hapticFeedback) "开" else "关"}")
    }.joinToString(" · ")
    return SettingsHubSummaries(
        appearance = "$styleName · $modeName",
        navigation = navSummary,
        browsing = "$qualityName · 关注$followName",
        interaction = interactionSummary,
        advanced = "缓存 $cacheSize · 设备参数与更新",
        about = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
    )
}

@Composable
internal fun MiuixSettingsContent(
    summaries: SettingsHubSummaries,
    onThemeSettings: () -> Unit,
    onNavLayout: () -> Unit,
    onBrowsing: () -> Unit,
    onInteraction: () -> Unit,
    onAdvanced: () -> Unit,
    onAbout: () -> Unit,
) {
    PreferenceGroup("个性化") {
        PreferenceLink(
            title = "外观与显示",
            summary = summaries.appearance,
            icon = Icons.Outlined.Palette,
            onClick = onThemeSettings,
        )
        PreferenceLink(
            title = "导航与底栏",
            summary = summaries.navigation,
            icon = Icons.Outlined.DashboardCustomize,
            onClick = onNavLayout,
        )
    }
    PreferenceGroup("功能与系统") {
        PreferenceLink(
            title = "浏览与过滤",
            summary = summaries.browsing,
            icon = Icons.Outlined.Tune,
            onClick = onBrowsing,
        )
        PreferenceLink(
            title = "交互与触感",
            summary = summaries.interaction,
            icon = Icons.Outlined.TouchApp,
            onClick = onInteraction,
        )
        PreferenceLink(
            title = "数据与高级",
            summary = summaries.advanced,
            icon = Icons.Outlined.Storage,
            onClick = onAdvanced,
        )
        PreferenceLink(
            title = "关于",
            summary = summaries.about,
            icon = Icons.Outlined.Info,
            onClick = onAbout,
        )
    }
    Spacer(Modifier.height(24.dp))
}

@Composable
internal fun PreferenceLink(
    title: String,
    summary: String? = null,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
) {
    top.yukonga.miuix.kmp.preference.ArrowPreference(
        title = title,
        summary = summary,
        startAction = icon?.let {
            {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 12.dp).size(22.dp),
                    tint = MiuixTheme.colorScheme.primary,
                )
            }
        },
        onClick = onClick,
        endActions = { trailing?.invoke() },
    )
}
