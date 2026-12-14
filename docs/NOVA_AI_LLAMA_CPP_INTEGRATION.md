# NOVA AI — llama.cpp Integration Decision

Status: implementation plan; native inference is not yet connected.

## Existing build constraints

- Android app already invokes CMake 3.22.1 from `app/src/main/cpp/CMakeLists.txt`.
- That CMake project builds several independent shared libraries for audio analysis, loop mixing, DSD, USB and exclusive output.
- Existing ABI splits are `arm64-v8a`, `armeabi-v7a`, and `x86_64`.
- The app already has a deliberately reduced ONNX Runtime AAR for Automix. That runtime is not a GGUF/LLM runtime and must not be reused as if it could load GGUF.
- Native builds must preserve Android 16 KB page-size alignment flags and must not change Media3/player code.

## Selected inference direction

Use upstream `ggml-org/llama.cpp` as the GGUF inference runtime, behind the existing `NovaChatEngine` Kotlin interface. The official Android documentation describes both an Android binding and NDK/CMake cross-compilation. Cross-compilation guidance explicitly disables host-native CPU tuning and OpenMP for portable Android builds.

Reference: https://github.com/ggml-org/llama.cpp/blob/master/docs/android.md

## Integration requirements

1. Pin an immutable upstream llama.cpp commit before adding it to CMake; never track a moving branch in a release build.
2. Start with CPU-only inference. Do not enable GPU/Vulkan/ OpenCL paths until device coverage is proven.
3. Build only the ABIs required by the app's distribution. Keep the app's existing ABI split policy aligned with the native outputs.
4. Add a dedicated `bitchord_llama` shared library and JNI bridge; do not merge inference code into audio/player libraries.
5. JNI lifecycle must expose load, generate/cancel, and unload. Kotlin must serialize model lifecycle operations and collect generation off the main thread.
6. On Activity backgrounding or memory pressure, inference must be cancellable and the model unloadable. Never retain a native context after unload.
7. Validate model path under app-private storage; do not pass arbitrary external paths to native code.
8. Return explicit native error codes/messages for unsupported model, allocation failure, cancellation, and generation failure. Never show fabricated assistant output.
9. Keep inference local. Network access is only for optional model download and existing online music features; no hosted inference API key or paid endpoint is required.
10. Do not bundle a multi-gigabyte GGUF inside the APK. Download the selected model on demand with size, checksum, license, and free-space checks.

## Initial 6 GB RAM device profile

- Begin conservatively with 2,048 context tokens and 4 CPU threads.
- Keep generation length capped (initially 256 tokens).
- Treat quantized model file size as different from peak runtime RAM; test actual peak memory on the target handset.
- Offer a smaller model or disable inference gracefully if Android reports memory pressure.
- Do not claim compatibility until a real device test records load time, peak memory, tokens/second, and thermal behaviour.

## Acceptance gate

The implementation is complete only after:
- all supported ABIs compile;
- a model can be downloaded, checksum-verified, loaded, prompted, cancelled, and unloaded;
- the chat screen streams actual model tokens;
- repeated load/unload and low-memory tests pass;
- existing playback, background audio, and scrolling remain unaffected.

Until those checks pass, the UI must continue to identify the engine as unavailable rather than pretending chat works.

## Kotlin integration refinement

The current upstream Android documentation now includes a first-party Android Studio binding in `examples/llama.android`. It exposes an `AiChat` facade and collects generated tokens through Kotlin `Flow`. Prefer evaluating this binding before writing a bespoke JNI layer: it may reduce lifecycle, tokenization, and cancellation code that NOVA would otherwise have to maintain.

Reference: https://github.com/ggml-org/llama.cpp/tree/master/examples/llama.android

The app-facing contract has therefore been updated to stream text chunks through `NovaChatEngine.streamReply()`. The unavailable implementation throws a clear error rather than returning fake text. The actual llama.cpp binding, model manager, and UI collection are still pending.

