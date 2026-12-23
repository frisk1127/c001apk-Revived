package com.example.c001apk.compose.ui.component.cards

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import com.example.c001apk.compose.ui.component.design.Badge
import androidx.compose.material3.MaterialTheme
import com.example.c001apk.compose.ui.component.design.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.ui.component.CoilLoader
import com.example.c001apk.compose.ui.component.LinkText
import com.example.c001apk.compose.ui.theme.cardBg
import com.example.c001apk.compose.ui.theme.isMiuix
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.squircle.squircleClip
import com.example.c001apk.compose.util.DateUtils.fromToday

/**
 * Created by bggRGjQaUbCoE on 2024/6/13
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessageCard(
    modifier: Modifier = Modifier,
    data: HomeFeedResponse.Data,
    onOpenLink: (String, String?) -> Unit,
    onViewUser: (String) -> Unit,
    onHandleMessage: ((String, Int) -> Unit)? = null,
    onViewChat: ((String, String, String) -> Unit)? = null,
) {

    if (com.example.c001apk.compose.ui.theme.isMiuix()) {
        com.example.c001apk.compose.ui.component.cards.miuix.MiuixConversationCard(
            modifier, data, onOpenLink, onViewUser, onHandleMessage, onViewChat)
        return
    }

    ConstraintLayout(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isMiuix()) Modifier.squircleClip(CardDefaults.CornerRadius)
                else Modifier.clip(MaterialTheme.shapes.medium)
            )
            .background(
                if (data.isTop == 1) MaterialTheme.colorScheme.primaryContainer
                else cardBg()
            )
            .combinedClickable(
                onClick = {
                    onViewChat?.let {
                        it(
                            data.ukey.orEmpty(),
                            data.messageUid.orEmpty(),
                            data.messageUsername.orEmpty()
                        )
                    }
                },
                onLongClick = {
                    onHandleMessage?.let { it(data.ukey.orEmpty(), data.isTop ?: 0) }
                }
            )
            .padding(10.dp)
    ) {

        val (avatar, name, message, time, badge) = createRefs()

        CoilLoader(
            url = data.messageUserAvatar,
            modifier = Modifier
                .aspectRatio(1f)
                .clip(CircleShape)
                .constrainAs(avatar) {
                    start.linkTo(parent.start)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                    height = Dimension.fillToConstraints
                }
                .clickable {
                    onViewUser(data.messageUid.orEmpty())
                }
        )

        Text(
            text = data.messageUsername.orEmpty(),
            modifier = Modifier
                .padding(horizontal = 10.dp)
                .constrainAs(name) {
                    start.linkTo(avatar.end)
                    top.linkTo(parent.top)
                    end.linkTo(time.start)
                    width = Dimension.fillToConstraints
                },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp)
        )

        Text(
            text = fromToday(data.dateline ?: 0),
            modifier = Modifier
                .constrainAs(time) {
                    top.linkTo(parent.top)
                    end.linkTo(parent.end)
                },
            color = com.example.c001apk.compose.ui.component.design.secondaryTextColor(),
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp)
        )

        LinkText(
            text = data.message.orEmpty(),
            onOpenLink = onOpenLink,
            maxLines = 1,
            modifier = Modifier
                .padding(start = 10.dp, end = if (data.unreadNum != 0) 10.dp else 0.dp)
                .constrainAs(message) {
                    start.linkTo(avatar.end)
                    top.linkTo(name.bottom)
                    end.linkTo(if (data.unreadNum != 0) badge.start else parent.end)
                    width = Dimension.fillToConstraints
                }
        )

        if (data.unreadNum != 0) {
            Badge(
                modifier = Modifier
                    .constrainAs(badge) {
                        top.linkTo(name.bottom)
                        end.linkTo(parent.end)
                    }
            ) {
                Text(text = data.unreadNum.toString())
            }
        }

    }

}
