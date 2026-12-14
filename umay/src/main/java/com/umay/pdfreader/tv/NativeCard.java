package com.umay.pdfreader.tv;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdLoader;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.nativead.MediaView;
import com.google.android.gms.ads.nativead.NativeAd;
import com.google.android.gms.ads.nativead.NativeAdOptions;
import com.google.android.gms.ads.nativead.NativeAdView;
import com.umay.pdfreader.R;

/**
 * Kanal listesinde gorunen native reklam karti (v10.12, coklu kart v10.15).
 *
 * Neden: native eBGPM banner'in 2-3 kati. Kart liste satiri gibi durur, kullaniciyi
 * oynatma ekraninda rahatsiz etmez (video ustunde reklam kurali bozulmaz).
 *
 * COKLU YUVA (v10.15): listeye iki kart konabilir (8. ve 20. kanaldan sonra).
 * Her yuva KENDI reklam nesnesini yukler (ayni NativeAd iki gorunume baglanamaz),
 * boylece iki kart ayni anda dolu olabilir.
 *
 * AC/KAPA: Ads.NATIVE_UNITS_REAL bos ise kart HIC olusturulmaz. AdMob konsolunda
 * "Yeni reklam birimi -> Native" acip kimligi listeye ekleyince kart devreye girer.
 * Debug derlemede Google'in resmi native test birimi kullanilir.
 *
 * Davranis: reklam bir kez istenir, gelen nesne yeniden cizilir (her kaydirmada yeni
 * istek gitmez). Bir birim dolmazsa ANINDA siradaki birim denenir (mediation-lite),
 * hepsi bos donerse kart gizlenir ve 60 sn sonra yeniden denenir.
 */
public final class NativeCard {

    private static final long RETRY_MS = 60L * 1000L;

    /** Ayni anda kac farkli kart yuvasi desteklenir (8. ve 20. kanal). */
    public static final int MAX_SLOTS = 2;

    // --- yuva basina durum ---
    private static final NativeAd[] loaded = new NativeAd[MAX_SLOTS];
    private static final boolean[] loading = new boolean[MAX_SLOTS];
    private static final long[] lastTryAt = new long[MAX_SLOTS];
    /** Mediation-lite: bu yuvada sirada denenecek birim (Ads.NATIVE_UNITS). */
    private static final int[] unitIdx = new int[MAX_SLOTS];
    /** Ust uste kac birim bos dondu (sonsuz dongu korumasi). */
    private static final int[] fails = new int[MAX_SLOTS];
    /** En son cizilen kartlar: yukleme bitince ekrani tazelemek icin. */
    private static final java.lang.ref.WeakReference<NativeAdView>[] lastView =
            new java.lang.ref.WeakReference[MAX_SLOTS];
    private static final Parts[] lastParts = new Parts[MAX_SLOTS];

    private NativeCard() { }

    /** Kart gosterilebilir mi? (SDK + kimlik + riza + sahip modu + abonelik) */
    public static boolean enabled(Activity a) {
        if (a == null || !Ads.SDK_READY || !Ads.nativeEnabled()) return false;
        try {
            if (Prefs.adsOff(a) || Prefs.subActive(a)) return false;
        } catch (Throwable ignored) { }
        return AdManager.adsAllowed();
    }

    /** Tek yuvali eski cagri. */
    public static View render(final Activity a) {
        return render(a, 0);
    }

    /**
     * Listeye konacak karti kurar; gosterilemiyorsa null.
     * slot: 0 = birinci kart, 1 = ikinci kart (her biri farkli reklam nesnesi).
     */
    @SuppressWarnings("unchecked")
    public static View render(final Activity a, int slot) {
        if (!enabled(a)) return null;
        final int s = Math.max(0, Math.min(MAX_SLOTS - 1, slot));
        final NativeAdView nav = new NativeAdView(a);
        final Parts p = build(a, nav);
        lastView[s] = new java.lang.ref.WeakReference<NativeAdView>(nav);
        lastParts[s] = p;
        if (loaded[s] != null) {
            bind(nav, p, loaded[s]);
        } else {
            placeholder(a, p);
            long now = System.currentTimeMillis();
            if (!loading[s] && now - lastTryAt[s] > RETRY_MS) {
                fails[s] = 0;
                load(a, s);
            }
        }
        return nav;
    }

