# UMAY AI proxy (10.8)

Amaç: Gemini anahtarı telefonda durmasın. Uygulama yalnız bu sunucuya bağlanır.
Sunucu anahtarı tutar, cihaz başına günlük kota uygular.

## Sözleşme
`POST /v1/chat`

```
başlık : X-Umay-Device: <kurulum UUID>
gövde  : {"question":"...","context":"...","history":[{"role":"user","text":"..."}]}
yanıt  : {"reply":"...","remaining":12}
hata   : 429 {"error":"quota"} · 400 · 502
```

## Kurulum (Cloudflare Workers, ücretsiz plan yeter)
```bash
cd server/ai-proxy
npm i -g wrangler
wrangler login
wrangler kv namespace create UMAY_QUOTA
# çıkan id'yi wrangler.toml içine yaz (dosya worker.js başındaki yorumda örnek)
wrangler secret put GEMINI_KEY     # aistudio.google.com anahtarı
wrangler deploy
```

Adres: `https://umay-ai-proxy.<hesap>.workers.dev`

## Uygulamaya bağlama
`local.properties` dosyasına ekle:
```
umay.aiProxyUrl=https://umay-ai-proxy.<hesap>.workers.dev
```
Sonra derle. Adres boşsa proxy kapalıdır; kullanıcı kendi anahtarını girer.

## Kota
`wrangler.toml` içinde `DAILY_LIMIT = "20"`. Sayaç KV'de 26 saat yaşar.
Dolunca istemci 429 alır, ödüllü reklam teklifi çıkar.

## Notlar
- Anahtar yalnız `GEMINI_KEY` sırrında durur; depoya yazılmaz.
- Sunucu gövdeyi 16 KB ile sınırlar (maliyet koruması).
- CORS açık: tarayıcıdan test kolay olsun diye. Üretimde kısıtlanabilir.
