package com.galaxy.navi

import android.content.Context
import android.graphics.*
import android.view.View

class LumenLogoView(context: Context) : View(context) {
    private val pRing = Paint(1).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
    private val pPlanet = Paint(1).apply { style = Paint.Style.STROKE }
    private val pStar = Paint(1).apply { color = Color.parseColor("#00F0FF"); style = Paint.Style.FILL }
    private val pText = Paint(1).apply {
        textSize = GalaxyColors.dp(context, 30).toFloat()
        textAlign = Paint.Align.CENTER; isFakeBoldText = true
    }
    private val ringPath = Path(); private val starPath = Path()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat(); val h = height.toFloat(); if (w <= 0 || h <= 0) return
        val cx = w * 0.5f; val cy = h * 0.38f; val r = w * 0.18f

        // Planeta central (anillo circular azul degradado)
        pPlanet.strokeWidth = r * 0.13f
        pPlanet.shader = LinearGradient(cx - r, cy - r, cx + r, cy + r,
            intArrayOf(Color.parseColor("#00F0FF"), Color.parseColor("#2563EB")), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(cx, cy, r, pPlanet)

        // Anillo orbital que cruza hacia la estrella
        pRing.strokeWidth = r * 0.15f
        pRing.shader = LinearGradient(cx - r * 1.3f, cy + r * 0.7f, cx + r * 1.2f, cy - r * 0.7f,
            intArrayOf(Color.parseColor("#1D4ED8"), Color.parseColor("#00F0FF")), null, Shader.TileMode.CLAMP)
        ringPath.reset()
        ringPath.moveTo(cx - r * 1.28f, cy + r * 0.6f)
        ringPath.cubicTo(cx - r * 0.5f, cy + r * 1.25f, cx + r * 0.85f, cy + r * 0.35f, cx + r * 1.16f, cy - r * 0.75f)
        canvas.drawPath(ringPath, pRing)

        // Estrella de 4 puntas en la órbita superior
        val sx = cx + r * 1.16f; val sy = cy - r * 0.75f; val sl = r * 0.40f; val sw = r * 0.08f
        starPath.reset()
        starPath.moveTo(sx, sy - sl); starPath.lineTo(sx + sw, sy - sw); starPath.lineTo(sx + sl, sy)
        starPath.lineTo(sx + sw, sy + sw); starPath.lineTo(sx, sy + sl); starPath.lineTo(sx - sw, sy + sw)
        starPath.lineTo(sx - sl, sy); starPath.lineTo(sx - sw, sy - sw); starPath.close()
        canvas.drawPath(starPath, pStar)

        // Texto Lumen
        pText.color = GalaxyColors.TEXT
        canvas.drawText("Lumen", cx, h * 0.86f, pText)
    }
}
