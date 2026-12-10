# NOVA AI source system

NOVA AI is being structured like the music source layer: each backend implements
`NovaAiSource`, and `NovaAiSourceRouter` tries configured sources in priority
order. It can fail over only before the first generated token; after output starts,
the error is surfaced rather than silently switching and duplicating an answer.

## Source targets

| Source | Type | Credential | Current status |
|---|---|---:|---|
| NOVA Local / Qwen 2.5 0.5B | On-device | No | Model downloader exists; llama.cpp runtime is not connected |
| Google Gemini | Online | User API key | Catalog entry only; adapter not connected |
| Groq | Online | User API key | Catalog entry only; adapter not connected |
| OpenRouter | Online | User API key | Catalog entry only; adapter not connected |

The catalogue is descriptive metadata, not proof of a working connection. The
provider free tiers, available models, rate limits, and regional access can
change. Do not advertise any online source as lifetime-free.

## Required next implementation

1. Implement each online adapter against its current official API and streaming
   protocol. Store credentials with Android Keystore-backed encrypted storage;
   never commit keys or write them to logs.
2. Add a source manager screen to add/remove keys, choose priority, test a
   connection, and choose automatic failover.
3. Persist conversations locally and pass bounded conversation context to the
   selected source.
4. Integrate the pinned llama.cpp native runtime for the local GGUF source.
5. Build and test the app, including provider error, timeout, cancellation,
   rate-limit, and offline scenarios, on a physical 6 GB RAM device.

No provider should be marked connected until a real request has succeeded.
