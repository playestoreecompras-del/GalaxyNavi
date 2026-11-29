package com.galaxy.navi

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.*

data class HomeRefs(
    val root: LinearLayout,
    val subtitleTv: TextView,
    val centerSearchEt: EditText,
    val blockedTv: TextView = TextView(root.context),
    val proxyTv: TextView = TextView(root.context),
    val exitIpTv: TextView = TextView(root.context)
)

object BrowserHomeView {
    fun build(
        a: Activity,
        onSearch: (String) -> Unit,
        onCheckIp: () -> Unit,
        onExt: () -> Unit
    ): HomeRefs {
        val d = { v: Int -> GalaxyColors.dp(a, v) }
        val root = LinearLayout(a).apply {
            orientation = 1
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(d(24), d(20), d(24), d(20))
        }

        root.addView(LumenLogoView(a).apply {
            layoutParams = LinearLayout.LayoutParams(d(130), d(130))
        })

        root.addView(TextView(a).apply {
            text = "Lumen"
            textSize = 28f
            setTypeface(null, Typeface.BOLD)
            setTextColor(GalaxyColors.TEXT_MAIN)
            letterSpacing = 0.08f
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(-2, -2).apply { topMargin = d(6) }
        })

        val sub = TextView(a).apply {
            text = "Navegación privada y extensiones"
            textSize = 13f
            setTextColor(GalaxyColors.TEXT_MUTED)
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(-2, -2).apply { topMargin = d(2); bottomMargin = d(22) }
        }
        root.addView(sub)

        val sBox = LinearLayout(a).apply {
            orientation = 0
            gravity = 16
            background = GalaxyColors.glassBox(a, GalaxyColors.CARD_BG, GalaxyColors.BORDER, 24)
            setPadding(d(16), d(6), d(12), d(6))
            layoutParams = LinearLayout.LayoutParams(-1, d(50)).apply { bottomMargin = d(18) }
        }
        val sEt = EditText(a).apply {
            hint = "Buscar o escribir URL..."
            setHintTextColor(GalaxyColors.TEXT_MUTED)
            setTextColor(GalaxyColors.TEXT_MAIN)
            textSize = 14f
            isSingleLine = true
            imeOptions = EditorInfo.IME_ACTION_GO
            background = null
            layoutParams = LinearLayout.LayoutParams(0, -1, 1f)
            setOnEditorActionListener { _, id, _ ->
                if (id == EditorInfo.IME_ACTION_GO || id == EditorInfo.IME_ACTION_DONE) {
                    onSearch(text.toString()); true
                } else false
            }
        }
        val go = ImageView(a).apply {
            setImageDrawable(GalaxyIcons.draw(a, "forward", GalaxyColors.BLUE_ACCENT, 20))
            layoutParams = LinearLayout.LayoutParams(d(32), d(32))
            setOnClickListener { onSearch(sEt.text.toString()) }
        }
        sBox.addView(sEt); sBox.addView(go); root.addView(sBox)

        val qRow = LinearLayout(a).apply { orientation = 0; layoutParams = LinearLayout.LayoutParams(-1, -2) }
        fun qBtn(t: String, fn: () -> Unit) = TextView(a).apply {
            text = t; textSize = 13f; setTextColor(GalaxyColors.TEXT_MAIN); gravity = Gravity.CENTER
            background = GalaxyColors.glassBox(a, GalaxyColors.CARD_BG, GalaxyColors.BORDER, 12)
            setPadding(d(12), d(11), d(12), d(11))
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(d(4), 0, d(4), 0) }
            setOnClickListener { fn() }
        }
        qRow.addView(qBtn("Ver mi IP") { onCheckIp() })
        qRow.addView(qBtn("Extensiones") { onExt() })
        root.addView(qRow)

        return HomeRefs(root, sub, sEt)
    }
}
