package com.music.bitchord.auth

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

/**
 * PKCE material for Spotify's Authorization Code flow.
 *
 * This class only creates protocol values; it does not open a WebView, store
 * credentials, or contact Spotify. The caller must keep [state] and
 * [codeVerifier] for one authorization attempt and discard them afterwards.
 */
data class SpotifyPkce private constructor(
    val codeVerifier: String,
    val codeChallenge: String,
    val state: String,
) {
    /** Compare callback state without an early-exit string comparison. */
    fun acceptsState(returnedState: String?): Boolean {
        if (returnedState.isNullOrBlank()) return false
        return MessageDigest.isEqual(
            state.toByteArray(Charsets.US_ASCII),
            returnedState.toByteArray(Charsets.US_ASCII),
        )
    }

    companion object {
        private val random = SecureRandom()
        private const val VERIFIER_BYTES = 32
        private const val STATE_BYTES = 32

        /** Restores a verifier/challenge/state tuple read from encrypted pending-auth storage. */
        fun restore(codeVerifier: String, codeChallenge: String, state: String): SpotifyPkce {
            require(codeVerifier.isNotBlank() && codeChallenge.isNotBlank() && state.isNotBlank()) {
                "PKCE values must not be blank"
            }
            val expectedChallenge = MessageDigest.getInstance("SHA-256")
                .digest(codeVerifier.toByteArray(Charsets.US_ASCII))
                .base64Url()
            require(MessageDigest.isEqual(
                expectedChallenge.toByteArray(Charsets.US_ASCII),
                codeChallenge.toByteArray(Charsets.US_ASCII),
            )) { "PKCE challenge does not match verifier" }
            return SpotifyPkce(codeVerifier, codeChallenge, state)
        }

        /** Creates RFC 7636 S256 values and an independent CSRF state token. */
        fun create(): SpotifyPkce {
            val verifier = randomBytes(VERIFIER_BYTES).base64Url()
            val challenge = MessageDigest.getInstance("SHA-256")
                .digest(verifier.toByteArray(Charsets.US_ASCII))
                .base64Url()
            val state = randomBytes(STATE_BYTES).base64Url()
            return SpotifyPkce(verifier, challenge, state)
        }

        private fun randomBytes(size: Int): ByteArray =
            ByteArray(size).also(random::nextBytes)

        private fun ByteArray.base64Url(): String =
            Base64.getUrlEncoder().withoutPadding().encodeToString(this)
    }
}
