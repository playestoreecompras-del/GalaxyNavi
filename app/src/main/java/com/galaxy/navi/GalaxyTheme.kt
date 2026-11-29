package com.galaxy.navi

import android.content.Context
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.view.View

object GalaxyColors {
    var isIncognito = false

    val BG get() = if (isIncognito) Color.parseColor("#030712") else Color.parseColor("#FFFFFF")
    val CARD_BG get() = if (isIncognito) Color.parseColor("#0B132B") else Color.parseColor("#F1F5F9")
    val BORDER get() = if (isIncognito) Color.parseColor("#0284C7") else Color.parseColor("#BAE6FD")
    val BLUE_ACCENT get() = if (isIncognito) Color.parseColor("#38BDF8") else Color.parseColor("#0284C7")
    val TEXT_MAIN get() = if (isIncognito) Color.parseColor("#F8FAFC") else Color.parseColor("#0F172A")
    val TEXT_MUTED get() = if (isIncognito) Color.parseColor("#94A3B8") else Color.parseColor("#64748B")
    val TEXT_SECONDARY get() = TEXT_MUTED

    fun dp(c: Context, v: Int) = (v * c.resources.displayMetrics.density).toInt()
    fun glassBox(c: Context, bg: Int = CARD_BG, st: Int = BORDER, rad: Int = 16, w: Int = 1) = GradientDrawable().apply {
        setColor(bg); cornerRadius = dp(c, rad).toFloat(); setStroke(dp(c, w), st)
    }
}

class GalaxySpaceView(context: Context) : View(context) {
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(GalaxyColors.BG)
    }
}
