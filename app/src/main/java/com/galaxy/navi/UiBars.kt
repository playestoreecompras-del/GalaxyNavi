package com.galaxy.navi

import android.app.Activity
import android.graphics.Color
import android.view.Gravity
import android.view.inputmethod.EditorInfo
import android.widget.*

data class TopRefs(val bar: LinearLayout, val url: EditText, val pb: ProgressBar)

object UiBars {
    fun top(a: Activity, onShield: () -> Unit, onNav: (String) -> Unit, onReload: () -> Unit): TopRefs {
        val d = { v: Int -> GalaxyColors.dp(a, v) }
        val bar = LinearLayout(a).apply {
            orientation = 1
            background = GalaxyColors.box(a, GalaxyColors.SURFACE, GalaxyColors.BORDER, 0)
            setPadding(d(8), d(6), d(8), d(6))
        }
        val row = LinearLayout(a).apply { orientation = 0; gravity = 16 }
        val shBtn = ImageView(a).apply {
            setImageDrawable(GalaxyIcons.draw(a, "shield", GalaxyColors.BLUE, 20))
            scaleType = ImageView.ScaleType.CENTER
            layoutParams = LinearLayout.LayoutParams(d(34), d(36)).apply { rightMargin = d(6) }
            setOnClickListener { onShield() }
        }
        val uEt = EditText(a).apply {
            hint = "Buscar o escribir dirección..."; setHintTextColor(GalaxyColors.MUTED)
            setTextColor(GalaxyColors.TEXT); textSize = 13f; isSingleLine = true
            imeOptions = EditorInfo.IME_ACTION_GO
            background = GalaxyColors.box(a, GalaxyColors.BG, GalaxyColors.BORDER, 18)
            setPadding(d(12), d(7), d(12), d(7))
            layoutParams = LinearLayout.LayoutParams(0, d(38), 1f)
            setOnEditorActionListener { _, id, _ ->
                if (id == EditorInfo.IME_ACTION_GO || id == EditorInfo.IME_ACTION_DONE) {
                    onNav(text.toString()); true
                } else false
            }
        }
        val rel = TextView(a).apply {
            text = "↻"; textSize = 18f; setTextColor(GalaxyColors.TEXT); gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(d(34), d(38)).apply { leftMargin = d(4) }
            setOnClickListener { onReload() }
        }
        row.addView(shBtn); row.addView(uEt); row.addView(rel)
        val pb = ProgressBar(a, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100; visibility = android.view.View.GONE
            layoutParams = LinearLayout.LayoutParams(-1, d(3)).apply { topMargin = d(2) }
        }
        bar.addView(row); bar.addView(pb)
        return TopRefs(bar, uEt, pb)
    }

    fun bottom(
        a: Activity, onH: () -> Unit, onBookmark: () -> Unit,
        onExt: () -> Unit, onT: () -> Unit, onMenu: () -> Unit
    ): Pair<LinearLayout, TextView> {
        val d = { v: Int -> GalaxyColors.dp(a, v) }
        val bot = LinearLayout(a).apply {
            orientation = 0; gravity = 16
            background = GalaxyColors.box(a, GalaxyColors.SURFACE, GalaxyColors.BORDER, 0)
            setPadding(d(6), d(6), d(6), d(6))
        }
        fun ic(n: String, fn: () -> Unit) = ImageView(a).apply {
            setImageDrawable(GalaxyIcons.draw(a, n, GalaxyColors.TEXT, 20))
            scaleType = ImageView.ScaleType.CENTER
            layoutParams = LinearLayout.LayoutParams(0, d(38), 1f)
            setOnClickListener { fn() }
        }
        val tCnt = TextView(a).apply {
            text = "1"; textSize = 11f; setTypeface(null, 1); setTextColor(GalaxyColors.TEXT); gravity = Gravity.CENTER
            background = GalaxyColors.box(a, GalaxyColors.SURFACE, GalaxyColors.BORDER, 6, 1)
            layoutParams = LinearLayout.LayoutParams(d(24), d(22))
        }
        val tWrap = FrameLayout(a).apply {
            layoutParams = LinearLayout.LayoutParams(0, d(38), 1f)
            addView(tCnt, FrameLayout.LayoutParams(d(24), d(22), Gravity.CENTER))
            setOnClickListener { onT() }
        }
        val menuBtn = TextView(a).apply {
            text = "⋮"; textSize = 22f; setTypeface(null, 1); setTextColor(GalaxyColors.TEXT); gravity = Gravity.CENTER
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
