# NOVA AI runtime integration decision

Status: implementation gate / not yet connected

## Repository constraints verified

The Android app currently has:

- `minSdk = 26`.
- CMake `3.22.1`.
- Existing ABI splits: `armeabi-v7a`, `arm64-v8a`, and `x86_64`, plus a universal APK.
- A single existing native CMake project that builds several audio-related shared libraries.
- 16 KB ELF LOAD-segment alignment on the native libraries. New native targets must preserve this.
- Existing playback, USB audio, DSD, loop-mix, and Automix native components that must not be disturbed.

## Why the upstream Android sample is not a drop-in dependency

The upstream `examples/llama.android/lib` Gradle module currently declares minSdk 33, CMake 3.31.6, NDK 29, and ABI filters `arm64-v8a` / `x86_64`. Copying that module unchanged would raise the app's minimum Android version or require invasive build changes, and would not preserve the existing 32-bit ABI.

Sources:
- https://github.com/ggml-org/llama.cpp/blob/master/examples/llama.android/lib/build.gradle.kts
- https://github.com/ggml-org/llama.cpp/blob/master/docs/android.md

## Preferred integration route

Build llama.cpp as an isolated optional native target using its C API, with a pinned upstream commit and explicit JNI wrapper. Keep it out of the existing audio library targets and link only the new NOVA AI JNI library to llama.cpp. The runtime must:

1. Start with CPU-only portable settings; do not assume GPU/OpenCL support.
2. Initially package the runtime for `arm64-v8a`; keep the app's other ABI variants buildable without the optional runtime and show a clear unsupported-device state.
3. Preserve app minSdk 26 and existing CMake baseline unless a measured upstream requirement proves otherwise.
4. Keep the existing 16 KB page-size linker alignment on every new shared library.
5. Expose only a small JNI surface: create/load, generate-token callback, cancel generation, unload/destroy.
6. Serialize model access; cancellation must interrupt generation and release locks.
7. Use conservative profile defaults (2048 context, 256 generated tokens, 4 threads) as tunable starting values, not RAM guarantees.
8. Never load a model on the UI thread. Handle allocation/load failures and unload on lifecycle/background transitions.
9. Never block or reconfigure the Media3 playback path. AI must be an optional background feature.

The official Android guide documents a portable NDK build using `GGML_NATIVE=OFF`, `GGML_OPENMP=OFF`, `GGML_LLAMAFILE=OFF`, and `LLAMA_OPENSSL=OFF`. Confirm option names against the exact pinned llama.cpp commit before wiring CMake.

## Required release validation

- CI builds all existing app variants and runs unit tests.
- Native CI builds the AI target for arm64-v8a and verifies 16 KB ELF alignment.
- Install and load/unload repeatedly on a physical 6 GB phone.
- Record model load time, peak process PSS/RSS, generation tokens/sec, thermal behaviour, battery drain, and playback underruns.
- Test Hindi, Hinglish, English, cancellation, app background/foreground, low-storage, corrupt-model, and low-memory cases.
- Keep chat submission disabled until the native runtime reports Ready.

## Current implementation boundary

The Kotlin engine interface and verified GGUF downloader are present. The llama.cpp JNI runtime and real inference are not yet implemented. Do not label the feature offline-AI-complete until the release validation above passes.
