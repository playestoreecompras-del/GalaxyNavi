package com.galaxy.navi

import android.content.Context
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.view.View
import kotlin.math.sin
import kotlin.random.Random

object GalaxyColors {
    val DEEP_SPACE = Color.parseColor("#000000")
    val NEBULA = Color.parseColor("#04060A")
    val COSMIC = Color.parseColor("#0A0E17")
    val WHITE = Color.parseColor("#FFFFFF")
    val SILVER = Color.parseColor("#E2E8F0")
    val TEXT_SECONDARY = Color.parseColor("#94A3B8")

    fun dp(c: Context, v: Int) = (v * c.resources.displayMetrics.density).toInt()
    fun glassBox(c: Context, bg: Int = 0xD905070C.toInt(), st: Int = 0x55FFFFFF, rad: Int = 18, w: Int = 1) = GradientDrawable().apply {
        setColor(bg); cornerRadius = dp(c, rad).toFloat(); setStroke(dp(c, w), st)
    }
}

private data class GStar(val xf: Float, val yf: Float, val r: Float, val sp: Float, val ph: Float, val col: Int)

class GalaxySpaceView(context: Context) : View(context) {
    private val bgP = Paint(); private val haloP = Paint(1); private val blkP = Paint(1).apply { color = Color.BLACK }
    private val glowP = Paint(1).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
    private val starP = Paint(1); private val lRect = RectF(); private val dRect = RectF()
    private val stars = List(70) { i ->
        val p = intArrayOf(-1, 0xFFE2E8F0.toInt(), 0xFFCBD5E1.toInt())
        GStar(Random.nextFloat(), Random.nextFloat(), Random.nextFloat() * 2.5f + 1f, Random.nextFloat() * 0.012f + 0.004f, Random.nextFloat() * 6.28f, p[i % p.size])
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        super.onSizeChanged(w, h, ow, oh); if (w <= 0 || h <= 0) return
        bgP.shader = LinearGradient(0f, 0f, 0f, h.toFloat(), intArrayOf(GalaxyColors.DEEP_SPACE, GalaxyColors.NEBULA, GalaxyColors.COSMIC, GalaxyColors.DEEP_SPACE), null, Shader.TileMode.CLAMP)
        haloP.shader = RadialGradient(w * 0.5f, h * 0.23f, (w * 0.52f).coerceAtLeast(10f), intArrayOf(Color.argb(120, 255, 255, 255), Color.argb(45, 226, 232, 240), 0), null, Shader.TileMode.CLAMP)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas); if (width <= 0 || height <= 0) return
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgP)
        val ms = System.currentTimeMillis(); val t = (ms % 10000L) / 10000f * 6.28318f
        stars.forEach { s ->
            val a = (75 + 180 * ((sin((t + s.ph).toDouble()) + 1.0) / 2.0)).toInt().coerceIn(0, 255)
            val yp = ((s.yf + (t / 6.28318f) * s.sp * 4f) % 1f) * height
            starP.color = Color.argb(a, Color.red(s.col), Color.green(s.col), Color.blue(s.col)); canvas.drawCircle(s.xf * width, yp, s.r, starP)
        }
        val cx = width * 0.5f; val cy = height * 0.23f; val rc = width * 0.135f
        val pu = (0.85f + 0.15f * sin((ms % 4000L) / 4000.0 * 6.28318)).toFloat(); val sp = (ms % 7000L) / 7000f * 360f
        canvas.drawCircle(cx, cy, width * 0.5f, haloP); canvas.save(); canvas.translate(cx, cy); canvas.rotate(-8f)
        val rl = rc * 1.18f; lRect.set(-rl, -rl, rl, rl)
        glowP.strokeWidth = 18f; glowP.color = Color.argb((45 * pu).toInt(), 255, 255, 255); canvas.drawArc(lRect, 185f, 170f, false, glowP); canvas.drawArc(lRect, 10f, 160f, false, glowP)
        glowP.strokeWidth = 7f; glowP.color = Color.argb((130 * pu).toInt(), 255, 255, 255); canvas.drawArc(lRect, 185f, 170f, false, glowP); canvas.drawArc(lRect, 12f, 156f, false, glowP)
        glowP.strokeWidth = 2.5f; glowP.color = Color.argb(235, 255, 255, 255); canvas.drawArc(lRect, 185f, 170f, false, glowP); canvas.drawArc(lRect, 18f, 144f, false, glowP)
        canvas.drawCircle(0f, 0f, rc, blkP); glowP.strokeWidth = 2f; glowP.color = Color.argb(180, 255, 255, 255); canvas.drawCircle(0f, 0f, rc, glowP)
        val dx = rc * 3.05f; val dy = rc * 0.24f; dRect.set(-dx, -dy, dx, dy)
        glowP.strokeWidth = 24f; glowP.color = Color.argb((50 * pu).toInt(), 255, 255, 255); canvas.drawArc(dRect, 0f, 180f, false, glowP)
        glowP.strokeWidth = 11f; glowP.color = Color.argb((145 * pu).toInt(), 255, 255, 255); canvas.drawArc(dRect, -4f, 188f, false, glowP)
        glowP.strokeWidth = 4f; glowP.color = Color.argb(250, 255, 255, 255); canvas.drawArc(dRect, -6f, 192f, false, glowP)
        glowP.strokeWidth = 3f; glowP.color = Color.argb(210, 255, 255, 255); canvas.drawArc(dRect, (sp % 180f), 45f, false, glowP)
        canvas.restore(); if (isAttachedToWindow) postInvalidateDelayed(40)
    }
}
