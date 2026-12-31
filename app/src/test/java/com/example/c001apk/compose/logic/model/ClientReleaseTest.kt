package com.example.c001apk.compose.logic.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClientReleaseTest {

    private val stableJson = """
        {
          "tag_name": "350-a1b2c3d4",
          "name": "350-a1b2c3d4",
          "draft": false,
          "prerelease": false,
          "body": "正式版更新说明",
          "assets": [
            {
              "name": "c001apk-Revived_a1b2c3d4(350).apk",
              "state": "uploaded",
              "browser_download_url": "https://github.com/frisk1127/c001apk-Revived/releases/download/350-a1b2c3d4/c001apk-Revived_a1b2c3d4(350).apk"
            }
          ]
        }
    """.trimIndent()

    private val ciPrereleaseJson = """
        {
          "tag_name": "ci-prerelease",
          "name": "c001apk-Revived CI Pre-release (1522bfc3)",
          "draft": false,
          "prerelease": true,
          "target_commitish": "1522bfc3deadbeef",
          "body": "自动同步自 GitHub Actions CI 构建。\n- **产物**: `c001apk-Revived_1522bfc3-fix-ui-polish(355).apk`",
          "assets": [
            {
              "name": "c001apk-Revived_1522bfc3-fix-ui-polish(355).apk",
              "state": "uploaded",
              "browser_download_url": "https://github.com/frisk1127/c001apk-Revived/releases/download/ci-prerelease/c001apk-Revived_1522bfc3-fix-ui-polish(355).apk"
            }
          ]
        }
    """.trimIndent()

    @Test
    fun parseStableReleaseSucceeds() {
        val release = ClientRelease.parse(stableJson)
        assertEquals("350-a1b2c3d4", release.tag)
        assertEquals(350, release.versionCode)
        assertFalse(release.isPrerelease)
        assertEquals("a1b2c3d4", release.commitSha)
    }

    @Test(expected = IllegalArgumentException::class)
    fun parseRejectsPrereleaseInStableChannel() {
        ClientRelease.parse(ciPrereleaseJson)
    }

    @Test
    fun parseLatestCandidatePicksNewerCiPrereleaseWhenEnabled() {
        val listJson = "[$ciPrereleaseJson, $stableJson]"
        val release = ClientRelease.parseLatestCandidate(listJson, includePrerelease = true)
        assertTrue(release.isPrerelease)
        assertEquals("ci-prerelease", release.tag)
        assertEquals(355, release.versionCode)
        assertEquals("1522bfc3", release.commitSha)
        assertEquals(
            "https://github.com/frisk1127/c001apk-Revived/releases/download/ci-prerelease/c001apk-Revived_1522bfc3-fix-ui-polish(355).apk",
            release.apkUrl,
        )
    }

    @Test
    fun isNewerThanDetectsNewerCommitOnSameVersionCodeForCi() {
        val release = ClientRelease.parseLatestCandidate("[$ciPrereleaseJson]", includePrerelease = true)
        assertTrue(release.isNewerThan(354, "09b2affe-fix-ui-polish"))
        assertTrue(release.isNewerThan(355, "9999aaaa-fix-ui-polish"))
        assertFalse(release.isNewerThan(355, "1522bfc3-fix-ui-polish"))
        assertFalse(release.isNewerThan(355, "1522bfc-fix-ui-polish"))
        assertFalse(release.isNewerThan(356, "ffff0000-fix-ui-polish"))
    }
}
