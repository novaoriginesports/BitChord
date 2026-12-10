package com.music.bitchord.ai

/**
 * Source choices shown by NOVA's future source manager.
 *
 * These are integration targets, not claims that their adapters are already
 * connected. Online services may change free-tier quotas or availability.
 */
object NovaAiSourceCatalog {
    val localQwen = NovaAiSourceDescriptor(
        id = "local-qwen-0.5b",
        name = "NOVA Local (Qwen 2.5 0.5B)",
        kind = NovaAiSourceKind.ON_DEVICE,
        requiresUserCredential = false,
        description = "Private offline source; requires the model file and native runtime.",
    )

    val gemini = NovaAiSourceDescriptor(
        id = "google-gemini",
        name = "Google Gemini",
        kind = NovaAiSourceKind.ONLINE,
        requiresUserCredential = true,
        description = "Online source; requires the user's API key and is subject to current quotas.",
    )

    val groq = NovaAiSourceDescriptor(
        id = "groq",
        name = "Groq",
        kind = NovaAiSourceKind.ONLINE,
        requiresUserCredential = true,
        description = "Fast hosted inference; requires the user's API key and current plan limits.",
    )

    val openRouter = NovaAiSourceDescriptor(
        id = "openrouter",
        name = "OpenRouter",
        kind = NovaAiSourceKind.ONLINE,
        requiresUserCredential = true,
        description = "Model gateway; availability and free-model limits vary by model.",
    )

    val all = listOf(localQwen, gemini, groq, openRouter)
}
