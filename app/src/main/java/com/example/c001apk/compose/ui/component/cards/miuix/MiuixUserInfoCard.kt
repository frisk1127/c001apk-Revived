package com.example.c001apk.compose.ui.component.cards.miuix

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.component.ImageView
import com.example.c001apk.compose.ui.component.CoilLoader
import com.example.c001apk.compose.ui.component.design.contentPress
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.ffflist.FFFListType
import com.example.c001apk.compose.util.DateUtils.fromToday
import com.example.c001apk.compose.util.copyText
import com.example.c001apk.compose.util.makeToast
import com.example.c001apk.compose.util.ImageShowUtil
import top.yukonga.miuix.kmp.basic.*
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun MiuixUserInfoCard(
    data: HomeFeedResponse.Data,
    onFollow: (String, Int) -> Unit,
    onPMUser: (String, String) -> Unit,
    onViewFFFList: (String, String) -> Unit,
    headerTopInset: Dp = 0.dp,
    externalCoverBackdrop: Boolean = false,
    onCoverHeightMeasured: ((Int) -> Unit)? = null,
) {
    val context = LocalContext.current
    val preferences = LocalUserPreferences.current
    val ownProfile = preferences.isLogin && data.uid == preferences.uid
    val isFollowed = data.isFollow == 1
    val hasCover = !data.cover.isNullOrBlank() || externalCoverBackdrop
    val titleColor = if (hasCover) Color.White else MiuixTheme.colorScheme.onSurface
    val metaColor = if (hasCover) Color.White.copy(alpha = .78f) else MiuixTheme.colorScheme.onSurfaceVariantSummary
    val bioColor = if (hasCover) Color.White.copy(alpha = .9f) else MiuixTheme.colorScheme.onSurface.copy(alpha = .86f)
    val badgeBg = if (hasCover) Color.White.copy(alpha = .14f) else MiuixTheme.colorScheme.secondaryContainer
    val badgeText = if (hasCover) Color.White else MiuixTheme.colorScheme.onSecondaryContainer
    var coverBounds by remember { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
    Column(Modifier.fillMaxWidth().testTag("miuix-user-profile")) {
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 180.dp + headerTopInset)
                .onGloballyPositioned { coverBounds = it.boundsInWindow() }
                .onSizeChanged { onCoverHeightMeasured?.invoke(it.height) }
                .then(
                    if (externalCoverBackdrop) Modifier
                    else Modifier.background(MiuixTheme.colorScheme.surfaceContainer)
                )
        ) {
            if (!externalCoverBackdrop && !data.cover.isNullOrBlank()) {
                CoilLoader(url = data.cover, modifier = Modifier.matchParentSize()
                    .testTag("miuix-user-cover").semantics { contentDescription = "查看主页背景图" }
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        ImageShowUtil.startBigImgViewSimple(context, listOf(data.cover.orEmpty()),
                            userAgent = preferences.userAgent, originBounds = coverBounds)
                    })
                Box(Modifier.matchParentSize().background(Brush.verticalGradient(
                    listOf(Color.Black.copy(alpha = .18f), Color.Black.copy(alpha = .64f))
                )))
            } else if (externalCoverBackdrop) {
                Box(
                    Modifier
                        .matchParentSize()
                        .testTag("miuix-user-cover")
                        .semantics { contentDescription = "查看主页背景图" }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            enabled = !data.cover.isNullOrBlank(),
                        ) {
                            ImageShowUtil.startBigImgViewSimple(
                                context,
                                listOf(data.cover.orEmpty()),
                                userAgent = preferences.userAgent,
                                originBounds = coverBounds,
                            )
                        }
                )
            }
            Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp,
                top = 20.dp + headerTopInset, bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    ImageView(url = data.userAvatar.orEmpty(), isRound = true, modifier = Modifier.size(64.dp))
                    if (!ownProfile) FlowRow(
                        Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ProfileCoverActionPill(
                            text = "私信",
                            primary = false,
                            onCover = hasCover,
                            onClick = rememberHapticClick {
                                if (preferences.isLogin) onPMUser(data.uid.orEmpty(), data.username.orEmpty())
                                else context.makeToast("请先登录")
                            },
                        )
                        ProfileCoverActionPill(
                            text = if (isFollowed) "已关注" else "关注",
                            primary = !isFollowed,
                            onCover = hasCover,
                            onClick = rememberHapticClick { onFollow(data.uid.orEmpty(), data.isFollow ?: 0) },
                        )
                    }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(data.username.orEmpty(), Modifier.weight(1f, fill = false).clickable(
                        interactionSource = remember { MutableInteractionSource() }, indication = null,
                        onClick = rememberHapticClick { context.copyText(data.username.orEmpty()) }),
                        style = MiuixTheme.textStyles.title3, color = titleColor,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Surface(shape = RoundedCornerShape(8.dp), color = badgeBg) {
                        Text("Lv.${data.level ?: 0}", Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MiuixTheme.textStyles.footnote2, color = badgeText,
                            maxLines = 1)
                    }
                }
                FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("UID: ${data.uid.orEmpty()}", Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() }, indication = null,
                        onClick = rememberHapticClick { context.copyText(data.uid.orEmpty()) }),
                        style = MiuixTheme.textStyles.footnote1, color = metaColor,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if ((data.logintime ?: 0) > 0) {
                        Text("${fromToday(data.logintime ?: 0)}活跃", style = MiuixTheme.textStyles.footnote1,
                            color = metaColor, maxLines = 1)
                    }
                }
                if (!data.bio.isNullOrBlank()) Text(data.bio, style = MiuixTheme.textStyles.body2,
                    color = bioColor)
            }
        }
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp)) {
            Card(Modifier.fillMaxWidth(), insideMargin = PaddingValues(0.dp)) {
                Row(Modifier.fillMaxWidth()) {
                    val values = listOf((data.feed?.id ?: 0).toString(), (data.beLikeNum ?: 0).toString(), (data.follow ?: 0).toString(), (data.fans ?: 0).toString())
                    listOf("动态", "获赞", "关注", "粉丝").forEachIndexed { index, label ->
                        val action = if (index >= 2) Modifier.contentPress().clickable(onClick = rememberHapticClick {
                            onViewFFFList(data.uid.orEmpty(), if (index == 2) FFFListType.USER_FOLLOW.name else FFFListType.FAN.name)
                        }) else Modifier
                        Column(Modifier.weight(1f).then(action).padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(values[index], style = MiuixTheme.textStyles.headline1, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(label, style = MiuixTheme.textStyles.footnote2, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileCoverActionPill(
    text: String,
    primary: Boolean,
    onCover: Boolean,
    onClick: () -> Unit,
) {
    val fill = when {
        onCover && primary -> Color.White.copy(alpha = 0.92f)
        onCover -> Color(0xFF14161A).copy(alpha = 0.48f)
        primary -> MiuixTheme.colorScheme.primary
        else -> MiuixTheme.colorScheme.secondaryContainer
    }
    val borderColor = when {
        onCover && primary -> Color.White
        onCover -> Color.White.copy(alpha = 0.28f)
        else -> Color.Transparent
    }
    val contentColor = when {
        onCover && primary -> Color(0xFF14161A)
        onCover -> Color.White
        primary -> MiuixTheme.colorScheme.onPrimary
        else -> MiuixTheme.colorScheme.onSecondaryContainer
    }
    Box(
        modifier = Modifier
            .contentPress(pressedScale = 0.95f)
            .clip(CircleShape)
            .background(fill)
            .border(0.8.dp, borderColor, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 36.dp)
            .padding(horizontal = 18.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = if (primary) FontWeight.SemiBold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
        )
    }
}
