# NOVA Online Gateway API contract

The Android client implementation is `NovaOnlineGatewaySource`. It is a
zero-user-credential client: no provider key is accepted by the constructor,
stored in preferences, or shipped in the APK.

## Deployment requirement

This repository change implements the Android streaming client only. It does
not create or deploy a production gateway, provision provider credentials, or
make online chat live. Set a public HTTPS gateway base URL through the app's
build configuration when wiring the application graph. Do not set a private
provider API key in Gradle, BuildConfig, resources, or the APK.

## Endpoint

`POST /v1/chat/completions`

Request content type: `application/json`

Accept: `text/event-stream`

```json
{
  "model": "nova-default",
  "stream": true,
  "messages": [
    {"role": "user", "content": "Namaste NOVA"}
  ]
}
```

The gateway may ignore or map the public model alias `nova-default` to its
server-side provider/model selection. It must not trust a client-supplied
provider name, URL, or credential.

## Streaming response

Return HTTP 200 and server-sent events, one JSON object per `data:` line,
followed by `data: [DONE]`.

```text
data: {"choices":[{"delta":{"content":"Namaste"}}]}

data: {"choices":[{"delta":{"content":"! Kaise ho?"}}]}

data: [DONE]
```

Errors before streaming should use a non-200 status and a bounded JSON error
body. If an error occurs after token streaming begins, close the stream and
return an error event/terminate; the Android router intentionally will not
switch sources after it has displayed partial output.

## Server-side security and operations

- Keep all upstream provider keys in server-side secret storage.
- Require HTTPS; never expose upstream credentials in responses or logs.
- Enforce per-install abuse controls, request/token limits, concurrency limits,
  bounded prompt/context size, and provider timeouts.
- Apply provider selection and failover on the server before emitting the first
  token. Do not change provider mid-answer.
- Return 429 for quota/rate limits and 503 when no upstream is available.
- Minimise prompt retention; publish a privacy policy and implement deletion
  controls before public release.
- Do not advertise lifetime-free/unlimited online inference unless funding and
  quotas genuinely support that promise.

## Android implementation status

Implemented: bounded request validation, HTTPS-only base URL check, JSON
request body, SSE delta parsing, cancellation propagation through Ktor, and a
120-second request timeout.

Still required: supply the production gateway URL, construct and inject the
source into the app's source router, implement/deploy the server, and run
instrumented tests against the deployed service.
