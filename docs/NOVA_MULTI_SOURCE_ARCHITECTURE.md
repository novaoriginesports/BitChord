# NOVA Music — Multi-Source Architecture

This is the implementation contract for the NOVA Music fork on `nova-beast-ui`.
It extends the existing app; it is not a rewrite. The verified repository
baseline and risks are recorded in
[`NOVA_SOURCE_ENGINE_AUDIT.md`](NOVA_SOURCE_ENGINE_AUDIT.md).

## 1. Existing foundation (verified)

- Android app: Kotlin, Jetpack Compose, Media3/ExoPlayer.
- Shared Kotlin modules: `:shared` and `:sharedUi`.
- Existing YouTube Music/InnerTube search and stream-resolution path.
- Existing `MusicSource`, `SourceRegistry`, and `SourceResolver` framework.
- Existing addon protocol and legacy module/QuickJS code.
- Existing local media repository, queue, downloads, lyrics, and foreground
  media session.
- A JioSaavn adapter and unofficial endpoint client exist, with JioSaavn
  disabled by default. This is **not** verified as officially licensed; do not
  expand or ship it until provider permission and playback rights are secured.
- Spotify-related WebView login, local playlist storage, and canvas artwork
  exist. A supported Spotify Web API OAuth/PKCE catalogue adapter or authorized
  Spotify audio playback integration has **not** been established by the audit.
- The production Android flavor already uses `com.nova.music`; preserve it.
- The existing `nova-debug-apk.yml` workflow builds `assembleProdDebug`.

## 2. Target logical architecture

```text
NOVA Compose UI
  └── Unified Search / Source Settings / Track Details
        └── CatalogCoordinator (incremental, backwards-compatible)
              ├── Existing SourceRegistry
              │     ├── YouTubeSource (existing)
              │     ├── AddonSource (existing, user-configured)
              │     ├── LocalMediaRepository (existing local files)
              │     ├── SpotifyCatalogAdapter (future; official OAuth only)
              │     └── LicensedCatalogAdapter (future; written permission)
              └── Existing TrackMatcher + SourceResolver
                    └── Existing Queue / Media3 PlaybackService
```

The coordinator owns bounded search fan-out, timeout/cancellation, partial
results, deduplication, attribution, and source priority. Search/catalogue
metadata is distinct from playback permission: a result is playable only when
its provider-approved playback route is explicitly available.

## 3. Source contract and normalized results

Build incrementally around the existing `MusicSource` interface. Do not
replace it in one migration. Add explicit, independently declared capabilities
only when required: search, browse, library, playlists, playback, lyrics, and
authentication.

A normalized catalogue result should retain title, artists, album, duration,
artwork, explicit flag, provider track ID, canonical provider URL, source ID,
and playback capability. Keep the existing `Song` mapping compatible with
queue/history/library until a tested migration is ready.

Never persist OAuth tokens or web-session cookies in source configuration or
logs. Use Android Keystore-backed storage and OAuth PKCE where supported.

## 4. Provider boundaries

### YouTube Music

Preserve the existing adapter and resolver; do not duplicate stream extraction
or replace existing queue/playback paths. Any new official player integration
must use the provider-approved player surface and preserve required branding,
ads, and playback behaviour. Do not add a downloader, ad blocker, or stream
proxy.

### Spotify

Replace the WebView cookie-based login with supported OAuth authorization
code + PKCE before implementing catalogue/library access. Use only supported
Spotify Web API scopes and approved app/player/SDK handoff paths. Spotify
metadata/library access does not grant permission to extract or re-stream audio
through NOVA's Media3 player.

### JioSaavn and other catalogues

The existing JioSaavn client uses an unofficial endpoint; its presence in the
repository is not proof of permission. Keep it disabled/unavailable for public
production until written provider permission and playback rights are confirmed.
Do not add scraping, synthetic client-IP headers, or workarounds for access
controls. Implement future catalogue adapters against official/licensed APIs.

### Local and user-owned files

Keep local media as a first-class source through the existing repository and
Media3 playback. Respect Android storage permissions and user rights.

### User-configured addons

Preserve the existing manifest, sandbox, bounded reads, health checks, and
per-source failure isolation. Do not broaden addon execution privileges.

## 5. Unified search behaviour

1. Query only enabled sources that explicitly support search.
2. Run source queries concurrently with bounded concurrency, timeout, and
   cancellation.
3. Return successful sources even when another source fails.
4. Deduplicate conservatively: provider IDs first, then title + artist +
   duration; retain distinct recordings and source attribution.
5. Expose source filters and source-specific availability/error states.
6. Never label a metadata-only result as playable.
7. Keep existing search and playback behaviour until the replacement passes
   regression tests.

## 6. Playback routing

Reuse `SourceResolver`, `TrackMatcher`, and Media3. Keep provider identity and
playback capability attached to every result. Cross-source substitution must
be transparent and must match the same recording; never substitute provider
audio where the provider requires its own player.

## 7. Rollout plan

- Step 1 — architecture contract (completed).
- Step 2 — audit existing source engine and provider boundaries (completed).
- Step 3 — regression tests and capability model, without playback changes.
- Step 4 — unified multi-source search and source filters.
- Step 5 — supported Spotify OAuth PKCE + metadata/library integration.
- Step 6 — additional licensed catalogue only after written permission.
- Step 7 — targeted tests, `assembleProdDebug`, and APK publication only
  after CI succeeds.

## 8. Non-regression requirements

- Keep `com.nova.music` and NOVA branding.
- Keep the `nova-beast-ui` branch.
- Do not remove or rename existing modules, source settings, player screens,
  queue, downloads, or build workflows.
- No API keys, OAuth secrets, cookies, or keystores in Git.
- Build and test each phase before the next.
