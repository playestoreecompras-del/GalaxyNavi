package com.galaxy.navi

import android.content.Context
import android.graphics.*
import android.view.View

class LumenLogoView(context: Context) : View(context) {
    private val pStroke = Paint(1).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
    private val pStar = Paint(1).apply { color = Color.parseColor("#00F0FF"); style = Paint.Style.FILL }
    private val pText = Paint(1).apply {
        textSize = GalaxyColors.dp(context, 32).toFloat(); textAlign = Paint.Align.CENTER; isFakeBoldText = true
    }
    private val ringPath = Path(); private val starPath = Path()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat(); val h = height.toFloat(); if (w <= 0 || h <= 0) return
        val cx = w * 0.5f; val cy = h * 0.36f; val r = w * 0.16f

        // Planeta central con degradado azul y celeste
        pStroke.strokeWidth = r * 0.14f
        pStroke.shader = LinearGradient(cx - r, cy - r, cx + r, cy + r,
            intArrayOf(Color.parseColor("#00F0FF"), Color.parseColor("#2563EB")), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(cx, cy, r, pStroke)

        // Anillo orbital cruzado
        pStroke.strokeWidth = r * 0.12f
        pStroke.shader = LinearGradient(cx - r * 1.3f, cy + r * 0.8f, cx + r * 1.3f, cy - r * 0.8f,
            intArrayOf(Color.parseColor("#2563EB"), Color.parseColor("#00F0FF")), null, Shader.TileMode.CLAMP)
        ringPath.reset()
        ringPath.moveTo(cx - r * 1.25f, cy + r * 0.55f)
        ringPath.cubicTo(cx - r * 0.5f, cy + r * 1.15f, cx + r * 0.85f, cy + r * 0.35f, cx + r * 1.15f, cy - r * 0.75f)
        canvas.drawPath(ringPath, pStroke)

        // Estrella brillante en la punta del anillo
        val sx = cx + r * 1.15f; val sy = cy - r * 0.75f; val sl = r * 0.38f; val sw = r * 0.09f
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
