package com.example.c001apk.compose.logic.network

import com.example.c001apk.compose.util.TokenDeviceUtils.getTokenV2
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TokenV3Test {
    @Test
    fun matchesReferenceVectors() {
        val cases = listOf(
            Triple(
                "synthetic-test-device",
                1770000000L,
                "v3JDJ5JDA0JE5qazRNREJsT0RBdk16VXhZemxsTnVOeS96WDhRWDE5NXNheklDN05mbE1ZRy9EaDN4cEhP",
            ),
            Triple(
                "synthetic-test-device",
                1770000099L,
                "v3JDJ5JDA0JE5qazRNREJsWlRNdllUUTFaV1ppWU9zaW9qYzhta0NSeFgvUVlnWjhCbVouTmppMjdBMGku",
            ),
            Triple(
                "synthetic-test-device",
                1791921600L,
                "v3JDJ5JDA0JE5tRmpaVGhrWXpFdlkyUmtaREkxWmVzMnNhSDd3eklCLkEuRG1naEVNc1J6cjNMQjRkVUhH",
            ),
        )
        for ((device, timestamp, expected) in cases) {
            assertEquals(
                "Vector mismatch for timestamp=$timestamp",
                expected,
                TokenV3.create(deviceCode = device, appCode = 2604201, timestampSeconds = timestamp),
            )
        }
    }

    @Test
    fun generatesValidTokenForCurrentDefaultAppCode() {
        val token = TokenV3.create(deviceCode = "synthetic-test-device")
        assertTrue(token.startsWith("v3"))
        assertTrue(token.length > 40)
    }

    @Test
    fun legacyV2TokenStillGeneratesCleanPrefix() {
        val token = "synthetic-test-device".getTokenV2()
        assertTrue(token.startsWith("v2"))
        assertTrue(token.length > 40)
    }
}
