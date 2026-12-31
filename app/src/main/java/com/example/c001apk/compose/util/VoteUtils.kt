package com.example.c001apk.compose.util

import com.example.c001apk.compose.logic.model.HomeFeedResponse
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

object VoteUtils {

    const val VOTE_TYPE_PK = 0
    const val VOTE_TYPE_MULTI = 1

    const val DEFAULT_PK_LEFT_ARGB = 0xFFF44336.toInt()
    const val DEFAULT_PK_RIGHT_ARGB = 0xFF2196F3.toInt()

    fun selectedOptionIds(vote: HomeFeedResponse.Vote): List<String> =
        vote.userSelectedOption
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            .orEmpty()

    fun hasUserVoted(vote: HomeFeedResponse.Vote): Boolean =
        selectedOptionIds(vote).isNotEmpty()

    fun isExpired(
        vote: HomeFeedResponse.Vote,
        nowSeconds: Long = System.currentTimeMillis() / 1000L,
    ): Boolean {
        val end = vote.endTime ?: return false
        return end > 0L && nowSeconds >= end
    }

    fun allowsAnonymous(vote: HomeFeedResponse.Vote): Boolean =
        vote.anonymousStatus == 1

    fun effectiveMinSelect(vote: HomeFeedResponse.Vote): Int =
        (vote.minSelectNum ?: 1).coerceAtLeast(1)

    fun effectiveMaxSelect(vote: HomeFeedResponse.Vote): Int =
        (vote.maxSelectNum ?: 1).coerceAtLeast(effectiveMinSelect(vote))

    fun formatDeadline(
        endTimeSeconds: Long?,
        nowSeconds: Long = System.currentTimeMillis() / 1000L,
    ): String {
        val end = endTimeSeconds ?: return ""
        if (end <= 0L) return ""
        if (nowSeconds >= end) {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(end * 1000L))
            return "${date}已截止"
        }
        val remaining = end - nowSeconds
        return when {
            remaining > 86400L -> "剩余${remaining / 86400L}天"
            remaining > 3600L -> "剩余${remaining / 3600L}小时"
            remaining >= 60L -> "剩余${remaining / 60L}分钟"
            else -> "即将截止"
        }
    }

    fun buildSelectOptionFieldMap(optionIds: List<String>): HashMap<String, String> =
        HashMap<String, String>(optionIds.size).apply {
            optionIds.forEachIndexed { index, id ->
                put("select_option[$index]", id)
            }
        }

    fun orderedOptions(
        vote: HomeFeedResponse.Vote,
        showResult: Boolean,
    ): List<HomeFeedResponse.Option> {
        val list = vote.options.orEmpty()
        if (vote.type == VOTE_TYPE_MULTI && showResult && list.size > 1) {
            return list.sortedByDescending { it.totalSelectNum ?: 0L }
        }
        return list
    }

    fun computeOptionPercentages(options: List<HomeFeedResponse.Option>): List<Int> {
        if (options.isEmpty()) return emptyList()
        val total = options.sumOf { (it.totalSelectNum ?: 0L).coerceAtLeast(0L) }
        if (total <= 0L) return List(options.size) { 0 }
        return options.map { option ->
            val count = (option.totalSelectNum ?: 0L).coerceAtLeast(0L)
            ((count * 100.0) / total).roundToInt().coerceIn(0, 100)
        }
    }

    fun computePkFractions(leftCount: Long, rightCount: Long): Pair<Float, Float> {
        val l = leftCount.coerceAtLeast(0L)
        val r = rightCount.coerceAtLeast(0L)
        val total = l + r
        if (total <= 0L) return 0.5f to 0.5f
        val leftPercent = ((l.toDouble() / total.toDouble()) * 100.0).roundToInt().coerceIn(0, 100)
        val leftFraction = leftPercent / 100f
        return leftFraction to (1f - leftFraction)
    }

    fun parseColorArgb(raw: String?, fallbackArgb: Int): Int {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) return fallbackArgb
        val hex = if (trimmed.startsWith("#")) trimmed.substring(1) else trimmed
        return when (hex.length) {
            6 -> hex.toLongOrNull(16)?.let { (0xFF000000L or it).toInt() } ?: fallbackArgb
            8 -> hex.toLongOrNull(16)?.toInt() ?: fallbackArgb
            else -> fallbackArgb
        }
    }
}
