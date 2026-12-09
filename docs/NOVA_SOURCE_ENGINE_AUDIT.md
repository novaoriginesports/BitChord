# NOVA Music — Existing Source Engine Audit

Audit target: `novaoriginesports/BitChord` on `nova-beast-ui`.
Scope: source adapters, registry, resolver, provider auth, app identity, and APK workflow.
This is a read-only code audit; no playback implementation was changed in this phase.

## Findings

### Already implemented

| Area | Existing code | Finding |
|---|---|---|
| Source contract | `data/sources/MusicSource.kt` | `MusicSource` already defines config identity, kind, health, search, and stream resolution. |
| Registry/config | `data/sources/SourceRegistry.kt` | Encrypted preferences, built-in seeding, enable/disable, source ordering, and instance creation already exist. |
| Playback routing | `data/sources/SourceResolver.kt` | Pinned source resolution, cross-source matching, fallback, quality selection, and download routing already exist. |
| YouTube | `data/sources/YouTubeSource.kt` | Existing adapter delegates catalogue search to `YtMusicRepository` and stream resolution to `StreamResolver`. |
| JioSaavn | `data/sources/JioSaavnSource.kt` + `data/jiosaavn/JioSaavnService.kt` | Existing optional adapter and service are present. JioSaavn is seeded disabled by default. |
| Addons | `data/sources/AddonSource.kt` and `data/sources/addon/*` | User-configured HTTP addon protocol exists, including manifest/capability handling. |
| Modules | `data/sources/ModuleSource.kt` and `data/sources/module/*` | Legacy module-index/QuickJS implementation remains in the tree; registry migration comments indicate retired built-in module configs are removed. |
| Local media | `data/LocalMediaRepository.kt` | Existing local media repository is present; keep it as a first-class source, not a remote provider. |
| Spotify | `ui/screens/SpotifyLibraryScreen.kt`, `data/spotify/SpotifyLibrary.kt`, `data/spotify/SpotifyImporter.kt`, `auth/SpotifyLoginScreen.kt`, `data/canvas/SpotifyToken.kt` | Spotify playlist/library browsing and playlist import exist, but they use the Spotify web player's private GraphQL/embed endpoints and a web-session cookie/token harvest. This is not the supported public Web API OAuth/PKCE integration. No authorized Spotify audio stream implementation was established. Do not describe this as officially supported Spotify API streaming. |

## Important provider and security observations

1. `JioSaavnService.kt` calls the public `api.php` endpoint directly and performs client-side URL decryption/rendition selection. The repository does not establish that this endpoint is an official, licensed distribution API. The service also sets synthetic `X-Forwarded-For` and `X-Real-IP` headers. Do not expand this implementation or treat it as production-cleared. Before public release, obtain written provider permission/licensing and remove IP-spoofing headers; otherwise keep the source unavailable/disabled in production.
2. `SpotifyLoginScreen.kt` obtains an `sp_dc` web-session cookie from a WebView. This is not OAuth authorization-code + PKCE and must not be reused as a Spotify API access token. Replace this flow with Spotify's supported developer authorization flow before adding catalogue/library features.
3. Existing Spotify library browsing/import is coupled to private web-player GraphQL/embed endpoints and a harvested web-session token. It is fragile and may violate provider terms; do not expand that path. Migrate to supported Spotify developer OAuth and public API access where available. Spotify playback must remain in Spotify's supported app/player/SDK handoff paths. Do not extract, proxy, record, or re-stream Spotify audio into Media3.
4. YouTube's current InnerTube/stream-resolver path is already deeply coupled to existing app behaviour. Do not replace or duplicate it during source-engine work. Any new official YouTube playback integration must obey YouTube's player, branding, ads, and API requirements.
5. Addon/module endpoints are user-configured external services. Preserve existing sandboxing, bounded network reads, source health/error isolation, and secret handling. Never add arbitrary downloaded code execution outside the existing reviewed sandbox.
6. The production flavor already sets `applicationId = "com.nova.music"` and app label `Nova.`. Keep this identity.
7. `.github/workflows/nova-debug-apk.yml` already builds `assembleProdDebug` and uploads/publishes the resulting APK. Do not add a duplicate APK workflow.

## Existing test coverage

- `app/src/test/java/com/music/bitchord/SourcesTest.kt` already covers source-key routing, format/quality decisions, matching, and resolver behaviour.
- `app/src/test/java/com/music/bitchord/SpotifyWebViewGuardTest.kt` covers the Spotify WebView host allowlist.
- `shared/src/jvmTest/kotlin/com/music/bitchord/data/spotify/SpotifyLibraryTest.kt` covers parsing of Spotify playlist and track pages and playlist ID validation.
- Add focused tests for source capability declarations, search fan-out/partial failures, and migration/opt-in rules before changing the source engine.

## Recommended implementation sequence

- Step A — add regression tests around existing `MusicSource`, `SourceRegistry`, and `SourceResolver` behaviours before changing routing.
- Step B — add explicit source capability metadata and a normalized catalogue result type only where the current `Song` model is insufficient. Keep the current `MusicSource` contract backwards-compatible during migration.
- Step C — make unified search fan out across enabled, searchable sources with bounded concurrency/timeouts, cancellation, attribution, stable deduplication, and partial results.
- Step D — replace Spotify WebView cookie login with supported OAuth PKCE and implement metadata/library import only within Spotify developer policy.
- Step E — keep JioSaavn disabled/unavailable for production until official permission and playback rights are documented. If permission is secured, implement a clean official adapter rather than extending the current unofficial endpoint.
- Step F — preserve Media3 for local files and explicitly authorized direct streams; keep provider-owned playback within provider-approved players.
- Step G — run targeted unit tests and the existing `assembleProdDebug` CI workflow after each change.

## Non-regression checklist

- Preserve the current queue, Media3 service/session, downloads, offline library, lyrics, scrobbling, local playlists, and NOVA branding.
- Preserve existing source config IDs and migration behaviour.
- Preserve the default JioSaavn opt-out.
- Do not add credentials, web-session cookies, or API secrets to Git or logs.
- Do not claim an integration is playable until its provider permissions and playback capability are actually implemented and verified.
