package com.umay.pdfreader.data

import com.umay.pdfreader.*
import com.umay.pdfreader.core.*
import com.umay.pdfreader.data.*
import android.content.Context
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * v58 (12.6) — Proje yarışmaları akışı.
 *
 * Neden: yarışma tarihleri her dönem değişiyor; uygulamayı güncellemeden
 * tarihleri tazelemek gerekiyor. Sunucuda duran tek bir JSON dosyası
 * (`BuildConfig.COMPETITION_FEED_URL`) günlük okunur.
 *
 * Kural: uydurma tarih yazılmaz. Akış yoksa uygulama içindeki sabit liste
 * (`CompetitionStore.ALL`) kullanılır ve ekranda "sabit liste" yazar.
 *
 * JSON biçimi:
 * {
 *   "updated": "2026-12-14",
 *   "items": [
 *     {"id":"tubitak-2209a","title":"2209-A ...","org":"TÜBİTAK",
 *      "category":"Üniversite","summary":"...","details":"...",
 *      "deadline":"18 Kasım 2026 17:30","support":"...","url":"https://...",
 *      "badge":"2209-A"}
 *   ]
 * }
 */
object CompetitionFeed {

    private const val CACHE = "competitions_feed.json"
    private const val KEY_TS = "competitions_feed_ts"
    private const val KEY_LAST_OK = "competitions_feed_last_ok"

    val configured: Boolean get() = BuildConfig.COMPETITION_FEED_URL.isNotBlank()

    /** Son başarılı güncelleme zamanı (ms). 0 = hiç güncellenmedi. */
    fun lastUpdate(ctx: Context): Long = AppPrefs.getLong(ctx, KEY_LAST_OK, 0L)

    /** 24 saatten eski mi? */
    fun isStale(ctx: Context): Boolean =
        System.currentTimeMillis() - lastUpdate(ctx) > 24L * 60 * 60 * 1000

    /** Önbellekteki akışı belleğe alır (ağ yok). */
    fun loadCached(ctx: Context) {
        try {
            val f = File(ctx.filesDir, CACHE)
            if (!f.exists()) return
            applyJson(f.readText())
        } catch (t: Throwable) {
            BookStore.logError(ctx, "CompetitionFeed.loadCached", t)
        }
    }

    /**
     * Akışı indirir, önbelleğe yazar ve listeye ekler.
     * @return yeni öğe sayısı (-1 = hata)
     */
    fun refresh(ctx: Context): Int {
        if (!configured) return -1
        return try {
            val conn = (URL(BuildConfig.COMPETITION_FEED_URL).openConnection()
                    as HttpURLConnection).apply {
                connectTimeout = 15000
                readTimeout = 20000
                requestMethod = "GET"
                setRequestProperty("Accept", "application/json")
            }
            val code = conn.responseCode
            if (code != 200) {
                BookStore.logError(ctx, "CompetitionFeed.refresh",
                    IllegalStateException("HTTP $code"))
                return -1
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val n = applyJson(body)
            File(ctx.filesDir, CACHE).writeText(body)
            AppPrefs.putLong(ctx, KEY_LAST_OK, System.currentTimeMillis())
            AppPrefs.putLong(ctx, KEY_TS, System.currentTimeMillis())
            n
        } catch (t: Throwable) {
            BookStore.logError(ctx, "CompetitionFeed.refresh", t)
            -1
        }
    }

    /** Açılışta çağrılır: önbellek hemen, ağ gerekiyorsa arka planda. */
    fun ensureFresh(ctx: Context) {
        loadCached(ctx)
        if (!configured || !isStale(ctx)) return
        Thread {
            try { refresh(ctx) } catch (_: Throwable) { }
        }.start()
    }

    /** JSON'u listeye çevirir. Bozuk kayıt atlanır; çökme olmaz. */
    private fun applyJson(body: String): Int {
        val root = JSONObject(body)
        val arr = root.optJSONArray("items") ?: return 0
        val out = ArrayList<CompetitionStore.Competition>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val id = o.optString("id").trim()
            val title = o.optString("title").trim()
            if (id.isEmpty() || title.isEmpty()) continue
            val category = o.optString("category").trim().ifBlank { "Üniversite" }
            val (from, to) = colorsFor(category)
            out.add(
                CompetitionStore.Competition(
                    id = id,
                    title = title,
                    org = o.optString("org").trim(),
                    category = category,
                    summary = o.optString("summary").trim(),
                    details = o.optString("details").trim(),
                    deadline = o.optString("deadline").trim()
                        .ifBlank { "Güncel takvim resmî sitede" },
                    support = o.optString("support").trim(),
                    url = o.optString("url").trim(),
                    colorFrom = from,
                    colorTo = to,
                    badge = o.optString("badge").trim()
                )
            )
        }
        CompetitionStore.setRemote(out)
        return out.size
    }

    private fun colorsFor(category: String): Pair<Int, Int> = when {
        category.contains("Girişim", true) -> 0xFFF2620C.toInt() to 0xFF7A2A00.toInt()
        category.contains("Savunma", true) -> 0xFF6B3FD4.toInt() to 0xFF2A1560.toInt()
        category.contains("Teknoloji", true) -> 0xFF0E7C86.toInt() to 0xFF063B40.toInt()
        else -> 0xFF1D63D8.toInt() to 0xFF0E2E6B.toInt()
    }
}
