package com.galaxy.navi

import android.app.*
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.*
import android.widget.*

object GalaxyMenuDialog {
    fun show(
        a: Activity,
        incognitoOn: Boolean,
        pcWinOn: Boolean,
        onOpenControlCenter: () -> Unit,
        onOpenProxies: () -> Unit,
        onToggleIncognito: () -> Unit,
        onReload: () -> Unit,
        onTranslate: () -> Unit,
        onDownloads: () -> Unit,
        onTogglePcWin: () -> Unit,
        onHistory: () -> Unit
    ) {
        val d = { v: Int -> GalaxyColors.dp(a, v) }
        val dlg = Dialog(a).apply { requestWindowFeature(1); window?.setBackgroundDrawable(ColorDrawable(0)) }
        val root = LinearLayout(a).apply {
            orientation = 1; setPadding(d(14), d(14), d(14), d(14))
            background = GalaxyColors.glassBox(a, 0xF5060911.toInt(), 0x55FFFFFF, 18)
        }

        val top = LinearLayout(a).apply { orientation = 0; gravity = 16; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(10) } }
        top.addView(TextView(a).apply { text = "OPCIONES"; textSize = 14f; setTypeface(null, 1); setTextColor(-1); layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
        top.addView(ProxyDialogViews.pill(a, "Cerrar", 0xFF141B2D.toInt(), GalaxyColors.TEXT_SECONDARY, sz = 11f).apply { setOnClickListener { dlg.dismiss() } })
        root.addView(top)

        fun menuItem(iconRes: String, title: String, stateText: String = "", onClick: () -> Unit) {
            val row = LinearLayout(a).apply {
                orientation = 0; gravity = 16; setPadding(d(12), d(9), d(12), d(9))
                background = GalaxyColors.glassBox(a, 0xFF0D1322.toInt(), 0x22FFFFFF, 12)
                layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(6) }
                setOnClickListener { dlg.dismiss(); onClick() }
            }
            row.addView(ImageView(a).apply {
                setImageDrawable(GalaxyIcons.draw(a, iconRes, Color.WHITE, 20))
                layoutParams = LinearLayout.LayoutParams(d(24), d(24)).apply { rightMargin = d(10) }
            })
            row.addView(TextView(a).apply {
                text = title; setTextColor(-1); textSize = 13f; setTypeface(null, 1)
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
            })
            if (stateText.isNotEmpty()) {
                row.addView(TextView(a).apply { text = stateText; setTextColor(GalaxyColors.TEXT_SECONDARY); textSize = 11f })
            }
            root.addView(row)
        }

        menuItem("galaxy_shield", "Escudo Galaxy") { onOpenControlCenter() }
        menuItem("proxy_shield", "Proxys") { onOpenProxies() }
        menuItem("incognito", "Modo Incógnito", if (incognitoOn) "ON" else "OFF") { onToggleIncognito() }
        menuItem("home", "Recargar Página") { onReload() }
        menuItem("translate", "Traducir Página") { onTranslate() }
        menuItem("download", "Descargas") { onDownloads() }
        menuItem("desktop", "Sitio para computadoras", if (pcWinOn) "ON" else "OFF") { onTogglePcWin() }
        menuItem("bookmark", "Historial") { onHistory() }

        dlg.setContentView(root)
        dlg.window?.setLayout((a.resources.displayMetrics.widthPixels * 0.88).toInt(), -2)
        dlg.show()
    }
}
