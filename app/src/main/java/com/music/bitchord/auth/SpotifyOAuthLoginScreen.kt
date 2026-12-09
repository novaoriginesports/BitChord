package com.music.bitchord.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/** Minimal browser-based Spotify PKCE sign-in surface. */
@Composable
fun SpotifyOAuthLoginScreen(
    clientId: String = "",
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val coordinator = remember(context, clientId) { SpotifyOAuthCoordinator(context, clientId = clientId) }
    var message by remember { mutableStateOf("Secure sign-in opens Spotify in your browser.") }
    var launching by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Connect Spotify",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = "NOVA uses Spotify's official Authorization Code + PKCE sign-in. Your password stays with Spotify; no embedded login page or client secret is used.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(
            enabled = !launching,
            onClick = {
                launching = true
                coordinator.begin(context)
                    .onSuccess {
                        message = "Spotify browser opened. Approve access, then return to NOVA."
                    }
                    .onFailure { error ->
                        message = error.message ?: "Spotify sign-in could not start."
                        launching = false
                    }
            },
        ) {
            Text(if (launching) "Waiting for Spotify…" else "Continue with Spotify")
        }
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
