package com.galaxy.navi

import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.*

object BrowserHomeView {
    fun build(
        a: Activity,
        onCtrl: () -> Unit,
        onRad: (Boolean) -> Unit,
        onIp: () -> Unit,
        onNav: (String) -> Unit
    ): HomeRefs {
        val d = { v: Int -> GalaxyColors.dp(a, v) }
        val root = LinearLayout(a).apply {
            orientation = 1
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(d(24), d(12), d(24), d(12))
        }

        // Espacio suficiente para dejar libre el Eclipse animado completo
        root.addView(View(a).apply { layoutParams = LinearLayout.LayoutParams(-1, d(240)) })

        root.addView(TextView(a).apply {
            text = "GALAXY NAVi"; textSize = 22f; setTypeface(null, 1); setTextColor(-1)
            letterSpacing = 0.16f; gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(-2, -2).apply { topMargin = d(2) }
        })

        val sub = TextView(a).apply {
            text = "Navegación privada • Proxys & Extensiones"; textSize = 12f; setTextColor(GalaxyColors.TEXT_SECONDARY)
            gravity = Gravity.CENTER; layoutParams = LinearLayout.LayoutParams(-2, -2).apply { topMargin = d(4); bottomMargin = d(16) }
        }
        root.addView(sub)

        // Barra central de búsqueda tipo Google
        val sBox = LinearLayout(a).apply {
            orientation = 0; gravity = 16
            background = GalaxyColors.glassBox(a, 0xCC0A0E1A.toInt(), 0x55FFFFFF, 22)
            setPadding(d(14), d(6), d(12), d(6))
            layoutParams = LinearLayout.LayoutParams(-1, d(48)).apply { bottomMargin = d(14) }
        }
        val sEt = EditText(a).apply {
            hint = "Buscar en Galaxia o escribir URL..."; setHintTextColor(GalaxyColors.TEXT_SECONDARY); setTextColor(-1)
            textSize = 13f; isSingleLine = true; imeOptions = EditorInfo.IME_ACTION_GO; background = null
            layoutParams = LinearLayout.LayoutParams(0, -1, 1f)
            setOnEditorActionListener { _, id, _ ->
                if (id == EditorInfo.IME_ACTION_GO || id == EditorInfo.IME_ACTION_DONE) { onNav(text.toString()); true } else false
            }
        }
        val go = ImageView(a).apply {
            setImageDrawable(GalaxyIcons.draw(a, "forward", -1, 18))
            layoutParams = LinearLayout.LayoutParams(d(30), d(30))
            setOnClickListener { onNav(sEt.text.toString()) }
        }
        sBox.addView(sEt); sBox.addView(go); root.addView(sBox)

        val (tv1, tv2, exitTv) = HomeCards.addCards(a, root, onCtrl, onRad, onIp)
        return HomeRefs(root, sub, tv1, tv2, exitTv, sEt)
    }
}
