package com.example.c001apk.compose.ui.component.cards

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MoreVert
import com.example.c001apk.compose.ui.component.design.DropdownMenu
import com.example.c001apk.compose.ui.component.design.DropdownMenuItem
import com.example.c001apk.compose.ui.component.design.Icon
import com.example.c001apk.compose.ui.component.design.IconButton
import androidx.compose.material3.MaterialTheme
import com.example.c001apk.compose.ui.component.design.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.c001apk.compose.ui.component.design.MenuAction
import com.example.c001apk.compose.ui.component.design.MiuixActionMenuButton
import com.example.c001apk.compose.ui.component.design.MiuixSymbols
import com.example.c001apk.compose.ui.component.design.contentCard
import com.example.c001apk.compose.ui.component.design.contentPress
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.squircle.squircleClip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.example.c001apk.compose.R
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.ui.component.CoilLoader
import com.example.c001apk.compose.ui.component.LinkText
import com.example.c001apk.compose.util.DateUtils
import com.example.c001apk.compose.util.ReportType
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.select.Elements

/**
 * Created by bggRGjQaUbCoE on 2024/6/11
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NotificationCard(
    modifier: Modifier = Modifier,
    data: HomeFeedResponse.Data,
    onViewUser: (String) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onReport: ((String, ReportType) -> Unit)? = null,
    onDeleteNotice: ((String) -> Unit)? = null,
) {

    var dropdownMenuExpanded by remember { mutableStateOf(false) }
    val miuix = com.example.c001apk.compose.ui.theme.isMiuix()
    val context = LocalContext.current
    val isFollow by lazy { data.type == "contacts_follow" }

    ConstraintLayout(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = if (miuix) 16.dp else 10.dp)
            .contentPress(enabled = miuix)
            .contentCard()
            .then(if (miuix) Modifier.squircleClip(CardDefaults.CornerRadius) else Modifier)
            .combinedClickable(
                onClick = {
                    if (isFollow) {
                        onOpenLink(data.url.orEmpty(), null)
                    } else {
                        val doc: Document = Jsoup.parse(data.note.orEmpty())
                        val links: Elements = doc.select("a[href]")
                        onOpenLink(
                            links
                                .getOrNull(0)
                                ?.attr("href")
                                .orEmpty(),
                            null
                        )
                    }
                },
                onLongClick = {
                    onDeleteNotice?.let { it(data.id.orEmpty()) }
                }
            )
            .padding(if (miuix) PaddingValues(start = 6.dp, top = 6.dp, end = 16.dp, bottom = 6.dp) else PaddingValues(0.dp))
    ) {

        val (avatar, username, expand, message, dateLine) = createRefs()
        val headerBottom = createBottomBarrier(avatar, username, expand)

        CoilLoader(
            url = data.fromUserAvatar,
            modifier = Modifier
                .padding(start = 10.dp, top = 10.dp)
                .size(30.dp)
                .contentPress(enabled = miuix, pressedScale = .92f)
                .clip(CircleShape)
                .constrainAs(avatar) {
                    start.linkTo(parent.start)
                    top.linkTo(parent.top)
                }
                .clickable {
                    onViewUser(data.fromuid.orEmpty())
                }
        )

        Text(
            text = data.fromusername.orEmpty(),
            modifier = Modifier
                .padding(start = 10.dp, top = 10.dp, end = 10.dp)
                .constrainAs(username) {
                    start.linkTo(avatar.end)
                    top.linkTo(parent.top)
                    if (miuix) bottom.linkTo(avatar.bottom)
                    end.linkTo(expand.start)
                    width = Dimension.fillToConstraints
                },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleSmall,
        )

        LinkText(
            text = data.note.orEmpty(),
            modifier = Modifier
                .padding(start = 10.dp, top = 5.dp, end = 10.dp)
                .constrainAs(message) {
                    start.linkTo(avatar.end)
                    top.linkTo(if (miuix) headerBottom else username.bottom)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                },
            lineSpacingMultiplier = 1.2f,
            onOpenLink = if (isFollow) null else onOpenLink,
        )

        Text(
            text = DateUtils.fromToday(data.dateline ?: 0),
            modifier = Modifier
                .padding(start = 10.dp, top = 10.dp, bottom = 10.dp)
                .constrainAs(dateLine) {
                    start.linkTo(avatar.end)
                    top.linkTo(message.bottom)
                },
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp),
            color = com.example.c001apk.compose.ui.component.design.secondaryTextColor()
        )

        Box(
            modifier = Modifier
                .constrainAs(expand) {
                    top.linkTo(parent.top)
                    end.linkTo(parent.end)
                }) {

            if (miuix) {
                MiuixActionMenuButton(
                    contentDescription = "更多选项",
                    actions = buildList {
                        add(MenuAction("拉黑", MiuixSymbols.Blocklist) {})
                        add(MenuAction(context.getString(R.string.menu_report), MiuixSymbols.Report) {
                            onReport?.invoke(data.fromuid.orEmpty(), ReportType.USER)
                        })
                    },
                )
            } else {
                IconButton(
                    onClick = com.example.c001apk.compose.ui.component.rememberHapticClick {
                        dropdownMenuExpanded = true
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.ExpandMore,
                        contentDescription = "更多选项",
                        tint = MaterialTheme.colorScheme.outline
                    )
                }

                DropdownMenu(
                    expanded = dropdownMenuExpanded,
                    onDismissRequest = {
                        dropdownMenuExpanded = false
                    },
                ) {
                    listOf("拉黑", stringResource(id = R.string.menu_report)).forEachIndexed { index, menu ->
                        DropdownMenuItem(
                            text = { Text(menu) },
                            onClick = {
                                dropdownMenuExpanded = false
                                when (index) {
                                    1 -> onReport?.let { it(data.fromuid.orEmpty(), ReportType.USER) }
                                }
                            }
                        )
                    }
                }
            }

        }

    }
}
