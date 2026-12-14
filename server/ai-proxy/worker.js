/**
 * UMAY AI proxy — Cloudflare Worker (tek dosya).
 *
 * Ne yapar: uygulamadan gelen soruyu sunucudaki Gemini anahtarıyla yanıtlar.
 * Anahtar APK'da durmaz. Cihaz başına günlük kota uygular.
 *
 * Kurulum:
 *   npm i -g wrangler
 *   wrangler kv namespace create UMAY_QUOTA      # dönen id'yi wrangler.toml'a yaz
 *   wrangler secret put GEMINI_KEY               # Google AI Studio anahtarı
 *   wrangler deploy
 *
 * wrangler.toml:
 *   name = "umay-ai-proxy"
 *   main = "worker.js"
 *   compatibility_date = "2026-01-01"
 *   [[kv_namespaces]]
 *   binding = "UMAY_QUOTA"
 *   id = "<kv id>"
 *   [vars]
 *   DAILY_LIMIT = "20"
 *   MODEL = "gemini-flash-lite-latest"
 */

const CORS = {
  "Content-Type": "application/json; charset=utf-8",
  "Access-Control-Allow-Origin": "*",
};

function json(obj, code = 200) {
  return new Response(JSON.stringify(obj), { status: code, headers: CORS });
}

export default {
  async fetch(req, env) {
    if (req.method !== "POST") return json({ error: "POST gerekli" }, 405);
    const url = new URL(req.url);
    if (url.pathname !== "/v1/chat") return json({ error: "yol yok" }, 404);

    const device = (req.headers.get("X-Umay-Device") || "").trim();
    if (device.length < 8) return json({ error: "cihaz kimliği yok" }, 400);

    const day = new Date().toISOString().slice(0, 10);
    const key = `q:${day}:${device}`;
    const limit = parseInt(env.DAILY_LIMIT || "20", 10);
    const used = parseInt((await env.UMAY_QUOTA.get(key)) || "0", 10);
    if (used >= limit) return json({ error: "quota", remaining: 0 }, 429);

    let body;
    try { body = await req.json(); } catch { return json({ error: "JSON bozuk" }, 400); }
    const question = String(body.question || "").slice(0, 4000);
    const context = String(body.context || "").slice(0, 16000);
    if (!question) return json({ error: "soru boş" }, 400);

    const model = env.MODEL || "gemini-flash-lite-latest";
    const text =
      "Sen Umay adlı Türkçe ders asistanısın. Kaynak parçaları aşağıdadır.\n\n" + context +
      "\n\nSORU: " + question;

    const r = await fetch(
      `https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent?key=${env.GEMINI_KEY}`,
      {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ contents: [{ parts: [{ text }] }] }),
      }
    );

    if (!r.ok) {
      const t = await r.text();
      return json({ error: `üst sağlayıcı ${r.status}: ${t.slice(0, 200)}` }, 502);
    }
    const data = await r.json();
    const reply = (data?.candidates?.[0]?.content?.parts || [])
      .map((p) => p.text || "").join("").trim();
    if (!reply) return json({ error: "boş yanıt" }, 502);

    await env.UMAY_QUOTA.put(key, String(used + 1), { expirationTtl: 60 * 60 * 26 });
    return json({ reply, remaining: limit - used - 1 });
  },
};
