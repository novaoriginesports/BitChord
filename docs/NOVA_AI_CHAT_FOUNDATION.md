# NOVA AI Chat — Foundation

## Goal

Add an optional, on-device AI chat assistant to NOVA without changing the existing music playback pipeline.

## Repository facts verified

- Android app module: `app`
- Android package/application ID currently: `com.music.bitchord`
- Main Android Compose entry point: `app/src/main/java/com/music/bitchord/MainActivity.kt`
- App startup and platform integration: `BitChordApplication.kt`
- Shared UI host bridge: `app/src/main/java/com/music/bitchord/ui/AndroidAppUiHost.kt`
- The existing app already uses Jetpack Compose and AndroidX Media3.
- The root project also has shared Kotlin Multiplatform modules; the first AI integration should remain Android-app scoped until cross-platform requirements are explicit.

## Proposed architecture

1. **Chat UI (Compose):** isolated NOVA AI destination and conversation state. No changes to player, queue, downloads, or source resolution.
2. **Inference boundary:** a small Kotlin interface (for example, `NOVAChatEngine`) so the UI is not coupled to a particular native runtime.
3. **Local runtime:** evaluate llama.cpp Android JNI integration, packaged for supported Android ABIs. Keep native code behind the inference interface.
4. **Model delivery:** download an explicitly selected compatible GGUF model on first use, verify file size/hash when published, store in app-private files, and provide pause/resume/delete controls.
5. **Device profile:** start with a small quantized model class suitable for a 6 GB RAM phone. Do not assume a model is safe to load solely from its on-disk size; check available memory and allow the user to unload it.
6. **Online music actions:** keep search/playback actions separate from model inference. The assistant may request a structured music-search action, but existing repository search/playback APIs remain the source of truth.
7. **Privacy and safety:** no account/API key required for local chat; disclose that online music lookups still need connectivity. Never send private listening history or account cookies to an external model endpoint.

## Non-goals for the first milestone

- No replacement of Media3 or the current playback service.
- No cloud AI provider or paid API key.
- No automatic playback, downloads, or account actions without an explicit user action.
- No claim of guaranteed performance until tested on the target phone.

## Acceptance criteria

- App launches and existing playback works unchanged with AI unused.
- AI screen can be opened and exited without disturbing playback.
- Model download can be cancelled and retried.
- Model load failures (insufficient memory, unsupported ABI, corrupt file) show recoverable UI errors rather than crashing the app.
- A real-device build and memory/performance test are required before enabling the feature by default.

## Implementation order

1. Add the inference interface and an unavailable-engine placeholder.
2. Add the isolated Compose chat destination.
3. Integrate and build the Android llama.cpp JNI runtime for the app's supported ABIs.
4. Add model download, integrity checks, and lifecycle/unload handling.
5. Connect safe structured music-search actions.
6. Test on a 6 GB RAM Android device and tune context length / thread count.

This document is a plan, not a claim that the runtime or chat feature has already been implemented.
