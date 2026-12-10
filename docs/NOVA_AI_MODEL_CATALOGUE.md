# NOVA AI — Initial GGUF Model Selection

Date: 2026-12-11
Status: candidate selected; download remains disabled until SHA-256 is independently verified.

## Selected candidate

- Model repository: https://huggingface.co/Qwen/Qwen2.5-0.5B-Instruct-GGUF
- Base model: Qwen/Qwen2.5-0.5B-Instruct
- Artifact: `qwen2.5-0.5b-instruct-q4_k_m.gguf`
- Exact reported file size: 491,400,032 bytes (about 469 MiB)
- Repository license metadata: Apache-2.0
- Repository access: public / ungated
- Parameter count: 0.5B class (repository reports 630,167,424 total parameters)
- Repository revision observed: `9217f5db79a29953eb74d5343926648285ec7e67`

## Why this is the first candidate

A 0.5B model is a conservative starting point for a 6 GB RAM Android phone. Q4_K_M is a practical quality/size compromise and is about 469 MiB on disk. It is substantially more realistic for first-device validation than a multi-billion-parameter model.

The model card describes multilingual support across 29+ languages, but its explicit language tags are not a guarantee of strong Hindi performance. NOVA must run Hindi and Hinglish prompt tests on the target handset before calling the experience good.

## Download URL

`https://huggingface.co/Qwen/Qwen2.5-0.5B-Instruct-GGUF/resolve/9217f5db79a29953eb74d5343926648285ec7e67/qwen2.5-0.5b-instruct-q4_k_m.gguf`

Pinning the repository revision prevents a moving `main` branch from silently changing the selected artifact.

## Integrity gate — do not skip

The file listing exposed a 40-character repository object identifier, not a verified 64-character SHA-256 digest suitable for `NovaModelDownloadManager`. Therefore **no checksum is fabricated or inserted**. Before enabling download, retrieve the LFS SHA-256 for this exact file/revision from trusted Hugging Face file metadata, verify it independently, and store that 64-hex digest in the model catalogue. Until then, do not instantiate `NovaModelArtifact` or show a Download button for this candidate.

## License and cost

The repository advertises Apache-2.0. This is a free-to-download model candidate and local inference does not require a paid inference API. Keep the upstream LICENSE and model attribution available in the app. “Lifetime free” cannot be guaranteed as a promise about third-party hosting availability.

## Acceptance tests before release

1. Verify the exact 64-character LFS SHA-256 and byte count for the pinned file.
2. Download over HTTPS and confirm the manager reports Ready only after digest verification.
3. Load it using the final llama.cpp runtime on the actual 6 GB handset.
4. Measure peak RAM, load time, generation speed, heat and battery use.
5. Test Hindi, Hinglish, English, music discovery questions and long chat sessions.
6. Keep local chat disabled gracefully if memory allocation fails; never affect playback.

## Sources

- Model card: https://huggingface.co/Qwen/Qwen2.5-0.5B-Instruct-GGUF
- Exact file listing: https://huggingface.co/Qwen/Qwen2.5-0.5B-Instruct-GGUF/tree/9217f5db79a29953eb74d5343926648285ec7e67
- Upstream model family: https://github.com/QwenLM/Qwen2.5
