package com.music.bitchord.auth

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

/**
 * Exchanges Spotify Authorization Code + PKCE grants.
 *
 * This is a public-client flow: no client secret is embedded in the APK.
 * Tokens are persisted only through AuthStore's encrypted credential prefs.
 */
class SpotifyTokenClient(
    private val clientId: String,
    private val authStore: AuthStore,
    private val http: OkHttpClient = OkHttpClient(),
) {
    data class Token(
        val accessToken: String,
        val refreshToken: String?,
        val expiresInSeconds: Long,
        val tokenType: String,
        val scope: String,
    )

    sealed interface Result {
        data class Success(val token: Token) : Result
        data class Failure(val message: String) : Result
    }

    suspend fun exchangeAuthorizationCode(
        code: String,
        pending: SpotifyOAuthRequest.Pending,
    ): Result = withContext(Dispatchers.IO) {
        if (clientId.isBlank() || code.isBlank()) {
            return@withContext Result.Failure("Spotify Client ID or authorization code is missing")
        }
        if (pending.redirectUri.isBlank() || pending.pkce.codeVerifier.isBlank()) {
            return@withContext Result.Failure("Spotify sign-in request has expired")
        }
        postToken(
            FormBody.Builder()
                .add("grant_type", "authorization_code")
                .add("code", code)
                .add("redirect_uri", pending.redirectUri)
                .add("client_id", clientId)
                .add("code_verifier", pending.pkce.codeVerifier)
                .build(),
            preserveRefreshToken = false,
        )
    }

    suspend fun refreshAccessToken(): Result = withContext(Dispatchers.IO) {
        val refreshToken = authStore.settingSecret(KEY_REFRESH_TOKEN)
            ?: return@withContext Result.Failure("Spotify account needs to sign in again")
        if (clientId.isBlank()) {
            return@withContext Result.Failure("Spotify Client ID is not configured")
        }
        postToken(
            FormBody.Builder()
                .add("grant_type", "refresh_token")
                .add("refresh_token", refreshToken)
                .add("client_id", clientId)
                .build(),
            preserveRefreshToken = true,
        )
    }

    fun accessToken(): String? = authStore.settingSecret(KEY_ACCESS_TOKEN)

    fun accessTokenExpiryMillis(): Long =
        authStore.settingSecret(KEY_EXPIRES_AT)?.toLongOrNull() ?: 0L

    fun clear() {
        authStore.setSettingSecret(KEY_ACCESS_TOKEN, null)
        authStore.setSettingSecret(KEY_REFRESH_TOKEN, null)
        authStore.setSettingSecret(KEY_EXPIRES_AT, null)
        authStore.setSettingSecret(KEY_TOKEN_TYPE, null)
        authStore.setSettingSecret(KEY_SCOPE, null)
    }

    private fun postToken(body: FormBody, preserveRefreshToken: Boolean): Result {
        val request = Request.Builder()
            .url(TOKEN_ENDPOINT)
            .post(body)
            .header("Accept", "application/json")
            .build()
        return try {
            http.newCall(request).execute().use { response ->
                val responseBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val providerError = runCatching {
                        JSONObject(responseBody).optString("error")
                    }.getOrNull().orEmpty()
                    return Result.Failure(
                        when (providerError) {
                            "invalid_grant" -> "Spotify sign-in expired or was revoked. Please sign in again."
                            "invalid_client" -> "Spotify Client ID was rejected. Check app configuration."
                            else -> "Spotify token request failed (HTTP ${response.code})"
                        },
                    )
                }
                val json = JSONObject(responseBody)
                val access = json.optString("access_token").takeIf { it.isNotBlank() }
                    ?: return Result.Failure("Spotify returned no access token")
                val refresh = json.optString("refresh_token")
                    .takeIf { it.isNotBlank() }
                    ?: if (preserveRefreshToken) authStore.settingSecret(KEY_REFRESH_TOKEN) else null
                val expires = json.optLong("expires_in", 0L)
                if (expires <= 0L) return Result.Failure("Spotify returned an invalid token lifetime")

                val token = Token(
                    accessToken = access,
                    refreshToken = refresh,
                    expiresInSeconds = expires,
                    tokenType = json.optString("token_type", "Bearer"),
                    scope = json.optString("scope"),
                )
                authStore.setSettingSecret(KEY_ACCESS_TOKEN, token.accessToken)
                if (token.refreshToken != null) {
                    authStore.setSettingSecret(KEY_REFRESH_TOKEN, token.refreshToken)
                }
                authStore.setSettingSecret(
                    KEY_EXPIRES_AT,
                    (System.currentTimeMillis() + expires * 1000L).toString(),
                )
                authStore.setSettingSecret(KEY_TOKEN_TYPE, token.tokenType)
                authStore.setSettingSecret(KEY_SCOPE, token.scope)
                Result.Success(token)
            }
        } catch (_: Exception) {
            Result.Failure("Could not reach Spotify. Check your connection and try again.")
        }
    }

    private companion object {
        const val TOKEN_ENDPOINT = "https://accounts.spotify.com/api/token"
        const val KEY_ACCESS_TOKEN = "spotify_oauth_access_token"
        const val KEY_REFRESH_TOKEN = "spotify_oauth_refresh_token"
        const val KEY_EXPIRES_AT = "spotify_oauth_expires_at"
        const val KEY_TOKEN_TYPE = "spotify_oauth_token_type"
        const val KEY_SCOPE = "spotify_oauth_scope"
    }
}
