# NOVA MUSIC

NOVA MUSIC combines the refreshed BitChord Android music-player foundation with selected Pika Music capabilities in one NOVA-branded app.

## Android experience

- Home stays clean: there is no search field at the top; Search is its own navigation destination.
- NOVA AI is available from the top-right Home action.
- Production package identity remains `com.music.bitchord` for compatibility with the original installed app.
- YouTube Music playback, background playback, queues, playlists, local files, downloads, SMB/WebDAV, synced lyrics, crossfade, Automix/equalizer and existing integrations are retained.
- Music recognition is available from Search: audio is fingerprinted on-device and the compact fingerprint is sent to Shazam for matching. Recognition requires internet; the raw microphone recording is not saved.
- NOVA AI includes online chat when the NOVA gateway is configured, plus an optional Qwen 2.5 0.5B GGUF model for on-device offline inference after download.
- NOVA AI Music Studio can propose playlists or DJ sets, resolve suggestions to real YouTube Music tracks, preview existing-playlist edits and save changes to the signed-in library.

## Build and verification

The pull-request check runs Android unit tests and builds one optimized ARM64 QA APK using the production package ID. It is debug-signed for QA and is **not** an update for an existing production-signed install.

The official release workflow is tag-triggered (`v*`). It validates the original release keystore, builds one production ARM64 APK and publishes the canonical asset `NOVA-MUSIC-arm64.apk`. Do not generate a replacement signing key: update compatibility depends on the original key.

## Upstream and license

NOVA MUSIC retains the GPL-3.0 license and credits [BitChord](https://github.com/kushagrasinghx/BitChord) and [PikaMusic](https://github.com/sauravverse1-ship-it/PikaMusic), both GPL-3.0 projects. Upstream notices and attribution must remain with derived code.

The legacy music folder `Music/BitChord` is intentionally preserved so existing downloads remain discoverable. Internal package and database identifiers are also preserved for upgrade compatibility.

The app is not affiliated with YouTube, Google or Shazam. Third-party matching and integrations depend on their respective services.
