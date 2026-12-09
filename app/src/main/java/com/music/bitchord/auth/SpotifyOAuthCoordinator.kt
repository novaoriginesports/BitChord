package com.music.bitchord.auth

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.music.bitchord.BuildConfig

/**
 * Android boundary for Spotify Authorization Code + PKCE.
 *
 * Opens the system browser (never an embedded WebView), persists one pending
 * verifier/state in encrypted preferences, and consumes only this app's
 * registered callback before exchanging the one-time authorization code.
 */
class SpotifyOAuthCoordinator(
    context: Context,
    private val clientId: String = BuildConfig.SPOTIFY_CLIENT_ID,
    private val authStore: AuthStore = AuthStore(context.applicationContext),
    private val tokenClient: SpotifyTokenClient = SpotifyTokenClient(
        clientId = clientId,
        authStore = authStore,
    ),
) {
    sealed interface CallbackResult {
        data class Connected(val token: SpotifyTokenClient.Token) : CallbackResult
        data class Rejected(val reason: String) : CallbackResult
        data object NotForSpotify : CallbackResult
    }

    /** Creates and saves a one-time PKCE request, then opens Spotify in browser. */
    fun begin(context: Context): Result<String> = runCatching {
        require(clientId.isNotBlank()) {
            "Spotify Client ID configure nahi hai. local.properties mein SPOTIFY_CLIENT_ID add karein."
        }
        val redirectUri = "${BuildConfig.APPLICATION_ID}://spotify-callback"
        val pending = SpotifyOAuthRequest.create(clientId, redirectUri)
        authStore.setSettingSecret(KEY_PENDING_REDIRECT, pending.redirectUri)
        authStore.setSettingSecret(KEY_PENDING_VERIFIER, pending.pkce.codeVerifier)
        authStore.setSettingSecret(KEY_PENDING_CHALLENGE, pending.pkce.codeChallenge)
        authStore.setSettingSecret(KEY_PENDING_STATE, pending.pkce.state)

        val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(pending.authorizationUrl))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(browserIntent)
        pending.authorizationUrl
    }

    /** Returns NotForSpotify for unrelated app links; pending state is single-use. */
    suspend fun complete(callbackUri: Uri?): CallbackResult {
        if (callbackUri == null ||
            !callbackUri.scheme.equals(BuildConfig.APPLICATION_ID, ignoreCase = true) ||
            !callbackUri.host.equals("spotify-callback", ignoreCase = true)
        ) return CallbackResult.NotForSpotify

        val redirect = authStore.settingSecret(KEY_PENDING_REDIRECT)
        val verifier = authStore.settingSecret(KEY_PENDING_VERIFIER)
        val challenge = authStore.settingSecret(KEY_PENDING_CHALLENGE)
        val state = authStore.settingSecret(KEY_PENDING_STATE)
        if (redirect == null || verifier == null || challenge == null || state == null) {
            clearPending()
            return CallbackResult.Rejected("Spotify sign-in request nahi mila ya expire ho gaya.")
        }

        val pending = SpotifyOAuthRequest.Pending(
            authorizationUrl = "",
            redirectUri = redirect,
            pkce = SpotifyPkce.restore(verifier, challenge, state),
        )
        val parsed = SpotifyOAuthRequest.parseCallback(callbackUri.toString(), pending)
        clearPending()

        return when (parsed) {
            is SpotifyOAuthRequest.Callback.Authorized -> when (
                val result = tokenClient.exchangeAuthorizationCode(parsed.code, pending)
            ) {
                is SpotifyTokenClient.Result.Success -> CallbackResult.Connected(result.token)
                is SpotifyTokenClient.Result.Failure -> CallbackResult.Rejected(result.message)
            }
            is SpotifyOAuthRequest.Callback.Failed ->
                CallbackResult.Rejected("Spotify authorization: ${parsed.error}")
            SpotifyOAuthRequest.Callback.Invalid ->
                CallbackResult.Rejected("Spotify callback verify nahi ho saka.")
        }
    }

    fun signOut() = tokenClient.clear()

    private fun clearPending() {
        authStore.setSettingSecret(KEY_PENDING_REDIRECT, null)
        authStore.setSettingSecret(KEY_PENDING_VERIFIER, null)
        authStore.setSettingSecret(KEY_PENDING_CHALLENGE, null)
        authStore.setSettingSecret(KEY_PENDING_STATE, null)
    }

    private companion object {
        const val KEY_PENDING_REDIRECT = "spotify_oauth_pending_redirect"
        const val KEY_PENDING_VERIFIER = "spotify_oauth_pending_verifier"
        const val KEY_PENDING_CHALLENGE = "spotify_oauth_pending_challenge"
        const val KEY_PENDING_STATE = "spotify_oauth_pending_state"
    }
}
