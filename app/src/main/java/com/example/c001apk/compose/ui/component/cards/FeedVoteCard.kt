package com.example.c001apk.compose.ui.component.cards

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.HowToVote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.ui.component.design.CircularProgressIndicator
import com.example.c001apk.compose.ui.component.design.Icon
import com.example.c001apk.compose.ui.component.design.Switch
import com.example.c001apk.compose.ui.component.design.Text
import com.example.c001apk.compose.ui.component.design.contentPress
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.theme.isMiuix
import com.example.c001apk.compose.util.CookieUtil.isLogin
import com.example.c001apk.compose.util.VoteUtils
import com.example.c001apk.compose.util.makeToast
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FeedVoteCard(
    vote: HomeFeedResponse.Vote,
    feedId: String,
    feedMessageTitle: String?,
    isFeedContent: Boolean,
    modifier: Modifier = Modifier,
    isVoting: Boolean = false,
    selectedFilterOptionId: String? = null,
    onOpenVoteFeed: (() -> Unit)? = null,
    onSubmitVote: ((voteId: String, optionIds: List<String>, anonymous: Boolean) -> Unit)? = null,
    onSelectFilterOption: ((String?) -> Unit)? = null,
) {
    val options = vote.options.orEmpty()
    if (options.isEmpty()) return

    val context = LocalContext.current
    val miuix = isMiuix()
    val voteId = vote.id?.takeIf { it.isNotBlank() } ?: feedId
    val isPk = vote.type == VoteUtils.VOTE_TYPE_PK && options.size >= 2
    val userSelectedIds = remember(vote.userSelectedOption) { VoteUtils.selectedOptionIds(vote).toSet() }
    val hasVoted = userSelectedIds.isNotEmpty()
    val expired = remember(vote.endTime) { VoteUtils.isExpired(vote) }
    val showResult = hasVoted || expired
    val allowsAnonymous = VoteUtils.allowsAnonymous(vote)
    val minSelect = VoteUtils.effectiveMinSelect(vote)
    val maxSelect = VoteUtils.effectiveMaxSelect(vote)

    val containerBg = if (miuix) MiuixTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceContainer
    val primaryColor = if (miuix) MiuixTheme.colorScheme.primary else MaterialTheme.colorScheme.primary
    val onPrimaryColor = if (miuix) MiuixTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimary
    val onSurfaceColor = if (miuix) MiuixTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface
    val secondaryColor = if (miuix) MiuixTheme.colorScheme.onSurfaceVariantSummary else MaterialTheme.colorScheme.onSurfaceVariant
    val outlineColor = if (miuix) MiuixTheme.colorScheme.outline.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant

    val pendingSelection = remember(voteId, vote.userSelectedOption) { mutableStateListOf<String>() }
    var anonymousChecked by remember(voteId) { mutableStateOf(false) }
    var animateBars by remember(voteId, showResult) { mutableStateOf(!showResult) }
    LaunchedEffect(voteId, showResult) {
        if (showResult) animateBars = true
    }

    val badgeLabel = when {
        isPk -> "PK 投票"
        maxSelect > 1 -> "多选 · 最多${maxSelect}项"
        else -> "单选投票"
    }
    val deadlineText = remember(vote.endTime) { VoteUtils.formatDeadline(vote.endTime) }
    val metaLine = buildList {
        add("共 ${vote.totalVoteNum ?: 0} 人参与")
        if ((vote.totalCommentNum ?: 0) > 0 && !isFeedContent) {
            add("${vote.totalCommentNum} 观点")
        }
        if (deadlineText.isNotBlank()) add(deadlineText)
    }.joinToString(" · ")

    val cardModifier = modifier
        .fillMaxWidth()
        .then(if (miuix) Modifier.squircleClip(16.dp) else Modifier.clip(RoundedCornerShape(16.dp)))
        .background(containerBg)
        .then(
            if (!isFeedContent && onOpenVoteFeed != null) {
                Modifier.clickable(onClick = onOpenVoteFeed)
            } else {
                Modifier
            },
        )
        .padding(14.dp)

    Column(
        modifier = cardModifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Header badge + participant metadata
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(primaryColor.copy(alpha = 0.14f))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.HowToVote,
                        contentDescription = null,
                        tint = primaryColor,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = badgeLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = primaryColor,
                        maxLines = 1,
                    )
                }
            }
            Text(
                text = metaLine,
                fontSize = 12.sp,
                color = secondaryColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }

        // Distinct vote title if different from the feed title already displayed above
        val voteTitle = vote.messageTitle?.trim().orEmpty()
        if (voteTitle.isNotEmpty() && voteTitle != feedMessageTitle?.trim().orEmpty()) {
            Text(
                text = voteTitle,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = onSurfaceColor,
                maxLines = if (isFeedContent) 4 else 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (isPk) {
            PkVoteBody(
                leftOption = options[0],
                rightOption = options[1],
                userSelectedIds = userSelectedIds,
                showResult = showResult,
                animateBars = animateBars,
                interactive = isFeedContent && !showResult && !isVoting && onSubmitVote != null,
                selectedFilterOptionId = selectedFilterOptionId,
                onSurfaceColor = onSurfaceColor,
                secondaryColor = secondaryColor,
                onVoteOption = { optionId ->
                    if (!isLogin) {
                        context.makeToast("请先登录")
                    } else {
                        onSubmitVote?.invoke(voteId, listOf(optionId), anonymousChecked)
                    }
                },
                onFilterOption = if (isFeedContent && showResult && onSelectFilterOption != null) {
                    { optionId ->
                        onSelectFilterOption(if (selectedFilterOptionId == optionId) null else optionId)
                    }
                } else null,
            )
        } else {
            val ordered = remember(vote, showResult) { VoteUtils.orderedOptions(vote, showResult) }
            val displayed = if (isFeedContent) ordered else ordered.take(3)
            val percentages = remember(ordered) { VoteUtils.computeOptionPercentages(ordered) }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                displayed.forEachIndexed { idx, option ->
                    val optionId = option.id.orEmpty()
                    val isUserChoice = optionId in userSelectedIds
                    val isChecked = optionId in pendingSelection
                    val isFilterActive = isFeedContent && !selectedFilterOptionId.isNullOrEmpty() && selectedFilterOptionId == optionId

                    if (showResult) {
                        MultiVoteResultRow(
                            option = option,
                            percent = percentages.getOrElse(idx) { 0 },
                            isUserChoice = isUserChoice,
                            isFilterActive = isFilterActive,
                            animateBars = animateBars,
                            miuix = miuix,
                            primaryColor = primaryColor,
                            onSurfaceColor = onSurfaceColor,
                            secondaryColor = secondaryColor,
                            outlineColor = outlineColor,
                            onClick = if (isFeedContent && onSelectFilterOption != null && optionId.isNotEmpty()) {
                                rememberHapticClick {
                                    onSelectFilterOption(if (selectedFilterOptionId == optionId) null else optionId)
                                }
                            } else null,
                        )
                    } else {
                        MultiVoteSelectableRow(
                            option = option,
                            checked = isChecked,
                            singleChoice = maxSelect == 1,
                            interactive = isFeedContent && !isVoting && onSubmitVote != null,
                            miuix = miuix,
                            primaryColor = primaryColor,
                            onPrimaryColor = onPrimaryColor,
                            onSurfaceColor = onSurfaceColor,
                            outlineColor = outlineColor,
                            onToggle = {
                                if (!isFeedContent || isVoting) return@MultiVoteSelectableRow
                                if (optionId.isEmpty()) return@MultiVoteSelectableRow
                                if (optionId in pendingSelection) {
                                    pendingSelection.remove(optionId)
                                } else if (maxSelect == 1) {
                                    pendingSelection.clear()
                                    pendingSelection.add(optionId)
                                } else if (pendingSelection.size >= maxSelect) {
                                    context.makeToast("最多只能选择 ${maxSelect} 项")
                                } else {
                                    pendingSelection.add(optionId)
                                }
                            },
                        )
                    }
                }
            }

            if (!isFeedContent && ordered.size > 3) {
                Text(
                    text = "还有 ${ordered.size - 3} 个选项，点击查看详情",
                    fontSize = 12.sp,
                    color = primaryColor,
                    fontWeight = FontWeight.Medium,
                )
            }
        }

        // Anonymous toggle & submit CTA in feed detail before voting
        if (isFeedContent && !showResult && onSubmitVote != null) {
            if (allowsAnonymous) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "匿名投票",
                        fontSize = 13.sp,
                        color = secondaryColor,
                    )
                    Switch(
                        checked = anonymousChecked,
                        onCheckedChange = { anonymousChecked = it },
                        enabled = !isVoting,
                    )
                }
            }

            if (!isPk) {
                val canSubmit = !isVoting && pendingSelection.size >= minSelect
                val onVoteClick = rememberHapticClick {
                    if (!isLogin) {
                        context.makeToast("请先登录")
                    } else if (pendingSelection.size < minSelect) {
                        context.makeToast("至少需要选择 ${minSelect} 项")
                    } else {
                        onSubmitVote(voteId, pendingSelection.toList(), anonymousChecked)
                    }
                }
                if (miuix) {
                    top.yukonga.miuix.kmp.basic.Button(
                        onClick = onVoteClick,
                        enabled = canSubmit,
                        colors = MiuixButtonDefaults.buttonColorsPrimary(),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (isVoting) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp))
                        } else {
                            top.yukonga.miuix.kmp.basic.Text(
                                text = if (pendingSelection.isEmpty()) "请选择选项后投票" else "投票 (${pendingSelection.size})",
                                color = onPrimaryColor,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                } else {
                    Button(
                        onClick = onVoteClick,
                        enabled = canSubmit,
                        shapes = ButtonDefaults.shapes(),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (isVoting) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp))
                        } else {
                            Text(
                                text = if (pendingSelection.isEmpty()) "请选择选项后投票" else "投票 (${pendingSelection.size})",
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            } else if (isVoting) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("正在提交投票...", fontSize = 12.sp, color = secondaryColor)
                }
            }
        } else if (isFeedContent && showResult) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                val statusLabel = when {
                    expired -> "投票已结束"
                    hasVoted && vote.userAnonymousStatus == 1 -> "已匿名投票"
                    hasVoted -> "已投票"
                    else -> ""
                }
                if (statusLabel.isNotEmpty()) {
                    Text(
                        text = statusLabel,
                        fontSize = 12.sp,
                        color = secondaryColor,
                    )
                }
                if (!selectedFilterOptionId.isNullOrEmpty() && onSelectFilterOption != null) {
                    Text(
                        text = "清除观点筛选",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = primaryColor,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = rememberHapticClick { onSelectFilterOption(null) })
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun PkVoteBody(
    leftOption: HomeFeedResponse.Option,
    rightOption: HomeFeedResponse.Option,
    userSelectedIds: Set<String>,
    showResult: Boolean,
    animateBars: Boolean,
    interactive: Boolean,
    selectedFilterOptionId: String?,
    onSurfaceColor: Color,
    secondaryColor: Color,
    onVoteOption: (String) -> Unit,
    onFilterOption: ((String) -> Unit)?,
) {
    val leftColor = remember(leftOption.color) {
        Color(VoteUtils.parseColorArgb(leftOption.color, VoteUtils.DEFAULT_PK_LEFT_ARGB))
    }
    val rightColor = remember(rightOption.color) {
        Color(VoteUtils.parseColorArgb(rightOption.color, VoteUtils.DEFAULT_PK_RIGHT_ARGB))
    }
    val leftId = leftOption.id.orEmpty()
    val rightId = rightOption.id.orEmpty()
    val leftSelected = leftId in userSelectedIds
    val rightSelected = rightId in userSelectedIds

    if (!showResult) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(leftColor)
                    .then(
                        if (interactive && leftId.isNotEmpty()) {
                            Modifier
                                .contentPress()
                                .clickable(onClick = rememberHapticClick { onVoteOption(leftId) })
                        } else Modifier,
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = leftOption.title.orEmpty(),
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = "VS",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = secondaryColor,
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(rightColor)
                    .then(
                        if (interactive && rightId.isNotEmpty()) {
                            Modifier
                                .contentPress()
                                .clickable(onClick = rememberHapticClick { onVoteOption(rightId) })
                        } else Modifier,
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = rightOption.title.orEmpty(),
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    } else {
        val leftCount = (leftOption.totalSelectNum ?: 0L).coerceAtLeast(0L)
        val rightCount = (rightOption.totalSelectNum ?: 0L).coerceAtLeast(0L)
        val (targetLeft, targetRight) = remember(leftCount, rightCount) {
            VoteUtils.computePkFractions(leftCount, rightCount)
        }
        val animProgress by animateFloatAsState(
            targetValue = if (animateBars) 1f else 0f,
            animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            label = "pk-vote-bar",
        )
        val leftWeight = (0.5f + (targetLeft - 0.5f) * animProgress).coerceIn(0.12f, 0.88f)
        val rightWeight = (1f - leftWeight).coerceIn(0.12f, 0.88f)
        val leftPct = (targetLeft * 100f).toInt()
        val rightPct = (targetRight * 100f).toInt()

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .then(
                            if (selectedFilterOptionId == leftId) Modifier.background(leftColor.copy(alpha = 0.14f))
                            else Modifier,
                        )
                        .then(
                            if (onFilterOption != null && leftId.isNotEmpty()) {
                                Modifier.clickable(onClick = rememberHapticClick { onFilterOption(leftId) })
                            } else Modifier,
                        )
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = leftOption.title.orEmpty(),
                        color = leftColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (leftSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "已选",
                            tint = leftColor,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .then(
                            if (selectedFilterOptionId == rightId) Modifier.background(rightColor.copy(alpha = 0.14f))
                            else Modifier,
                        )
                        .then(
                            if (onFilterOption != null && rightId.isNotEmpty()) {
                                Modifier.clickable(onClick = rememberHapticClick { onFilterOption(rightId) })
                            } else Modifier,
                        )
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
                ) {
                    if (rightSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "已选",
                            tint = rightColor,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                    Text(
                        text = rightOption.title.orEmpty(),
                        color = rightColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .clip(RoundedCornerShape(10.dp)),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Box(
                    modifier = Modifier
                        .weight(leftWeight)
                        .fillMaxHeight()
                        .background(leftColor)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = "$leftPct%",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(rightWeight)
                        .fillMaxHeight()
                        .background(rightColor)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Text(
                        text = "$rightPct%",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(text = "${leftCount}票", fontSize = 11.sp, color = onSurfaceColor.copy(alpha = 0.72f))
                Text(text = "${rightCount}票", fontSize = 11.sp, color = onSurfaceColor.copy(alpha = 0.72f))
            }
        }
    }
}

@Composable
private fun MultiVoteSelectableRow(
    option: HomeFeedResponse.Option,
    checked: Boolean,
    singleChoice: Boolean,
    interactive: Boolean,
    miuix: Boolean,
    primaryColor: Color,
    onPrimaryColor: Color,
    onSurfaceColor: Color,
    outlineColor: Color,
    onToggle: () -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    val borderColor = if (checked) primaryColor else outlineColor
    val bgColor = if (checked) primaryColor.copy(alpha = 0.10f) else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bgColor)
            .border(BorderStroke(1.dp, borderColor), shape)
            .then(
                if (interactive) {
                    Modifier
                        .then(if (miuix) Modifier.contentPress() else Modifier)
                        .clickable(onClick = rememberHapticClick(onClick = onToggle))
                } else Modifier,
            )
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (interactive) {
            val indicatorShape = if (singleChoice) CircleShape else RoundedCornerShape(6.dp)
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(indicatorShape)
                    .background(if (checked) primaryColor else Color.Transparent)
                    .border(BorderStroke(1.5.dp, if (checked) primaryColor else outlineColor), indicatorShape),
                contentAlignment = Alignment.Center,
            ) {
                if (checked) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = onPrimaryColor,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
        Text(
            text = option.title.orEmpty(),
            fontSize = 14.sp,
            fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal,
            color = if (checked) primaryColor else onSurfaceColor,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun MultiVoteResultRow(
    option: HomeFeedResponse.Option,
    percent: Int,
    isUserChoice: Boolean,
    isFilterActive: Boolean,
    animateBars: Boolean,
    miuix: Boolean,
    primaryColor: Color,
    onSurfaceColor: Color,
    secondaryColor: Color,
    outlineColor: Color,
    onClick: (() -> Unit)?,
) {
    val shape = RoundedCornerShape(12.dp)
    val fillFraction by animateFloatAsState(
        targetValue = if (animateBars) (percent / 100f).coerceIn(0f, 1f) else 0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "multi-vote-progress",
    )
    val barColor = if (isUserChoice) primaryColor.copy(alpha = 0.20f) else onSurfaceColor.copy(alpha = 0.08f)
    val borderColor = when {
        isFilterActive -> primaryColor
        isUserChoice -> primaryColor.copy(alpha = 0.45f)
        else -> outlineColor.copy(alpha = 0.7f)
    }
    val textColor = if (isUserChoice || isFilterActive) primaryColor else onSurfaceColor

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (miuix) Modifier.squircleClip(12.dp) else Modifier.clip(shape))
            .border(BorderStroke(if (isFilterActive) 1.5.dp else 1.dp, borderColor), shape)
            .then(
                if (onClick != null) {
                    Modifier
                        .then(if (miuix) Modifier.contentPress() else Modifier)
                        .clickable(onClick = onClick)
                } else Modifier,
            ),
    ) {
        if (fillFraction > 0.001f) {
            Box(
                modifier = Modifier
                    .matchParentSize(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fillFraction)
                        .background(barColor),
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = option.title.orEmpty(),
                fontSize = 14.sp,
                fontWeight = if (isUserChoice || isFilterActive) FontWeight.SemiBold else FontWeight.Normal,
                color = textColor,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (isUserChoice) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "已选",
                    tint = primaryColor,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = "${option.totalSelectNum ?: 0}票 · ${percent}%",
                fontSize = 12.sp,
                fontWeight = if (isUserChoice) FontWeight.SemiBold else FontWeight.Medium,
                color = if (isUserChoice) primaryColor else secondaryColor,
                maxLines = 1,
            )
        }
    }
}
