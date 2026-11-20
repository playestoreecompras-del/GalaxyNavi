package com.galaxy.navi

import android.app.Activity
import android.graphics.*
import android.view.*
import android.view.inputmethod.EditorInfo
import android.widget.*

data class TopRefs(val bar: LinearLayout, val sh: ImageView, val url: EditText, val px: TextView, val pb: ProgressBar)

object UiBars {
    fun top(a: Activity, onCtrl: () -> Unit, onNav: (String) -> Unit, onRad: (Boolean) -> Unit): TopRefs {
        val d = { v: Int -> GalaxyColors.dp(a, v) }
        val bar = LinearLayout(a).apply { orientation = 1; background = GalaxyColors.glassBox(a, 0xCC05070C.toInt(), 0x22FFFFFF, 16); setPadding(d(10), d(8), d(10), d(8)) }
        val row = LinearLayout(a).apply { orientation = 0; gravity = 16 }
        val sh = ImageView(a).apply { setImageDrawable(GalaxyIcons.draw(a, "shield", -1, 20)); scaleType = ImageView.ScaleType.CENTER; background = GalaxyColors.glassBox(a, 0x1AFFFFFF, 0x66FFFFFF, 20); layoutParams = LinearLayout.LayoutParams(d(38), d(38)); setOnClickListener { onCtrl() } }
        val uEt = EditText(a).apply {
            hint = "Buscar en Galaxia o escribir URL..."; setHintTextColor(GalaxyColors.TEXT_SECONDARY); setTextColor(-1); textSize = 13f; isSingleLine = true; imeOptions = EditorInfo.IME_ACTION_GO
            background = GalaxyColors.glassBox(a, 0xAA02040C.toInt(), 0x55FFFFFF, 20); setPadding(d(14), d(8), d(14), d(8)); layoutParams = LinearLayout.LayoutParams(0, d(40), 1f).apply { setMargins(d(8), 0, d(8), 0) }
            setOnEditorActionListener { _, id, _ -> if (id == EditorInfo.IME_ACTION_GO || id == EditorInfo.IME_ACTION_DONE) { onNav(text.toString()); true } else false }
        }
        val px = TextView(a).apply { text = "PROXY"; textSize = 11f; setTypeface(null, 1); setTextColor(-1); gravity = Gravity.CENTER; background = GalaxyColors.glassBox(a, 0xFF141B2D.toInt(), 0x66FFFFFF, 14); setPadding(d(10), d(8), d(10), d(8)); layoutParams = LinearLayout.LayoutParams(-2, d(38)); setOnClickListener { onRad(false) } }
        row.addView(sh); row.addView(uEt); row.addView(px)
        val pb = ProgressBar(a, null, android.R.attr.progressBarStyleHorizontal).apply { max = 100; visibility = View.GONE; layoutParams = LinearLayout.LayoutParams(-1, d(3)).apply { topMargin = d(4) } }
        bar.addView(row); bar.addView(pb); return TopRefs(bar, sh, uEt, px, pb)
    }

    fun bottom(a: Activity, getCur: () -> String, canB: () -> Boolean, canF: () -> Boolean, onB: () -> Unit, onF: () -> Unit, onH: () -> Unit, onT: () -> Unit, onExt: () -> Unit, onHis: () -> Unit, onRel: () -> Unit, onClr: () -> Unit): Pair<LinearLayout, TextView> {
        val d = { v: Int -> GalaxyColors.dp(a, v) }
        val bot = LinearLayout(a).apply { orientation = 0; gravity = 16; background = GalaxyColors.glassBox(a, 0xEE05070C.toInt(), 0x22FFFFFF, 0); setPadding(d(4), d(6), d(4), d(6)) }
        fun ic(n: String, fn: () -> Unit) = ImageView(a).apply { setImageDrawable(GalaxyIcons.draw(a, n, -1, 19)); scaleType = ImageView.ScaleType.CENTER; layoutParams = LinearLayout.LayoutParams(0, d(38), 1f); setOnClickListener { fn() } }
        val tCnt = TextView(a).apply { text = "1"; textSize = 11f; setTypeface(null, 1); setTextColor(-1); gravity = Gravity.CENTER; background = GalaxyColors.glassBox(a, 0, -1, 6, 1); layoutParams = LinearLayout.LayoutParams(d(24), d(22)) }
        val tWrap = FrameLayout(a).apply { layoutParams = LinearLayout.LayoutParams(0, d(38), 1f); addView(tCnt, FrameLayout.LayoutParams(d(24), d(22), Gravity.CENTER)); setOnClickListener { onT() } }
        bot.addView(ic("back") { if (getCur() != "galaxy://home" && canB()) onB() else onH() }); bot.addView(ic("forward") { if (getCur() != "galaxy://home" && canF()) onF() })
        bot.addView(ic("home") { onH() }); bot.addView(tWrap); bot.addView(ic("ext") { onExt() }); bot.addView(ic("history") { onHis() })
        bot.addView(ic("reload") { if (getCur() != "galaxy://home") onRel() }); bot.addView(ic("clear") { onClr() })
        return bot to tCnt
    }
}
