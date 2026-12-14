package com.umay.pdfreader.tv;

import android.content.Context;
import android.graphics.Matrix;
import android.view.TextureView;
import com.umay.pdfreader.R;

/**
 * v10.29: PiP (yüzen ekran) düzeltmesi.
 *
 * PlayerView (SurfaceView) ile PiP'e girildiğinde yüzen pencere açılıyor ama
 * içi siyah kalıyordu: Surface katmanı sistem tarafından o küçük pencerede
 * çizilmiyor. TextureView ise PiP'te normal çizilir.
 *
 * Bu sınıf TextureView'ı video çözünürlüğüne göre ölçekler:
 *   MODE_FIT  → tamamı görünür (kenarda siyah şerit)
 *   MODE_FILL → kutu tamamen dolar, taşan kısım kırpılır (PiP'te kullanılır)
 */
public class VideoSurfaceView extends TextureView {

    public static final int MODE_FIT = 0;
    public static final int MODE_FILL = 1;

    private int mode = MODE_FIT;
    private int vw = 0;
    private int vh = 0;

    public VideoSurfaceView(Context c) {
        super(c);
    }

    /** Oynatıcıdan gelen gerçek video boyutu. */
    public void setVideoSize(int w, int h) {
        if (w <= 0 || h <= 0) return;
        if (vw == w && vh == h) return;
        vw = w;
        vh = h;
        apply();
    }

    public void setResizeMode(int m) {
        mode = m;
        apply();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        apply();
    }

    /** TextureView kareyi kutunun tamamına gererek çizer; oranı matrisle düzeltiriz. */
    private void apply() {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0 || vw <= 0 || vh <= 0) {
            setTransform(null);
            return;
        }
        float sx = (float) w / vw;
        float sy = (float) h / vh;
        float s = (mode == MODE_FILL) ? Math.max(sx, sy) : Math.min(sx, sy);
        Matrix m = new Matrix();
        m.setScale(s / sx, s / sy, w / 2f, h / 2f);
        setTransform(m);
    }
}
