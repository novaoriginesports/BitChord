# NOVA AI Android configuration

The Android app reads the public gateway base URL from the Gradle property
`NOVA_AI_GATEWAY_URL` or environment variable of the same name. This is a
public HTTPS endpoint, not a secret.

For a local build, add this line to the ignored root `local.properties`:

```properties
NOVA_AI_GATEWAY_URL=https://YOUR-DEPLOYED-GATEWAY-DOMAIN
```

Alternatively, set `NOVA_AI_GATEWAY_URL` in the build environment. Do not put
provider keys in `local.properties`, Gradle properties, BuildConfig, or the
APK. The app's chat screen enables online sending only when this URL is present.

If the value is blank, the chat screen stays in setup state and explains that
the gateway has not been deployed. This is intentional; the app must not fake
AI responses or silently call an unrelated public provider.

The current chat screen streams assistant output and retains the conversation
in memory for the active screen. Persistent chat history, streaming retry
controls, and local model fallback are separate remaining implementation work.
