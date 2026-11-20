package com.galaxy.navi

import android.app.Activity
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.view.*
import android.widget.*

data class HomeRefs(val root: LinearLayout, val subtitleTv: TextView, val blockedTv: TextView, val proxyTv: TextView, val exitIpTv: TextView)

object BrowserHomeView {
    fun build(activity: Activity, onOpenControls: () -> Unit, onOpenRadar: (Boolean) -> Unit, onCheckIp: () -> Unit, onFocusSearch: () -> Unit): HomeRefs {
        val d = { v: Int -> GalaxyColors.dp(activity, v) }
        val c = LinearLayout(activity).apply { orientation = 1; gravity = Gravity.CENTER; setPadding(d(24), d(20), d(24), d(20)) }
        c.addView(View(activity).apply { layoutParams = LinearLayout.LayoutParams(d(120), d(150)) })
        c.addView(TextView(activity).apply { text = "GALAXY NAVi"; textSize = 22f; setTypeface(null, 1); setTextColor(-1); letterSpacing = 0.16f; gravity = Gravity.CENTER; layoutParams = LinearLayout.LayoutParams(-2, -2).apply { topMargin = d(8) } })
        val sub = TextView(activity).apply { text = "Navegación privada • Proxys & Extensiones"; textSize = 12f; setTextColor(GalaxyColors.TEXT_SECONDARY); gravity = Gravity.CENTER; layoutParams = LinearLayout.LayoutParams(-2, -2).apply { topMargin = d(4); bottomMargin = d(24) } }
        c.addView(sub)

        val row = LinearLayout(activity).apply { orientation = 0; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(12) } }
        fun card(lbl: String, init: String, fn: () -> Unit): Pair<LinearLayout, TextView> {
            val box = LinearLayout(activity).apply { orientation = 1; gravity = Gravity.CENTER; background = GalaxyColors.glassBox(activity, 0xCC080C16.toInt(), 0x33FFFFFF, 14); setPadding(d(12), d(14), d(12), d(14)); layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(d(5), 0, d(5), 0) }; setOnClickListener { fn() } }
            val tv = TextView(activity).apply { text = init; textSize = 18f; setTypeface(null, 1); setTextColor(-1) }
            box.addView(tv); box.addView(TextView(activity).apply { text = lbl; textSize = 10f; letterSpacing = 0.1f; setTextColor(GalaxyColors.TEXT_SECONDARY); setPadding(0, d(3), 0, 0) }); return box to tv
        }
        val (c1, tv1) = card("BLOQUEADOS", "0") { onOpenControls() }
        val (c2, tv2) = card("CONEXIÓN", "Directo") { onOpenRadar(false) }
        row.addView(c1); row.addView(c2); c.addView(row)

        val exitTv = TextView(activity).apply { textSize = 11f; setTextColor(0xFFCBD5E1.toInt()); gravity = Gravity.CENTER; visibility = View.GONE; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(14) } }
        c.addView(exitTv)
        c.addView(TextView(activity).apply {
            text = "Conectar Proxy Automático"; textSize = 14f; setTypeface(null, 1); setTextColor(Color.BLACK); gravity = Gravity.CENTER
            background = GradientDrawable().apply { setColor(-1); cornerRadius = d(14).toFloat() }; setPadding(d(16), d(14), d(16), d(14))
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(12) }; setOnClickListener { onOpenRadar(true) }
        })
        val qRow = LinearLayout(activity).apply { orientation = 0; layoutParams = LinearLayout.LayoutParams(-1, -2) }
        fun qBtn(t: String, fn: () -> Unit) = TextView(activity).apply {
            text = t; textSize = 13f; setTextColor(-1); gravity = Gravity.CENTER; background = GalaxyColors.glassBox(activity, 0xCC080C16.toInt(), 0x33FFFFFF, 12)
            setPadding(d(12), d(12), d(12), d(12)); layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(d(5), 0, d(5), 0) }; setOnClickListener { fn() }
        }
        qRow.addView(qBtn("Ver mi IP") { onCheckIp() }); qRow.addView(qBtn("Buscar en Galaxia") { onFocusSearch() })
        c.addView(qRow); return HomeRefs(c, sub, tv1, tv2, exitTv)
    }
}