For the first integration, target `arm64-v8a` first because that is the practical phone ABI. Keep other existing app ABIs buildable without the optional AI engine, or add them only after their native artifacts are verified. Upstream's current Android build guide documents a portable NDK build with `GGML_NATIVE=OFF`, `GGML_OPENMP=OFF`, `GGML_LLAMAFILE=OFF`, and `LLAMA_OPENSSL=OFF`.

## Verified model download foundation

`NovaModelDownloadManager` now provides the storage/download boundary:

- Downloads only from HTTPS URLs into the app-private `filesDir/nova-ai/models` directory.
- Requires an explicit artifact ID, exact expected byte count, SHA-256 digest, and license label; no unverified model URL or checksum is embedded in the app.
- Checks free storage before downloading, rejects unexpected response sizes, and verifies the final SHA-256 before exposing the GGUF file.
- Writes to a temporary `.part` file and only renames it to the final model path after verification.
- Exposes a `StateFlow` for idle, byte progress, ready, and failed states. Coroutine cancellation removes the partial file.
- Validates model IDs to prevent path traversal and refuses non-HTTPS URLs.

This is a download/storage component only. It does not prove that a model is licensed for redistribution, compatible with llama.cpp, or small enough for a particular handset. The UI must not enable chat until a runtime successfully loads the verified file. A trusted model catalogue with pinned URL, size, checksum, and license review is still required.

## Upstream binding compatibility review (2026-12-11)

The upstream `examples/llama.android/lib` source was inspected before adding it as a dependency. Its public Kotlin API is:

- `AiChat.getInferenceEngine(context)` creates the inference engine.
- `InferenceEngine.loadModel(path)` loads a GGUF file.
- `setSystemPrompt(prompt)` configures the system prompt.
- `sendUserPrompt(message, predictLength)` returns a Kotlin `Flow<String>`.
- `cleanUp()` unloads the model and `destroy()` releases the engine.

The current upstream library build has important constraints that do not match this app unchanged:

| Setting | NOVA MUSIC | Upstream Android binding |
| --- | --- | --- |
| Minimum Android API | 26 | 33 |
| CMake | 3.22.1 | 3.31.6 |
| NDK | App's configured NDK | 29.0.13113456 |
| ABI filters | armeabi-v7a, arm64-v8a, x86_64 | arm64-v8a, x86_64 |

Upstream sources:
- https://github.com/ggml-org/llama.cpp/tree/master/examples/llama.android
- https://github.com/ggml-org/llama.cpp/blob/master/examples/llama.android/lib/build.gradle.kts
- https://github.com/ggml-org/llama.cpp/blob/master/examples/llama.android/lib/src/main/java/com/arm/aichat/InferenceEngine.kt

**Integration decision:** do not add this library as a direct dependency yet. Doing so unchanged would raise the effective minimum Android version and alter native toolchain/ABI assumptions. Do not silently raise `minSdk`, remove an ABI, or replace the app's existing CMake setup.

Next engineering gate: build the upstream library in an isolated Android library module/toolchain, verify whether its API-33 requirement can safely be reduced to API 26 (including runtime API usage), then connect an adapter from `InferenceEngine.sendUserPrompt()` to `NovaChatEngine.streamReply()`. If API 26 compatibility cannot be proven, keep the AI feature optional and clearly mark unsupported devices rather than breaking the music app.

No upstream runtime dependency has been added and no actual model inference is enabled by this review.

## Model-host redirect handling

The model downloader now follows a bounded set of standard HTTP redirects manually. This is needed for common model registries that redirect downloads to a separate CDN. Every redirect destination is checked to remain HTTPS; clear-text HTTP downgrade redirects are rejected. Redirect chains are limited to five hops, and intermediate connections are disconnected before following the next URL.

This does not replace checksum verification: the final downloaded bytes must still match the pinned expected size and SHA-256 digest before the file is exposed as ready.
