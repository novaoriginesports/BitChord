# NOVA AI source system

NOVA AI must feel built into NOVA Music, not like a collection of third-party
services the user has to connect. The required product experience is **install,
open Chat, and start talking**. No user-supplied API key, provider account,
manual source connection, or provider setup screen may be required for the
default experience.

The source layer is structured like the music source layer: each backend
implements `NovaAiSource`, and `NovaAiSourceRouter` tries available sources
in priority order. It can fail over only before the first generated token; after
output starts, the error is surfaced rather than silently switching and
duplicating an answer.

## Required user experience

1. **Zero-setup default:** Chat is available immediately after installation.
   The app must not show a “connect Gemini/Groq/OpenRouter” requirement.
2. **Built-in local AI:** Offer the small Qwen GGUF model as an in-app,
   first-run download (with clear download size and storage notice). Once
   downloaded and verified, it can answer without internet or an API key.
   Until llama.cpp inference is actually integrated and tested, do not claim
   local chat is working.
3. **NOVA-managed online AI:** Online requests go through a NOVA-controlled
   HTTPS gateway. Provider credentials stay on the server, never in the APK
   or client logs. The app must not ask the user to create provider accounts
   or paste API keys.
4. **Automatic routing:** Prefer the NOVA online gateway when reachable and
   permitted by service policy; automatically fall back to the on-device model
   on network/provider failure. Do not switch mid-answer after tokens have
   already been shown.
5. **Graceful limits:** Explain temporary service limits and fall back locally.
   Never imply that third-party free tiers are lifetime or unlimited.
6. **No fake readiness:** Do not enable send until at least one real inference
   source is ready. Do not label a source connected based only on catalogue
   metadata.

## Hosting and cost reality

A no-setup online experience requires NOVA to operate and fund the gateway
(or obtain a genuinely sponsored service). Provider API keys must be provisioned
by NOVA operators, not end users. Hosted inference has variable cost, quotas,
and availability; “lifetime free and unlimited online AI” cannot be promised
without a sustainable funded arrangement. If the gateway is unavailable or
quota-limited, local inference remains the no-key fallback after its model has
been downloaded.

The gateway must enforce per-install/device abuse controls, request/token
limits, timeouts, provider failover, and privacy-conscious retention. Do not
ship a shared provider secret inside the Android app: APK secrets can be
extracted.

## Source inventory and implementation status

| Source | Type | Credential visible to user | Current status |
|---|---|---:|---|
| NOVA Local / Qwen 2.5 0.5B | On-device | No | Model downloader exists; llama.cpp runtime is not connected |
| NOVA Online Gateway | Online | No | Product requirement; backend endpoint and hosted inference are not implemented |
| Google Gemini / Groq / OpenRouter | Server-side providers only | No | Candidate upstreams; no client adapters should require user keys |

The catalogue is descriptive metadata, not proof of a working connection.
Provider free tiers, models, rate limits, and regional access can change.
Never advertise any online source as lifetime-free.

## Required next implementation

1. Build and deploy a NOVA HTTPS gateway with server-side provider credentials,
   quotas, abuse prevention, timeouts, and privacy policy.
2. Implement the Android gateway adapter; no API-key entry or provider
   connection UI in the consumer app.
3. Integrate the pinned llama.cpp native runtime for the local GGUF source.
4. Wire automatic online-to-local fallback, including offline startup and
   provider quota/rate-limit handling.
5. Persist conversations locally and pass bounded context to the selected
   source; provide clear privacy and delete-chat controls.
6. Build and test provider error, timeout, cancellation, rate-limit, offline,
   and local-memory scenarios on a physical 6 GB RAM device.

A user-facing “advanced diagnostics” screen may show service status, but must
not require manual connection or configuration for normal chat use.
