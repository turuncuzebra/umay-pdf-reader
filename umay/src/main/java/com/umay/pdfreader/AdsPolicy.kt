package com.umay.pdfreader

import com.umay.pdfreader.*
import com.umay.pdfreader.core.*
import com.umay.pdfreader.data.*

/**
 * v58 (11.5) — Reklam yerleşim kuralları (tek yerde, test edilebilir).
 *
 * Kurallar:
 *  - **Banner yalnız ana ekranın altında.** Okuyucu, sohbet, kasa, ayarlar ve
 *    TV ekranlarında banner yok (okuma akışını bölmez).
 *  - **Ödüllü video** yalnız AI hakkı bittiğinde, AI ekranlarında (ana ekran,
 *    sohbet, okuyucu) teklif edilir. Kasa ve ayarlarda teklif edilmez.
 *  - Reklam için üç koşul birlikte gerekir: kullanıcı izni (UMP), gerçek birim
 *    kimliği, ayarlardaki anahtar. Biri yoksa reklam gösterilmez.
 *  - Test kimliğiyle reklam yüklenmez; "Test Reklamı" kullanıcıya gösterilmez.
 */
object AdsPolicy {

    /** Banner'a izin verilen ekranlar. */
    private val BANNER_SCREENS = setOf("home", "courses", "settings")

    /** Ödüllü videoya izin verilen ekranlar (AI hakkı için). */
    private val REWARDED_SCREENS = setOf("home", "chat", "reader")

    fun bannerAllowed(screen: String): Boolean =
        screen.trim().lowercase() in BANNER_SCREENS

    fun rewardedAllowed(screen: String): Boolean =
        screen.trim().lowercase() in REWARDED_SCREENS

    /**
     * Geçiş reklamına izin verilen yerler. Yalnız ağır iş biter:
     * belge içe alma. Sayfa geçişi, kitap açma, okuyucu YOK.
     */
    private val INTERSTITIAL_SCREENS = setOf("home", "scanner")

    fun interstitialAllowed(screen: String): Boolean =
        screen.trim().lowercase() in INTERSTITIAL_SCREENS

    /**
     * Reklam gösterilebilir mi?
     * @param consentGranted UMP onayı var mı
     * @param realUnits gerçek AdMob birim kimlikleri girildi mi
     * @param userEnabled Ayarlar'daki reklam anahtarı
     */
    fun canShow(consentGranted: Boolean, realUnits: Boolean, userEnabled: Boolean): Boolean =
        consentGranted && realUnits && userEnabled
}
