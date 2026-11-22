package com.galaxy.navi

import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*

data class HomeRefs(
    val root: LinearLayout,
    val subtitleTv: TextView,
    val blockedTv: TextView,
    val proxyTv: TextView,
    val exitIpTv: TextView,
    val centerSearchEt: EditText
)

object HomeCards {
    fun addCards(a: Activity, root: LinearLayout, onCtrl: () -> Unit, onRad: (Boolean) -> Unit, onIp: () -> Unit): Triple<TextView, TextView, TextView> {
        val d = { v: Int -> GalaxyColors.dp(a, v) }
        val row = LinearLayout(a).apply { orientation = 0; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(10) } }
        fun card(lbl: String, init: String, fn: () -> Unit): Pair<LinearLayout, TextView> {
            val box = LinearLayout(a).apply {
                orientation = 1; gravity = 1
                background = GalaxyColors.glassBox(a, 0xCC080C16.toInt(), 0x33FFFFFF, 14)
                setPadding(d(12), d(12), d(12), d(12))
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(d(4), 0, d(4), 0) }
                setOnClickListener { fn() }
            }
            val tv = TextView(a).apply { text = init; textSize = 17f; setTypeface(null, 1); setTextColor(-1) }
            box.addView(tv)
            box.addView(TextView(a).apply { text = lbl; textSize = 10f; setTextColor(GalaxyColors.TEXT_SECONDARY); setPadding(0, d(2), 0, 0) })
            return box to tv
        }
        val (c1, tv1) = card("BLOQUEADOS", "0") { onCtrl() }
        val (c2, tv2) = card("CONEXIÓN", "Directo") { onRad(false) }
        row.addView(c1); row.addView(c2); root.addView(row)

        val exitTv = TextView(a).apply {
            textSize = 11f; setTextColor(0xFFCBD5E1.toInt()); gravity = Gravity.CENTER; visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(10) }
        }
        root.addView(exitTv)

        root.addView(TextView(a).apply {
            text = "Conectar Proxy Automático"; textSize = 13f; setTypeface(null, 1); setTextColor(Color.BLACK); gravity = 1
            background = GradientDrawable().apply { setColor(-1); cornerRadius = d(12).toFloat() }
            setPadding(d(16), d(12), d(16), d(12)); layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(10) }
            setOnClickListener { onRad(true) }
        })

        root.addView(TextView(a).apply {
            text = "Ver mi IP"; textSize = 13f; setTextColor(-1); gravity = 1
            background = GalaxyColors.glassBox(a, 0xCC080C16.toInt(), 0x33FFFFFF, 12)
            setPadding(d(12), d(10), d(12), d(10)); layoutParams = LinearLayout.LayoutParams(-1, -2)
            setOnClickListener { onIp() }
        })

        return Triple(tv1, tv2, exitTv)
    }
}
