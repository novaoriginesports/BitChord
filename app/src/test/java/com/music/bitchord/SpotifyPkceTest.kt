package com.music.bitchord

import com.music.bitchord.auth.SpotifyPkce
import java.security.MessageDigest
import java.util.Base64
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpotifyPkceTest {
    @Test
    fun `creates RFC 7636 S256 challenge from verifier`() {
        val pkce = SpotifyPkce.create()
        val expected = Base64.getUrlEncoder().withoutPadding().encodeToString(
            MessageDigest.getInstance("SHA-256")
                .digest(pkce.codeVerifier.toByteArray(Charsets.US_ASCII)),
        )
        assertEquals(expected, pkce.codeChallenge)
        assertTrue(pkce.codeVerifier.length in 43..128)
        assertTrue(pkce.codeVerifier.matches(Regex("[A-Za-z0-9._~-]+")))
        assertTrue(pkce.codeChallenge.matches(Regex("[A-Za-z0-9_-]+")))
    }

    @Test
    fun `generates independent state and verifier values`() {
        val first = SpotifyPkce.create()
        val second = SpotifyPkce.create()
        assertNotEquals(first.codeVerifier, second.codeVerifier)
        assertNotEquals(first.state, second.state)
        assertNotEquals(first.codeChallenge, second.codeChallenge)
    }

    @Test
    fun `restores pending values only when challenge matches verifier`() {
        val original = SpotifyPkce.create()
        val restored = SpotifyPkce.restore(
            original.codeVerifier,
            original.codeChallenge,
            original.state,
        )
        assertEquals(original, restored)
        try {
            SpotifyPkce.restore(original.codeVerifier, "incorrect-challenge", original.state)
            throw AssertionError("Expected invalid PKCE challenge to be rejected")
        } catch (_: IllegalArgumentException) {
            // Expected: encrypted pending state must remain internally consistent.
        }
    }

    @Test
    fun `accepts only the exact callback state`() {
        val pkce = SpotifyPkce.create()
        assertTrue(pkce.acceptsState(pkce.state))
        assertFalse(pkce.acceptsState(null))
        assertFalse(pkce.acceptsState(""))
        assertFalse(pkce.acceptsState("wrong-state"))
    }
}
