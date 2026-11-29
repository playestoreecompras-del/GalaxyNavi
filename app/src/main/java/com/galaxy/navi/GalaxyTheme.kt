package com.galaxy.navi

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable

object GalaxyColors {
    var isIncognito = false

    // Normal: Blanco y Azul (Startpage) | Incógnito: Negro y Azul
    val BG get() = if (isIncognito) Color.parseColor("#050811") else Color.parseColor("#F8F9FA")
    val SURFACE get() = if (isIncognito) Color.parseColor("#0D1322") else Color.parseColor("#FFFFFF")
    val BORDER get() = if (isIncognito) Color.parseColor("#1E293B") else Color.parseColor("#E2E8F0")
    val BLUE get() = if (isIncognito) Color.parseColor("#38BDF8") else Color.parseColor("#0284C7")
    val TEXT get() = if (isIncognito) Color.parseColor("#F8FAFC") else Color.parseColor("#1E293B")
    val MUTED get() = if (isIncognito) Color.parseColor("#94A3B8") else Color.parseColor("#64748B")

    fun dp(c: Context, v: Int) = (v * c.resources.displayMetrics.density).toInt()
    fun box(c: Context, bg: Int = SURFACE, st: Int = BORDER, rad: Int = 14, w: Int = 1) = GradientDrawable().apply {
        setColor(bg); cornerRadius = dp(c, rad).toFloat(); setStroke(dp(c, w), st)
    }
}
