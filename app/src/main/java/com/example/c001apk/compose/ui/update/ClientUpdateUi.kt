package com.example.c001apk.compose.ui.update

import android.widget.TextView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.c001apk.compose.BuildConfig
import com.example.c001apk.compose.constant.Constants.URL_RELEASES
import com.example.c001apk.compose.constant.Constants.URL_TELEGRAM_CHANNEL
import com.example.c001apk.compose.constant.Constants.URL_TELEGRAM_CI_CHANNEL
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.component.design.AlertDialog
import com.example.c001apk.compose.ui.component.design.HorizontalDivider
import com.example.c001apk.compose.ui.component.design.Icon
import com.example.c001apk.compose.ui.component.design.Text
import com.example.c001apk.compose.ui.component.design.TextButton
import com.example.c001apk.compose.ui.component.design.contentPress
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.component.settings.BasicListItem
import com.example.c001apk.compose.ui.component.settings.SwitchListItem
import com.example.c001apk.compose.ui.theme.isMiuix
import com.example.c001apk.compose.util.openInBrowser
import io.noties.markwon.Markwon
import io.noties.markwon.ext.tables.TableAwareMovementMethod
import io.noties.markwon.ext.tables.TablePlugin
import io.noties.markwon.movement.MovementMethodPlugin
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme

fun aboutClientUpdateItems(): List<@Composable () -> Unit> = listOf(
    {
        val updates = LocalClientUpdates.current
        val betaChannel = LocalUserPreferences.current.clientUpdateBetaChannel
        val title = if (updates?.checking == true) "正在检查更新…" else "检查更新"
        val check = rememberHapticClick { updates?.check() }
        BasicListItem(
            headlineText = title,
            supportingText = if (betaChannel) "通过 GitHub Releases 获取正式版与 CI 测试版" else "通过 GitHub Releases 获取正式版",
            leadingImageVector = Icons.Outlined.SystemUpdate,
            onClick = if (updates != null && !updates.checking) check else null,
        )
    },
    {
        val updates = LocalClientUpdates.current
        val prefs = LocalUserPreferences.current
        val automatic = prefs.autoCheckClientUpdate
        val betaChannel = prefs.clientUpdateBetaChannel
        SwitchListItem(
            value = automatic,
            headlineText = "自动检查客户端更新",
            supportingText = if (betaChannel) "启动时检查正式版与每次 CI 构建" else "启动时检查 GitHub 正式版",
            leadingImageVector = Icons.Outlined.SystemUpdate,
            onValueChanged = { updates?.setAutomatic(it) },
        )
    },
    {
        val updates = LocalClientUpdates.current
        val betaChannel = LocalUserPreferences.current.clientUpdateBetaChannel
        SwitchListItem(
            value = betaChannel,
            headlineText = "测试通道（CI 测试版）",
            supportingText = "开启后接收 GitHub Pre-release 与每次 CI 构建更新",
            leadingImageVector = Icons.Outlined.Science,
            onValueChanged = { updates?.setBetaChannel(it) },
        )
    },
    {
        val context = LocalContext.current
        val channel = rememberHapticClick { context.openInBrowser(URL_TELEGRAM_CHANNEL) }
        BasicListItem(
            headlineText = "Telegram 频道",
            supportingText = "@c001apk_revived · 版本更新与项目消息",
            leadingImageVector = Icons.AutoMirrored.Outlined.Send,
            onClick = channel,
        )
    },
)

