package com.example.c001apk.compose.ui.component.cards

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.component.ImageView
import com.example.c001apk.compose.ui.component.design.Button
import com.example.c001apk.compose.ui.component.design.FilledTonalButton
import com.example.c001apk.compose.ui.component.design.Icon
import com.example.c001apk.compose.ui.component.design.OutlinedIconButton
import com.example.c001apk.compose.ui.component.design.Text
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.ffflist.FFFListType
import com.example.c001apk.compose.util.CookieUtil
import com.example.c001apk.compose.util.DateUtils.fromToday
import com.example.c001apk.compose.util.copyText
import com.example.c001apk.compose.util.makeToast

/**
 * Created by bggRGjQaUbCoE on 2024/6/4
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UserInfoCard(
    data: HomeFeedResponse.Data,
    onFollow: (String, Int) -> Unit,
    onPMUser: (String, String) -> Unit,
    onViewFFFList: (String, String) -> Unit,
    headerTopInset: Dp = 0.dp,
    externalCoverBackdrop: Boolean = false,
    onCoverHeightMeasured: ((Int) -> Unit)? = null,
) {
    if (com.example.c001apk.compose.ui.theme.isMiuix()) {
        com.example.c001apk.compose.ui.component.cards.miuix.MiuixUserInfoCard(
            data = data,
            onFollow = onFollow,
            onPMUser = onPMUser,
            onViewFFFList = onViewFFFList,
            headerTopInset = headerTopInset,
            externalCoverBackdrop = externalCoverBackdrop,
            onCoverHeightMeasured = onCoverHeightMeasured,
        )
        return
    }

    val context = LocalContext.current
    val prefs = LocalUserPreferences.current
    val ownProfile = prefs.isLogin && data.uid == prefs.uid
    val hasCover = !data.cover.isNullOrBlank()
    val coverHeight = 148.dp + headerTopInset

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(coverHeight)
                .onSizeChanged { onCoverHeightMeasured?.invoke(it.height) },
        ) {
            if (hasCover) {
                ImageView(
                    modifier = Modifier.fillMaxSize(),
                    url = data.cover.orEmpty(),
                    isCover = true,
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                                    MaterialTheme.colorScheme.surfaceContainer,
                                ),
                            ),
                        ),
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.40f),
                            0.45f to Color.Black.copy(alpha = 0.08f),
                            1f to Color.Black.copy(alpha = 0.44f),
                        ),
                    ),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = (coverHeight - 24.dp).coerceAtLeast(0.dp), start = 14.dp, end = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Overlapping MD3 Expressive profile card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceBright,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ImageView(
                            modifier = Modifier.size(68.dp),
                            url = data.userAvatar.orEmpty(),
                            isRound = true,
                            borderWidth = 3f,
                            borderColor = MaterialTheme.colorScheme.surfaceBright.toArgb(),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = data.username.orEmpty(),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .weight(1f, fill = false)
                                        .clickable(onClick = rememberHapticClick { context.copyText(data.username.orEmpty()) }),
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                ) {
                                    Text(
                                        text = "Lv.${data.level ?: 0}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        fontStyle = FontStyle.Italic,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = "UID: ${data.uid.orEmpty()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.clickable(onClick = rememberHapticClick { context.copyText(data.uid.orEmpty()) }),
                                )
                                if ((data.logintime ?: 0) > 0) {
                                    Text(
                                        text = "${fromToday(data.logintime ?: 0)}活跃",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }

                    if (!data.bio.isNullOrBlank()) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = rememberHapticClick { context.copyText(data.bio) }),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                        ) {
                            Text(
                                text = data.bio,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            )
                        }
                    }

                    if (!ownProfile) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedIconButton(
                                onClick = rememberHapticClick {
                                    if (CookieUtil.isLogin) {
                                        onPMUser(data.uid.orEmpty(), data.username.orEmpty())
                                    } else {
                                        context.makeToast("请先登录")
                                    }
                                },
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Mail,
                                    contentDescription = "发送私信",
                                )
                            }
                            if (data.isFollow == 1) {
                                FilledTonalButton(
                                    onClick = rememberHapticClick {
                                        onFollow(data.uid.orEmpty(), data.isFollow ?: 0)
                                    },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(text = "已关注")
                                }
                            } else {
                                Button(
                                    onClick = rememberHapticClick {
                                        onFollow(data.uid.orEmpty(), data.isFollow ?: 0)
                                    },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(text = "关注")
                                }
                            }
                        }
                    }
                }
            }

            // Grouped 4-column expressive stat cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val stats = listOf(
                    Triple("动态", (data.feed?.id ?: 0).toString(), null),
                    Triple("获赞", (data.beLikeNum ?: 0).toString(), null),
                    Triple("关注", (data.follow ?: 0).toString(), FFFListType.USER_FOLLOW.name),
                    Triple("粉丝", (data.fans ?: 0).toString(), FFFListType.FAN.name),
                )
                stats.forEach { (label, value, targetType) ->
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .then(
                                if (targetType != null) {
                                    Modifier.clickable(
                                        onClick = rememberHapticClick {
                                            onViewFFFList(data.uid.orEmpty(), targetType)
                                        },
                                    )
                                } else Modifier,
                            ),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceBright,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = value,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}
