package com.example.c001apk.compose.ui.component.cards

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Message
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.ThumbUp
import com.example.c001apk.compose.ui.component.design.Badge
import androidx.compose.material3.MaterialTheme
import com.example.c001apk.compose.ui.component.design.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.c001apk.compose.ui.component.design.contentCard
import com.example.c001apk.compose.ui.component.design.contentPress
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import com.example.c001apk.compose.util.CookieUtil

/**
 * Created by bggRGjQaUbCoE on 2024/6/10
 */

val backgroundList = listOf("#2196f3", "#00bcd4", "#4caf50", "#f44336", "#ff9800")
val iconList = listOf(
    Icons.Default.AlternateEmail,
    Icons.AutoMirrored.Outlined.Message,
    Icons.Outlined.ThumbUp,
    Icons.Outlined.PersonAdd,
    Icons.Outlined.Mail
)
val titleList = listOf("@我的动态", "@我的评论", "我收到的赞", "好友关注", "私信")

@OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MessageListCard(
    modifier: Modifier = Modifier,
    background: String,
    imageVector: ImageVector,
    title: String,
    count: Int?,
    segmentedIndex: Int? = null,
    segmentedCount: Int = 1,
    onViewNotice: () -> Unit,
) {

    if (com.example.c001apk.compose.ui.theme.isMiuix()) {
        top.yukonga.miuix.kmp.preference.ArrowPreference(title = title, enabled = CookieUtil.isLogin,
            modifier = modifier, onClick = onViewNotice,
            startAction = {
                com.example.c001apk.compose.ui.component.design.Icon(imageVector, null, Modifier.padding(end = 12.dp),
                    tint = if (CookieUtil.isLogin) top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.primary
                        else top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.disabledOnSecondaryVariant)
            }, endActions = {
                count?.takeIf { it > 0 }?.let { value ->
                    top.yukonga.miuix.kmp.basic.Badge { top.yukonga.miuix.kmp.basic.Text(value.toString()) }
                }
            })
        return
    }
    if (segmentedIndex != null) {
        androidx.compose.material3.SegmentedListItem(
            onClick = { if (CookieUtil.isLogin) onViewNotice() },
            enabled = CookieUtil.isLogin,
            shapes = androidx.compose.material3.ListItemDefaults.segmentedShapes(segmentedIndex, segmentedCount),
            colors = androidx.compose.material3.ListItemDefaults.segmentedColors(
                containerColor = MaterialTheme.colorScheme.surfaceBright,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceBright,
            ),
            modifier = modifier.fillMaxWidth(),
            leadingContent = {
                MessageCardLogo(background = background, imageVector = imageVector)
            },
            trailingContent = {
                androidx.compose.foundation.layout.Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                ) {
                    count?.takeIf { it > 0 }?.let {
                        Badge { Text(text = it.toString()) }
                    }
                    Image(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurfaceVariant),
                    )
                }
            },
            content = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                )
            },
        )
        return
    }
    ConstraintLayout(
        modifier = modifier
            .fillMaxWidth()
            .contentCard()
            .clickable {
                if (CookieUtil.isLogin) {
                    onViewNotice()
                }
            }
            .padding(10.dp),
    ) {

        val (icon, name, badge, arrow) = createRefs()

        MessageCardLogo(
            background = background,
            imageVector = imageVector,
            modifier = Modifier
                .constrainAs(icon) {
                    start.linkTo(parent.start)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                }
        )

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
            modifier = Modifier
                .padding(start = 10.dp)
                .constrainAs(name) {
                    start.linkTo(icon.end)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                }
        )

        count?.let {
            if (it > 0) {
                Badge(
                    modifier = Modifier
                        .constrainAs(badge) {
                            start.linkTo(name.start)
                            end.linkTo(arrow.start)
                            top.linkTo(parent.top)
                            bottom.linkTo(parent.bottom)
                        }
                ) {
                    Text(text = it.toString())
                }
            }
        }

        Image(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .constrainAs(arrow) {
                    end.linkTo(parent.end)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                }
        )

    }

}

@Composable
private fun MessageCardLogo(
    modifier: Modifier = Modifier,
    background: String,
    imageVector: ImageVector,
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color(android.graphics.Color.parseColor(background))),
        contentAlignment = Alignment.Center
    ) {
        Image(
            imageVector = imageVector,
            contentDescription = null,
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onPrimary)
        )
    }
}
