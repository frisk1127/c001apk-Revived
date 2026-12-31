package com.example.c001apk.compose.ui.component.cards.miuix

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.ui.component.design.MiuixSymbols
import com.example.c001apk.compose.ui.component.design.NoNativeHaptics
import com.example.c001apk.compose.ui.component.design.contentPress
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.component.rememberSwitchHapticController
import com.example.c001apk.compose.util.CookieUtil.isLogin
import com.example.c001apk.compose.util.VoteUtils
import com.example.c001apk.compose.util.makeToast
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.preference.CheckboxLocation
import top.yukonga.miuix.kmp.preference.CheckboxPreference
import top.yukonga.miuix.kmp.preference.RadioButtonLocation
import top.yukonga.miuix.kmp.preference.RadioButtonPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

@Composable
fun MiuixFeedVoteCard(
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
    val voteId = vote.id?.takeIf { it.isNotBlank() } ?: feedId
    val isPk = vote.type == VoteUtils.VOTE_TYPE_PK && options.size >= 2
    val userSelectedIds = remember(vote.userSelectedOption) { VoteUtils.selectedOptionIds(vote).toSet() }
    val hasVoted = userSelectedIds.isNotEmpty()
    val expired = remember(vote.endTime) { VoteUtils.isExpired(vote) }
    val hasOptionCounts = remember(options) { options.any { (it.totalSelectNum ?: 0L) > 0L } }
    // List endpoints may omit per-option counts for expired votes; avoid rendering misleading all-0% bars in previews.
    val showResult = hasVoted || (expired && (isFeedContent || hasOptionCounts || (vote.totalVoteNum ?: 0) == 0))
    val allowsAnonymous = VoteUtils.allowsAnonymous(vote)
    val minSelect = VoteUtils.effectiveMinSelect(vote)
    val maxSelect = VoteUtils.effectiveMaxSelect(vote)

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

    val nestedCardColors = CardDefaults.defaultColors(
        color = MiuixTheme.colorScheme.surface,
        contentColor = MiuixTheme.colorScheme.onSurface,
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (!isFeedContent && onOpenVoteFeed != null) {
                    Modifier
                        .squircleClip(16.dp)
                        .background(MiuixTheme.colorScheme.surface)
                        .clickable(onClick = onOpenVoteFeed)
                        .padding(14.dp)
                } else {
                    Modifier
                },
            ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Miuix-style metadata header: tonal squircle badge matching MiuixFeedHeader + footnote summary
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(7.dp),
                color = MiuixTheme.colorScheme.tertiaryContainer,
            ) {
                Text(
                    text = badgeLabel,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    color = MiuixTheme.colorScheme.primary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                )
            }
            Text(
                text = metaLine,
                style = MiuixTheme.textStyles.footnote1,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }

        val voteTitle = vote.messageTitle?.trim().orEmpty()
        if (voteTitle.isNotEmpty() && voteTitle != feedMessageTitle?.trim().orEmpty()) {
            Text(
                text = voteTitle,
                style = MiuixTheme.textStyles.headline2,
                color = MiuixTheme.colorScheme.onBackground,
                maxLines = if (isFeedContent) 4 else 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (isPk) {
            MiuixPkVoteSection(
                leftOption = options[0],
                rightOption = options[1],
                userSelectedIds = userSelectedIds,
                showResult = showResult,
                animateBars = animateBars,
                isFeedContent = isFeedContent,
                interactive = isFeedContent && !showResult && !isVoting && onSubmitVote != null,
                selectedFilterOptionId = selectedFilterOptionId,
                nestedCardColors = nestedCardColors,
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

            if (!showResult && isFeedContent && onSubmitVote != null) {
                // Native Miuix grouped Card with RadioButtonPreference / CheckboxPreference
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    colors = nestedCardColors,
                    pressFeedbackType = PressFeedbackType.None,
                ) {
                    val feedback = rememberHapticClick {}
                    val rowMargin = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                    CompositionLocalProvider(LocalHapticFeedback provides NoNativeHaptics) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (maxSelect == 1) Modifier.selectableGroup() else Modifier),
                        ) {
                            displayed.forEach { option ->
                                val optionId = option.id.orEmpty()
                                val checked = optionId in pendingSelection
                                if (maxSelect == 1) {
                                    RadioButtonPreference(
                                        title = option.title.orEmpty(),
                                        selected = checked,
                                        enabled = !isVoting,
                                        radioButtonLocation = RadioButtonLocation.End,
                                        insideMargin = rowMargin,
                                        onClick = {
                                            if (optionId.isNotEmpty() && !isVoting) {
                                                feedback()
                                                pendingSelection.clear()
                                                pendingSelection.add(optionId)
                                            }
                                        },
                                    )
                                } else {
                                    CheckboxPreference(
                                        title = option.title.orEmpty(),
                                        checked = checked,
                                        enabled = !isVoting,
                                        checkboxLocation = CheckboxLocation.End,
                                        insideMargin = rowMargin,
                                        onCheckedChange = { wantChecked ->
                                            if (optionId.isEmpty() || isVoting) return@CheckboxPreference
                                            feedback()
                                            if (!wantChecked) {
                                                pendingSelection.remove(optionId)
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
                    }
                }
            } else if (!showResult) {
                // Compact feed list preview: borderless tonal squircle rows
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    displayed.forEach { option ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .squircleClip(11.dp)
                                .background(MiuixTheme.colorScheme.secondaryContainer)
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                        ) {
                            Text(
                                text = option.title.orEmpty(),
                                style = MiuixTheme.textStyles.body2,
                                color = MiuixTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            } else {
                // Result view: borderless Miuix Card with native LinearProgressIndicator bars
                val resultsContent: @Composable () -> Unit = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        displayed.forEachIndexed { idx, option ->
                            val optionId = option.id.orEmpty()
                            val isUserChoice = optionId in userSelectedIds
                            val isFilterActive = isFeedContent && !selectedFilterOptionId.isNullOrEmpty() && selectedFilterOptionId == optionId
                            MiuixMultiVoteResultRow(
                                option = option,
                                percent = percentages.getOrElse(idx) { 0 },
                                isUserChoice = isUserChoice,
                                isFilterActive = isFilterActive,
                                animateBars = animateBars,
                                onClick = if (isFeedContent && onSelectFilterOption != null && optionId.isNotEmpty()) {
                                    rememberHapticClick {
                                        onSelectFilterOption(if (selectedFilterOptionId == optionId) null else optionId)
                                    }
                                } else null,
                            )
                        }
                    }
                }
                if (isFeedContent) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 16.dp,
                        insideMargin = PaddingValues(14.dp),
                        colors = nestedCardColors,
                        pressFeedbackType = PressFeedbackType.None,
                    ) {
                        resultsContent()
                    }
                } else {
                    resultsContent()
                }
            }

            if (!isFeedContent && (ordered.size > 3 || (expired && !showResult))) {
                Text(
                    text = when {
                        expired && !showResult -> "投票已截止，点击查看结果"
                        else -> "还有 ${ordered.size - 3} 个选项，点击查看详情"
                    },
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium,
                )
            }
        }

        // Anonymous toggle & primary Miuix CTA in feed detail
        if (isFeedContent && !showResult && onSubmitVote != null) {
            if (allowsAnonymous) {
                val switchHaptics = rememberSwitchHapticController()
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    colors = nestedCardColors,
                    pressFeedbackType = PressFeedbackType.None,
                ) {
                    CompositionLocalProvider(LocalHapticFeedback provides switchHaptics.hapticFeedback) {
                        SwitchPreference(
                            title = "匿名投票",
                            summary = "不公开你的投票身份",
                            checked = anonymousChecked,
                            enabled = !isVoting,
                            insideMargin = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            onCheckedChange = { enabled ->
                                switchHaptics.triggerIfNotHandledBySwitch()
                                anonymousChecked = enabled
                            },
                        )
                    }
                }
            }

            if (!isPk) {
                val canSubmit = !isVoting && pendingSelection.size >= minSelect
                val submitLabel = when {
                    isVoting -> "正在提交..."
                    pendingSelection.isEmpty() -> "请选择选项后投票"
                    else -> "投票 (${pendingSelection.size})"
                }
                TextButton(
                    text = submitLabel,
                    onClick = rememberHapticClick {
                        if (!isLogin) {
                            context.makeToast("请先登录")
                        } else if (pendingSelection.size < minSelect) {
                            context.makeToast("至少需要选择 ${minSelect} 项")
                        } else {
                            onSubmitVote(voteId, pendingSelection.toList(), anonymousChecked)
                        }
                    },
                    enabled = canSubmit,
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                    cornerRadius = 14.dp,
                    minHeight = 46.dp,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else if (isVoting) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    InfiniteProgressIndicator(size = 18.dp, strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "正在提交投票...",
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
            }
        } else if (isFeedContent && showResult) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                val statusLabel = when {
                    expired -> "投票已结束"
                    hasVoted && vote.userAnonymousStatus == 1 -> "已匿名投票 · 点击选项可筛选观点"
                    hasVoted -> "已投票 · 点击选项可筛选观点"
                    else -> ""
                }
                if (statusLabel.isNotEmpty()) {
                    Text(
                        text = statusLabel,
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
                if (!selectedFilterOptionId.isNullOrEmpty() && onSelectFilterOption != null) {
                    Text(
                        text = "清除筛选",
                        style = MiuixTheme.textStyles.footnote1,
                        fontWeight = FontWeight.Medium,
                        color = MiuixTheme.colorScheme.primary,
                        modifier = Modifier
                            .squircleClip(6.dp)
                            .clickable(onClick = rememberHapticClick { onSelectFilterOption(null) })
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MiuixPkVoteSection(
    leftOption: HomeFeedResponse.Option,
    rightOption: HomeFeedResponse.Option,
    userSelectedIds: Set<String>,
    showResult: Boolean,
    animateBars: Boolean,
    isFeedContent: Boolean,
    interactive: Boolean,
    selectedFilterOptionId: String?,
    nestedCardColors: top.yukonga.miuix.kmp.basic.CardColors,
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
                    .heightIn(min = 46.dp)
                    .squircleClip(14.dp)
                    .background(leftColor.copy(alpha = 0.14f))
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
                    style = MiuixTheme.textStyles.body2,
                    color = leftColor,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(MiuixTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "VS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 46.dp)
                    .squircleClip(14.dp)
                    .background(rightColor.copy(alpha = 0.14f))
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
                    style = MiuixTheme.textStyles.body2,
                    color = rightColor,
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
            animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
            label = "miuix-pk-bar",
        )
        val leftWeight = (0.5f + (targetLeft - 0.5f) * animProgress).coerceIn(0.08f, 0.92f)
        val rightWeight = (1f - leftWeight).coerceIn(0.08f, 0.92f)
        val leftPct = (targetLeft * 100f).toInt()
        val rightPct = (targetRight * 100f).toInt()

        val resultBody: @Composable () -> Unit = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .squircleClip(10.dp)
                            .then(
                                if (selectedFilterOptionId == leftId) Modifier.background(leftColor.copy(alpha = 0.12f))
                                else Modifier,
                            )
                            .then(
                                if (onFilterOption != null && leftId.isNotEmpty()) {
                                    Modifier.contentPress().clickable(onClick = rememberHapticClick { onFilterOption(leftId) })
                                } else Modifier,
                            )
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "$leftPct%",
                                style = MiuixTheme.textStyles.title3,
                                color = leftColor,
                                fontWeight = FontWeight.Bold,
                            )
                            if (leftSelected) {
                                Icon(
                                    imageVector = MiuixSymbols.Ok,
                                    contentDescription = "已选",
                                    tint = leftColor,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                        Text(
                            text = leftOption.title.orEmpty(),
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onSurface,
                            fontWeight = if (leftSelected) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .squircleClip(10.dp)
                            .then(
                                if (selectedFilterOptionId == rightId) Modifier.background(rightColor.copy(alpha = 0.12f))
                                else Modifier,
                            )
                            .then(
                                if (onFilterOption != null && rightId.isNotEmpty()) {
                                    Modifier.contentPress().clickable(onClick = rememberHapticClick { onFilterOption(rightId) })
                                } else Modifier,
                            )
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (rightSelected) {
                                Icon(
                                    imageVector = MiuixSymbols.Ok,
                                    contentDescription = "已选",
                                    tint = rightColor,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Text(
                                text = "$rightPct%",
                                style = MiuixTheme.textStyles.title3,
                                color = rightColor,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(
                            text = rightOption.title.orEmpty(),
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onSurface,
                            fontWeight = if (rightSelected) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // Sleek HyperOS split track
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .squircleClip(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(leftWeight)
                            .fillMaxHeight()
                            .background(leftColor),
                    )
                    Box(
                        modifier = Modifier
                            .weight(rightWeight)
                            .fillMaxHeight()
                            .background(rightColor),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "${leftCount} 票",
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                    Text(
                        text = "${rightCount} 票",
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
            }
        }

        if (isFeedContent) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp,
                insideMargin = PaddingValues(12.dp),
                colors = nestedCardColors,
                pressFeedbackType = PressFeedbackType.None,
            ) {
                resultBody()
            }
        } else {
            resultBody()
        }
    }
}

@Composable
private fun MiuixMultiVoteResultRow(
    option: HomeFeedResponse.Option,
    percent: Int,
    isUserChoice: Boolean,
    isFilterActive: Boolean,
    animateBars: Boolean,
    onClick: (() -> Unit)?,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = if (animateBars) (percent / 100f).coerceIn(0f, 1f) else 0f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "miuix-multi-vote-progress",
    )
    val foregroundColor = if (isUserChoice || isFilterActive) {
        MiuixTheme.colorScheme.primary
    } else {
        MiuixTheme.colorScheme.onSurfaceVariantActions.copy(alpha = 0.45f)
    }
    val rowBg = if (isFilterActive) MiuixTheme.colorScheme.tertiaryContainer else Color.Transparent

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .squircleClip(12.dp)
            .background(rowBg)
            .then(
                if (onClick != null) {
                    Modifier
                        .contentPress()
                        .clickable(onClick = onClick)
                        .padding(horizontal = if (isFilterActive) 8.dp else 2.dp, vertical = 4.dp)
                } else {
                    Modifier.padding(vertical = 2.dp)
                },
            ),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = option.title.orEmpty(),
                style = MiuixTheme.textStyles.body2,
                fontWeight = if (isUserChoice || isFilterActive) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isUserChoice || isFilterActive) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurface,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (isUserChoice) {
                Icon(
                    imageVector = MiuixSymbols.Ok,
                    contentDescription = "已选",
                    tint = MiuixTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = "${option.totalSelectNum ?: 0}票 · ${percent}%",
                style = MiuixTheme.textStyles.footnote1,
                fontWeight = if (isUserChoice) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isUserChoice) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurfaceVariantSummary,
                maxLines = 1,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(MiuixTheme.colorScheme.secondaryContainer),
        ) {
            if (animatedProgress > 0.001f) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(animatedProgress.coerceIn(0f, 1f))
                        .clip(CircleShape)
                        .background(foregroundColor),
                )
            }
        }
    }
}
