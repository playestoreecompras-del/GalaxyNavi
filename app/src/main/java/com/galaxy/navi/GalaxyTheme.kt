package com.galaxy.navi

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View

object GalaxyColors {
    var isIncognito = false

    val BG get() = if (isIncognito) Color.parseColor("#050811") else Color.parseColor("#F8F9FA")
    val SURFACE get() = if (isIncognito) Color.parseColor("#0D1322") else Color.parseColor("#FFFFFF")
    val BORDER get() = if (isIncognito) Color.parseColor("#1E293B") else Color.parseColor("#E2E8F0")
    val BLUE get() = if (isIncognito) Color.parseColor("#38BDF8") else Color.parseColor("#0284C7")
    val TEXT get() = if (isIncognito) Color.parseColor("#F8FAFC") else Color.parseColor("#1E293B")
    val MUTED get() = if (isIncognito) Color.parseColor("#94A3B8") else Color.parseColor("#64748B")

    val TEXT_SECONDARY get() = MUTED
    val DEEP_SPACE get() = BG

    fun dp(c: Context, v: Int) = (v * c.resources.displayMetrics.density).toInt()

    fun box(c: Context, bg: Int = SURFACE, st: Int = BORDER, rad: Int = 14, w: Int = 1) = GradientDrawable().apply {
        setColor(bg); cornerRadius = dp(c, rad).toFloat(); setStroke(dp(c, w), st)
    }

    fun glassBox(c: Context, bg: Int = SURFACE, st: Int = BORDER, rad: Int = 14, w: Int = 1) = box(c, bg, st, rad, w)
}

class GalaxySpaceView(context: Context) : View(context) {
    override fun onDraw(canvas: android.graphics.Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(GalaxyColors.BG)
    }
}
