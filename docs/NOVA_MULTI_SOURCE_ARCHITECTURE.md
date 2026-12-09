# NOVA Music — Multi-Source Architecture

This document is the implementation contract for the NOVA Music fork on
`nova-beast-ui`. It extends the existing BitChord architecture; it is not a
rewrite and must preserve the existing player, queue, library, downloads,
foreground media session, and NOVA branding.

## 1. Existing foundation (reuse; do not duplicate)

- Android application: Kotlin, Jetpack Compose, Media3/ExoPlayer.
- Shared JVM/Kotlin modules: `:shared` and `:sharedUi`.
- Existing YouTube Music / InnerTube client and stream-resolution code.
- Existing pluggable source/add-on mechanism and source health checks.
- Existing Spotify account integration.
- Existing local library, playback queue, offline library, lyrics, and
  foreground media session.
- Existing Go backend is for Listen Together; do not turn it into a music
  proxy or copyrighted audio host.

## 2. Target logical architecture

```text
Compose UI
  └── Unified Search / Source Settings / Track Details
        └── CatalogCoordinator
              ├── SourceRegistry
              │     ├── YouTubeMusicAdapter (existing; preserve)
              │     ├── LicensedCatalogAdapter (only with provider approval)
              │     ├── SpotifyLibraryAdapter (metadata / user library /
              │     │   hand-off to official Spotify app or supported SDK)
              │     ├── LocalLibraryAdapter
              │     └── UserConfiguredModuleAdapter (existing module contract)
              └── TrackMatcher + MetadataMerger
                    └── Unified Track model
                          └── Existing Queue / Media3 PlaybackService
```

The coordinator owns search fan-out, timeout handling, deduplication, source
priority, and error isolation. Adapters return catalog metadata and an
explicit playback capability; they do not silently turn metadata URLs into
audio streams.

## 3. Common source contract

Every adapter must expose:

- Stable source ID and display name.
- Capabilities: search, browse, playlists, library, playback, lyrics, and
  authentication (each independently declared).
- Search and browse methods with cancellation and bounded timeouts.
- A normalized track identity: title, artists, album, duration, artwork,
  explicit flag, provider ID, canonical URL, and source ID.
- Playback resolution only when the provider's official API, SDK, and licence
  expressly permit it.
- Authentication state and a health-check result without exposing tokens.
- Clear errors: unavailable, rate-limited, authentication-required,
  unsupported-region, and provider-policy-blocked.

Never persist access tokens in source configuration or logs. Store secrets in
Android Keystore-backed storage and use OAuth PKCE where supported.

## 4. Provider rules

### YouTube Music

Keep the existing implementation isolated behind its current adapter. Any
new official embedded playback path must use the supported YouTube player and
preserve its required player UI, branding, ads, and playback behaviour. Do not
add a downloader, ad blocker, or a proxy that extracts or republishes streams.
The IFrame Player API is a player-control API, not a licence to detach audio.

### Spotify

Treat Spotify as a connected-library/catalog integration, not a source of
audio bytes for NOVA's own player. Use supported OAuth scopes and official
handoff / playback controls only where eligible. Do not merge Spotify streams,
lyrics, or other Spotify content into another provider's stream. Playback
control endpoints may require Premium and are subject to Spotify's current
developer policy.

### JioSaavn / other catalogues

Do not ship an unofficial or scraped endpoint as a production dependency.
Implement an adapter only after an official API, written permission, or
licensed distribution agreement is available. Until then show the source as
"not configured" rather than implying playback is available.

### Local and user-owned files

Local files remain a first-class playback source through Media3. User-provided
files may be indexed and played subject to Android storage permissions and
the user's rights to those files.

## 5. Unified search behaviour

1. Search only adapters that declare `search` and are enabled.
2. Run requests concurrently with per-source timeout and cancellation.
3. Return successful providers even if another provider fails.
4. Normalize metadata; deduplicate by provider IDs first, then conservative
   title + artist + duration matching.
5. Keep every provider attribution and canonical link visible.
6. Sort by user-selected source priority, then relevance.
7. Never claim that a result is playable until its playback capability has
   been verified.

## 6. Playback routing

The queue stores a normalized track plus its source identity and playback
capability. The playback router chooses only a compatible, authorized route.
It must not substitute a different provider's audio without an explicit,
transparent match. Existing Media3 playback remains the route for local files
and other legally resolvable direct streams. Provider-owned players stay inside
their required SDK/player surface.

## 7. Rollout plan

- Phase 0 — audit existing source/module contracts and current CI build.
- Phase 1 — document and test the normalized source model and registry without
  changing existing playback.
- Phase 2 — route existing YouTube Music and local library through the common
  catalog interface, preserving behaviour.
- Phase 3 — connect Spotify library metadata and official handoff.
- Phase 4 — add any additional catalogue only after official access and
  playback rights are confirmed.
- Phase 5 — add unified search UI, source filters, source health, and settings.
- Phase 6 — run unit tests and the existing `assembleProdDebug` workflow;
  publish the APK only after CI succeeds.

## 8. Non-regression requirements

- Keep the `com.nova.music` production application ID.
- Keep the existing `nova-beast-ui` branch and NOVA Forest palette.
- Do not remove or rename existing modules, source settings, player screens,
  or build workflows.
- No API keys, OAuth secrets, keystores, or user tokens in Git.
- Each implementation phase must build and test before the next phase.
