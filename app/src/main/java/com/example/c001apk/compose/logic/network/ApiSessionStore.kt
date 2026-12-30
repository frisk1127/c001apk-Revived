package com.example.c001apk.compose.logic.network

import android.content.Context
import android.content.SharedPreferences
import com.example.c001apk.compose.util.CookieUtil
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.HttpUrl
import java.net.URLEncoder
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

data class ApiSessionContext(
    val generation: Long,
    val identity: String,
    val revision: Long,
)

/**
 * Persists Coolapk API session cookie (SESSID) and accepted captcha validation proof
 * scoped to the active account/device identity. Never logs stored token/cookie values.
 */
@Singleton
class ApiSessionStore @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val processId = UUID.randomUUID().toString()
    private val lock = Any()

    private var revision: Long = 0L

    // In-memory validation proof used during the active retry before server confirmation.
    private var pendingValidation: String? = null
    private var pendingGeneration: Long = -1L
    private var pendingIdentity: String = ""
    private var pendingSessionHash: String = ""
    private var pendingExpiresAt: Long = 0L

    fun capture(generation: Long, identity: String): ApiSessionContext = synchronized(lock) {
        ApiSessionContext(generation = generation, identity = identity, revision = revision)
    }

    fun cookieFor(url: HttpUrl, identity: String): String = synchronized(lock) {
        if (!allows(url)) return@synchronized ""
        val record = readSessidRecord(identity) ?: return@synchronized ""
        val domain = record.domain
        val path = record.path
        if (domain != "coolapk.com" && domain != url.host) return@synchronized ""
        val reqPath = url.encodedPath
        val prefix = if (path.endsWith("/")) path else "$path/"
        if (reqPath != path && !reqPath.startsWith(prefix)) return@synchronized ""
        "SESSID=${record.value}"
    }

    fun sessionHash(identity: String): String = synchronized(lock) {
        sha256(readSessidRecord(identity)?.value.orEmpty())
    }

    fun saveSessid(
        url: HttpUrl,
        setCookieHeaders: List<String>,
        context: ApiSessionContext,
        currentGeneration: Long,
        currentIdentity: String,
    ): String? = synchronized(lock) {
        if (!allows(url)) return@synchronized null
        if (context.generation != currentGeneration ||
            context.identity != currentIdentity ||
            context.revision != revision
        ) {
            return@synchronized null
        }

        val now = System.currentTimeMillis()
        for (header in setCookieHeaders) {
            val cookie = parseSessidHeader(url, header, now) ?: continue
            if (cookie.value.isEmpty() || cookie.expiresAt <= now) {
                clearLocked()
                return@synchronized null
            }
            if (!VALID_SESSID.matches(cookie.value)) continue
            revision++
            prefs.edit()
                .putString(KEY_SESSID_IDENTITY, context.identity)
                .putString(KEY_SESSID_VALUE, cookie.value)
                .putString(KEY_SESSID_DOMAIN, cookie.domain)
                .putString(KEY_SESSID_PATH, cookie.path)
                .putLong(KEY_SESSID_EXPIRES, cookie.expiresAt)
                .apply()
            CookieUtil.SESSID = "SESSID=${cookie.value}"
            return@synchronized sha256(cookie.value)
        }
        return@synchronized sha256(readSessidRecord(context.identity)?.value.orEmpty())
    }

    fun setPendingValidation(proof: String, context: ApiSessionContext): String = synchronized(lock) {
        val encoded = URLEncoder.encode(proof, "UTF-8")
        pendingValidation = encoded
        pendingGeneration = context.generation
        pendingIdentity = context.identity
        pendingSessionHash = sha256(readSessidRecord(context.identity)?.value.orEmpty())
        pendingExpiresAt = System.currentTimeMillis() + VALIDATION_TTL_MS
        encoded
    }

    fun currentValidation(generation: Long, identity: String): String? = synchronized(lock) {
        val now = System.currentTimeMillis()
        val currentHash = sha256(readSessidRecord(identity)?.value.orEmpty())
        if (pendingValidation != null) {
            if (pendingGeneration == generation &&
                pendingIdentity == identity &&
                pendingSessionHash == currentHash &&
                pendingExpiresAt > now
            ) {
                return@synchronized pendingValidation
            }
            clearPendingLocked()
        }
        val storedIdentity = prefs.getString(KEY_VAL_IDENTITY, null) ?: return@synchronized null
        val storedSession = prefs.getString(KEY_VAL_SESSION, null) ?: return@synchronized null
        val storedProcess = prefs.getString(KEY_VAL_PROCESS, null)
        val storedGen = prefs.getLong(KEY_VAL_GENERATION, -1L)
        val storedExpires = prefs.getLong(KEY_VAL_EXPIRES, 0L)
        val storedValue = prefs.getString(KEY_VAL_VALUE, null) ?: return@synchronized null
        if (storedIdentity != identity ||
            storedSession != currentHash ||
            (storedProcess == processId && storedGen != generation) ||
            storedExpires <= now
        ) {
            return@synchronized null
        }
        storedValue
    }

    fun persistValidation(
        encodedProof: String,
        context: ApiSessionContext,
        acceptedSessionHash: String,
        currentGeneration: Long,
        currentIdentity: String,
    ) = synchronized(lock) {
        if (context.generation != currentGeneration || context.identity != currentIdentity) {
            return@synchronized
        }
        val currentHash = sha256(readSessidRecord(currentIdentity)?.value.orEmpty())
        if (acceptedSessionHash != currentHash) return@synchronized
        prefs.edit()
            .putString(KEY_VAL_IDENTITY, context.identity)
            .putString(KEY_VAL_SESSION, acceptedSessionHash)
            .putString(KEY_VAL_PROCESS, processId)
            .putLong(KEY_VAL_GENERATION, context.generation)
            .putString(KEY_VAL_VALUE, encodedProof)
            .putLong(KEY_VAL_EXPIRES, System.currentTimeMillis() + VALIDATION_TTL_MS)
            .apply()
        clearPendingLocked()
    }

    fun invalidateValidation() = synchronized(lock) {
        clearPendingLocked()
        prefs.edit()
            .remove(KEY_VAL_IDENTITY)
            .remove(KEY_VAL_SESSION)
            .remove(KEY_VAL_PROCESS)
            .remove(KEY_VAL_GENERATION)
            .remove(KEY_VAL_VALUE)
            .remove(KEY_VAL_EXPIRES)
            .apply()
    }

    fun clear() = synchronized(lock) {
        clearLocked()
    }

    private fun clearLocked() {
        revision++
        CookieUtil.SESSID = ""
        clearPendingLocked()
        prefs.edit().clear().apply()
    }

    private fun clearPendingLocked() {
        pendingValidation = null
        pendingGeneration = -1L
        pendingIdentity = ""
        pendingSessionHash = ""
        pendingExpiresAt = 0L
    }

    private data class SessidRecord(
        val value: String,
        val domain: String,
        val path: String,
    )

    private fun readSessidRecord(identity: String): SessidRecord? {
        val storedIdentity = prefs.getString(KEY_SESSID_IDENTITY, null) ?: return null
        val expiresAt = prefs.getLong(KEY_SESSID_EXPIRES, 0L)
        if (storedIdentity != identity || expiresAt <= System.currentTimeMillis()) return null
        val value = prefs.getString(KEY_SESSID_VALUE, null) ?: return null
        val domain = prefs.getString(KEY_SESSID_DOMAIN, null) ?: return null
        val path = prefs.getString(KEY_SESSID_PATH, null) ?: return null
        return SessidRecord(value = value, domain = domain, path = path)
    }

    companion object {
        private const val PREFS_NAME = "coolapk_api_session"
        private const val MAX_SESSID_AGE_MS = 7L * 24L * 60L * 60L * 1000L
        private const val VALIDATION_TTL_MS = 24L * 60L * 60L * 1000L
        private val ALLOWED_HOSTS = setOf("api.coolapk.com", "api2.coolapk.com")
        private val VALID_SESSID = Regex("^[A-Za-z0-9,._~%+/-]{1,512}$")

        private const val KEY_SESSID_IDENTITY = "sessid_identity"
        private const val KEY_SESSID_VALUE = "sessid_value"
        private const val KEY_SESSID_DOMAIN = "sessid_domain"
        private const val KEY_SESSID_PATH = "sessid_path"
        private const val KEY_SESSID_EXPIRES = "sessid_expires"

        private const val KEY_VAL_IDENTITY = "val_identity"
        private const val KEY_VAL_SESSION = "val_session"
        private const val KEY_VAL_PROCESS = "val_process"
        private const val KEY_VAL_GENERATION = "val_generation"
        private const val KEY_VAL_VALUE = "val_value"
        private const val KEY_VAL_EXPIRES = "val_expires"

        fun allows(url: HttpUrl): Boolean =
            url.isHttps && url.port == 443 && url.host in ALLOWED_HOSTS

        internal data class ParsedSessid(
            val value: String,
            val domain: String,
            val path: String,
            val expiresAt: Long,
        )

        /**
         * Parses a SESSID Set-Cookie header without invoking OkHttp's PublicSuffixDatabase
         * (which requires okhttp3/internal/publicsuffix/publicsuffixes.gz stripped by APK packaging).
         */
        internal fun parseSessidHeader(url: HttpUrl, header: String, nowMs: Long): ParsedSessid? {
            val segments = header.split(';')
            val pair = segments.firstOrNull()?.trim() ?: return null
            val eq = pair.indexOf('=')
            if (eq <= 0) return null
            if (pair.substring(0, eq).trim() != "SESSID") return null
            val value = pair.substring(eq + 1).trim()

            val hostLower = url.host.lowercase(Locale.ROOT)
            var domain = hostLower
            val lastSlash = url.encodedPath.lastIndexOf('/')
            var path = if (lastSlash <= 0) "/" else url.encodedPath.substring(0, lastSlash)
            var maxAgeSeconds: Long? = null
            var expiresDateMs: Long? = null

            for (i in 1 until segments.size) {
                val attr = segments[i].trim()
                if (attr.isEmpty()) continue
                val attrEq = attr.indexOf('=')
                val attrName = (if (attrEq >= 0) attr.substring(0, attrEq) else attr)
                    .trim().lowercase(Locale.ROOT)
                val attrValue = if (attrEq >= 0) attr.substring(attrEq + 1).trim() else ""
                when (attrName) {
                    "domain" -> if (attrValue.isNotEmpty()) {
                        domain = attrValue.removePrefix(".").lowercase(Locale.ROOT)
                    }
                    "path" -> if (attrValue.startsWith("/")) {
                        path = attrValue
                    }
                    "max-age" -> {
                        maxAgeSeconds = attrValue.toLongOrNull()
                    }
                    "expires" -> if (attrValue.isNotEmpty()) {
                        expiresDateMs = parseHttpDate(attrValue)
                    }
                }
            }

            if (domain != "coolapk.com" && domain != hostLower) return null
            if (!path.startsWith("/") || path.length > 256) return null

            val maxCap = nowMs + MAX_SESSID_AGE_MS
            val expiresAt = when {
                maxAgeSeconds != null -> {
                    if (maxAgeSeconds <= 0L) 0L
                    else nowMs + minOf(maxAgeSeconds, MAX_SESSID_AGE_MS / 1000L) * 1000L
                }
                expiresDateMs != null -> minOf(expiresDateMs, maxCap)
                else -> maxCap
            }
            return ParsedSessid(value = value, domain = domain, path = path, expiresAt = expiresAt)
        }

        private fun parseHttpDate(raw: String): Long? {
            val patterns = arrayOf(
                "EEE, dd MMM yyyy HH:mm:ss zzz",
                "EEE, dd-MMM-yyyy HH:mm:ss zzz",
                "EEE, dd MMM yy HH:mm:ss zzz",
            )
            for (pattern in patterns) {
                val parsed = runCatching {
                    SimpleDateFormat(pattern, Locale.US).apply {
                        timeZone = TimeZone.getTimeZone("GMT")
                    }.parse(raw)?.time
                }.getOrNull()
                if (parsed != null) return parsed
            }
            return null
        }

        fun identityFor(
            xAppDevice: String,
            isLogin: Boolean,
            uid: String,
            token: String,
        ): String {
            val raw = "$xAppDevice|$isLogin|${if (isLogin) uid else ""}|${if (isLogin) token else ""}"
            return sha256(raw)
        }

        private fun sha256(input: String): String {
            val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
            val sb = StringBuilder(bytes.size * 2)
            for (b in bytes) {
                val hex = Integer.toHexString(b.toInt() and 0xff)
                if (hex.length == 1) sb.append('0')
                sb.append(hex)
            }
            return sb.toString()
        }
    }
}