@Composable
fun AboutClientUpdates() {
    val context = LocalContext.current
    val updates = LocalClientUpdates.current
    val prefs = LocalUserPreferences.current
    val automatic = prefs.autoCheckClientUpdate
    val betaChannel = prefs.clientUpdateBetaChannel
    val title = if (updates?.checking == true) "正在检查更新…" else "检查更新"
    val checkSummary = if (betaChannel) "通过 GitHub Releases 获取正式版与 CI 测试版" else "通过 GitHub Releases 获取正式版"
    val autoSummary = if (betaChannel) "启动时检查正式版与每次 CI 构建" else "启动时检查 GitHub 正式版"
    val check = rememberHapticClick { updates?.check() }
    val channel = rememberHapticClick { context.openInBrowser(URL_TELEGRAM_CHANNEL) }
    if (isMiuix()) {
        val autoSwitchHaptics = com.example.c001apk.compose.ui.component.rememberSwitchHapticController()
        val betaSwitchHaptics = com.example.c001apk.compose.ui.component.rememberSwitchHapticController()
        ArrowPreference(title = title, summary = checkSummary,
            enabled = updates != null && !updates.checking, onClick = check)
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.ui.platform.LocalHapticFeedback provides autoSwitchHaptics.hapticFeedback,
        ) {
            SwitchPreference(title = "自动检查客户端更新", summary = autoSummary,
                checked = automatic, enabled = updates != null,
                onCheckedChange = {
                    autoSwitchHaptics.triggerIfNotHandledBySwitch()
                    updates?.setAutomatic(it)
                })
        }
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.ui.platform.LocalHapticFeedback provides betaSwitchHaptics.hapticFeedback,
        ) {
            SwitchPreference(title = "测试通道（CI 测试版）", summary = "开启后接收 GitHub Pre-release 与每次 CI 构建更新",
                checked = betaChannel, enabled = updates != null,
                onCheckedChange = {
                    betaSwitchHaptics.triggerIfNotHandledBySwitch()
                    updates?.setBetaChannel(it)
                })
        }
        ArrowPreference(title = "Telegram 频道", summary = "@c001apk_revived · 版本更新与项目消息", onClick = channel)
    } else {
        BasicListItem(headlineText = title, supportingText = checkSummary,
            leadingImageVector = Icons.Outlined.SystemUpdate,
            onClick = if (updates != null && !updates.checking) check else null)
        SwitchListItem(value = automatic, headlineText = "自动检查客户端更新",
            supportingText = autoSummary, leadingImageVector = Icons.Outlined.SystemUpdate,
            onValueChanged = { updates?.setAutomatic(it) })
        SwitchListItem(value = betaChannel, headlineText = "测试通道（CI 测试版）",
            supportingText = "开启后接收 GitHub Pre-release 与每次 CI 构建更新", leadingImageVector = Icons.Outlined.Science,
            onValueChanged = { updates?.setBetaChannel(it) })
        BasicListItem(headlineText = "Telegram 频道", supportingText = "@c001apk_revived · 版本更新与项目消息",
            leadingImageVector = Icons.AutoMirrored.Outlined.Send, onClick = channel)
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ClientUpdateDialog(viewModel: ClientUpdateViewModel) {
    val notice = viewModel.notice ?: return
    val context = LocalContext.current
    val release = notice.release
    val miuix = isMiuix()

    val dialogTitle = when {
        notice.error != null -> "检查更新失败"
        notice.hasUpdate && release?.isPrerelease == true -> "发现 CI 测试版"
        notice.hasUpdate -> "发现新版本"
        else -> "已是最新版本"
    }
    val dialogIcon: ImageVector = when {
        notice.error != null -> Icons.Outlined.ErrorOutline
        notice.hasUpdate && release?.isPrerelease == true -> Icons.Outlined.Science
        notice.hasUpdate -> Icons.Outlined.SystemUpdate
        else -> Icons.Outlined.CheckCircle
    }
    val remoteVersionText = release?.let {
        if (it.isPrerelease) "${it.commitSha.take(8).ifBlank { it.tag }} (${it.versionCode})"
        else it.tag
    }
    val channelBadge = release?.let { if (it.isPrerelease) "CI 测试版" else "正式版" }

    val openStableChannel = rememberHapticClick { context.openInBrowser(URL_TELEGRAM_CHANNEL) }
    val openCiChannel = rememberHapticClick { context.openInBrowser(URL_TELEGRAM_CI_CHANNEL) }
    val openGithub = rememberHapticClick { context.openInBrowser(release?.pageUrl ?: URL_RELEASES) }

    AlertDialog(
        onDismissRequest = viewModel::dismiss,
        modifier = Modifier.testTag("client-update-dialog"),
        icon = if (!miuix) ({
            Icon(
                imageVector = dialogIcon,
                contentDescription = null,
                tint = if (notice.error != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp),
            )
        }) else null,
        title = { Text(dialogTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                UpdateVersionSummaryCard(
                    miuix = miuix,
                    currentVersion = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                    remoteVersion = remoteVersionText,
                    channelBadge = channelBadge,
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    if (notice.error != null) {
                        Text(
                            text = notice.error,
                            style = if (miuix) MiuixTheme.textStyles.body2 else MaterialTheme.typography.bodyMedium,
                            color = if (miuix) MiuixTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else if (release != null) {
                        ReleaseNotes(release.notes)
                    }
                }

                if (!miuix) {
                    HorizontalDivider()
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    UpdateLinkChip(
                        label = "正式频道",
                        icon = Icons.AutoMirrored.Outlined.Send,
                        miuix = miuix,
                        onClick = openStableChannel,
                        modifier = Modifier.weight(1f).testTag("update-telegram-channel"),
                    )
                    UpdateLinkChip(
                        label = "CI 频道",
                        icon = Icons.Outlined.Science,
                        miuix = miuix,
                        onClick = openCiChannel,
                        modifier = Modifier.weight(1f).testTag("update-telegram-ci-channel"),
                    )
                    UpdateLinkChip(
                        label = "GitHub",
                        icon = Icons.Outlined.Code,
                        miuix = miuix,
                        onClick = openGithub,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        confirmButton = {
            val confirmAction: () -> Unit = {
                if (notice.error != null) {
                    viewModel.dismiss()
                    viewModel.check()
                } else {
                    if (notice.hasUpdate) context.openInBrowser(release?.apkUrl ?: release?.pageUrl ?: URL_RELEASES)
                    viewModel.dismiss()
                }
            }
            val confirmLabel = when {
                notice.error != null -> "重试"
                !notice.hasUpdate -> "知道了"
                release?.apkUrl != null -> "下载更新"
                else -> "查看发布页"
            }
            if (miuix) {
                TextButton(onClick = confirmAction) { Text(confirmLabel) }
            } else {
                androidx.compose.material3.Button(
                    onClick = confirmAction,
                    shapes = androidx.compose.material3.ButtonDefaults.shapes(),
                ) { Text(confirmLabel) }
            }
        },
        dismissButton = if (notice.hasUpdate || notice.error != null) ({
            TextButton(onClick = viewModel::dismiss) { Text(if (notice.hasUpdate) "稍后" else "关闭") }
        }) else null,
    )
}

@Composable
private fun UpdateVersionSummaryCard(
    miuix: Boolean,
    currentVersion: String,
    remoteVersion: String?,
    channelBadge: String?,
) {
    if (miuix) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .squircleClip(12.dp)
                .background(MiuixTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                top.yukonga.miuix.kmp.basic.Text(
                    text = "当前版本",
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
                top.yukonga.miuix.kmp.basic.Text(
                    text = currentVersion,
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (remoteVersion != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        top.yukonga.miuix.kmp.basic.Text(
                            text = "最新版本",
                            style = MiuixTheme.textStyles.footnote1,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        )
                        if (channelBadge != null) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MiuixTheme.colorScheme.tertiaryContainer)
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                top.yukonga.miuix.kmp.basic.Text(
                                    text = channelBadge,
                                    color = MiuixTheme.colorScheme.primary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                    top.yukonga.miuix.kmp.basic.Text(
                        text = remoteVersion,
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    } else {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "当前版本",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = currentVersion,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (remoteVersion != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "最新版本",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (channelBadge != null) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                ) {
                                    Text(
                                        text = channelBadge,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                        Text(
                            text = remoteVersion,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UpdateLinkChip(
    label: String,
    icon: ImageVector,
    miuix: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (miuix) {
        Box(
            modifier = modifier
                .height(36.dp)
                .squircleClip(10.dp)
                .background(MiuixTheme.colorScheme.secondaryContainer)
                .contentPress()
                .clickable(onClick = onClick)
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            top.yukonga.miuix.kmp.basic.Text(
                text = label,
                style = MiuixTheme.textStyles.footnote1,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    } else {
        Surface(
            onClick = onClick,
            modifier = modifier.height(36.dp),
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ReleaseNotes(markdown: String) {
    val context = LocalContext.current
    val preferences = LocalUserPreferences.current
    val color = (if (isMiuix()) MiuixTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface).toArgb()
    val linkColor = (if (isMiuix()) MiuixTheme.colorScheme.primary else MaterialTheme.colorScheme.primary).toArgb()
    val renderer = remember(context) {
        Markwon.builder(context).usePlugin(TablePlugin.create(context))
            .usePlugin(MovementMethodPlugin.create(TableAwareMovementMethod.create())).build()
    }
    val content = remember(renderer, markdown) { renderer.toMarkdown(markdown) }
    AndroidView(modifier = Modifier.fillMaxWidth(), factory = { TextView(it) }, update = { text ->
        text.setTextColor(color)
        text.setLinkTextColor(linkColor)
        text.textSize = 14f * preferences.fontScale * preferences.contentScale
        renderer.setParsedMarkdown(text, content)
    })
}
