package com.example.c001apk.compose.util

import com.example.c001apk.compose.logic.model.HomeFeedResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VoteUtilsTest {

    @Test
    fun buildSelectOptionFieldMapMatchesCoolapkApiContract() {
        val map = VoteUtils.buildSelectOptionFieldMap(listOf("101", "205", "309"))
        assertEquals(
            mapOf(
                "select_option[0]" to "101",
                "select_option[1]" to "205",
                "select_option[2]" to "309",
            ),
            map,
        )
    }

    @Test
    fun selectedOptionIdsAndVotedStateHandleCommaSeparatedValues() {
        val unvoted = HomeFeedResponse.Vote(id = "1", userSelectedOption = "")
        assertFalse(VoteUtils.hasUserVoted(unvoted))
        assertEquals(emptyList<String>(), VoteUtils.selectedOptionIds(unvoted))

        val voted = HomeFeedResponse.Vote(id = "1", userSelectedOption = "12, 34, ")
        assertTrue(VoteUtils.hasUserVoted(voted))
        assertEquals(listOf("12", "34"), VoteUtils.selectedOptionIds(voted))
    }

    @Test
    fun multiVoteResultOptionsSortDescendingAndComputePercentages() {
        val options = listOf(
            HomeFeedResponse.Option(id = "a", title = "A", totalSelectNum = 10L),
            HomeFeedResponse.Option(id = "b", title = "B", totalSelectNum = 30L),
            HomeFeedResponse.Option(id = "c", title = "C", totalSelectNum = 60L),
        )
        val vote = HomeFeedResponse.Vote(id = "1", type = VoteUtils.VOTE_TYPE_MULTI, options = options)

        val orderedBefore = VoteUtils.orderedOptions(vote, showResult = false)
        assertEquals(listOf("a", "b", "c"), orderedBefore.map { it.id })

        val orderedAfter = VoteUtils.orderedOptions(vote, showResult = true)
        assertEquals(listOf("c", "b", "a"), orderedAfter.map { it.id })
        assertEquals(listOf(60, 30, 10), VoteUtils.computeOptionPercentages(orderedAfter))
    }

    @Test
    fun pkFractionsAndDeadlineAndColorParsingHandleEdgeCases() {
        assertEquals(0.5f to 0.5f, VoteUtils.computePkFractions(0L, 0L))
        val (l, r) = VoteUtils.computePkFractions(75L, 25L)
        assertEquals(0.75f, l, 0.001f)
        assertEquals(0.25f, r, 0.001f)

        val now = 1_700_000_000L
        assertEquals("剩余2天", VoteUtils.formatDeadline(now + 2 * 86400L + 100L, now))
        assertEquals("剩余3小时", VoteUtils.formatDeadline(now + 3 * 3600L + 10L, now))
        assertEquals("剩余5分钟", VoteUtils.formatDeadline(now + 5 * 60L + 10L, now))
        assertTrue(VoteUtils.formatDeadline(now - 60L, now).endsWith("已截止"))

        assertEquals(0xFF123456.toInt(), VoteUtils.parseColorArgb("#123456", VoteUtils.DEFAULT_PK_LEFT_ARGB))
        assertEquals(VoteUtils.DEFAULT_PK_RIGHT_ARGB, VoteUtils.parseColorArgb("invalid", VoteUtils.DEFAULT_PK_RIGHT_ARGB))
    }
}
