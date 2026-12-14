package com.umay.pdfreader.ai

import com.umay.pdfreader.core.*
import com.umay.pdfreader.data.*

import com.umay.pdfreader.weather.*
import com.umay.pdfreader.prayer.*
import com.umay.pdfreader.vault.*
import com.umay.pdfreader.shelf.*
import com.umay.pdfreader.tts.*
import com.umay.pdfreader.*
import android.app.Activity
import android.content.Context

/**
 * v46 — AI VERİ ONAYI (1.16).
 *
 * Belge metni veya sayfa görüntüsü seçilen yapay zekâ sağlayıcısına gider.
 * Kullanıcı bunu bir kez açıkça onaylar. Onay yoksa `ApiClient` ağ isteği
 * GÖNDERMEZ; çağrılar `AiConsent.Required` hatası alır.
 *
 * Kayıt `umay_prefs` içinde tutulur (yedekten ayrı değil; onay bir tercihtir).
 */
object AiConsent {

    private const val KEY = "ai_consent_v1"

    @Volatile
    private var appCtx: Context? = null

    fun init(ctx: Context) {
        appCtx = ctx.applicationContext
    }

    fun isGranted(ctx: Context? = appCtx): Boolean =
        ctx != null && try {
            AppPrefs.getBool(ctx, KEY, false)
        } catch (_: Throwable) {
            false
        }

    fun grant(ctx: Context) {
        try {
            AppPrefs.putBool(ctx, KEY, true)
        } catch (_: Throwable) {}
    }

    fun revoke(ctx: Context) {
        try {
            AppPrefs.putBool(ctx, KEY, false)
        } catch (_: Throwable) {}
    }

    /** Ağ kapısı: onay yoksa fırlatır. ApiClient bunu her istekte çağırır. */
    fun require() {
        if (!isGranted()) throw Required()
    }

    class Required : Exception(
        "Yapay zekâ kullanımı için onay gerekli (Ayarlar → AI)."
    )

    /**
     * Onay yoksa tek seferlik diyalog gösterir; onaylanınca `onAllow`.
     * Onay varsa doğrudan çalışır.
     */
    fun ensure(activity: Activity, onDeny: (() -> Unit)? = null, onAllow: () -> Unit) {
        if (isGranted(activity)) {
            onAllow()
            return
        }
        try {
            androidx.appcompat.app.AlertDialog.Builder(activity)
                .setTitle("Yapay zekâ kullanımı")
                .setMessage(
                    "Belge metniniz veya sayfa görüntünüz, seçtiğiniz yapay zekâ " +
                        "sağlayıcısına (ör. Google Gemini) gönderilir. Bu özellik " +
                        "isteğe bağlıdır; onay vermezseniz AI özellikleri çalışmaz."
                )
                .setPositiveButton("Onaylıyorum") { _, _ ->
                    grant(activity)
                    onAllow()
                }
                .setNegativeButton("Vazgeç") { _, _ -> onDeny?.invoke() }
                .setCancelable(true)
                .setOnCancelListener { onDeny?.invoke() }
                .show()
        } catch (_: Throwable) {
            // Diyalog açılamazsa ağ isteği yine de gitmez (kapı kapalı).
        }
    }
}
