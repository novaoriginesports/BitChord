# NOVA Music — Spotify OAuth setup

NOVA uses Spotify Authorization Code + PKCE in the system browser. It does not ask for a Spotify password inside the app and does not embed a Spotify Client Secret.

## Spotify Developer Dashboard

1. Create an app at https://developer.spotify.com/dashboard.
2. Copy the app's **Client ID** (it is public configuration; never copy the Client Secret into NOVA).
3. Add these Redirect URIs exactly:
   - Production NOVA: `com.nova.music://spotify-callback`
   - Development build: `com.dev.bitchord://spotify-callback`
4. Save the app settings.

## Configure builds

For a local build, add this line to the ignored `local.properties` file:

```properties
SPOTIFY_CLIENT_ID=your_public_client_id
```

For GitHub Actions, add a repository **Actions variable** named `SPOTIFY_CLIENT_ID` with the same Client ID. It is not a secret, and the workflow reads it as a build-time variable. Do not add a Client Secret.

## Current integration boundary

- Sign-in opens the system browser.
- The app callback validates the redirect and CSRF state.
- The authorization code is exchanged with PKCE; access and refresh tokens are stored in AuthStore's encrypted preferences.
- Spotify Web API library browsing is not yet migrated from the legacy private Web Player endpoints. Spotify audio is not extracted or proxied by this OAuth flow.
