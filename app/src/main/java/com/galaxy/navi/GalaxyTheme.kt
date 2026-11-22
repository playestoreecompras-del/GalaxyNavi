package com.galaxy.navi

import android.content.Context
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.view.View
import kotlin.math.*
import kotlin.random.Random

object GalaxyColors {
    val DEEP_SPACE = Color.parseColor("#000000")
    val NEBULA = Color.parseColor("#030509")
    val COSMIC = Color.parseColor("#080B14")
    val WHITE = Color.parseColor("#FFFFFF")
    val SILVER = Color.parseColor("#E2E8F0")
    val TEXT_SECONDARY = Color.parseColor("#94A3B8")

    fun dp(c: Context, v: Int) = (v * c.resources.displayMetrics.density).toInt()
    fun glassBox(c: Context, bg: Int = 0xD905070C.toInt(), st: Int = 0x55FFFFFF, rad: Int = 18, w: Int = 1) = GradientDrawable().apply {
        setColor(bg); cornerRadius = dp(c, rad).toFloat(); setStroke(dp(c, w), st)
    }
}

private data class EclipseDust(
    val distFactor: Float,
    var angle: Float,
    val speed: Float,
    val radius: Float,
    val baseAlpha: Int
)

class GalaxySpaceView(context: Context) : View(context) {
    private val bgP = Paint()
    private val haloP = Paint(1)
    private val blackP = Paint(1).apply { color = Color.BLACK }
    private val rimP = Paint(1).apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
    }
    private val dustP = Paint(1)

    private val particles = List(130) {
        EclipseDust(
            distFactor = 1.05f + Random.nextFloat() * 0.45f,
            angle = Random.nextFloat() * 6.28318f,
            speed = (0.003f + Random.nextFloat() * 0.009f) * (if (Random.nextBoolean()) 1 else -1),
            radius = Random.nextFloat() * 2.2f + 0.8f,
            baseAlpha = Random.nextInt(90, 255)
        )
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        super.onSizeChanged(w, h, ow, oh)
        if (w <= 0 || h <= 0) return
        bgP.shader = LinearGradient(0f, 0f, 0f, h.toFloat(),
            intArrayOf(GalaxyColors.DEEP_SPACE, GalaxyColors.NEBULA, GalaxyColors.COSMIC, GalaxyColors.DEEP_SPACE),
            null, Shader.TileMode.CLAMP)
        
        val cx = w * 0.5f
        val cy = h * 0.25f
        val r = w * 0.22f
        haloP.shader = RadialGradient(cx, cy, r * 1.55f,
            intArrayOf(Color.argb(230, 255, 255, 255), Color.argb(120, 240, 240, 255), Color.argb(30, 255, 255, 255), Color.TRANSPARENT),
            floatArrayOf(0.55f, 0.72f, 0.88f, 1f), Shader.TileMode.CLAMP)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width <= 0 || height <= 0) return
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgP)

        val cx = width * 0.5f
        val cy = height * 0.25f
        val rCore = width * 0.21f

        // Corona del Eclipse
        canvas.drawCircle(cx, cy, rCore * 1.55f, haloP)

        // Partículas de polvo estelar girando
        particles.forEach { p ->
            p.angle += p.speed
            val currentDist = rCore * p.distFactor
            val px = cx + cos(p.angle) * currentDist
            val py = cy + sin(p.angle) * currentDist
            dustP.color = Color.argb(p.baseAlpha, 255, 255, 255)
            canvas.drawCircle(px, py, p.radius, dustP)
        }

        // Borde brillante y núcleo negro absoluto
        canvas.drawCircle(cx, cy, rCore + 1f, rimP)
        canvas.drawCircle(cx, cy, rCore, blackP)

        if (isAttachedToWindow) postInvalidateOnAnimation()
    }
}
