package com.example.c001apk.compose.ui.component.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import com.example.c001apk.compose.ui.component.design.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.ui.component.CoilLoader
import com.example.c001apk.compose.ui.theme.cardBg
import top.yukonga.miuix.kmp.squircle.squircleClip

/**
 * Created by bggRGjQaUbCoE on 2024/6/6
 */
@Composable
fun IconMiniScrollCard(
    modifier: Modifier = Modifier,
    data: HomeFeedResponse.Data,
    onOpenLink: (String, String?) -> Unit
) {

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        if (!data.title.isNullOrEmpty()) {
            item(key = "title") {
                Text(
                    text = data.title,
                    fontSize = 15.sp
                )
            }
        }

        data.entities?.forEach {
            item(key = it.id) {
                IconMiniScrollCardItem(
                    isFeedContent = false,
                    logoUrl = it.logo.orEmpty(),
                    linkUrl = it.url.orEmpty(),
                    titleText = it.title.orEmpty(),
                    onOpenLink = onOpenLink
                )
            }
        }

    }

}

@Composable
fun IconMiniScrollCardItem(
    modifier: Modifier = Modifier,
    isFeedContent: Boolean,
    logoUrl: String,
    linkUrl: String,
    titleText: String,
    onOpenLink: (String, String?) -> Unit,
    isGridCard: Boolean = false,
) {
    val miuix = com.example.c001apk.compose.ui.theme.isMiuix()
    ConstraintLayout(
        modifier = modifier
            .then(
                if (miuix) {
                    if (isGridCard) Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    else Modifier
                } else Modifier
            )
            .then(
                if (miuix) Modifier.squircleClip(10.dp)
                else Modifier.clip(if (isGridCard) RectangleShape else RoundedCornerShape(8.dp))
            )
            .background(
                if (!miuix) {
                    if (isFeedContent) MaterialTheme.colorScheme.surfaceContainer
                    else MaterialTheme.colorScheme.surfaceBright
                } else cardBg()
            )
            .clickable {
                onOpenLink(linkUrl, titleText)
            }
            .padding(start = if (isGridCard) 8.dp else 5.dp, end = if (isGridCard && miuix) 8.dp else 5.dp)
            .padding(vertical = if (isGridCard && miuix) 7.dp else 5.dp)
    ) {
        val (logo, title) = createRefs()

        CoilLoader(
            url = logoUrl,
            modifier = Modifier
                .then(if (miuix) Modifier.squircleClip(5.dp) else Modifier.clip(RoundedCornerShape(4.dp)))
                .aspectRatio(1f)
                .constrainAs(logo) {
                    start.linkTo(parent.start)
                    top.linkTo(title.top)
                    bottom.linkTo(title.bottom)
                    height = Dimension.fillToConstraints
                }
        )

        Text(
            text = titleText,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = if (miuix) 7.dp else 5.dp)
                .constrainAs(title) {
                    start.linkTo(logo.end)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                    if (isGridCard) {
                        end.linkTo(parent.end)
                        width = Dimension.fillToConstraints
                    }
                },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }

}
