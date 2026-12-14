package com.umay.pdfreader

import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import java.util.concurrent.TimeUnit

/**
 * v59 — Reklamsız abonelik (Google Play Faturalandırma).
 *
 * Ürünler Play Console'da tanımlanır:
 *   abonelik kimliği : `umay_noads`
 *   temel planlar    : `monthly` (39,90 TL/ay), `yearly` (199 TL/yıl)
 *
 * Kural: Play politikası gereği dijital abonelik YALNIZ Play Faturalandırma
 * ile satılır. Harici ödeme bağlantısı yok.
 *
 * Hak (entitlement) cihazda tutulur: abonelik bitiş zamanı `pro_until`.
 * Uygulama açılışında `restore()` çağrılır; satın alma Play'de doğrulanır,
 * sonra `acknowledge` edilir (3 gün içinde yapılmazsa Google iade eder).
 */
object BillingManager {

    private const val TAG = "BillingManager"

    const val SUB_ID = "umay_noads"
    const val PLAN_MONTHLY = "monthly"
    const val PLAN_YEARLY = "yearly"

    /** Ekranda gösterilecek plan. */
    data class Plan(
        val basePlanId: String,
        val price: String,
        val offerToken: String,
        val details: ProductDetails
    ) {
        val title: String
            get() = if (basePlanId == PLAN_YEARLY) "Yıllık" else "Aylık"
    }

    private var client: BillingClient? = null
    private var plansCb: ((List<Plan>) -> Unit)? = null
    private var buyCb: ((Boolean, String?) -> Unit)? = null
    private var pendingPlan: String = ""

    private val listener = PurchasesUpdatedListener { result, purchases ->
        if (result.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            purchases.forEach { applyPurchase(it) }
            buyCb?.invoke(true, null)
        } else {
            buyCb?.invoke(false, messageFor(result.responseCode))
        }
        buyCb = null
    }

    private fun messageFor(code: Int): String = when (code) {
        BillingClient.BillingResponseCode.USER_CANCELED -> "Satın alma iptal edildi."
        BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> "Bu abonelik zaten açık."
        BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE -> "Play Mağaza şu an yanıt vermiyor."
        BillingClient.BillingResponseCode.BILLING_UNAVAILABLE -> "Bu cihazda faturalandırma kapalı."
        BillingClient.BillingResponseCode.ITEM_UNAVAILABLE -> "Abonelik ürünü Play'de tanımlı değil."
        else -> "Satın alma başarısız (kod $code)."
    }

    private fun ensureClient(ctx: Context, onReady: (BillingClient) -> Unit) {
        val mevcut = client
        if (mevcut != null && mevcut.isReady) {
            onReady(mevcut)
            return
        }
        val c = BillingClient.newBuilder(ctx.applicationContext)
            .setListener(listener)
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()
            )
            .build()
        client = c
        c.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    onReady(c)
                } else {
                    plansCb?.invoke(emptyList())
                    plansCb = null
                }
            }

            override fun onBillingServiceDisconnected() {
                Log.w(TAG, "Play bağlantısı koptu")
            }
        })
    }

    /** Play'deki abonelik planlarını fiyatlarıyla getirir. */
    fun loadPlans(ctx: Context, cb: (List<Plan>) -> Unit) {
        plansCb = cb
        ensureClient(ctx) { c ->
            val params = QueryProductDetailsParams.newBuilder()
                .setProductList(
                    listOf(
                        QueryProductDetailsParams.Product.newBuilder()
                            .setProductId(SUB_ID)
                            .setProductType(BillingClient.ProductType.SUBS)
                            .build()
                    )
                )
                .build()
            c.queryProductDetailsAsync(params) { res, sonuc ->
                val out = ArrayList<Plan>()
                if (res.responseCode == BillingClient.BillingResponseCode.OK) {
                    sonuc.productDetailsList.orEmpty().forEach { d ->
                        d.subscriptionOfferDetails.orEmpty().forEach { o ->
                            val price = o.pricingPhases.pricingPhaseList.lastOrNull()?.formattedPrice
                                ?: ""
                            out.add(Plan(o.basePlanId, price, o.offerToken, d))
                        }
                    }
                }
                val sorted = out.sortedBy { it.basePlanId }
                plansCb?.invoke(sorted)
                plansCb = null
            }
        }
    }

    /** Satın alma ekranını açar. */
    fun buy(activity: Activity, plan: Plan, cb: (Boolean, String?) -> Unit) {
        val c = client
        if (c == null || !c.isReady) {
            cb(false, "Play bağlantısı kurulamadı. İnterneti kontrol et.")
            return
        }
        buyCb = cb
        pendingPlan = plan.basePlanId
        val params = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(
                listOf(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(plan.details)
                        .setOfferToken(plan.offerToken)
                        .build()
                )
            )
            .build()
        val r = c.launchBillingFlow(activity, params)
        if (r.responseCode != BillingClient.BillingResponseCode.OK) {
            buyCb?.invoke(false, messageFor(r.responseCode))
            buyCb = null
        }
    }

    /** Satın alımı geri yükler (yeni cihaz, yeniden kurulum). */
    fun restore(ctx: Context, cb: ((Boolean) -> Unit)? = null) {
        ensureClient(ctx) { c ->
            val params = QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
            c.queryPurchasesAsync(params) { res, list ->
                var any = false
                if (res.responseCode == BillingClient.BillingResponseCode.OK) {
                    list.forEach {
                        if (applyPurchase(it)) any = true
                    }
                }
                cb?.invoke(any)
            }
        }
    }

    /** Satın alımı hakka çevirir. true = hak verildi. */
    private fun applyPurchase(p: Purchase): Boolean {
        if (p.purchaseState != Purchase.PurchaseState.PURCHASED) return false
        val ctx = AppPrefs.ctxOrNull() ?: return false

        if (!p.isAcknowledged) {
            val a = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(p.purchaseToken)
                .build()
            client?.acknowledgePurchase(a) { r ->
                if (r.responseCode != BillingClient.BillingResponseCode.OK) {
                    Log.w(TAG, "acknowledge başarısız: ${r.responseCode}")
                }
            }
        }

        val plan = basePlanOf(p.originalJson).ifBlank { pendingPlan }
        val gun = if (plan == PLAN_YEARLY) 366L else 31L
        val simdi = System.currentTimeMillis()
        val taban = maxOf(AppPrefs.proUntil(ctx), simdi)
        val bitis = taban + TimeUnit.DAYS.toMillis(gun)
        AppPrefs.setProUntil(ctx, bitis)
        Log.i(TAG, "abonelik: $plan · bitiş $bitis")
        return true
    }

    /** Purchase JSON içinden temel plan kimliğini çıkarır. */
    private fun basePlanOf(json: String): String = runCatching {
        val re = Regex("\"basePlanId\"\\s*:\\s*\"([^\"]+)\"")
        re.find(json)?.groupValues?.get(1) ?: ""
    }.getOrDefault("")

    /** Abonelik varsa reklamsız sayılır. */
    fun isPro(ctx: Context): Boolean = AppPrefs.isPro(ctx)
}
