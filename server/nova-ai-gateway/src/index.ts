export interface Env {
  AI_UPSTREAM_URL: string;
  AI_UPSTREAM_API_KEY: string;
  AI_UPSTREAM_MODEL: string;
  ALLOWED_ORIGINS?: string;
}

const MAX_BODY_BYTES = 64 * 1024;
const MAX_MESSAGES = 40;
const MAX_MESSAGE_CHARS = 16_000;

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    const url = new URL(request.url);
    if (request.method === "GET" && url.pathname === "/health") {
      return Response.json({ service: "nova-ai-gateway", status: "ok" });
    }
    if (request.method !== "POST" || url.pathname !== "/v1/chat/completions") {
      return Response.json({ error: "Not found" }, { status: 404 });
    }
    if (!env.AI_UPSTREAM_URL || !env.AI_UPSTREAM_API_KEY || !env.AI_UPSTREAM_MODEL) {
      return Response.json({ error: "NOVA AI upstream is not configured" }, { status: 503 });
    }

    const declaredLength = Number(request.headers.get("content-length") ?? 0);
    if (declaredLength > MAX_BODY_BYTES) {
      return Response.json({ error: "Request too large" }, { status: 413 });
    }

    let input: unknown;
    try {
      const rawBody = await request.arrayBuffer();
      if (rawBody.byteLength > MAX_BODY_BYTES) {
        return Response.json({ error: "Request too large" }, { status: 413 });
      }
      input = JSON.parse(new TextDecoder().decode(rawBody));
    } catch {
      return Response.json({ error: "Invalid JSON" }, { status: 400 });
    }
    if (!input || typeof input !== "object") {
      return Response.json({ error: "Invalid request" }, { status: 400 });
    }
    const body = input as { messages?: unknown; stream?: unknown };
    if (!Array.isArray(body.messages) || body.messages.length < 1 || body.messages.length > MAX_MESSAGES) {
      return Response.json({ error: "Invalid messages" }, { status: 400 });
    }
    const messages: Array<{ role: string; content: string }> = [];
    for (const item of body.messages) {
      if (!item || typeof item !== "object") {
        return Response.json({ error: "Invalid message" }, { status: 400 });
      }
      const message = item as { role?: unknown; content?: unknown };
      if (!["system", "user", "assistant"].includes(String(message.role)) ||
          typeof message.content !== "string" || !message.content.trim() ||
          message.content.length > MAX_MESSAGE_CHARS) {
        return Response.json({ error: "Invalid message content" }, { status: 400 });
      }
      messages.push({ role: message.role as string, content: message.content });
    }

    const upstream = await fetch(env.AI_UPSTREAM_URL, {
      method: "POST",
      headers: {
        "content-type": "application/json",
        "authorization": `Bearer ${env.AI_UPSTREAM_API_KEY}`,
      },
      body: JSON.stringify({
        model: env.AI_UPSTREAM_MODEL,
        stream: body.stream === true,
        messages,
        max_tokens: 700,
      }),
      signal: AbortSignal.timeout(120_000),
    }).catch(() => null);

    if (!upstream) {
      return Response.json({ error: "AI provider unavailable" }, { status: 503 });
    }
    if (!upstream.ok) {
      // Never relay provider response bodies: they can contain account or
      // infrastructure details. Keep upstream credentials server-side.
      return Response.json(
        { error: upstream.status === 429 ? "NOVA AI is busy. Try again shortly." : "AI provider unavailable" },
        { status: upstream.status === 429 ? 429 : 503 },
      );
    }
    if (body.stream === true) {
      if (!upstream.body) return Response.json({ error: "Empty upstream stream" }, { status: 502 });
      return new Response(upstream.body, {
        status: 200,
        headers: {
          "content-type": "text/event-stream; charset=utf-8",
          "cache-control": "no-cache, no-transform",
          "x-content-type-options": "nosniff",
        },
      });
    }
    return new Response(upstream.body, {
      status: 200,
      headers: { "content-type": "application/json", "cache-control": "no-store" },
    });
  },
};
