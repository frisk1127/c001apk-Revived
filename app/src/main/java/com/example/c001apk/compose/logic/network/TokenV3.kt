package com.example.c001apk.compose.logic.network

import com.example.c001apk.compose.constant.Constants
import com.example.c001apk.compose.util.Base64Utils
import com.example.c001apk.compose.util.Utils.getBase64
import com.example.c001apk.compose.util.Utils.getMD5
import org.mindrot.jbcrypt.BCrypt

/**
 * Offline Coolapk X-App-Token v3 generator compatible with API 16+ requests.
 * Protocol reference: coolapk-desktop auth.rs (MIT); see THIRD_PARTY_NOTICES.md.
 */
object TokenV3 {
    private const val ALPHABET =
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
    private val VALID_SALT = Regex("^[./A-Za-z0-9]{22}$")
    private val authBlob: ByteArray by lazy { Base64Utils.decode(TOKEN_V3_DATA.trim()) }

    fun create(
        deviceCode: String,
        appCode: Int = Constants.VERSION_CODE.toInt(),
        timestampSeconds: Long? = null,
    ): String {
        val now = timestampSeconds ?: (System.currentTimeMillis() / 1000L)
        for (offset in 0L..15L) {
            val time = now + offset
            val bucket = (((time + appCode.toLong()) % 100L) + 100L) % 100L
            val index = bucket.toInt() * 4 + 0x80
            if (index + 0x80 > authBlob.size) continue
            val chunk = String(authBlob, index, 0x80, Charsets.US_ASCII)
            val segment = Base64Utils.decode(chunk).toString(Charsets.UTF_8)
            val plain = "${Constants.APP_ID}&$segment&${deviceCode.getMD5()}&$time&$appCode"
            val password = Base64Utils.encode(plain.toByteArray(Charsets.UTF_8)).getMD5()
            val source = "${time.toString(16)}/${plain.getMD5()}".getBase64(isRaw = true)
            if (source.length < 22) continue
            val lastPos = ALPHABET.indexOf(source[21])
            if (lastPos < 0) continue
            val salt = source.substring(0, 21) + ALPHABET[(lastPos - 5 + 64) % 64]
            if (!VALID_SALT.matches(salt)) continue
            val hash = try {
                BCrypt.hashpw(password, "\$2a\$04\$$salt").replaceRange(0, 3, "\$2y")
            } catch (_: IllegalArgumentException) {
                continue
            }
            return "v3${hash.getBase64(isRaw = true)}"
        }
        error("无法生成请求签名，请检查系统时间")
    }
}
