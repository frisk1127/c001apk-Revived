package com.example.c001apk.compose.logic.model

import com.example.c001apk.compose.constant.Constants.URL_RELEASES
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

data class ClientRelease(
    val tag: String,
    val versionCode: Int,
    val name: String,
    val notes: String,
    val apkUrl: String?,
    val isPrerelease: Boolean = false,
    val commitSha: String = "",
) {
    val pageUrl: String get() = "$URL_RELEASES/tag/$tag"

    fun isNewerThan(currentVersionCode: Int, currentVersionName: String): Boolean {
        if (versionCode > currentVersionCode) return true
        if (isPrerelease && versionCode == currentVersionCode && commitSha.isNotEmpty()) {
            val localSha = currentVersionName.substringBefore('-').trim()
            if (localSha.isNotEmpty() &&
                !localSha.startsWith(commitSha, ignoreCase = true) &&
                !commitSha.startsWith(localSha, ignoreCase = true)
            ) {
                return true
            }
        }
        return false
    }

    companion object {
        private val stableTag = Regex("^([1-9][0-9]*)-([0-9a-fA-F]{7,40})$")
        private val apkVersionCode = Regex("""\(([1-9][0-9]*)\)(?:-[^.]+)?\.apk$""", RegexOption.IGNORE_CASE)
        private val bodyApkVersionCode = Regex("""(?:c001apk-Revived|c001apk-compose)_[^\s`]*\(([1-9][0-9]*)\)""", RegexOption.IGNORE_CASE)
        private val apkCommitSha = Regex("""^(?:c001apk-Revived|c001apk-compose)_([0-9a-fA-F]{7,40})(?:[-.(])""", RegexOption.IGNORE_CASE)
        private val titleCommitSha = Regex("""\(([0-9a-fA-F]{7,40})\)""")
        private val hexCommitSha = Regex("^[0-9a-fA-F]{7,40}$")

        fun parse(json: String): ClientRelease {
            val root = JsonParser.parseString(json).asJsonObject
            return parseObject(root, allowPrerelease = false)
                ?: error("无法识别发布版本，请在 GitHub 查看")
        }

        fun parseLatestCandidate(json: String, includePrerelease: Boolean): ClientRelease {
            val array = JsonParser.parseString(json).asJsonArray
            val candidates = array.mapNotNull { element ->
                if (!element.isJsonObject) return@mapNotNull null
                runCatching { parseObject(element.asJsonObject, allowPrerelease = includePrerelease) }.getOrNull()
            }
            if (candidates.isEmpty()) {
                error(if (includePrerelease) "暂未找到可用的正式版或 CI 测试版" else "未找到正式发布版本")
            }
            return candidates.maxWith(
                compareBy<ClientRelease> { it.versionCode }
                    .thenBy { !it.isPrerelease },
            )
        }

        private fun parseObject(root: JsonObject, allowPrerelease: Boolean): ClientRelease? {
            if (root.bool("draft")) return null
            val prerelease = root.bool("prerelease")
            if (prerelease && !allowPrerelease) {
                require(false) { "未找到正式发布版本" }
            }
            val tag = root.string("tag_name")
            if (tag.isBlank()) return null
            val name = root.string("name").ifBlank { tag }
            val body = root.string("body").ifBlank { "此版本未提供更新说明，可前往 GitHub 查看。" }

            val apkAssets = root.getAsJsonArray("assets")?.mapNotNull { element ->
                val asset = element.asJsonObject
                val assetName = asset.string("name")
                val url = asset.string("browser_download_url").toHttpUrlOrNull()
                val isDebug = assetName.contains("debug", ignoreCase = true)
                if (asset.string("state") != "uploaded" ||
                    !assetName.endsWith(".apk", ignoreCase = true) ||
                    (!prerelease && isDebug) ||
                    !(assetName.startsWith("c001apk-Revived_") || assetName.startsWith("c001apk-compose_")) ||
                    url == null || url.scheme != "https" || url.host != "github.com" ||
                    !url.encodedPath.startsWith("/frisk1127/c001apk-Revived/releases/download/$tag/")
                ) null
                else assetName to url.toString()
            }.orEmpty()

            val selectedAsset = apkAssets.sortedWith(
                compareByDescending<Pair<String, String>> { !it.first.contains("debug", ignoreCase = true) }
                    .thenByDescending { it.first.contains("_signed", ignoreCase = true) },
            ).firstOrNull()

            val stableMatch = stableTag.matchEntire(tag)
            val version = (
                if (stableMatch != null) {
                    stableMatch.groupValues[1].toIntOrNull()
                } else if (prerelease) {
                    selectedAsset?.first?.let { apkVersionCode.find(it)?.groupValues?.get(1)?.toIntOrNull() }
                        ?: bodyApkVersionCode.find(body)?.groupValues?.get(1)?.toIntOrNull()
                } else {
                    null
                }
            ) ?: return null

            val sha = stableMatch?.groupValues?.get(2)
                ?: selectedAsset?.first?.let { apkCommitSha.find(it)?.groupValues?.get(1) }
                ?: titleCommitSha.find(name)?.groupValues?.get(1)
                ?: root.string("target_commitish").takeIf { hexCommitSha.matches(it) }
                ?: ""

            val notes = if (body.length > 24_000) body.take(24_000) + "\n\n完整更新说明请前往 GitHub 查看。" else body
            return ClientRelease(
                tag = tag,
                versionCode = version,
                name = name,
                notes = notes,
                apkUrl = selectedAsset?.second,
                isPrerelease = prerelease,
                commitSha = sha,
            )
        }

        private fun JsonObject.string(key: String): String =
            get(key)?.takeUnless { it.isJsonNull }?.asString.orEmpty()

        private fun JsonObject.bool(key: String): Boolean =
            get(key)?.takeUnless { it.isJsonNull }?.asBoolean == true
    }
}
