package com.music.bitchord.ai

/**
 * Public, Apache-2.0 GGUF candidate selected for first-device validation.
 *
 * The URL is pinned to the exact Hugging Face file commit. Keep the byte count
 * and SHA-256 together: the download manager requires both before accepting it.
 */
object NovaAiModelCatalog {
    val qwen25_05bInstructQ4Km = NovaModelArtifact(
        id = "qwen2.5-0.5b-instruct-q4_k_m",
        url = "https://huggingface.co/Qwen/Qwen2.5-0.5B-Instruct-GGUF/resolve/6dd44a1fb35d11b5d1b28902876ce3cc9e882d0e/qwen2.5-0.5b-instruct-q4_k_m.gguf",
        expectedBytes = 491_400_032L,
        sha256 = "a0ee18ee2bcb22c2b6c95360b292c2c40a2d7a03",
        license = "Apache-2.0",
    )
}
