package com.galaxy.navi

import android.app.*
import android.graphics.Color
import android.view.*
import android.widget.*

data class TopDlgPart(val root: LinearLayout, val stTv: TextView, val rTab: TextView, val vTab: TextView, val sp: Spinner, val cEt: EditText)

object ProxyDialogTop {
    val COUNTRIES = listOf("Todos" to "all", "US - EEUU" to "US", "PE - Perú" to "PE", "MX - México" to "MX", "CO - Colombia" to "CO", "AR - Argentina" to "AR", "CL - Chile" to "CL", "BR - Brasil" to "BR", "ES - España" to "ES", "DE - Alemania" to "DE", "GB - UK" to "GB", "JP - Japón" to "JP")

    fun pill(a: Activity, t: String, bg: Int, fg: Int, st: Int = 0x33FFFFFF, sz: Float = 12f) = TextView(a).apply {
        val d = { v: Int -> GalaxyColors.dp(a, v) }; text = t; textSize = sz; setTypeface(null, 1); setTextColor(fg); gravity = Gravity.CENTER; background = GalaxyColors.glassBox(a, bg, st, 10); setPadding(d(10), d(8), d(10), d(8))
    }

    fun buildTop(a: Activity, dlg: Dialog, act: ProxyNode?): TopDlgPart {
        val d = { v: Int -> GalaxyColors.dp(a, v) }; val dk = 0xFF0D1322.toInt(); val br = 0x33FFFFFF
        val root = LinearLayout(a).apply { orientation = 1; setPadding(d(16), d(16), d(16), d(16)); background = GalaxyColors.glassBox(a, 0xF5060911.toInt(), 0x44FFFFFF, 20) }
        val top = LinearLayout(a).apply { orientation = 0; gravity = 16 }
        top.addView(TextView(a).apply { text = "GESTOR DE PROXYS"; textSize = 15f; setTypeface(null, 1); setTextColor(-1); layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
        top.addView(pill(a, "Cerrar", 0xFF141B2D.toInt(), GalaxyColors.TEXT_SECONDARY, sz = 11f).apply { setPadding(d(12), d(6), d(12), d(6)); setOnClickListener { dlg.dismiss() } })
        val stTv = TextView(a).apply { text = if (act != null) "Conectado: ${act.address}" else "Elige país o favoritos"; textSize = 11f; setTextColor(GalaxyColors.TEXT_SECONDARY); setPadding(0, d(4), 0, d(10)) }
        val tabR = LinearLayout(a).apply { orientation = 0; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(8) } }
        val rTab = pill(a, "Radar", -1, Color.BLACK).apply { layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { rightMargin = d(6) } }
        val vTab = pill(a, "Favoritos", 0xFF0F172A.toInt(), -1).apply { layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
        tabR.addView(rTab); tabR.addView(vTab)
        val cRow = LinearLayout(a).apply { orientation = 0; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(8) } }
        val sp = Spinner(a).apply {
            layoutParams = LinearLayout.LayoutParams(0, d(38), 1.15f).apply { rightMargin = d(6) }; background = GalaxyColors.glassBox(a, dk, br, 10)
            adapter = object : BaseAdapter() {
                override fun getCount() = COUNTRIES.size; override fun getItem(p: Int) = COUNTRIES[p].first; override fun getItemId(p: Int) = p.toLong()
                override fun getView(p: Int, cv: View?, g: ViewGroup?) = TextView(a).apply { text = COUNTRIES[p].first; setTextColor(-1); textSize = 12f; setPadding(d(10), d(8), d(10), d(8)) }
                override fun getDropDownView(p: Int, cv: View?, g: ViewGroup?) = TextView(a).apply { text = COUNTRIES[p].first; setTextColor(-1); setBackgroundColor(dk); textSize = 13f; setPadding(d(14), d(12), d(14), d(12)) }
            }
        }
        val cEt = EditText(a).apply { hint = "País (PE, US)"; setHintTe
