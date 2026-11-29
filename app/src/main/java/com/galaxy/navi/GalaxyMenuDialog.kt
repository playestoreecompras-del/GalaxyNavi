package com.galaxy.navi

import android.app.*
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.*
import android.widget.*

object GalaxyMenuDialog {
    fun show(
        a: Activity, canBack: Boolean, canFwd: Boolean, incOn: Boolean, pcOn: Boolean,
        onBack: () -> Unit, onFwd: () -> Unit, onBookmark: () -> Unit, onDownloads: () -> Unit, onReload: () -> Unit,
        onNewTab: () -> Unit, onIncognito: () -> Unit, onZap: () -> Unit, onExtStore: () -> Unit,
        onBookmarks: () -> Unit, onHistory: () -> Unit, onTogglePc: () -> Unit, onShield: () -> Unit
    ) {
        val d = { v: Int -> GalaxyColors.dp(a, v) }
        val dlg = Dialog(a).apply { requestWindowFeature(1); window?.setBackgroundDrawable(ColorDrawable(0)) }
        val root = LinearLayout(a).apply {
            orientation = 1; setPadding(d(14), d(14), d(14), d(14))
            background = GalaxyColors.box(a, GalaxyColors.SURFACE, GalaxyColors.BORDER, 20)
        }

        // Fila superior circular estilo Startpage: [←] [→] [🔖] [📥] [↻]
        val topRow = LinearLayout(a).apply {
            orientation = 0; gravity = 16; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(12) }
        }
        fun roundBtn(ic: String, en: Boolean = true, fn: () -> Unit) = ImageView(a).apply {
            val col = if (en) GalaxyColors.TEXT else GalaxyColors.MUTED
            setImageDrawable(GalaxyIcons.draw(a, ic, col, 18)); scaleType = ImageView.ScaleType.CENTER
            background = GalaxyColors.box(a, GalaxyColors.BG, GalaxyColors.BORDER, 20)
            layoutParams = LinearLayout.LayoutParams(0, d(40), 1f).apply { setMargins(d(3), 0, d(3), 0) }
            if (en) setOnClickListener { dlg.dismiss(); fn() }
        }
        topRow.addView(roundBtn("back", canBack) { onBack() })
        topRow.addView(roundBtn("forward", canFwd) { onFwd() })
        topRow.addView(roundBtn("bookmark") { onBookmark() })
        topRow.addView(roundBtn("download") { onDownloads() })
        topRow.addView(roundBtn("reload") { onReload() })
        root.addView(topRow)

        // Lista de opciones estilo Startpage
        fun item(ic: String, txt: String, tag: String = "", col: Int = GalaxyColors.TEXT, fn: () -> Unit) {
            val row = LinearLayout(a).apply {
                orientation = 0; gravity = 16; setPadding(d(8), d(10), d(8), d(10))
                setOnClickListener { dlg.dismiss(); fn() }
            }
            row.addView(ImageView(a).apply {
                setImageDrawable(GalaxyIcons.draw(a, ic, col, 20))
                layoutParams = LinearLayout.LayoutParams(d(24), d(24)).apply { rightMargin = d(12) }
            })
            row.addView(TextView(a).apply { text = txt; setTextColor(col); textSize = 14f; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
            if (tag.isNotEmpty()) row.addView(TextView(a).apply { text = tag; setTextColor(GalaxyColors.MUTED); textSize = 11f })
            root.addView(row)
        }

        item("add", "Nueva pestaña") { onNewTab() }
        item("incognito", "Nueva pestaña privada", if (incOn) "ON" else "OFF") { onIncognito() }
        item("planet_zap", "Zapear todas las pestañas y datos", "", Color.parseColor("#EF4444")) { onZap() }
        item("ext", "Tienda de Extensiones (.XPI)", "🧩") { onExtStore() }
        item("bookmark", "Favoritos / Guardados") { onBookmarks() }
        item("history", "Historial") { onHistory() }
        item("desktop", "Sitio para computadoras", if (pcOn) "ON" else "OFF") { onTogglePc() }
        item("shield", "Escudo Lumen") { onShield() }

        dlg.setContentView(root)
        dlg.window?.setLayout((a.resources.displayMetrics.widthPixels * 0.90).toInt(), -2); dlg.show()
    }
}
