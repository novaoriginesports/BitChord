# NOVA MUSIC

**NOVA MUSIC** is an Android music player developed by NOVA. ORIGIN. It is a customized fork of the open-source [BitChord](https://github.com/kushagrasinghx/BitChord) project.

> **Open-source notice:** NOVA MUSIC is derived from BitChord. The original project, its contributors, and applicable notices remain credited. This repository retains the upstream **GPL-3.0** license; see [LICENSE](LICENSE).

## Download

Get the available Android builds from the [NOVA MUSIC GitHub Releases](https://github.com/novaoriginesports/BitChord/releases/tag/nova-latest).

Check the release notes and APK variant before installing. APKs marked **debug** are for diagnostics; prefer a release/benchmark build when one is provided and verified for your device.

## Features

NOVA MUSIC inherits and customizes features from the upstream BitChord project, including:

- Search, browse, and play music available through supported online sources.
- Background playback and Android media controls.
- Playlists, liked songs, local music library, and offline downloads.
- Synchronized lyrics from supported lyric providers.
- Dynamic artwork-based theming and a Material 3 interface.
- Playback speed, sleep timer, equalizer integration, and audio quality controls.
- Optional integrations such as Spotify, Discord Rich Presence, Last.fm, and ListenBrainz, subject to their own configuration and service availability.

Some features depend on third-party services, source modules, credentials, or device capabilities. Availability can change independently of NOVA MUSIC.

## Project identity

- **App name:** NOVA MUSIC
- **Developer:** NOVA. ORIGIN
- **Android application ID:** currently inherited as `com.music.bitchord`; this must be reviewed and separated before a public NOVA release.
- **Repository:** [novaoriginesports/BitChord](https://github.com/novaoriginesports/BitChord)

The repository name has not yet been changed. The production Android flavor uses a NOVA-specific application ID so it can be installed separately from the upstream BitChord app.

## Build

This is an Android/Gradle project. A production APK is built with:

```bash
./gradlew assembleProdRelease
```

A properly signed distributable release requires the signing keystore and its credentials to be configured securely in the build environment. Never commit keystores, passwords, API secrets, or private credentials to the repository.

## Credits and legal

NOVA MUSIC is an independent fork and is not affiliated with, endorsed by, or connected to YouTube, Google, Spotify, or other third-party services.

- Original project: [BitChord by kushagrasinghx](https://github.com/kushagrasinghx/BitChord)
- Original contributors and third-party libraries retain their respective copyrights and licenses.
- This project is distributed under the terms of [GNU General Public License v3.0](LICENSE). Source-code changes and redistribution must comply with that license.
- Third-party service names and trademarks belong to their respective owners.

For upstream history, contribution details, and original acknowledgements, consult the [BitChord project](https://github.com/kushagrasinghx/BitChord).
