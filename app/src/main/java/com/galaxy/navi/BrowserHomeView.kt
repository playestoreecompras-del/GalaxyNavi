package com.galaxy.navi

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.inputmethod.EditorInfo
import android.widget.*

data class HomeRefs(
    val root: LinearLayout,
    val subtitleTv: TextView,
    val blockedTv: TextView,
    val centerSearchEt: EditText
)

object BrowserHomeView {
    fun build(
        a: Activity,
        onCtrl: () -> Unit,
        onSearch: (String) -> Unit
    ): HomeRefs {
        val d = { v: Int -> GalaxyColors.dp(a, v) }
        val root = LinearLayout(a).apply {
            orientation = 1
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(d(24), d(24), d(24), d(20))
        }

        // Nuevo Logo Lumen (Planeta con anillo orbital y estrella brillante)
        val logoView = LumenLogoView(a).apply {
            layoutParams = LinearLayout.LayoutParams(d(150), d(135)).apply {
                topMargin = d(20)
                bottomMargin = d(6)
            }
        }
        root.addView(logoView)

        root.addView(TextView(a).apply {
            text = "LUMEN"
            textSize = 24f
            setTypeface(null, 1)
            setTextColor(GalaxyColors.TEXT_MAIN)
            letterSpacing = 0.2f
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(-2, -2).apply { bottomMargin = d(2) }
        })

        val sub = TextView(a).apply {
            text = "Navegación privada • Extensiones"
            textSize = 12f
            setTextColor(GalaxyColors.TEXT_MUTED)
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(-2, -2).apply { bottomMargin = d(22) }
        }
        root.addView(sub)

        // BARRA DE BÚSQUEDA CENTRAL (ESTILO GOOGLE / STARTPAGE)
        val sBox = LinearLayout(a).apply {
            orientation = 0
            gravity = Gravity.CENTER_VERTICAL
            background = GalaxyColors.glassBox(a, GalaxyColors.CARD_BG, GalaxyColors.BORDER, 22)
            setPadding(d(14), d(6), d(12), d(6))
            layoutParams = LinearLayout.LayoutParams(-1, d(48)).apply { bottomMargin = d(18) }
        }
        val sEt = EditText(a).apply {
            hint = "Buscar en la web o escribir URL..."
            setHintTextColor(GalaxyColors.TEXT_MUTED)
            setTextColor(GalaxyColors.TEXT_MAIN)
            textSize = 13f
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
            setImageDrawable(GalaxyIcons.draw(a, "forward", GalaxyColors.BLUE_ACCENT, 18))
            layoutParams = LinearLayout.LayoutParams(d(30), d(30))
            setOnClickListener { onSearch(sEt.text.toString()) }
        }
        sBox.addView(sEt)
        sBox.addView(go)
        root.addView(sBox)

        // Tarjeta Escudo Lumen (Bloqueador de rastreadores)
        val shieldCard = LinearLayout(a).apply {
            orientation = 0
            gravity = Gravity.CENTER_VERTICAL
            background = GalaxyColors.glassBox(a, GalaxyColors.CARD_BG, GalaxyColors.BORDER, 14)
            setPadding(d(14), d(12), d(14), d(12))
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(10) }
            setOnClickListener { onCtrl() }
        }
        shieldCard.addView(ImageView(a).apply {
            setImageDrawable(GalaxyIcons.draw(a, "shield", GalaxyColors.BLUE_ACCENT, 20))
            layoutParams = LinearLayout.LayoutParams(d(24), d(24)).apply { rightMargin = d(10) }
        })
        val infoCol = LinearLayout(a).apply { orientation = 1; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
        infoCol.addView(TextView(a).apply { text = "Escudo Lumen"; textSize = 13f; setTypeface(null, 1); setTextColor(GalaxyColors.TEXT_MAIN) })
        val bTv = TextView(a).apply { text = "0 rastreadores bloqueados"; textSize = 11f; setTextColor(GalaxyColors.TEXT_MUTED) }
        infoCol.addView(bTv)
        shieldCard.addView(infoCol)
        root.addView(shieldCard)

        return HomeRefs(root, sub, bTv, sEt)
    }
}
