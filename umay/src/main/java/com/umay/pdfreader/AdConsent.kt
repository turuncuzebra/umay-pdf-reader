package com.umay.pdfreader

import com.umay.pdfreader.*
import com.umay.pdfreader.core.*
import com.umay.pdfreader.data.*

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform

/**
 * v54 (10.5) — UMP REKLAM ONAYI.
 *
 * Google'ın Kullanıcı Mesajlaşma Platformu (UMP):
 *  • AB/İngiltere kullanıcısından onay ister (GDPR).
 *  • Onay formu AdMob panelinde tanımlanmadıysa hiçbir şey göstermez,
 *    uygulama normal açılır (akış kilitlenmez).
 *  • "Reklam gizlilik ayarları" satırıyla kullanıcı seçimini değiştirebilir.
 *
 * Reklam SDK'sı yalnız onay akışı bittikten SONRA başlatılır; böylece onaysız
 * reklam isteği gönderilmez.
 */
object AdConsent {

    private const val TAG = "AdConsent"
    private var askedThisRun = false

    private fun info(ctx: Context): ConsentInformation =
        UserMessagingPlatform.getConsentInformation(ctx)

    /**
     * Onay durumunu tazeler, gerekiyorsa formu gösterir, sonra [onReady] çağırır.
     * Hata olsa bile [onReady] MUTLAKA çağrılır.
     */
    fun ensure(activity: Activity, onReady: () -> Unit) {
        try {
            if (askedThisRun) {
                onReady()
                return
            }
            askedThisRun = true
            val params = ConsentRequestParameters.Builder().build()
            UserMessagingPlatform.getConsentInformation(activity)
                .requestConsentInfoUpdate(
                    activity,
                    params,
                    {
                        try {
                            UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) {
                                onReady()
                            }
                        } catch (t: Throwable) {
                            Log.e(TAG, "form gösterilemedi", t)
                            onReady()
                        }
                    },
                    { error ->
                        Log.w(TAG, "onay bilgisi alınamadı: ${error.message}")
                        onReady()
                    }
                )
        } catch (t: Throwable) {
            Log.e(TAG, "UMP başlatılamadı", t)
            onReady()
        }
    }

    /** Kullanıcı seçimini sonradan değiştirmek için (Ayarlar satırı). */
    fun showPrivacyOptions(activity: Activity) {
        try {
            UserMessagingPlatform.showPrivacyOptionsForm(activity) { error ->
                if (error != null) Log.w(TAG, "gizlilik formu: ${error.message}")
            }
        } catch (t: Throwable) {
            Log.e(TAG, "gizlilik formu açılamadı", t)
        }
    }

    /** Onay formu bu bölgede gerekli mi? (Ayarlar satırını göstermek için) */
    fun isFormAvailable(ctx: Context): Boolean = try {
        info(ctx).consentStatus != ConsentInformation.ConsentStatus.UNKNOWN
    } catch (_: Throwable) {
        false
    }
}
