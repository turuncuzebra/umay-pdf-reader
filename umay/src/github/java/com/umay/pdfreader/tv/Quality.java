package com.umay.pdfreader.tv;

import android.content.Context;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import com.umay.pdfreader.R;

/**
 * Master m3u8 icindeki cozunurluk varyantlarini (360p/720p/1080p) listeler ve
 * kullanicinin veri tasarrufu tercihine gore dogru varyanti secer.
 */
public class Quality {

    public static class Variant {
        public final String label;
        public final String url;
        public final int height;
        Variant(String label, String url, int height) {
            this.label = label;
            this.url = url;
            this.height = height;
        }
        @Override public String toString() { return label; }
    }

    public interface Callback { void onResult(List<Variant> variants); }
    public interface UrlCallback { void onUrl(String url); }

    /** Kaba tahmin: saat basina MB. Kullaniciya "ne kadar yer" fikri vermek icin. */
    public static int hourlyMb(int height) {
        if (height <= 0) return 0;
        if (height <= 240) return 150;
        if (height <= 360) return 300;
        if (height <= 480) return 550;
        if (height <= 576) return 700;
        if (height <= 720) return 1200;
        return 2200;
    }

    public static void load(final String playlistUrl, final Callback cb) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                List<Variant> out = new ArrayList<Variant>();
                try {
                    String txt = fetch(playlistUrl);
                    if (txt != null && txt.contains("#EXT-X-STREAM-INF")) {
                        String base = playlistUrl.substring(0, playlistUrl.lastIndexOf('/') + 1);
                        String[] lines = txt.split("\n");
                        for (int i = 0; i < lines.length; i++) {
                            if (!lines[i].startsWith("#EXT-X-STREAM-INF")) continue;
                            String res = "";
                            int height = 0;
                            java.util.regex.Matcher m = java.util.regex.Pattern
                                    .compile("RESOLUTION=(\\d+)x(\\d+)").matcher(lines[i]);
                            if (m.find()) {
                                height = Integer.parseInt(m.group(2));
                                res = height + "p";
                            }
                            for (int j = i + 1; j < lines.length; j++) {
                                String c = lines[j].trim();
                                if (c.length() == 0 || c.startsWith("#")) continue;
                                String vurl = c.startsWith("http") ? c : base + c;
                                // HATA (tur 1): master "?token=..." taşıyorsa varyant da taşımalı.
                                if (!c.contains("?") && playlistUrl.contains("?"))
                                    vurl += "?" + playlistUrl.substring(playlistUrl.indexOf('?') + 1);
                                out.add(new Variant(
                                        res.length() == 0 ? ("varyant " + (out.size() + 1)) : res,
                                        vurl, height));
                                break;
                            }
                        }
                    }
                } catch (Exception ignored) { }
                cb.onResult(out);
            }
        }, "quality").start();
    }

    /**
     * Kanal icin oynatilacak URL.
     *
     * ÖNEMLİ (A/V senkron): eskiden kalite tercihi için **varyant playlist URL'i** seçilip
     * oynatıcıya veriliyordu. Düşük varyantlarda ses ayrı rendition'dan geldiğinde ses
     * görüntünün 4–7 sn önüne geçebiliyordu. Artık **master playlist** verilir; kalite
     * sınırı ExoPlayer'ın track seçimiyle uygulanır (`applyPref`), böylece ses ve görüntü
     * aynı master'dan, senkron halde gelir.
     */
    public static void resolve(final Context ctx, final String url, final UrlCallback cb) {
        if (cb == null) return;
        String custom = Prefs.quality(ctx, url);
        if (custom != null) { cb.onUrl(custom); return; }   // kanala özel seçim korunur
        cb.onUrl(url);                                      // master playlist
    }

    /**
     * Çoklu ekran (MediaPlayer) için: MediaPlayer'da track seçimi olmadığı için master
     * playlist verilirse ABR en yüksek kaliteyi (1080p) çekebiliyor ve veri hızla gidiyor.
     * Bu yüzden burada tercih edilen **varyant** URL'i seçilir.
     */
    public static void resolveForPlayer(final Context ctx, final String url,
                                        final UrlCallback cb) {
        if (cb == null) return;
        String custom = Prefs.quality(ctx, url);
        if (custom != null) { cb.onUrl(custom); return; }
        final int pref = Prefs.economy(ctx) ? -1 : Prefs.maxHeight(ctx);
        if (pref == 0) { cb.onUrl(url); return; }
        load(url, new Callback() {
            @Override public void onResult(List<Variant> variants) {
                cb.onUrl(variants.isEmpty() ? url : pick(variants, pref));
            }
        });
    }

    /**
     * 9.97: çoklu ekran pencereleri artık MASTER playlist ile açılır; tavan
     * ({@code applyQualityCap}) ile sınırlanır ve ExoPlayer kendi içinde ABR yapar.
     * Sabit varyant URL'i verildiğinde zayıf Wi-Fi'de kalite asla düşemiyor,
     * pencere sürekli donup yeniden bağlanıyordu.
     */
    public static void resolveAdaptive(final Context ctx, final String url, final UrlCallback cb) {
        if (cb == null) return;
        String custom = Prefs.quality(ctx, url);
        cb.onUrl(custom != null ? custom : url);
    }

    /** Kalite tercihini oynatıcıya uygula (varyant URL'i yerine track sınırı). */
    public static void applyPref(android.content.Context ctx,
                                 androidx.media3.exoplayer.ExoPlayer player) {
        if (player == null) return;
        try {
            int pref = Prefs.economy(ctx) ? -1 : Prefs.maxHeight(ctx);
            androidx.media3.common.TrackSelectionParameters.Builder b =
                    player.getTrackSelectionParameters().buildUpon();
            if (pref < 0) {
                b.setMaxVideoSize(426, 240);          // ekonomi: en düşük
            } else if (pref > 0) {
                b.setMaxVideoSize(Integer.MAX_VALUE, pref);
            } else {
                b.clearOverridesOfType(
                        androidx.media3.common.C.TRACK_TYPE_VIDEO);
            }
            player.setTrackSelectionParameters(b.build());
        } catch (Throwable ignored) { }
    }

    /** Her zaman en dusuk cozunurluk: mobil veride "sadece ses" icin. */
    public static void resolveLowest(final Context ctx, final String url, final UrlCallback cb) {
        if (cb == null) return;
        String custom = Prefs.quality(ctx, url);
        if (custom != null) { cb.onUrl(custom); return; }
        load(url, new Callback() {
            @Override public void onResult(List<Variant> variants) {
                cb.onUrl(variants.isEmpty() ? url : lowest(variants));
            }
        });
    }

    /** Hedef yukseklige en yakin (tercihen ustunu) varyant. */
    public static String pick(List<Variant> list, int pref) {
        if (list == null || list.isEmpty()) return null;
        if (pref < 0) return lowest(list);
        Variant best = null;
        for (Variant v : list) {
            if (v.height <= 0) continue;
            if (v.height >= pref && (best == null || v.height < best.height)) best = v;
        }
        if (best == null) {
            for (Variant v : list) {
                if (v.height <= 0) continue;
                if (best == null || v.height > best.height) best = v;
            }
        }
        return best == null ? list.get(0).url : best.url;
    }

    /** En dusuk cozunurluklu varyant (veri tasarrufu icin). */
    public static String lowest(List<Variant> list) {
        if (list == null || list.isEmpty()) return null;
        Variant best = null;
        for (Variant v : list) {
            if (v.height <= 0) continue;
            if (best == null || v.height < best.height) best = v;
        }
        if (best != null) return best.url;
        return list.get(list.size() - 1).url;
    }

    private static String fetch(String url) {
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
            c.setConnectTimeout(7000); c.setReadTimeout(7000);
            c.setRequestProperty("User-Agent", "Mozilla/5.0");
            InputStream in = c.getInputStream();
            java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            // canli akista okuma bitmez: playlist icin ilk 256 KB yeter (9.84)
            while (bo.size() < 262144 && (n = in.read(buf)) > 0) bo.write(buf, 0, n);
            in.close();
            return new String(bo.toByteArray(), "UTF-8");
        } catch (Exception e) { return null; }
    }
}
