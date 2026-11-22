package com.galaxy.navi

import android.app.Activity
import android.graphics.Color
import android.view.Gravity
import android.view.inputmethod.EditorInfo
import android.widget.*

data class TopRefs(val bar: LinearLayout, val url: EditText, val pb: ProgressBar)

object UiBars {
    fun top(a: Activity, onNav: (String) -> Unit, onReload: () -> Unit): TopRefs {
        val d = { v: Int -> GalaxyColors.dp(a, v) }
        val bar = LinearLayout(a).apply {
            orientation = 1
            background = GalaxyColors.glassBox(a, 0xCC05070C.toInt(), 0x22FFFFFF, 16)
            setPadding(d(10), d(8), d(10), d(8))
        }
        val row = LinearLayout(a).apply { orientation = 0; gravity = 16 }
        val uEt = EditText(a).apply {
            hint = "Escribir URL o buscar..."
            setHintTextColor(GalaxyColors.TEXT_SECONDARY)
            setTextColor(-1)
            textSize = 13f
            isSingleLine = true
            imeOptions = EditorInfo.IME_ACTION_GO
            background = GalaxyColors.glassBox(a, 0xAA02040C.toInt(), 0x33FFFFFF, 18)
            setPadding(d(14), d(7), d(14), d(7))
            layoutParams = LinearLayout.LayoutParams(0, d(38), 1f)
            setOnEditorActionListener { _, id, _ ->
                if (id == EditorInfo.IME_ACTION_GO || id == EditorInfo.IME_ACTION_DONE) {
                    onNav(text.toString()); true
                } else false
            }
        }
        val relBtn = TextView(a).apply {
            text = "↻"; textSize = 18f; setTextColor(-1); gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(d(34), d(38)).apply { leftMargin = d(6) }
            setOnClickListener { onReload() }
        }
        row.addView(uEt); row.addView(relBtn)
        val pb = ProgressBar(a, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100; visibility = android.view.View.GONE
            layoutParams = LinearLayout.LayoutParams(-1, d(3)).apply { topMargin = d(3) }
        }
        bar.addView(row); bar.addView(pb)
        return TopRefs(bar, uEt, pb)
    }

    fun bottom(
        a: Activity,
        onH: () -> Unit,
        onBookmark: () -> Unit,
        onExt: () -> Unit,
        onT: () -> Unit,
        onMenu: () -> Unit
    ): Pair<LinearLayout, TextView> {
        val d = { v: Int -> GalaxyColors.dp(a, v) }
        val bot = LinearLayout(a).apply {
            orientation = 0; gravity = 16
            background = GalaxyColors.glassBox(a, 0xEE05070C.toInt(), 0x22FFFFFF, 0)
            setPadding(d(6), d(6), d(6), d(6))
        }
        fun ic(n: String, fn: () -> Unit) = ImageView(a).apply {
            setImageDrawable(GalaxyIcons.draw(a, n, -1, 20))
            scaleType = ImageView.ScaleType.CENTER
            layoutParams = LinearLayout.LayoutParams(0, d(38), 1f)
            setOnClickListener { fn() }
        }
        val tCnt = TextView(a).apply {
            text = "1"; textSize = 11f; setTypeface(null, 1); setTextColor(-1); gravity = Gravity.CENTER
            background = GalaxyColors.glassBox(a, 0, -1, 6, 1)
            layoutParams = LinearLayout.LayoutParams(d(24), d(22))
        }
        val tWrap = FrameLayout(a).apply {
            layoutParams = LinearLayout.LayoutParams(0, d(38), 1f)
            addView(tCnt, FrameLayout.LayoutParams(d(24), d(22), Gravity.CENTER))
            setOnClickListener { onT() }
        }
        val menuBtn = TextView(a).apply {
            text = "⋮"; textSize = 22f; setTypeface(null, 1); setTextColor(-1); gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, d(38), 1f)
            setOnClickListener { onMenu() }
        }

        bot.addView(ic("home") { onH() })
        bot.addView(ic("bookmark") { onBookmark() })
        bot.addView(ic("ext") { onExt() })
        bot.addView(tWrap)
        bot.addView(menuBtn)

        return bot to tCnt
    }
}
