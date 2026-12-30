package com.example.c001apk.compose.util

import com.example.c001apk.compose.constant.Constants
import com.example.c001apk.compose.constant.Constants.APP_ID
import com.example.c001apk.compose.constant.Constants.CHANNEL
import com.example.c001apk.compose.constant.Constants.DARK_MODE
import com.example.c001apk.compose.constant.Constants.LOCALE
import com.example.c001apk.compose.constant.Constants.MODE
import com.example.c001apk.compose.constant.Constants.REQUEST_WITH
import com.example.c001apk.compose.logic.datastore.UserPreferencesCompat
import com.example.c001apk.compose.logic.network.ApiSessionStore
import com.example.c001apk.compose.logic.network.CaptchaChallenge
import com.example.c001apk.compose.logic.network.CaptchaCoordinator
import com.example.c001apk.compose.logic.network.CaptchaVerifyOutcome
import com.example.c001apk.compose.logic.network.TokenV3
import com.example.c001apk.compose.logic.repository.UserPreferencesRepository
import com.example.c001apk.compose.util.TokenDeviceUtils.getTokenV2
import com.google.gson.JsonParser
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.FormBody
import okhttp3.Interceptor
import okhttp3.MultipartBody
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import javax.inject.Inject

/**
 * Created by bggRGjQaUbCoE on 2024/6/3
 */
