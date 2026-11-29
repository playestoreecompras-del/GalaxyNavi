package com.galaxy.navi

import android.app.Activity
import android.view.Gravity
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
    fun build(a: Activity, onTabs: () -> Unit, onZap: () -> Unit, onMenu: () -> Unit, onShield: () -> Unit, onNav: (String) -> Unit): HomeRefs {
        val d = { v: Int -> GalaxyColors.dp(a, v) }
        val root = LinearLayout(a).apply {
            orientation = 1; gravity = Gravity.CENTER_HORIZONTAL
            setBackgroundColor(GalaxyColors.BG); setPadding(d(18), d(8), d(18), d(16))
        }

        val top = LinearLayout(a).apply {
            orientation = 0; gravity = 16 or Gravity.END
            layoutParams = LinearLayout.LayoutParams(-1, d(44)).apply { bottomMargin = d(36) }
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

        root.addView(LumenLogoView(a).apply { layoutParams = LinearLayout.LayoutParams(-1, d(145)).apply { bottomMargin = d(22) } })

        val sBox = LinearLayout(a).apply {
            orientation = 0; gravity = 16; background = GalaxyColors.box(a, GalaxyColors.SURFACE, GalaxyColors.BORDER, 24, 1)
            setPadding(d(10), d(4), d(10), d(4)); layoutParams = LinearLayout.LayoutParams(-1, d(50))
        }
        val miniLogo = ImageView(a).apply {
            setImageDrawable(GalaxyIcons.draw(a, "lumen_logo", GalaxyColors.BLUE, 20))
            layoutParams = LinearLayout.LayoutParams(d(26), d(26)).apply { rightMargin = d(6) }
        }
        val sEt = EditText(a).apply {
            hint = "Buscar en Lumen o escribir dirección..."; setHintTextColor(GalaxyColors.MUTED); setTextColor(GalaxyColors.TEXT)
            textSize = 13f; isSingleLine = true; imeOptions = EditorInfo.IME_ACTION_GO; background = null
            layoutParams = LinearLayout.LayoutParams(0, -1, 1f)
            setOnEditorActionListener { _, id, _ -> if (id == EditorInfo.IME_ACTION_GO || id == EditorInfo.IME_ACTION_DONE) { onNav(text.toString()); true } else false }
        }
        val shieldBtn = ImageView(a).apply {
            setImageDrawable(GalaxyIcons.draw(a, "shield", GalaxyColors.BLUE, 20))
            scaleType = ImageView.ScaleType.CENTER
            layoutParams = LinearLayout.LayoutParams(d(32), d(32)).apply { leftMargin = d(6) }
            setOnClickListener { onShield() }
        }
        sBox.addView(miniLogo); sBox.addView(sEt); sBox.addView(shieldBtn); root.addView(sBox)

        val quoteTv = TextView(a).apply {
            text = "“${LumenQuotes.getRandom()}”"
            textSize = 12f; setTextColor(GalaxyColors.MUTED); gravity = Gravity.CENTER; setLineSpacing(0f, 1.25f)
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = d(36); leftMargin = d(14); rightMargin = d(14) }
        }
        root.addView(quoteTv)

        return HomeRefs(root, sEt, tCnt)
    }
}
