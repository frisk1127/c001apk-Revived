package com.example.c001apk.compose.logic.network

import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ApiSessionStoreTest {
    @Test
    fun parsesCoolapkSessidWithoutPublicSuffixDatabase() {
        val url = "https://api2.coolapk.com/v6/main/indexV8?page=1".toHttpUrl()
        val now = 1_798_623_900_000L
        val header =
            "SESSID=a1-5b2efc77e1ff7cef617158156d642000; expires=Fri, 09 Apr 2027 09:45:01 GMT; Max-Age=8640000; path=/; domain=.coolapk.com"
        val parsed = ApiSessionStore.parseSessidHeader(url, header, now)
        assertNotNull(parsed)
        assertEquals("a1-5b2efc77e1ff7cef617158156d642000", parsed!!.value)
        assertEquals("coolapk.com", parsed.domain)
        assertEquals("/", parsed.path)
        assertEquals(now + 7L * 24L * 60L * 60L * 1000L, parsed.expiresAt)
    }

    @Test
    fun ignoresUnrelatedCookiesAndForeignDomains() {
        val url = "https://api.coolapk.com/v6/feed/detail?id=1".toHttpUrl()
        val now = 1_798_623_900_000L
        assertNull(ApiSessionStore.parseSessidHeader(url, "token=deleted; Max-Age=0; domain=.coolapk.com", now))
        assertNull(ApiSessionStore.parseSessidHeader(url, "SESSID=abc; domain=.evil.com; path=/", now))
    }

    @Test
    fun marksZeroMaxAgeOrPastExpiresAsExpired() {
        val url = "https://api.coolapk.com/v6/feed/detail?id=1".toHttpUrl()
        val now = 1_798_623_900_000L
        val expiredByMaxAge = ApiSessionStore.parseSessidHeader(url, "SESSID=abc; Max-Age=0; path=/; domain=.coolapk.com", now)
        assertNotNull(expiredByMaxAge)
        assertTrue(expiredByMaxAge!!.expiresAt <= now)

        val expiredByDate = ApiSessionStore.parseSessidHeader(
            url,
            "SESSID=abc; expires=Thu, 01 Jan 1970 00:00:01 GMT; path=/; domain=.coolapk.com",
            now,
        )
        assertNotNull(expiredByDate)
        assertTrue(expiredByDate!!.expiresAt <= now)
    }
}