class AddCookiesInterceptor @Inject constructor(
    private val preferences: UserPreferencesRepository,
    private val apiSessionStore: ApiSessionStore,
    private val captchaCoordinator: CaptchaCoordinator,
) : Interceptor {

    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        var session = runBlocking { preferences.data.first() }
        val host = original.url.host
        if (host != "coolapk.com" && !host.endsWith(".coolapk.com")) {
            return chain.proceed(original.newBuilder().header("User-Agent", session.userAgent).build())
        }
        if (session.protocolRevision < UserPreferencesCompat.CURRENT_PROTOCOL_REVISION) {
            runBlocking { preferences.migrateProtocolParams() }
            session = runBlocking { preferences.data.first() }
        }

        val isApiHost = ApiSessionStore.allows(original.url)
        val identity = ApiSessionStore.identityFor(
            xAppDevice = session.xAppDevice,
            isLogin = session.isLogin,
            uid = session.uid,
            token = session.token,
        )
        val sessionContext = if (isApiHost) {
            apiSessionStore.capture(session.sessionGeneration, identity)
        } else {
            null
        }
        val requestEpoch = captchaCoordinator.currentEpoch()
        val sentValidation = if (isApiHost) {
            apiSessionStore.currentValidation(session.sessionGeneration, identity)
        } else {
            null
        }

        val initialRequest = buildSignedRequest(
            original = original,
            session = session,
            identity = identity,
            validationCookie = sentValidation,
            extraField = null,
        )
        val response = chain.proceed(initialRequest)
        val afterInitial = verifySessionUnchanged(session, response)

        if (!isApiHost) return response

        val afterIdentity = ApiSessionStore.identityFor(
            xAppDevice = afterInitial.xAppDevice,
            isLogin = afterInitial.isLogin,
            uid = afterInitial.uid,
            token = afterInitial.token,
        )
        if (sessionContext != null) {
            apiSessionStore.saveSessid(
                url = initialRequest.url,
                setCookieHeaders = response.headers("Set-Cookie"),
                context = sessionContext,
                currentGeneration = afterInitial.sessionGeneration,
                currentIdentity = afterIdentity,
            )
        }

        if (original.url.encodedPath in SILENT_CAPTCHA_PATHS) return response
        val peekedBody = peekJsonBody(response) ?: return response
        val challenge = CaptchaChallenge.fromBody(peekedBody) ?: return response

        // If another concurrent request already established a newer validate cookie, reuse it once.
        if (challenge.usesCookieProtocol) {
            val latestValidation = apiSessionStore.currentValidation(session.sessionGeneration, identity)
            if (latestValidation != null && latestValidation != sentValidation) {
                response.close()
                return retryWithValidation(
                    chain = chain,
                    original = original,
                    session = session,
                    identity = identity,
                    validationCookie = latestValidation,
                    extraField = null,
                    persistOnSuccess = null,
                )
            }
        }

        val outcome = captchaCoordinator.requestVerification(
            challenge = challenge,
            requestEpoch = requestEpoch,
            onBeforePrompt = {
                if (challenge.usesCookieProtocol) {
                    apiSessionStore.invalidateValidation()
                }
            },
        )

        return when (outcome) {
            is CaptchaVerifyOutcome.CompletedByPeer -> {
                if (!challenge.usesCookieProtocol) return response
                val peerValidation = apiSessionStore.currentValidation(session.sessionGeneration, identity)
                    ?: return response
                response.close()
                retryWithValidation(
                    chain = chain,
                    original = original,
                    session = session,
                    identity = identity,
                    validationCookie = peerValidation,
                    extraField = null,
                    persistOnSuccess = null,
                )
            }

            is CaptchaVerifyOutcome.Verified -> {
                val current = runBlocking { preferences.data.first() }
                if (!sameSessionIdentity(session, current)) {
                    return response
                }
                val retryContext = apiSessionStore.capture(session.sessionGeneration, identity)
                if (challenge.usesCookieProtocol) {
                    val encodedProof = apiSessionStore.setPendingValidation(outcome.proof, retryContext)
                    response.close()
                    retryWithValidation(
                        chain = chain,
                        original = original,
                        session = session,
                        identity = identity,
                        validationCookie = encodedProof,
                        extraField = null,
                        persistOnSuccess = Pair(encodedProof, retryContext),
                    )
                } else {
                    response.close()
                    retryWithValidation(
                        chain = chain,
                        original = original,
                        session = session,
                        identity = identity,
                        validationCookie = apiSessionStore.currentValidation(session.sessionGeneration, identity),
                        extraField = challenge.field to outcome.proof,
                        persistOnSuccess = null,
                    )
                }
            }

            CaptchaVerifyOutcome.Cancelled,
            CaptchaVerifyOutcome.Unavailable,
            -> response
        }
    }

    private fun retryWithValidation(
        chain: Interceptor.Chain,
        original: Request,
        session: UserPreferencesCompat,
        identity: String,
        validationCookie: String?,
        extraField: Pair<String, String>?,
        persistOnSuccess: Pair<String, com.example.c001apk.compose.logic.network.ApiSessionContext>?,
    ): Response {
        val retryContext = persistOnSuccess?.second
            ?: apiSessionStore.capture(session.sessionGeneration, identity)
        val retryRequest = buildSignedRequest(
            original = original,
            session = session,
            identity = identity,
            validationCookie = validationCookie,
            extraField = extraField,
        )
        val retried = chain.proceed(retryRequest)
        val afterRetry = verifySessionUnchanged(session, retried)
        val afterIdentity = ApiSessionStore.identityFor(
            xAppDevice = afterRetry.xAppDevice,
            isLogin = afterRetry.isLogin,
            uid = afterRetry.uid,
            token = afterRetry.token,
        )
        val acceptedSession = apiSessionStore.saveSessid(
            url = retryRequest.url,
            setCookieHeaders = retried.headers("Set-Cookie"),
            context = retryContext,
            currentGeneration = afterRetry.sessionGeneration,
            currentIdentity = afterIdentity,
        )

        if (persistOnSuccess != null) {
            val retriedPeek = peekJsonBody(retried)
            if (CaptchaChallenge.fromBody(retriedPeek) != null) {
                apiSessionStore.invalidateValidation()
            } else if (acceptedSession != null && isAcceptedApiJson(retriedPeek)) {
                apiSessionStore.persistValidation(
                    encodedProof = persistOnSuccess.first,
                    context = persistOnSuccess.second,
                    acceptedSessionHash = acceptedSession,
                    currentGeneration = afterRetry.sessionGeneration,
                    currentIdentity = afterIdentity,
                )
            }
        }
        return retried
    }

    private fun buildSignedRequest(
        original: Request,
        session: UserPreferencesCompat,
        identity: String,
        validationCookie: String?,
        extraField: Pair<String, String>?,
    ): Request {
        val prepared = if (extraField != null) {
            attachProofField(original, extraField.first, extraField.second)
        } else {
            original
        }
        val deviceCode = session.xAppDevice
        val versionName = session.versionName.ifBlank { Constants.VERSION_NAME }
        val versionCode = session.versionCode.ifBlank { Constants.VERSION_CODE }
        val apiVersion = session.apiVersion.ifBlank { Constants.API_VERSION }

        val cookieHeader = buildCookieHeader(
            url = prepared.url,
            session = session,
            identity = identity,
            validationCookie = validationCookie,
        )

        val baseRequest = prepared.newBuilder().apply {
            header("User-Agent", session.userAgent)
            header("X-Requested-With", REQUEST_WITH)
            header("X-Sdk-Int", session.sdkInt)
            header("X-Sdk-Locale", LOCALE)
            header("X-App-Id", APP_ID)
            header("X-App-Version", versionName)
            header("X-App-Code", versionCode)
            header("X-Api-Version", apiVersion)
            header("X-App-Device", deviceCode)
            header("X-Dark-Mode", DARK_MODE)
            header("X-App-Channel", CHANNEL)
            header("X-App-Mode", MODE)
            header("X-App-Supported", versionCode)
            if (prepared.body !is MultipartBody) {
                header("Content-Type", "application/x-www-form-urlencoded")
            }
            if (cookieHeader.isNotEmpty()) {
                header("Cookie", cookieHeader)
            } else {
                removeHeader("Cookie")
            }
        }.build().withFeedApiCompatibility()

        val finalApiVersion = baseRequest.header("X-Api-Version")?.toIntOrNull()
            ?: Constants.API_VERSION.toInt()
        val finalAppCode = baseRequest.header("X-App-Code")?.toIntOrNull()
            ?: Constants.VERSION_CODE.toInt()
        val token = if (finalApiVersion >= 14) {
            TokenV3.create(deviceCode = deviceCode, appCode = finalAppCode)
        } else {
            deviceCode.getTokenV2()
        }
        return baseRequest.newBuilder()
            .header("X-App-Token", token)
            .build()
    }

    private fun buildCookieHeader(
        url: okhttp3.HttpUrl,
        session: UserPreferencesCompat,
        identity: String,
        validationCookie: String?,
    ): String {
        val parts = mutableListOf<String>()
        if (session.isLogin) {
            parts += "uid=${session.uid}; username=${session.username}; token=${session.token}"
        }
        val sessid = apiSessionStore.cookieFor(url, identity)
            .ifEmpty { CookieUtil.SESSID.takeIf { it.startsWith("SESSID=") }.orEmpty() }
        if (sessid.isNotEmpty()) {
            parts += sessid
        }
        if (url.isHttps && !validationCookie.isNullOrEmpty()) {
            parts += "validate=$validationCookie"
        }
        return parts.joinToString("; ")
    }

    private fun attachProofField(request: Request, field: String, proof: String): Request {
        val body = request.body
        return when {
            body is FormBody -> {
                val formBuilder = FormBody.Builder()
                for (i in 0 until body.size) {
                    val name = body.name(i)
                    if (name != field) {
                        formBuilder.add(name, body.value(i))
                    }
                }
                formBuilder.add(field, proof)
                request.newBuilder().method(request.method, formBuilder.build()).build()
            }

            body is MultipartBody -> {
                val multiBuilder = MultipartBody.Builder().setType(body.type)
                body.parts.forEach { part -> multiBuilder.addPart(part) }
                multiBuilder.addFormDataPart(field, proof)
                request.newBuilder().method(request.method, multiBuilder.build()).build()
            }

            else -> {
                val newUrl = request.url.newBuilder()
                    .setQueryParameter(field, proof)
                    .build()
                request.newBuilder().url(newUrl).build()
            }
        }
    }

    private fun verifySessionUnchanged(
        session: UserPreferencesCompat,
        response: Response,
    ): UserPreferencesCompat {
        val current = runBlocking { preferences.data.first() }
        if (!sameSessionIdentity(session, current)) {
            response.close()
            throw IOException("会话已更新，请重试")
        }
        return current
    }

    private fun sameSessionIdentity(a: UserPreferencesCompat, b: UserPreferencesCompat): Boolean =
        a.sessionGeneration == b.sessionGeneration &&
            a.xAppDevice == b.xAppDevice &&
            a.isLogin == b.isLogin &&
            (!a.isLogin || (a.uid == b.uid && a.token == b.token))

    private fun peekJsonBody(response: Response): String? {
        if (!response.isSuccessful) return null
        val contentType = response.header("Content-Type").orEmpty()
        if (contentType.isNotEmpty() &&
            !contentType.contains("json", ignoreCase = true) &&
            !contentType.contains("text", ignoreCase = true)
        ) {
            return null
        }
        return runCatching { response.peekBody(PEEK_LIMIT_BYTES).string() }.getOrNull()
    }

    private fun isAcceptedApiJson(rawBody: String?): Boolean {
        if (rawBody.isNullOrBlank()) return false
        val root = runCatching { JsonParser.parseString(rawBody.trim()) }.getOrNull()
            ?.takeIf { it.isJsonObject }?.asJsonObject ?: return false
        val marker = root.get("messageStatus")?.takeIf { it.isJsonPrimitive }?.asString.orEmpty()
        if (marker.startsWith("err_", ignoreCase = true)) return false
        val code = root.get("code")?.takeIf { it.isJsonPrimitive }?.asString?.toIntOrNull()
        if (code != null && code !in setOf(0, 1, 200)) return false
        val status = root.get("status")?.takeIf { it.isJsonPrimitive }?.asString?.toIntOrNull()
        if (status != null && status !in setOf(0, 1)) return false
        return root.has("data") && !root.get("data").isJsonNull
    }

    private companion object {
        const val PEEK_LIMIT_BYTES = 65_536L
        val SILENT_CAPTCHA_PATHS = setOf(
            "/v6/account/checkLoginInfo",
            "/v6/notification/checkCount",
        )
    }
}
