package com.example.c001apk.compose.logic.network

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser

/**
 * Parses Coolapk `err_request_captcha_v2` (NetEase Yidun / NEC) challenge responses.
 * Protocol reference: coolapk-desktop neteaseCaptcha.ts (MIT) & TG-Twilight/c001apk.
 */
data class CaptchaChallenge(
    val captchaId: String,
    val field: String,
) {
    val usesCookieProtocol: Boolean get() = this.field.isEmpty()

    fun proof(validate: String?): String? {
        if (validate.isNullOrEmpty() || validate.length > 8192 || INVALID_VALUE.containsMatchIn(validate)) {
            return null
        }
        return "NEC:${captchaId.take(8)}:$validate"
    }

    fun acceptsProof(proof: String?): Boolean {
        if (proof == null) return false
        return proof.startsWith("NEC:${captchaId.take(8)}:") &&
            proof.length in 14..8205 &&
            !INVALID_VALUE.containsMatchIn(proof)
    }

    companion object {
        const val DEFAULT_ID = "414e5c9b866a03db03f860a1a9101672"
        const val DEFAULT_FIELD = "_v2_post_token"
        private val VALID_ID = Regex("^[a-zA-Z0-9]{16,64}$")
        private val VALID_FIELD = Regex("^_[a-zA-Z0-9_]{1,63}$")
        private val INVALID_VALUE = Regex("[\\s\\u0000-\\u001f]")

        fun fromBody(rawBody: String?): CaptchaChallenge? {
            if (rawBody.isNullOrBlank()) return null
            val trimmed = rawBody.trimStart()
            if (!trimmed.startsWith("{")) return null
            val root = runCatching { JsonParser.parseString(trimmed) }.getOrNull()
                ?.takeIf { it.isJsonObject }?.asJsonObject ?: return null
            val status = root.stringOrNull("messageStatus")
            if (status != "err_request_captcha_v2") return null

            val extraObj = parseExtraObject(root.get("messageExtra"))
                ?: parseExtraObject(root.get("extra"))
                ?: root

            val rawId = extraObj.stringOrNull("captchaId") ?: root.stringOrNull("captchaId")
            val captchaId = rawId?.takeIf { VALID_ID.matches(it) } ?: DEFAULT_ID

            val rawField = extraObj.stringOrNull("captchaField") ?: root.stringOrNull("captchaField")
            // Explicitly blank captchaField selects Coolapk's `validate` Cookie protocol.
            val field = when {
                rawField == null -> DEFAULT_FIELD
                rawField.trim().isEmpty() -> ""
                VALID_FIELD.matches(rawField.trim()) -> rawField.trim()
                else -> DEFAULT_FIELD
            }
            return CaptchaChallenge(captchaId = captchaId, field = field)
        }

        private fun parseExtraObject(element: JsonElement?): JsonObject? {
            if (element == null || element.isJsonNull) return null
            if (element.isJsonObject) return element.asJsonObject
            if (element.isJsonPrimitive && element.asJsonPrimitive.isString) {
                return runCatching { JsonParser.parseString(element.asString) }.getOrNull()
                    ?.takeIf { it.isJsonObject }?.asJsonObject
            }
            return null
        }

        private fun JsonObject.stringOrNull(key: String): String? {
            val el = get(key) ?: return null
            return if (el.isJsonPrimitive) runCatching { el.asString }.getOrNull() else null
        }
    }
}
