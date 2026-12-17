# NOVA MUSIC

NOVA MUSIC is an Android music player built from the BitChord codebase, with a separate NOVA-branded experience and a roadmap that brings selected Pika Music capabilities into one app.

## Android app

- Package identity: `com.music.bitchord` (preserved for compatibility with the original installed app).
- Home: clean music feed with NOVA AI entry at the top-right.
- Search: its own navigation destination; no search bar is placed on Home.
- Playback: YouTube Music streaming, background playback, offline downloads, queue and playlist management, crossfade, Automix and equalizer.
- Library: local music plus network sources such as SMB and WebDAV.
- Lyrics and artwork: synced lyrics, artwork-driven theming and animated player surfaces.
- Integrations: Spotify playlist import, Discord presence, Last.fm, Listen Together and microphone-based music recognition.

## Build and QA

The pull-request check builds a single optimized ARM64 QA APK with the production application ID. It is debug-signed for verification and is **not** an update for an already production-signed install.

The official release workflow is tag-triggered (`v*`). It validates the existing release keystore, builds the production ARM64 APK, and publishes one canonical asset named `NOVA-MUSIC-arm64.apk`. Do not generate a replacement signing key: update compatibility depends on the original key.

## Upstream projects and license

NOVA MUSIC retains the GPL-3.0 license and credits the original [BitChord](https://github.com/kushagrasinghx/BitChord) project. Selected Pika Music components are being evaluated for integration from [PikaMusic](https://github.com/sauravverse1-ship-it/PikaMusic), also GPL-3.0. Keep upstream notices and attribution with any ported code.

The app is not affiliated with YouTube or Google. Music availability and third-party integrations depend on their respective services.
