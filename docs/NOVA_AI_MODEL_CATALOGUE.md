# NOVA AI — Initial GGUF Model Selection

Date: 2026-12-11
Status: candidate selected; artifact size and SHA-256 verified from the Hugging Face file page.

## Selected candidate

- Model repository: https://huggingface.co/Qwen/Qwen2.5-0.5B-Instruct-GGUF
- Base model: Qwen/Qwen2.5-0.5B-Instruct
- Artifact: `qwen2.5-0.5b-instruct-q4_k_m.gguf`
- Exact file size: 491,400,032 bytes (about 469 MiB)
- SHA-256: `74a4da8c9fdbcd15bd1f6d01d621410d31c6fc00986f5eb687824e7b93d7a9db`
- File commit: `6dd44a1fb35d11b5d1b28902876ce3cc9e882d0e`
- Repository license metadata: Apache-2.0
- Repository access: public / ungated
- Parameter count: 0.5B class (repository reports 630,167,424 total parameters)

## Why this is the first candidate

A 0.5B model is a conservative starting point for a 6 GB RAM Android phone. Q4_K_M is a practical quality/size compromise and is about 469 MiB on disk. It is substantially more realistic for first-device validation than a multi-billion-parameter model.

The model card describes multilingual support across 29+ languages, but its explicit language tags are not a guarantee of strong Hindi performance. NOVA must run Hindi and Hinglish prompt tests on the target handset before calling the experience good.

## Pinned download URL

`https://huggingface.co/Qwen/Qwen2.5-0.5B-Instruct-GGUF/resolve/6dd44a1fb35d11b5d1b28902876ce3cc9e882d0e/qwen2.5-0.5b-instruct-q4_k_m.gguf`

The file's last-commit identifier is pinned so a moving `main` branch cannot silently change the selected artifact.

## Integrity

The SHA-256 above is the 64-character digest displayed in the Hugging Face Xet pointer details for this exact file. The file tree independently reports 491,400,032 bytes and the file's last commit. The 40-character Xet hash is a different identifier and must not be used as the SHA-256 checksum.

The downloader must compare both the exact byte count and SHA-256 before reporting Ready. A failed or cancelled download must never be treated as a valid model.

## License and cost

The repository advertises Apache-2.0. This is a free-to-download model candidate and local inference does not require a paid inference API. Keep the upstream LICENSE and model attribution available in the app. “Lifetime free” cannot be guaranteed as a promise about third-party hosting availability.

## Acceptance tests before release

1. Download the pinned artifact over HTTPS and confirm exact byte count and SHA-256.
2. Load it using the final llama.cpp runtime on the actual 6 GB handset.
3. Measure peak RAM, load time, generation speed, heat and battery use.
4. Test Hindi, Hinglish, English, music discovery questions and long chat sessions.
5. Keep local chat disabled gracefully if memory allocation fails; never affect playback.

## Sources

- Exact Hugging Face file page and Xet pointer details: https://huggingface.co/Qwen/Qwen2.5-0.5B-Instruct-GGUF/blob/main/qwen2.5-0.5b-instruct-q4_k_m.gguf
- Exact file tree: https://huggingface.co/Qwen/Qwen2.5-0.5B-Instruct-GGUF/tree/main
- Upstream model family: https://github.com/QwenLM/Qwen2.5
