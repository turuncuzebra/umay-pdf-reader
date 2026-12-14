package com.umay.pdfreader.ai

import com.umay.pdfreader.*
import com.umay.pdfreader.core.*
import com.umay.pdfreader.data.*

import android.content.Context
import com.umay.pdfreader.ApiClient
import com.umay.pdfreader.AppPrefs
import com.umay.pdfreader.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * v58 (10.8) — AI proxy istemcisi.
 *
 * Neden: model anahtarı APK içinde durursa herkes çıkarıp kullanır. Bu yüzden
 * anahtar sunucuda kalır; uygulama yalnız proxy adresini bilir. Proxy her
 * cihaz için günlük kota uygular ve kalan hakkı yanıtta döndürür.
 *
 * Adres `BuildConfig.AI_PROXY_URL` içinden gelir (`local.properties` →
 * `umay.aiProxyUrl` veya ortam değişkeni `UMAY_AI_PROXY_URL`).
 * Adres boşsa bu yol tamamen kapalıdır; kullanıcı kendi anahtarını girer.
 *
 * Sözleşme (sunucu): POST {proxy}/v1/chat
 *   gövde  : {"question": "...", "context": "...", "history": [{"role":"user","text":"..."}]}
 *   başlık : X-Umay-Device: <kurulum kimliği>
 *   yanıt  : {"reply": "...", "remaining": 12}
 *   hata   : 429 {"error":"quota"} · 400 {"error":"..."}
 */
object AiProxy {

    /** Proxy adresi tanımlı mı? */
    val configured: Boolean get() = BuildConfig.AI_PROXY_URL.isNotBlank()

    data class Reply(val text: String, val remaining: Int)

    /** Kotası dolmuş cihaz: kullanıcıya ödüllü reklam teklif edilir. */
    class QuotaExceeded : Exception("Günlük AI hakkın doldu.")

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val json = "application/json; charset=utf-8".toMediaType()

    fun ask(
        ctx: Context,
        question: String,
        context: String,
        history: List<ApiClient.Turn> = emptyList()
    ): Reply {
        AiConsent.require()
        if (!configured) throw IllegalStateException("AI proxy adresi tanımlı değil.")

        val hist = JSONArray()
        history.forEach {
            hist.put(
                JSONObject()
                    .put("role", if (it.fromUser) "user" else "assistant")
                    .put("text", it.text)
            )
        }
        val body = JSONObject()
            .put("question", question)
            .put("context", context)
            .put("history", hist)
            .toString()

        val req = Request.Builder()
            .url(BuildConfig.AI_PROXY_URL.trimEnd('/') + "/v1/chat")
            .header("X-Umay-Device", AppPrefs.installId(ctx))
            .post(body.toRequestBody(json))
            .build()

        client.newCall(req).execute().use { res ->
            val raw = res.body?.string().orEmpty()
            if (res.code == 429) {
                AppPrefs.setAiProxyRemaining(ctx, 0)
                throw QuotaExceeded()
            }
            if (!res.isSuccessful) {
                val msg = runCatching {
                    JSONObject(raw).optString("error").ifBlank { "HTTP ${res.code}" }
                }.getOrDefault("HTTP ${res.code}")
                throw IllegalStateException("AI sunucusu: $msg")
            }
            val obj = JSONObject(raw)
            val remaining = obj.optInt("remaining", -1)
            if (remaining >= 0) AppPrefs.setAiProxyRemaining(ctx, remaining)
            val text = obj.optString("reply").trim()
            if (text.isEmpty()) throw IllegalStateException("AI sunucusu boş yanıt verdi.")
            return Reply(text, remaining)
        }
    }
}
