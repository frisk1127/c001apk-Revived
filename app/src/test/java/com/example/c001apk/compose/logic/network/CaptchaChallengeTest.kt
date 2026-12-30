package com.example.c001apk.compose.logic.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CaptchaChallengeTest {
    @Test
    fun parsesGuestCookieProtocolChallenge() {
        val body = """
            {
              "message": "当前访问需要验证码",
              "messageStatus": "err_request_captcha_v2",
              "messageExtra": "{\"message\":\"当前访问需要验证码\",\"messageStatus\":\"err_request_captcha_v2\",\"captchaType\":\"NEC\",\"captchaId\":\"5fc4c10eccd64d178982bc560da43a91\",\"captchaField\":\"\"}",
              "code": 403
            }
        """.trimIndent()
        val challenge = CaptchaChallenge.fromBody(body)
        assertNotNull(challenge)
        assertEquals("5fc4c10eccd64d178982bc560da43a91", challenge!!.captchaId)
        assertEquals("", challenge.field)
        assertTrue(challenge.usesCookieProtocol)

        val proof = challenge.proof("valid_token_payload_123")
        assertEquals("NEC:5fc4c10e:valid_token_payload_123", proof)
        assertTrue(challenge.acceptsProof(proof))
        assertFalse(challenge.acceptsProof("NEC:00000000:valid_token_payload_123"))
        assertNull(challenge.proof("bad token with space"))
    }

    @Test
    fun defaultsToFormFieldWhenCaptchaFieldMissing() {
        val body = """
            {
              "messageStatus": "err_request_captcha_v2",
              "messageExtra": {"captchaId": "414e5c9b866a03db03f860a1a9101672"}
            }
        """.trimIndent()
        val challenge = CaptchaChallenge.fromBody(body)
        assertNotNull(challenge)
        assertEquals("_v2_post_token", challenge!!.field)
        assertFalse(challenge.usesCookieProtocol)
    }

    @Test
    fun ignoresNormalApiResponses() {
        assertNull(CaptchaChallenge.fromBody("""{"data":[{"id":"1"}]}"""))
        assertNull(CaptchaChallenge.fromBody("""{"messageStatus":"err_request_captcha","message":"验证码"}"""))
        assertNull(CaptchaChallenge.fromBody("not json"))
    }
}
