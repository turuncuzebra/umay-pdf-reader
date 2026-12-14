package com.umay.pdfreader

import android.app.Activity
import android.content.Context
import android.util.Log
import android.widget.FrameLayout
import com.umay.pdfreader.data.BookStore
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

/**
 * v59 — Reklam yerleşimi (11.5). Tek kapı: banner, ödüllü, geçiş.
 *
 * Tasarım kuralları:
 *  - **Banner**: yalnız üst seviye ekranların altında (ana sayfa, dersler,
 *    ayarlar). Okuyucu, sohbet, kasa, tarama, pomodoro ve TV ekranlarında YOK.
 *  - **Ödüllü video**: kullanıcının kendi isteğiyle. İki ödül var:
 *      · AI hakkı (+3) — kota dolunca
 *      · **2 saat reklamsız** — Ayarlar → Reklamsız süre
 *    Günde en çok 5 ödüllü reklam.
 *  - **Geçiş reklamı**: yalnız ağır iş bittiğinde (belge içe alma). 5 dakika
 *    soğuma, oturumda en çok 1 kez. Sayfa geçişinde, kitap açarken YOK.
 *  - Abonelik (Pro) varsa üçü de tamamen kapanır.
 */
object AdsManager {

    private const val TAG = "AdsManager"
    private const val COOLDOWN_MS = 5 * 60 * 1000L
    const val AD_FREE_HOURS = 2

    private var interstitial: InterstitialAd? = null
    private var loading = false
    private var lastShownAt = 0L
    private var sessionShown = 0

    /** Alt banner: kural izin veriyorsa yükler, yoksa alanı gizler. */
    fun attachBanner(activity: Activity, container: FrameLayout, screen: String) {
        try {
            AdMobManager.attachBanner(activity, container, screen)
        } catch (t: Throwable) {
            container.visibility = android.view.View.GONE
            BookStore.logError(activity, "AdsManager.banner", t)
        }
    }

    // ── Geçiş reklamı ────────────────────────────────────────────

    /** Geçiş reklamını önceden hazırla (açılışta). */
    fun warmUp(ctx: Context) = preload(ctx)

    private fun preload(ctx: Context) {
        if (loading || interstitial != null) return
        if (!AdMobManager.adsEnabled(ctx)) return
        loading = true
        try {
            InterstitialAd.load(
                ctx.applicationContext,
                AdMobManager.INTERSTITIAL_UNIT_ID,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        loading = false
                        interstitial = ad
                        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                            override fun onAdDismissedFullScreenContent() {
                                interstitial = null
                            }

                            override fun onAdFailedToShowFullScreenContent(err: AdError) {
                                interstitial = null
                            }
                        }
                    }

                    override fun onAdFailedToLoad(err: LoadAdError) {
                        loading = false
                        interstitial = null
                        Log.w(TAG, "geçiş reklamı yüklenemedi: ${err.message}")
                    }
                }
            )
        } catch (t: Throwable) {
            loading = false
            Log.e(TAG, "preload hatası", t)
        }
    }

    /**
     * Ağır iş bittikten sonra çağrılır. Kurallar tutmuyorsa hiçbir şey yapmaz.
     * @param screen işin yapıldığı ekran ("home", "scanner"…)
     */
    fun afterHeavyTask(activity: Activity, screen: String) {
        if (!AdMobManager.adsEnabled(activity)) return
        if (!AdsPolicy.interstitialAllowed(screen)) return
        val simdi = System.currentTimeMillis()
        if (simdi - lastShownAt < COOLDOWN_MS) return
        if (sessionShown >= 1) return

        val ad = interstitial
        if (ad == null) {
            preload(activity)
            return
        }
        try {
            lastShownAt = simdi
            sessionShown++
            interstitial = null
            ad.show(activity)
            preload(activity)
        } catch (t: Throwable) {
            Log.e(TAG, "show hatası", t)
        }
    }

    // ── Ödüllü: 2 saat reklamsız ────────────────────────────────

    /** Ayarlar'daki satır: ödüllü reklam izle, 2 saat reklamsız. */
    fun offerAdFreeTwoHours(activity: Activity) {
        if (AppPrefs.isPro(activity)) {
            android.widget.Toast.makeText(
                activity, "Aboneliğin var, reklamlar zaten kapalı.", android.widget.Toast.LENGTH_SHORT
            ).show()
            return
        }
        if (AppPrefs.adRewardLeftToday(activity) <= 0) {
            android.widget.Toast.makeText(
                activity, "Bugünkü reklam ödül hakkın doldu. Yarın tekrar dene.",
                android.widget.Toast.LENGTH_LONG
            ).show()
            return
        }
        if (!AdMobManager.adsEnabled(activity)) {
            // Reklam yoksa kullanıcıyı cezalandırmıyoruz: süre yine verilir.
            AppPrefs.setAdsFreeUntil(
                activity,
                System.currentTimeMillis() + AD_FREE_HOURS * 60 * 60 * 1000L
            )
            android.widget.Toast.makeText(
                activity, "Reklamlar şu an kapalı. Yine de $AD_FREE_HOURS saat reklamsız.",
                android.widget.Toast.LENGTH_LONG
            ).show()
            return
        }
        AdMobManager.showRewarded(
            activity,
            onEarned = {
                AppPrefs.adRewardSpend(activity)
                AppPrefs.setAdsFreeUntil(
                    activity,
                    System.currentTimeMillis() + AD_FREE_HOURS * 60 * 60 * 1000L
                )
                android.widget.Toast.makeText(
                    activity,
                    "Reklamlar $AD_FREE_HOURS saat kapalı. Teşekkürler!",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            },
            onUnavailable = { msg ->
                android.widget.Toast.makeText(activity, msg, android.widget.Toast.LENGTH_LONG).show()
            }
        )
    }

    /** Bir ödüllü reklam hakkı harcar; hak yoksa false. */
    fun spendReward(activity: Activity): Boolean = AppPrefs.adRewardSpend(activity)
}
