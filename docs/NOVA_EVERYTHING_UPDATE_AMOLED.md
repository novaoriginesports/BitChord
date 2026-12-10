# NOVA Music — Everything Update (AMOLED Edition)

## Product direction

- Visual direction: true-black AMOLED foundation, restrained charcoal elevation, white typography and electric-blue accents.
- Performance baseline: use `prodBenchmark` APK for all user-facing performance checks. Do not compare runtime smoothness using `prodDebug`.
- Motion rule: no continuous animation inside scrolling shelves; motion is limited to playback-focused surfaces and short transitions.
- Accessibility: respect system reduced-motion choices and keep contrast, touch targets and text scaling intact.

## Existing capabilities to build on

The current codebase already contains an equalizer/audio pipeline, crossfade and smart fade, sleep timer, synced lyrics infrastructure, Listen Together, downloads, source selection, Replay, Wear OS support and playback queue/history. New work should extend these systems rather than ship duplicate controls.

## Delivery sequence

### Wave 1 — AMOLED + performance foundation
- Apply true-black dark surfaces and neutral charcoal elevation.
- Keep the optimized benchmark APK as the recommended test build.
- Add repeatable Macrobenchmark coverage for Home, Library, Search and player open/close.
- Record frame timing and jank before changing scroll physics or adding motion.

### Wave 2 — NOVA Player Studio
- Playback visualizer with a low-cost static fallback and a user-controlled motion mode.
- Dynamic player artwork palette with cached color extraction; never decode artwork on the UI thread.
- Lyrics Studio improvements using the existing synced-lyrics pipeline.
- Optional karaoke presentation; no always-running animation when lyrics/player are off-screen.

### Wave 3 — NOVA Intelligence
- Listening profile / Audio DNA based only on local listening history, with a clear reset control.
- Mood and activity mixes built from existing catalog/search APIs.
- AI DJ recommendations only when a supported model/service and consented data path exist; graceful offline fallback.
- Smart Library: deduplication, most-played/recently-played views and opt-in auto playlists.

### Wave 4 — Audio Lab
- Extend existing equalizer presets and output diagnostics.
- Spatial audio and crossfade improvements only where the device/output supports them.
- Keep expensive analysis off the playback/UI critical path and reuse existing Automix worker/model infrastructure.

### Wave 5 — NOVA Connect
- Improve existing Listen Together rather than creating a second party system.
- Device handoff/control only after a reliable pairing and authorization design exists.
- Queue sync must be conflict-safe and must never interrupt the current playback session.

## Definition of done

- Feature is wired to real app state and playback APIs; no decorative or fake controls.
- Unit tests cover state transitions and edge cases.
- `assembleProdBenchmark` succeeds and the published ARM64 benchmark APK is verified.
- Scrolling and player transitions are checked on a physical Android device.
- Report measured results; never claim a frame-rate improvement without a trace or device test.