    /** Reklami ister. Riza/abonelik degistiyse istek gitmez. */
    private static void load(final Activity a, final int s) {
        if (a == null || !enabled(a)) return;
        loading[s] = true;
        lastTryAt[s] = System.currentTimeMillis();
        final String unit = Ads.nativeUnit(unitIdx[s] + s);
        try {
            AdLoader loader = new AdLoader.Builder(a.getApplicationContext(), unit)
                    .forNativeAd(new NativeAd.OnNativeAdLoadedListener() {
                        @Override public void onNativeAdLoaded(NativeAd ad) {
                            loading[s] = false;
                            fails[s] = 0;
                            loaded[s] = ad;
                            try {
                                NativeAdView v = lastView[s] == null ? null : lastView[s].get();
                                if (v != null && lastParts[s] != null) bind(v, lastParts[s], ad);
                            } catch (Throwable ignored) { }
                        }
                    })
                    .withAdListener(new AdListener() {
                        @Override public void onAdFailedToLoad(LoadAdError error) {
                            loading[s] = false;
                            hideLast(s);
                            String why = error == null ? "?" : error.getCode() + " " + error.getMessage();
                            android.util.Log.w("UmayAds", "native[" + s + "] dolmadi: " + why);
                            AdManager.event("native dolmadı · " + unit + " · " + why);
                            try {
                                CrashLog.eventThrottled(a, "ad", "native",
                                        "native reklam yuklenemedi: " + why, 30L * 60L * 1000L);
                            } catch (Throwable ignored) { }
                            // Mediation-lite: birim bossa siradaki birimi ANINDA dene.
                            // Ayni saniyede farkli birimler farkli talep havuzuna denk gelir.
                            fails[s]++;
                            if (Ads.NATIVE_UNITS.length > 1 && fails[s] < Ads.NATIVE_UNITS.length) {
                                unitIdx[s] = (unitIdx[s] + 1) % Ads.NATIVE_UNITS.length;
                                lastTryAt[s] = 0L;
                                load(a, s);
                            }
                        }

                        @Override public void onAdImpression() {
                            try { AdStats.note(a, "native"); } catch (Throwable ignored) { }
                        }
                    })
                    .withNativeAdOptions(new NativeAdOptions.Builder()
                            .setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT)
                            .build())
                    .build();
            loader.loadAd(new AdRequest.Builder().build());
        } catch (Throwable t) {
            loading[s] = false;
            android.util.Log.w("UmayAds", "native istegi hatasi: " + t);
            hideLast(s);
        }
    }

    /** Doluluk yokken kart satiri bos durmasin: karti gizle. */
    private static void hideLast(int s) {
        try {
            NativeAdView v = lastView[s] == null ? null : lastView[s].get();
            if (v != null) v.setVisibility(View.GONE);
        } catch (Throwable ignored) { }
    }

    // --- gorunum -------------------------------------------------------------

    private static final class Parts {
        ImageView icon;
        TextView headline, body, cta;
        MediaView media;
    }

    private static int dp(Activity a, int v) {
        return (int) (v * a.getResources().getDisplayMetrics().density);
    }

    /** NativeAdView icini kurar ve reklam alanlarini baglar. */
    private static Parts build(Activity a, NativeAdView nav) {
        Parts p = new Parts();
        nav.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout card = new LinearLayout(a);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(a, 12), dp(a, 8), dp(a, 12), dp(a, 8));
        card.setBackgroundColor(Color.parseColor("#0E1727"));
        nav.addView(card, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final TextView badge = new TextView(a);
        badge.setText("Reklam");
        badge.setTextSize(9.5f);
        badge.setTextColor(Color.parseColor("#8FA0B5"));
        card.addView(badge);

        p.media = new MediaView(a);
        p.media.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(a, 110)));
        p.media.setVisibility(View.GONE);
        card.addView(p.media);
        nav.setMediaView(p.media);

        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(a, 4);
        card.addView(row, rlp);

        p.icon = new ImageView(a);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(a, 44), dp(a, 44));
        ilp.rightMargin = dp(a, 10);
        p.icon.setLayoutParams(ilp);
        p.icon.setScaleType(ImageView.ScaleType.CENTER_CROP);
        p.icon.setVisibility(View.GONE);
        row.addView(p.icon);
        nav.setIconView(p.icon);

        LinearLayout texts = new LinearLayout(a);
        texts.setOrientation(LinearLayout.VERTICAL);
        row.addView(texts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        p.headline = new TextView(a);
        p.headline.setTextSize(13f);
        p.headline.setTextColor(Color.parseColor("#F2F6FF"));
        p.headline.setTypeface(p.headline.getTypeface(), Typeface.BOLD);
        p.headline.setMaxLines(2);
        p.headline.setEllipsize(android.text.TextUtils.TruncateAt.END);
        texts.addView(p.headline);
        nav.setHeadlineView(p.headline);

        p.body = new TextView(a);
        p.body.setTextSize(11f);
        p.body.setTextColor(Color.parseColor("#A9B7C6"));
        p.body.setMaxLines(2);
        p.body.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(a, 2);
        texts.addView(p.body, blp);
        nav.setBodyView(p.body);

        p.cta = new TextView(a);
        p.cta.setTextSize(11f);
        p.cta.setTypeface(p.cta.getTypeface(), Typeface.BOLD);
        p.cta.setTextColor(Color.WHITE);
        p.cta.setGravity(Gravity.CENTER);
        p.cta.setPadding(dp(a, 12), dp(a, 7), dp(a, 12), dp(a, 7));
        p.cta.setBackgroundColor(Color.parseColor("#FF7A18"));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.leftMargin = dp(a, 10);
        row.addView(p.cta, clp);
        nav.setCallToActionView(p.cta);

        return p;
    }

    /** Reklam gelene kadar sessiz yer tutucu (bos kutu birakmaz, metin arayuz dilinde). */
    private static void placeholder(Activity a, Parts p) {
        try {
            p.headline.setText(Lang.t(a, "ad_space"));
            p.body.setVisibility(View.GONE);
            p.cta.setVisibility(View.GONE);
        } catch (Throwable ignored) { }
    }

    /** Gelen reklami karttaki alanlara yazar ve kaydeder (tiklama/izlenme sayilir). */
    private static void bind(NativeAdView nav, Parts p, NativeAd ad) {
        if (nav == null || p == null || ad == null) return;
        nav.setVisibility(View.VISIBLE);
        CharSequence h = ad.getHeadline();
        p.headline.setText(h != null && h.length() > 0 ? h : "Sponsorlu");
        CharSequence b = ad.getBody();
        if (b != null && b.length() > 0) {
            p.body.setText(b);
            p.body.setVisibility(View.VISIBLE);
        } else {
            p.body.setVisibility(View.GONE);
        }
        CharSequence cta = ad.getCallToAction();
        if (cta != null && cta.length() > 0) {
            p.cta.setText(cta);
            p.cta.setVisibility(View.VISIBLE);
        } else {
            p.cta.setVisibility(View.GONE);
        }
        try {
            if (ad.getIcon() != null && ad.getIcon().getDrawable() != null) {
                p.icon.setImageDrawable(ad.getIcon().getDrawable());
                p.icon.setVisibility(View.VISIBLE);
            } else {
                p.icon.setVisibility(View.GONE);
            }
            if (ad.getMediaContent() != null) {
                p.media.setMediaContent(ad.getMediaContent());
                p.media.setVisibility(View.VISIBLE);
            } else {
                p.media.setVisibility(View.GONE);
            }
        } catch (Throwable ignored) { }
        nav.setNativeAd(ad);
    }
}
