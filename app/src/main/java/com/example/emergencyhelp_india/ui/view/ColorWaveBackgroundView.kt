package com.example.emergencyhelp_india.ui.view

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import kotlin.random.Random

/**
 * Renders a flowing, blurred, grainy warm colorwave across the top ~45% of the screen
 * on a deep black (#080808) canvas. Strictly warm palette (muted green, cream, amber/gold,
 * deep red) with zero blue/cyan/indigo shades.
 */
class ColorWaveBackgroundView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var cachedBitmap: Bitmap? = null
    private val drawPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w > 0 && h > 0) {
            cachedBitmap?.recycle()
            cachedBitmap = generateWaveBitmap(w, h)
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.parseColor("#080808"))
        cachedBitmap?.let { bmp ->
            canvas.drawBitmap(bmp, null, Rect(0, 0, width, height), drawPaint)
        }
    }

    private fun generateWaveBitmap(w: Int, h: Int): Bitmap {
        // Render at 1/3 resolution and upscale with bilinear filtering for a creamy blur
        val scale = 3
        val bw = (w / scale).coerceAtLeast(120)
        val bh = (h / scale).coerceAtLeast(200)
        val waveZoneH = bh * 0.45f

        val softBmp = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888)
        val c = Canvas(softBmp)
        c.drawColor(Color.parseColor("#080808"))

        // Primary flowing wave ribbon from top-left to bottom-right within top 45%
        val wavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            maskFilter = BlurMaskFilter(bw * 0.06f, BlurMaskFilter.Blur.NORMAL)
            shader = LinearGradient(
                0f, 0f,
                bw.toFloat(), waveZoneH,
                intArrayOf(
                    Color.parseColor("#993D9970"), // Muted green (warm-compatible)
                    Color.parseColor("#CCF2D3B1"), // Warm cream highlight
                    Color.parseColor("#E6FFBD35"), // Warm amber-gold
                    Color.parseColor("#F0E53945"), // Deep emergency red
                    Color.parseColor("#B39E1F28")  // Deep crimson fade
                ),
                floatArrayOf(0.0f, 0.28f, 0.52f, 0.78f, 1.0f),
                Shader.TileMode.CLAMP
            )
        }

        val wavePath = Path().apply {
            moveTo(-bw * 0.1f, waveZoneH * 0.18f)
            cubicTo(
                bw * 0.18f, waveZoneH * 0.02f,
                bw * 0.34f, waveZoneH * 0.58f,
                bw * 0.56f, waveZoneH * 0.30f
            )
            cubicTo(
                bw * 0.75f, waveZoneH * 0.08f,
                bw * 0.88f, waveZoneH * 0.68f,
                bw * 1.12f, waveZoneH * 0.42f
            )
            lineTo(bw * 1.12f, waveZoneH * 0.96f)
            cubicTo(
                bw * 0.84f, waveZoneH * 1.05f,
                bw * 0.68f, waveZoneH * 0.62f,
                bw * 0.46f, waveZoneH * 0.88f
            )
            cubicTo(
                bw * 0.26f, waveZoneH * 1.08f,
                bw * 0.10f, waveZoneH * 0.55f,
                -bw * 0.1f, waveZoneH * 0.72f
            )
            close()
        }
        c.drawPath(wavePath, wavePaint)

        // Bright warm crest highlight along the upper edge of the wave
        val crestPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = bw * 0.045f
            maskFilter = BlurMaskFilter(bw * 0.04f, BlurMaskFilter.Blur.NORMAL)
            shader = LinearGradient(
                0f, 0f,
                bw.toFloat(), waveZoneH * 0.6f,
                intArrayOf(
                    Color.parseColor("#663D9970"),
                    Color.parseColor("#CCFFF3E0"),
                    Color.parseColor("#CCFFBD35"),
                    Color.parseColor("#99E53945")
                ),
                floatArrayOf(0f, 0.35f, 0.65f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        val crestPath = Path().apply {
            moveTo(-bw * 0.1f, waveZoneH * 0.22f)
            cubicTo(
                bw * 0.18f, waveZoneH * 0.06f,
                bw * 0.34f, waveZoneH * 0.60f,
                bw * 0.56f, waveZoneH * 0.33f
            )
            cubicTo(
                bw * 0.75f, waveZoneH * 0.12f,
                bw * 0.88f, waveZoneH * 0.70f,
                bw * 1.12f, waveZoneH * 0.45f
            )
        }
        c.drawPath(crestPath, crestPaint)

        // Bottom vertical fade to pure #080808 so lower 55% stays clean deep black
        val fadePaint = Paint().apply {
            shader = LinearGradient(
                0f, waveZoneH * 0.62f,
                0f, waveZoneH * 1.05f,
                Color.TRANSPARENT,
                Color.parseColor("#080808"),
                Shader.TileMode.CLAMP
            )
        }
        c.drawRect(0f, waveZoneH * 0.62f, bw.toFloat(), bh.toFloat(), fadePaint)

        // Upscale to full output bitmap and apply fine film grain
        val fullBmp = Bitmap.createScaledBitmap(softBmp, w, h, true)
        softBmp.recycle()

        val fullCanvas = Canvas(fullBmp)
        val grainTile = createGrainTile()
        val grainPaint = Paint().apply {
            shader = BitmapShader(grainTile, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
            alpha = 24
        }
        fullCanvas.drawRect(0f, 0f, w.toFloat(), h * 0.48f, grainPaint)
        grainTile.recycle()

        return fullBmp
    }

    private fun createGrainTile(): Bitmap {
        val size = 96
        val tile = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(size * size)
        val rng = Random(42)
        for (i in pixels.indices) {
            val v = rng.nextInt(256)
            val a = if (rng.nextBoolean()) 90 else 45
            pixels[i] = Color.argb(a, v, v, v)
        }
        tile.setPixels(pixels, 0, size, 0, 0, size, size)
        return tile
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        cachedBitmap?.recycle()
        cachedBitmap = null
    }
}
