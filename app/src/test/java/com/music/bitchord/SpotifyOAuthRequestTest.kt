package com.music.bitchord

import com.music.bitchord.auth.SpotifyOAuthRequest
import java.net.URI
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpotifyOAuthRequestTest {
    private fun params(url: String): Map<String, String> =
        URI(url).rawQuery.orEmpty().split("&").associate { part ->
            val key = URLDecoder.decode(part.substringBefore("="), StandardCharsets.UTF_8.name())
            val value = URLDecoder.decode(part.substringAfter("=", ""), StandardCharsets.UTF_8.name())
            key to value
        }

    @Test fun createsAuthorizationCodePkceRequest() {
        val pending = SpotifyOAuthRequest.create(
            "public-client-id",
            "com.nova.music://spotify-callback",
        )
        val query = params(pending.authorizationUrl)
        assertEquals("public-client-id", query["client_id"])
        assertEquals("code", query["response_type"])
        assertEquals("com.nova.music://spotify-callback", query["redirect_uri"])
        assertEquals("S256", query["code_challenge_method"])
        assertEquals(pending.pkce.codeChallenge, query["code_challenge"])
        assertEquals(pending.pkce.state, query["state"])
        assertTrue(query["scope"].orEmpty().contains("user-library-read"))
        assertFalse(query.containsKey("client_secret"))
    }

    @Test fun acceptsOnlyMatchingRedirectAndState() {
        val pending = SpotifyOAuthRequest.create("client", "com.nova.music://spotify-callback")
        val callback = "com.nova.music://spotify-callback?code=auth-code&state=${pending.pkce.state}"
        val result = SpotifyOAuthRequest.parseCallback(callback, pending)
        assertEquals(SpotifyOAuthRequest.Callback.Authorized("auth-code"), result)

        val wrongState = "com.nova.music://spotify-callback?code=auth-code&state=wrong"
        assertEquals(SpotifyOAuthRequest.Callback.Invalid,
            SpotifyOAuthRequest.parseCallback(wrongState, pending))
        val wrongHost = "com.nova.music://attacker?code=auth-code&state=${pending.pkce.state}"
        assertEquals(SpotifyOAuthRequest.Callback.Invalid,
            SpotifyOAuthRequest.parseCallback(wrongHost, pending))
    }

    @Test fun surfacesProviderDenialOnlyAfterStateValidation() {
        val pending = SpotifyOAuthRequest.create("client", "com.nova.music://spotify-callback")
        val denied = "com.nova.music://spotify-callback?error=access_denied&state=${pending.pkce.state}"
        assertEquals(SpotifyOAuthRequest.Callback.Failed("access_denied"),
            SpotifyOAuthRequest.parseCallback(denied, pending))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsBlankClientId() {
        SpotifyOAuthRequest.create(" ", "com.nova.music://spotify-callback")
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInsecureHttpRedirect() {
        SpotifyOAuthRequest.create("client", "http://example.com/callback")
    }
}
