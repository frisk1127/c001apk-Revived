package com.example.c001apk.compose.ui.component.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import com.example.c001apk.compose.ui.component.design.HorizontalDivider
import com.example.c001apk.compose.ui.component.design.Text
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.theme.isMiuix
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Created by bggRGjQaUbCoE on 2024/6/12
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FeedReplySortCard(
    modifier: Modifier = Modifier,
    replyCount: String,
    selected: Int = 0,
    pinnedTopInset: Dp? = null,
    mergedInTopBar: Boolean = false,
    isRefreshing: Boolean = false,
    title: String = "评论",
    countSuffix: String = "回复",
    tabs: List<String> = listOf("默认", "最新", "热门", "楼主"),
    updateSortReply: (Int) -> Unit,
) {
    if (isMiuix()) {
        val surfaceColor = MiuixTheme.colorScheme.surface
        val bodyContent: @Composable () -> Unit = {
            Column(Modifier.fillMaxWidth()) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("miuix-comment-sort"),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        top.yukonga.miuix.kmp.basic.Text(title, Modifier.weight(1f), fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold, color = MiuixTheme.colorScheme.onSurface)
                        top.yukonga.miuix.kmp.basic.Text("共 $replyCount $countSuffix", fontSize = 12.sp,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                    }
                    if (tabs.size > 1) {
                        val haptic = rememberHapticClick {}
                        com.example.c001apk.compose.ui.component.design.FilledTabs(
                            tabs = tabs,
                            selectedTabIndex = selected.coerceIn(0, tabs.lastIndex), modifier = Modifier.fillMaxWidth(),
                            onTabSelected = { if (!isRefreshing) { haptic(); updateSortReply(it) } },
                        )
                    }
                }
                // Sorting drives this native indicator; pull gestures belong to the page container.
                top.yukonga.miuix.kmp.basic.PullToRefresh(
                    isRefreshing = isRefreshing,
                    onRefresh = {},
                    modifier = Modifier.fillMaxWidth()
                        .then(if (isRefreshing) Modifier.background(surfaceColor.copy(alpha = 0.85f)) else Modifier)
                        .testTag("comment-sort-refresh"),
                    color = MiuixTheme.colorScheme.primary,
                    refreshTexts = listOf("下拉刷新", "松开刷新", "正在刷新", "刷新完成"),
                    refreshTextStyle = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceVariantSummary),
                ) {}
            }
        }
        if (mergedInTopBar) {
            Column(modifier.fillMaxWidth()) { bodyContent() }
        } else {
            Column(modifier.fillMaxWidth()) { bodyContent() }
        }
        return
    }

    val options = tabs
    val haptic = rememberHapticClick {}
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "共 $replyCount $countSuffix",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (options.size > 1) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        ) {
            options.forEachIndexed { index, label ->
                val isSelected = selected == index
                val shapes = when (index) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                }
                ToggleButton(
                    checked = isSelected,
                    onCheckedChange = {
                        if (!isRefreshing) {
                            haptic()
                            updateSortReply(index)
                        }
                    },
                    shapes = shapes,
                    colors = androidx.compose.material3.ToggleButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceBright,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceBright.copy(alpha = 0.38f),
                        disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                        checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        }
    }
}
