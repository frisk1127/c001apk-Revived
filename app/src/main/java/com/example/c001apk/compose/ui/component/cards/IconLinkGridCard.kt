package com.example.c001apk.compose.ui.component.cards

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import com.example.c001apk.compose.ui.component.design.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.c001apk.compose.ui.component.design.contentCard
import com.example.c001apk.compose.ui.component.design.contentPress
import com.example.c001apk.compose.ui.component.rememberHapticClick
import top.yukonga.miuix.kmp.squircle.squircleClip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.ui.component.CoilLoader

/**
 * Created by bggRGjQaUbCoE on 2024/6/5
 */
@Composable
fun IconLinkGridCard(
    modifier: Modifier = Modifier,
    entities: List<HomeFeedResponse.Entities>?,
    onOpenLink: (String, String?) -> Unit
) {

    entities?.let {
        val pagerState = rememberPagerState { it.size / 5 }
        Column(
            modifier = modifier
                .fillMaxWidth()
                .contentCard()
        ) {
            HorizontalPager(
                modifier = Modifier.fillMaxWidth(),
                state = pagerState
            ) { index ->

                Row(modifier = Modifier.fillMaxWidth()) {
                    (0..4).forEach {
                        IconLinkGridCardItem(
                            Modifier.weight(1f),
                            entities.getOrNull(index * 5 + it)?.pic.orEmpty(),
                            entities.getOrNull(index * 5 + it)?.url.orEmpty(),
                            entities.getOrNull(index * 5 + it)?.title.orEmpty(),
                            onOpenLink
                        )
                    }
                }
            }

            if (pagerState.pageCount > 1) {
                CardIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    dimension = 5.dp,
                    defWidth = 1.5f,
                    selectedWidth = 2f,
                    defColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                    pagerState = pagerState,
                )
            }

        }
    }

}

@Composable
fun IconLinkGridCardItem(
    modifier: Modifier = Modifier,
    pic: String,
    url: String,
    title: String,
    onOpenLink: (String, String?) -> Unit
) {
    val miuix = com.example.c001apk.compose.ui.theme.isMiuix()
    Column(
        modifier = modifier
            .then(
                if (miuix) Modifier
                    .padding(horizontal = 2.dp, vertical = 4.dp)
                    .contentPress(pressedScale = 0.94f)
                    .squircleClip(12.dp)
                else Modifier
            )
            .clickable(
                onClick = rememberHapticClick {
                    onOpenLink(url, title)
                }
            )
            .padding(vertical = if (miuix) 6.dp else 0.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        CoilLoader(
            url = pic,
            modifier = Modifier
                .padding(top = if (miuix) 0.dp else 4.dp)
                .size(30.dp)
        )

        Text(
            text = title,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = if (miuix) 4.dp else 0.dp, bottom = if (miuix) 0.dp else 2.dp)
        )
    }

}
