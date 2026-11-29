package com.galaxy.navi

import android.app.*
import android.graphics.drawable.ColorDrawable
import android.view.*
import android.widget.*

object GalaxyMenuDialog {
    fun show(
        a: Activity,
        incognitoOn: Boolean,
        pcWinOn: Boolean,
        onToggleIncognito: () -> Unit,
        onClearAll: () -> Unit,
        onExtensions: () -> Unit,
        onBookmarks: () -> Unit,
        onHistory: () -> Unit,
        onDownloads: () -> Unit,
        onTogglePcWin: () -> Unit,
        onShield: () -> Unit
    ) {
        val d = { v: Int -> GalaxyColors.dp(a, v) }
        val dlg = Dialog(a).apply { requestWindowFeature(1); window?.setBackgroundDrawable(ColorDrawable(0)) }
        val root = LinearLayout(a).apply {
            orientation = 1; setPadding(d(14), d(14), d(14), d(14))
            background = GalaxyColors.glassBox(a, GalaxyColors.CARD_BG, GalaxyColors.BORDER, 20)
        }

        val top = LinearLayout(a).apply { orientation = 0; gravity = 16; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(10) } }
        top.addView(TextView(a).apply { text = "MENÚ LUMEN"; textSize = 14f; setTypeface(null, 1); setTextColor(GalaxyColors.TEXT_MAIN); layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
        top.addView(ProxyDialogViews.pill(a, "Cerrar", GalaxyColors.CARD_BG, GalaxyColors.TEXT_MUTED, sz = 11f).apply { setOnClickListener { dlg.dismiss() } })
        root.addView(top)

        fun item(iconRes: String, title: String, tag: String = "", isRed: Boolean = false, onClick: () -> Unit) {
            val row = LinearLayout(a).apply {
                orientation = 0; gravity = 16; setPadding(d(12), d(10), d(12), d(10))
                background = GalaxyColors.glassBox(a, GalaxyColors.CARD_BG, GalaxyColors.BORDER, 12)
                layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(6) }
                setOnClickListener { dlg.dismiss(); onClick() }
            }
            val icCol = if (isRed) android.graphics.Color.parseColor("#EF4444") else GalaxyColors.BLUE_ACCENT
            row.addView(ImageView(a).apply {
                setImageDrawable(GalaxyIcons.draw(a, iconRes, icCol, 20))
                layoutParams = LinearLayout.LayoutParams(d(24), d(24)).apply { rightMargin = d(10) }
            })
            val tCol = if (isRed) android.graphics.Color.parseColor("#EF4444") else GalaxyColors.TEXT_MAIN
            row.addView(TextView(a).apply { text = title; setTextColor(tCol); textSize = 13f; setTypeface(null, 1); layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
            if (tag.isNotEmpty()) row.addView(TextView(a).apply { text = tag; setTextColor(GalaxyColors.TEXT_MUTED); textSize = 11f })
            root.addView(row)
        }

        item("planet", "Zapear todas las pestañas y datos", "", true) { onClearAll() }
        item("incognito", "Modo Incógnito", if (incognitoOn) "ON" else "OFF") { onToggleIncognito() }
        item("ext", "Tienda de Extensiones (.XPI)") { onExtensions() }
        item("bookmark", "Favoritos / Guardados") { onBookmarks() }
        item("history", "Historial de Navegación") { onHistory() }
        item("download", "Descargas") { onDownloads() }
        item("desktop", "Sitio para computadoras", if (pcWinOn) "ON" else "OFF") { onTogglePcWin() }
        item("shield", "Escudo Lumen (Anti-Rastreo)") { onShield() }

        dlg.setContentView(root)
        dlg.window?.setLayout((a.resources.displayMetrics.widthPixels * 0.90).toInt(), -2); dlg.show()
    }
}
