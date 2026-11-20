package com.galaxy.navi

import android.app.*
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.*
import android.widget.*

data class ProxyDlgRefs(
    val dlg: Dialog, val statusTv: TextView, val radarTab: TextView, val vipTab: TextView,
    val spinner: Spinner, val countryEt: EditText, val autoBtn: TextView, val scanBtn: TextView,
    val rotateBtn: TextView, val disconnectBtn: TextView, val manualEt: EditText, val manualBtn: TextView,
    val listView: ListView, val countries: List<Pair<String, String>>
)

object ProxyDialogViews {
    fun pill(a: Activity, t: String, bg: Int, fg: Int, st: Int = 0x33FFFFFF, sz: Float = 12f) =
        ProxyDialogTop.pill(a, t, bg, fg, st, sz)

    fun build(a: Activity, act: ProxyNode?, rot: Boolean): ProxyDlgRefs {
        val d = { v: Int -> GalaxyColors.dp(a, v) }; val dk = 0xFF0D1322.toInt(); val br = 0x33FFFFFF
        val dlg = Dialog(a).apply { requestWindowFeature(1); window?.setBackgroundDrawable(ColorDrawable(0)) }
        val t = ProxyDialogTop.buildTop(a, dlg, act)
        val bRow = LinearLayout(a).apply { orientation = 0; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(6) } }
        val aBtn = pill(a, "Auto-Conectar", -1, Color.BLACK, -1).apply { layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { rightMargin = d(6) } }
        val sBtn = pill(a, "Buscar en País", 0xFF141B2D.toInt(), -1).apply { layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
        bRow.addView(aBtn); bRow.addView(sBtn)
        val rotBtn = pill(a, "Auto-rotación (3m): ${if (rot) "ON" else "OFF"}", if (rot) -1 else dk, if (rot) Color.BLACK else -1, sz = 11f).apply { layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(6) } }
        val dBtn = pill(a, "Desconectar", 0xFF450A0A.toInt(), -1, 0xFF991B1B.toInt(), 11f).apply { visibility = if (act != null) View.VISIBLE else View.GONE; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(6) } }
        val mRow = LinearLayout(a).apply { orientation = 0; gravity = 16; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(8) } }
        val mEt = EditText(a).apply { hint = "IP:PUERTO:USER:PASS"; setHintTextColor(GalaxyColors.TEXT_SECONDARY); setTextColor(-1); textSize = 12f; isSingleLine = true; setPadding(d(10), d(8), d(10), d(8)); background = GalaxyColors.glassBox(a, dk, br, 10); layoutParams = LinearLayout.LayoutParams(0, d(38), 1f).apply { rightMargin = d(6) } }
        val mBtn = pill(a, "Probar", 0xFF1E293B.toInt(), -1, sz = 11f).apply { setPadding(d(14), d(9), d(14), d(9)) }
        mRow.addView(mEt); mRow.addView(mBtn)
        val lv = ListView(a).apply { divider = ColorDrawable(0); dividerHeight = d(6); layoutParams = LinearLayout.LayoutParams(-1, d(195)) }
        listOf(bRow, rotBtn, dBtn, mRow, lv).forEach { t.root.addView(it) }
        dlg.setContentView(t.root); dlg.window?.setLayout((a.resources.displayMetrics.widthPixels * 0.94).toInt(), -2)
        return ProxyDlgRefs(dlg, t.stTv, t.rTab, t.vTab, t.sp, t.cEt, aBtn, sBtn, rotBtn, dBtn, mEt, mBtn, lv, ProxyDialogTop.COUNTRIES)
    }
}
