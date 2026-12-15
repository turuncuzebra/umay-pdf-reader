package com.umay.pdfreader.tv;

import android.content.Context;
import com.umay.pdfreader.R;

/**
 * v10.21: Kanal listesi otomatik tazeleme.
 *
 * - Türkiye listesi uygulamanın içinde gömülü olduğu için indirilmez.
 * - Diğer ülkelerde liste en fazla 15 dakikada bir, yalnız ekran açıkken ve
 *   internet varken arka planda yeniden indirilir. İndirme başarısızsa damga
 *   yazılmaz; bir sonraki açılışta yeniden denenir (internet yokken istek atılmaz).
 * - Liste değişince çağıran ekran {@code done} ile kendini tazeler.
 */
public final class ListRefresh {

    private static final long INTERVAL_MS = 15 * 60 * 1000L;

    private static volatile boolean running = false;

    private ListRefresh() { }

    public static void maybe(final Context ctx, final Runnable done) {
        final String cc = Prefs.country(ctx);
        if ("tr".equals(cc)) return;                       // gömülü liste, indirmeye gerek yok
        if (System.currentTimeMillis() - Prefs.listRefreshAt(ctx, cc) < INTERVAL_MS) return;
        if (running) return;
        if (!Net.online(ctx)) return;
        running = true;
        new Thread(new Runnable() {
            @Override public void run() {
                boolean changed = false;
                try {
                    int st = CountryRepo.downloadStatus(ctx, cc);
                    if (st != CountryRepo.DL_FAIL) {
                        Prefs.setListRefreshAt(ctx, cc, System.currentTimeMillis());
                    }
                    if (st == CountryRepo.DL_OK) {
                        CountryRepo.fetchGood(ctx, cc);    // sıralama için doğrulanmış liste
                        ChannelRepo.reload(ctx);
                        changed = true;
                    }
                } catch (Throwable ignored) {
                } finally {
                    running = false;
                }
                if (changed && done != null) done.run();
            }
        }, "list-refresh").start();
    }
}
