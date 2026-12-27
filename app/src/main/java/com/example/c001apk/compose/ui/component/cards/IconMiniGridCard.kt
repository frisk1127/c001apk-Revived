package com.example.c001apk.compose.ui.component.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.ui.component.CoilLoader
import com.example.c001apk.compose.ui.component.design.Text
import com.example.c001apk.compose.ui.component.design.contentCard
import com.example.c001apk.compose.ui.component.design.contentPress
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.theme.isMiuix
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Created by bggRGjQaUbCoE on 2024/6/7
 */
@Composable
fun IconMiniGridCard(
    modifier: Modifier = Modifier,
    data: HomeFeedResponse.Data,
    onOpenLink: (String, String?) -> Unit
) {
    val miuix = isMiuix()
    val items = data.entities.orEmpty()
    if (items.isEmpty() && data.title.isNullOrEmpty()) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .contentCard()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (!data.title.isNullOrEmpty()) {
            TitleCard(
                url = data.url.orEmpty(),
                title = data.title,
                onOpenLink = onOpenLink,
            )
        }

        val rowCount = (items.size + 1) / 2
        for (rowIndex in 0 until rowCount) {
            val left = items.getOrNull(rowIndex * 2)
            val right = items.getOrNull(rowIndex * 2 + 1)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (left != null) {
                    HotSearchGridChip(
                        modifier = Modifier.weight(1f),
                        miuix = miuix,
                        logoUrl = left.logo.orEmpty(),
                        title = left.title.orEmpty(),
                        onClick = { onOpenLink(left.url.orEmpty(), left.title.orEmpty()) },
                    )
                }
                if (right != null) {
                    HotSearchGridChip(
                        modifier = Modifier.weight(1f),
                        miuix = miuix,
                        logoUrl = right.logo.orEmpty(),
                        title = right.title.orEmpty(),
                        onClick = { onOpenLink(right.url.orEmpty(), right.title.orEmpty()) },
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun HotSearchGridChip(
    modifier: Modifier = Modifier,
    miuix: Boolean,
    logoUrl: String,
    title: String,
    onClick: () -> Unit,
) {
    val hapticClick = rememberHapticClick(onClick = onClick)
    if (miuix) {
        Row(
            modifier = modifier
                .contentPress(pressedScale = 0.96f)
                .squircleClip(12.dp)
                .background(MiuixTheme.colorScheme.surface)
                .clickable(onClick = hapticClick)
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (logoUrl.isNotEmpty()) {
                CoilLoader(
                    url = logoUrl,
                    modifier = Modifier
                        .size(22.dp)
                        .squircleClip(6.dp),
                )
            }
            Text(
                text = title,
                style = MiuixTheme.textStyles.body2.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
    } else {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            onClick = hapticClick,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (logoUrl.isNotEmpty()) {
                    CoilLoader(
                        url = logoUrl,
                        modifier = Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(6.dp)),
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
