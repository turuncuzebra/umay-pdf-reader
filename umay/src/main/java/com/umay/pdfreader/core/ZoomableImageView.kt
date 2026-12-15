package com.umay.pdfreader.core

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import androidx.appcompat.widget.AppCompatImageView

/**
 * Parmakla büyütülebilen / kaydırılabilen resim görünümü.
 *
 * - Başlangıçta resim kutuya sığdırılır (fit).
 * - İki parmakla 1x–4x arası yakınlaştırma, tek parmakla kaydırma.
 * - Çift dokunma: 1x ↔ 2,5x.
 * - Harici +/- düğmeleri için zoomIn/zoomOut/resetZoom.
 */
class ZoomableImageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : AppCompatImageView(context, attrs) {

    private val baseMatrix = Matrix()
    private val drawMatrix = Matrix()
    private var baseScale = 1f
    private var zoom = 1f
    private var tx = 0f
    private var ty = 0f
    private val maxZoom = 4f

    /** Yüzde olarak yakınlaştırma (100 = sığdırılmış hâli). */
    var onZoomChanged: ((Int) -> Unit)? = null

    private val scaleDetector = ScaleGestureDetector(context,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                val old = zoom
                val next = (old * detector.scaleFactor).coerceIn(1f, maxZoom)
                if (next == old) return true
                val cx = width / 2f
                val cy = height / 2f
                val fx = detector.focusX
                val fy = detector.focusY
                tx = fx - cx - (next / old) * (fx - cx - tx)
                ty = fy - cy - (next / old) * (fy - cy - ty)
                zoom = next
                applyMatrix()
                return true
            }
        })

    private val gestures = GestureDetector(context,
        object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent): Boolean = true

            override fun onScroll(
                e1: MotionEvent?, e2: MotionEvent, distanceX: Float, distanceY: Float
            ): Boolean {
                if (scaleDetector.isInProgress) return false
                if (zoom > 1.001f) {
                    tx -= distanceX
                    ty -= distanceY
                    applyMatrix()
                    return true
                }
                return false
            }

            override fun onDoubleTap(e: MotionEvent): Boolean {
                if (zoom > 1.05f) {
                    setZoom(1f, 0f, 0f)
                } else {
                    val next = 2.5f.coerceAtMost(maxZoom)
                    val cx = width / 2f
                    val cy = height / 2f
                    tx = e.x - cx - next * (e.x - cx)
                    ty = e.y - cy - next * (e.y - cy)
                    setZoom(next, tx, ty)
                }
                return true
            }
        })

    init {
        scaleType = ScaleType.MATRIX
    }

    override fun setImageBitmap(bm: Bitmap?) {
        super.setImageBitmap(bm)
        resetZoom()
    }

    override fun setImageDrawable(drawable: Drawable?) {
        super.setImageDrawable(drawable)
        resetZoom()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        configureBase()
        applyMatrix()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        scaleDetector.onTouchEvent(event)
        gestures.onTouchEvent(event)
        return true
    }

    /** Resmi kutuya sığdıran temel matrisi hesaplar. */
    private fun configureBase() {
        val d = drawable ?: return
        val dw = d.intrinsicWidth
        val dh = d.intrinsicHeight
        val vw = width - paddingLeft - paddingRight
        val vh = height - paddingTop - paddingBottom
        if (dw <= 0 || dh <= 0 || vw <= 0 || vh <= 0) return
        val s = minOf(vw.toFloat() / dw, vh.toFloat() / dh)
        baseScale = s
        baseMatrix.reset()
        baseMatrix.setScale(s, s)
        baseMatrix.postTranslate(
            paddingLeft + (vw - dw * s) / 2f,
            paddingTop + (vh - dh * s) / 2f
        )
    }

    private fun clampTranslation() {
        val d = drawable ?: return
        val contentW = d.intrinsicWidth * baseScale * zoom
        val contentH = d.intrinsicHeight * baseScale * zoom
        val vw = (width - paddingLeft - paddingRight).toFloat()
        val vh = (height - paddingTop - paddingBottom).toFloat()
        val maxX = ((contentW - vw) / 2f).coerceAtLeast(0f)
        val maxY = ((contentH - vh) / 2f).coerceAtLeast(0f)
        tx = tx.coerceIn(-maxX, maxX)
        ty = ty.coerceIn(-maxY, maxY)
    }

    private fun applyMatrix() {
        val d = drawable ?: return
        if (d.intrinsicWidth <= 0 || d.intrinsicHeight <= 0) return
        clampTranslation()
        val cx = width / 2f
        val cy = height / 2f
        drawMatrix.set(baseMatrix)
        drawMatrix.postTranslate(-cx, -cy)
        drawMatrix.postScale(zoom, zoom)
        drawMatrix.postTranslate(cx + tx, cy + ty)
        imageMatrix = drawMatrix
        onZoomChanged?.invoke((zoom * 100f).toInt())
    }

    private fun setZoom(newZoom: Float, newTx: Float, newTy: Float) {
        zoom = newZoom.coerceIn(1f, maxZoom)
        tx = newTx
        ty = newTy
        if (zoom <= 1.001f) {
            tx = 0f
            ty = 0f
        }
        applyMatrix()
    }

    fun resetZoom() {
        zoom = 1f
        tx = 0f
        ty = 0f
        configureBase()
        applyMatrix()
    }

    fun zoomIn() {
        setZoom(zoom * 1.3f, tx * 1.3f, ty * 1.3f)
    }

    fun zoomOut() {
        val next = (zoom / 1.3f).coerceAtLeast(1f)
        val ratio = next / zoom
        setZoom(next, tx * ratio, ty * ratio)
    }

    /** Şu anki yakınlaştırma yüzdesi (100 = sığdırılmış). */
    fun zoomPercent(): Int = (zoom * 100f).toInt()
}
