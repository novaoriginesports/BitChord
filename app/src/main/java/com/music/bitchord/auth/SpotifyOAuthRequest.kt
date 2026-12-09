package com.music.bitchord.auth

import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Builds and validates Spotify's public Authorization Code + PKCE redirect.
 *
 * The Client ID is public app configuration, never a client secret. The caller
 * must persist the verifier/state only for the lifetime of one auth attempt,
 * exchange the returned code over HTTPS, and store tokens in AuthStore.
 */
object SpotifyOAuthRequest {
    private const val AUTHORIZE_ENDPOINT = "https://accounts.spotify.com/authorize"
    val scopes: List<String> = listOf(
        "user-read-private",
        "user-read-email",
        "user-library-read",
        "playlist-read-private",
        "playlist-read-collaborative",
    )

    data class Pending(
        val authorizationUrl: String,
        val redirectUri: String,
        val pkce: SpotifyPkce,
    )

    sealed interface Callback {
        data class Authorized(val code: String) : Callback
        data class Failed(val error: String) : Callback
        data object Invalid : Callback
    }

    fun create(clientId: String, redirectUri: String): Pending {
        require(clientId.isNotBlank()) { "Spotify Client ID is required" }
        val redirect = URI(redirectUri)
        require(redirect.isAbsolute && redirect.scheme != null) { "Redirect URI must be absolute" }
        require(redirect.rawFragment == null && redirect.rawUserInfo == null) {
            "Redirect URI cannot contain a fragment or user info"
        }
        require(redirect.scheme.equals("https", true) ||
            (!redirect.scheme.equals("http", true) &&
                redirect.scheme.matches(Regex("[A-Za-z][A-Za-z0-9+.-]*")) && redirect.host != null)) {
            "Use HTTPS or an app-specific custom scheme with a host"
        }

        val pkce = SpotifyPkce.create()
        val params = linkedMapOf(
            "client_id" to clientId.trim(),
            "response_type" to "code",
            "redirect_uri" to redirectUri,
            "code_challenge_method" to "S256",
            "code_challenge" to pkce.codeChallenge,
            "state" to pkce.state,
            "scope" to scopes.joinToString(" "),
        )
        val query = params.entries.joinToString("&") { (key, value) ->
            "${encode(key)}=${encode(value)}"
        }
        return Pending("$AUTHORIZE_ENDPOINT?$query", redirectUri, pkce)
    }

    /** Accepts only the exact registered redirect and a matching CSRF state. */
    fun parseCallback(callbackUri: String?, pending: Pending): Callback {
        val callback = runCatching { URI(callbackUri ?: return Callback.Invalid) }.getOrNull()
            ?: return Callback.Invalid
        val expected = runCatching { URI(pending.redirectUri) }.getOrNull()
            ?: return Callback.Invalid
        if (!sameRedirect(callback, expected)) return Callback.Invalid

        val params = callback.rawQuery.orEmpty().split("&")
            .filter { it.isNotEmpty() }
            .mapNotNull { part ->
                val key = decode(part.substringBefore("="))
                val value = decode(part.substringAfter("=", ""))
                key?.let { it to value }
            }.toMap()

        if (!pending.pkce.acceptsState(params["state"])) return Callback.Invalid
        params["error"]?.takeIf { it.isNotBlank() }?.let { return Callback.Failed(it) }
        val code = params["code"]?.takeIf { it.isNotBlank() } ?: return Callback.Invalid
        return Callback.Authorized(code)
    }

    private fun sameRedirect(actual: URI, expected: URI): Boolean =
        actual.scheme.equals(expected.scheme, true) &&
            actual.rawAuthority.equals(expected.rawAuthority, true) &&
            actual.rawPath == expected.rawPath

    private fun encode(value: String): String =
        URLEncoder.encode(value, StandardCharsets.UTF_8.name())

    private fun decode(value: String): String? =
        runCatching { URLDecoder.decode(value, StandardCharsets.UTF_8.name()) }.getOrNull()
}
