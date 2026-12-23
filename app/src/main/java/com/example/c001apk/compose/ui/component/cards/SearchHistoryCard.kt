package com.example.c001apk.compose.ui.component.cards

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.ui.component.design.Text
import com.example.c001apk.compose.ui.component.design.contentPress
import com.example.c001apk.compose.ui.theme.cardBg
import com.example.c001apk.compose.ui.theme.isMiuix
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Created by bggRGjQaUbCoE on 2024/6/16
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SearchHistoryCard(
    modifier: Modifier = Modifier,
    data: String,
    onSearch: () -> Unit,
    onDelete: () -> Unit,
) {
    if (isMiuix()) {
        top.yukonga.miuix.kmp.basic.Text(
            modifier = modifier
                .contentPress(pressedScale = 0.95f)
                .clip(RoundedCornerShape(50))
                .background(MiuixTheme.colorScheme.surfaceContainer)
                .combinedClickable(
                    onClick = onSearch,
                    onLongClick = onDelete,
                )
                .padding(horizontal = 18.dp, vertical = 10.dp),
            text = data,
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurface,
        )
    } else {
        Text(
            modifier = modifier
                .clip(RoundedCornerShape(20.dp))
                .background(cardBg())
                .combinedClickable(
                    onClick = onSearch,
                    onLongClick = onDelete
                )
                .padding(horizontal = 12.dp, vertical = 6.dp),
            text = data,
            style = MaterialTheme.typography.titleSmall,
        )
    }
}
