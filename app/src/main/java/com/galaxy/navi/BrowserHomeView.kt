package com.galaxy.navi

import android.app.Activity
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.*

data class HomeRefs(
    val root: LinearLayout,
    val sEt: EditText,
    val tCnt: TextView,
    val subtitleTv: TextView = TextView(root.context),
    val blockedTv: TextView = TextView(root.context),
    val proxyTv: TextView = TextView(root.context),
    val exitIpTv: TextView = TextView(root.context)
)

object BrowserHomeView {
    fun build(a: Activity, onTabs: () -> Unit, onZap: () -> Unit, onMenu: () -> Unit, onNav: (String) -> Unit): HomeRefs {
        val d = { v: Int -> GalaxyColors.dp(a, v) }
        val root = LinearLayout(a).apply {
            orientation = 1; gravity = Gravity.CENTER_HORIZONTAL
            setBackgroundColor(GalaxyColors.BG); setPadding(d(16), d(8), d(16), d(16))
        }

        val top = LinearLayout(a).apply {
            orientation = 0; gravity = 16 or Gravity.END
            layoutParams = LinearLayout.LayoutParams(-1, d(44)).apply { bottomMargin = d(40) }
        }
        val tCnt = TextView(a).apply {
            text = "1"; textSize = 11f; setTypeface(null, 1); setTextColor(GalaxyColors.TEXT)
            gravity = Gravity.CENTER; background = GalaxyColors.box(a, GalaxyColors.SURFACE, GalaxyColors.BORDER, 6, 1)
            layoutParams = LinearLayout.LayoutParams(d(24), d(22))
        }
        val tWrap = FrameLayout(a).apply {
            layoutParams = LinearLayout.LayoutParams(d(36), d(36)).apply { rightMargin = d(6) }
            addView(tCnt, FrameLayout.LayoutParams(d(24), d(22), Gravity.CENTER)); setOnClickListener { onTabs() }
        }
        val zap = ImageView(a).apply {
            setImageDrawable(GalaxyIcons.draw(a, "planet_zap", GalaxyColors.BLUE, 22)); scaleType = ImageView.ScaleType.CENTER
            layoutParams = LinearLayout.LayoutParams(d(36), d(36)).apply { rightMargin = d(4) }; setOnClickListener { onZap() }
        }
        val menu = TextView(a).apply {
            text = "⋮"; textSize = 22f; setTypeface(null, 1); setTextColor(GalaxyColors.TEXT); gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(d(36), d(36)); setOnClickListener { onMenu() }
        }
        top.addView(tWrap); top.addView(zap); top.addView(menu); root.addView(top)

        root.addView(LumenLogoView(a).apply { layoutParams = LinearLayout.LayoutParams(-1, d(140)).apply { bottomMargin = d(20) } })

        val sBox = LinearLayout(a).apply {
            orientation = 0; gravity = 16; background = GalaxyColors.box(a, GalaxyColors.SURFACE, GalaxyColors.BORDER, 24, 1)
            setPadding(d(14), d(6), d(14), d(6)); layoutParams = LinearLayout.LayoutParams(-1, d(48))
        }
        val lupa = ImageView(a).apply {
            setImageDrawable(GalaxyIcons.draw(a, "search", GalaxyColors.MUTED, 18))
            layoutParams = LinearLayout.LayoutParams(d(22), d(22)).apply { rightMargin = d(8) }
        }
        val sEt = EditText(a).apply {
            hint = "Buscar en Lumen o escribir dirección..."; setHintTextColor(GalaxyColors.MUTED); setTextColor(GalaxyColors.TEXT)
            textSize = 14f; isSingleLine = true; imeOptions = EditorInfo.IME_ACTION_GO; background = null
            layoutParams = LinearLayout.LayoutParams(0, -1, 1f)
            setOnEditorActionListener { _, id, _ -> if (id == EditorInfo.IME_ACTION_GO || id == EditorInfo.IME_ACTION_DONE) { onNav(text.toString()); true } else false }
        }
        sBox.addView(lupa); sBox.addView(sEt); root.addView(sBox)
        return HomeRefs(root, sEt, tCnt)
    }
}
