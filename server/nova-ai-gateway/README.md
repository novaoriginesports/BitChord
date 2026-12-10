# NOVA AI Gateway

Cloudflare Worker implementation for the Android `NovaOnlineGatewaySource`.

## Local development

1. Install Node.js 20+.
2. Run `npm install`.
3. Add the upstream settings to a local, ignored `.dev.vars` file:

```dotenv
AI_UPSTREAM_URL=https://YOUR_OPENAI_COMPATIBLE_PROVIDER/v1/chat/completions
AI_UPSTREAM_API_KEY=YOUR_SERVER_SIDE_SECRET
AI_UPSTREAM_MODEL=YOUR_PROVIDER_MODEL
```

4. Run `npm run dev`; the health endpoint is `/health`.

Never commit `.dev.vars`, provider credentials, or production secrets.

## Production deployment

Set `AI_UPSTREAM_URL`, `AI_UPSTREAM_API_KEY` (as a secret), and
`AI_UPSTREAM_MODEL` in the Cloudflare Worker environment, then run
`npm run deploy`.

Before exposing this endpoint publicly, enable Cloudflare rate limiting or
place an authenticated abuse-control layer in front of it. Configure billing
alerts and provider spend limits. The worker validates payload sizes and
message bounds, but application-level checks alone are not a substitute for
edge rate limits and abuse monitoring.

The Android app must be built with the deployed public HTTPS gateway base URL.
The gateway URL is not a secret; the provider API key always stays in the
Worker secret store.

## Current limitation

This source code is ready for deployment, but it is not deployed by this
repository commit. A Cloudflare account, provider account/secret, and a
deployed public URL are external prerequisites. No lifetime-free or unlimited
online inference is promised.
