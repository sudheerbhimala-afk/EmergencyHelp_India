package com.example.emergencyhelp_india.ui.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View

/**
 * Stylized multi-colored dark dummy map backdrop for Nearby Help.
 * Matches the warm V4 palette (charcoal blocks, muted green parks, warm gold arterials,
 * deep red emergency markers) with zero blue/cyan/indigo shades.
 */
class DummyMapBackdropView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val clipPath = Path()
    private val rectF = RectF()

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#B8141212")
        style = Paint.Style.FILL
    }

    private val blockPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#24201F")
        style = Paint.Style.FILL
    }

    private val parkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#383D9970")
        style = Paint.Style.FILL
    }

    private val parkBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#553D9970")
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }

    private val redZonePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2BE53945")
        style = Paint.Style.FILL
    }

    private val minorRoadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#342F2D")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val arterialGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#33FFBD35")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val arterialPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#99FFBD35")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val poiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val poiRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
    }

    private val scrimPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var cornerRadiusPx = 24f * resources.displayMetrics.density

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        rectF.set(0f, 0f, w.toFloat(), h.toFloat())
        clipPath.reset()
        clipPath.addRoundRect(rectF, cornerRadiusPx, cornerRadiusPx, Path.Direction.CW)

        scrimPaint.shader = LinearGradient(
            0f, h * 0.45f,
            0f, h.toFloat(),
            Color.TRANSPARENT,
            Color.parseColor("#D9121010"),
            Shader.TileMode.CLAMP
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        canvas.save()
        canvas.clipPath(clipPath)

        // Base map surface
        canvas.drawRect(rectF, bgPaint)

        // Muted green park areas
        val park1 = RectF(w * 0.06f, h * 0.12f, w * 0.28f, h * 0.42f)
        canvas.drawRoundRect(park1, 18f, 18f, parkPaint)
        canvas.drawRoundRect(park1, 18f, 18f, parkBorderPaint)

        val park2 = RectF(w * 0.72f, h * 0.50f, w * 0.94f, h * 0.80f)
        canvas.drawRoundRect(park2, 20f, 20f, parkPaint)
        canvas.drawRoundRect(park2, 20f, 20f, parkBorderPaint)

        // Subtle warm crimson hospital/emergency district block
        val zoneRect = RectF(w * 0.66f, h * 0.10f, w * 0.90f, h * 0.34f)
        canvas.drawRoundRect(zoneRect, 18f, 18f, redZonePaint)

        // City blocks
        canvas.drawRoundRect(RectF(w * 0.33f, h * 0.08f, w * 0.58f, h * 0.24f), 10f, 10f, blockPaint)
        canvas.drawRoundRect(RectF(w * 0.08f, h * 0.52f, w * 0.30f, h * 0.78f), 10f, 10f, blockPaint)
        canvas.drawRoundRect(RectF(w * 0.36f, h * 0.64f, w * 0.62f, h * 0.84f), 10f, 10f, blockPaint)

        // Secondary street grid
        minorRoadPaint.strokeWidth = 3.5f
        canvas.drawLine(0f, h * 0.28f, w, h * 0.22f, minorRoadPaint)
        canvas.drawLine(0f, h * 0.72f, w, h * 0.68f, minorRoadPaint)
        canvas.drawLine(w * 0.31f, 0f, w * 0.34f, h, minorRoadPaint)
        canvas.drawLine(w * 0.65f, 0f, w * 0.62f, h, minorRoadPaint)
        canvas.drawLine(w * 0.15f, h * 0.05f, w * 0.45f, h * 0.95f, minorRoadPaint)

        // Primary arterial roads in warm amber/gold
        val arterial1 = Path().apply {
            moveTo(-w * 0.05f, h * 0.55f)
            quadTo(w * 0.35f, h * 0.44f, w * 0.50f, h * 0.46f)
            quadTo(w * 0.72f, h * 0.48f, w * 1.05f, h * 0.26f)
        }
        val arterial2 = Path().apply {
            moveTo(w * 0.46f, -h * 0.05f)
            quadTo(w * 0.48f, h * 0.42f, w * 0.50f, h * 0.46f)
            quadTo(w * 0.53f, h * 0.68f, w * 0.42f, h * 1.05f)
        }

        arterialGlowPaint.strokeWidth = 12f
        arterialPaint.strokeWidth = 4.5f
        canvas.drawPath(arterial1, arterialGlowPaint)
        canvas.drawPath(arterial2, arterialGlowPaint)
        canvas.drawPath(arterial1, arterialPaint)
        canvas.drawPath(arterial2, arterialPaint)

        // Central roundabout ring in gold
        canvas.drawCircle(w * 0.50f, h * 0.46f, h * 0.11f, arterialGlowPaint)
        canvas.drawCircle(w * 0.50f, h * 0.46f, h * 0.11f, arterialPaint)

        // Multi-colored mini service markers (Red = Hospital/Fire, Gold = Police, Green = Pharmacy)
        drawPoiMarker(canvas, w * 0.78f, h * 0.22f, Color.parseColor("#E53945"))
        drawPoiMarker(canvas, w * 0.22f, h * 0.64f, Color.parseColor("#FFBD35"))
        drawPoiMarker(canvas, w * 0.80f, h * 0.62f, Color.parseColor("#3D9970"))
        drawPoiMarker(canvas, w * 0.19f, h * 0.26f, Color.parseColor("#3D9970"))
        drawPoiMarker(canvas, w * 0.38f, h * 0.16f, Color.parseColor("#E53945"))

        // Bottom scrim for high-contrast GPS status text
        canvas.drawRect(0f, h * 0.45f, w, h, scrimPaint)

        canvas.restore()
    }

    private fun drawPoiMarker(canvas: Canvas, cx: Float, cy: Float, color: Int) {
        poiRingPaint.color = Color.argb(110, Color.red(color), Color.green(color), Color.blue(color))
        canvas.drawCircle(cx, cy, 11f, poiRingPaint)
        poiPaint.color = color
        canvas.drawCircle(cx, cy, 5.5f, poiPaint)
    }
}
