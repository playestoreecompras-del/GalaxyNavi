package com.galaxy.navi

import android.app.*
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.text.TextUtils
import android.view.*
import android.widget.*

object ExtensionsStore {
    private val catalog = listOf(
        Triple("cookie-editor", "Cookie-Editor", "Ver, editar, importar y exportar cookies reales"),
        Triple("ublock-origin", "uBlock Origin", "Bloqueador avanzado de anuncios y rastreadores"),
        Triple("darkreader", "Dark Reader", "Modo oscuro inteligente para cualquier web"),
        Triple("tampermonkey", "Tampermonkey", "Gestor oficial de scripts .user.js de 3ros")
    )

    fun show(a: Activity, onOpenUrl: (String) -> Unit) {
        val d = { v: Int -> GalaxyColors.dp(a, v) }; val dk = 0xFF0D1322.toInt()
        val dlg = Dialog(a).apply { requestWindowFeature(1); window?.setBackgroundDrawable(ColorDrawable(0)) }
        val root = LinearLayout(a).apply { orientation = 1; setPadding(d(16), d(16), d(16), d(16)); background = GalaxyColors.glassBox(a, 0xF5060911.toInt(), 0x44FFFFFF, 20) }

        val top = LinearLayout(a).apply { orientation = 0; gravity = 16; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(8) } }
        top.addView(TextView(a).apply { text = "EXTENSIONES (.XPI)"; textSize = 15f; setTypeface(null, 1); setTextColor(-1); layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
        top.addView(ProxyDialogViews.pill(a, "Cerrar", 0xFF141B2D.toInt(), GalaxyColors.TEXT_SECONDARY, sz = 11f).apply { setPadding(d(12), d(6), d(12), d(6)); setOnClickListener { dlg.dismiss() } })

        val uRow = LinearLayout(a).apply { orientation = 0; gravity = 16; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(8) } }
        val uEt = EditText(a).apply { hint = "Nombre add-on o URL .xpi"; setHintTextColor(GalaxyColors.TEXT_SECONDARY); setTextColor(-1); textSize = 11f; isSingleLine = true; setPadding(d(10), d(8), d(10), d(8)); background = GalaxyColors.glassBox(a, dk, 0x33FFFFFF, 10); layoutParams = LinearLayout.LayoutParams(0, d(38), 1f).apply { rightMargin = d(6) } }
        val uBtn = ProxyDialogViews.pill(a, "Instalar", -1, Color.BLACK, -1, 11f).apply { setPadding(d(12), d(9), d(12), d(9)) }
        uRow.addView(uEt); uRow.addView(uBtn)

        val stTv = TextView(a).apply { text = "Instaladas: ${GeckoExtManager.installed.size}"; textSize = 11f; setTextColor(GalaxyColors.TEXT_SECONDARY); setPadding(0, 0, 0, d(6)) }
        val lv = ListView(a).apply { divider = ColorDrawable(0); dividerHeight = d(6); layoutParams = LinearLayout.LayoutParams(-1, d(250)) }

        lateinit var ad: BaseAdapter
        fun totalRows() = GeckoExtManager.installed.size + catalog.size
        ad = object : BaseAdapter() {
            override fun getCount() = totalRows(); override fun getItem(p: Int) = p; override fun getItemId(p: Int) = p.toLong()
            override fun getView(p: Int, cv: View?, g: ViewGroup?): View {
                val instCount = GeckoExtManager.installed.size
                val row = LinearLayout(a).apply { orientation = 0; gravity = 16; setPadding(d(12), d(9), d(10), d(9)); background = GalaxyColors.glassBox(a, if (p < instCount) 0x1AFFFFFF else dk, if (p < instCount) -1 else 0x22FFFFFF, 12) }
                if (p < instCount) {
                    val ext = GeckoExtManager.installed[p]
                    row.addView(TextView(a).apply { text = ext.metaData.name ?: ext.id; setTextColor(-1); textSize = 13f; setTypeface(null, 1); maxLines = 1; ellipsize = TextUtils.TruncateAt.END; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
                    row.addView(ProxyDialogViews.pill(a, "Abrir", -1, Color.BLACK, -1, 10f).apply {
                        layoutParams = LinearLayout.LayoutParams(-2, -2).apply { rightMargin = d(4) }; setPadding(d(10), d(6), d(10), d(6))
                        setOnClickListener { dlg.dismiss(); if (!GeckoExtManager.openPopup(ext)) Toast.makeText(a, "Abre una web primero", Toast.LENGTH_SHORT).show() }
                    })
                    row.addView(ProxyDialogViews.pill(a, "×", 0xFF450A0A.toInt(), -1, 0xFF991B1B.toInt(), 12f).apply {
                        setPadding(d(10), d(4), d(10), d(4)); setOnClickListener { GeckoExtManager.uninstall(ext) { stTv.text = "Instaladas: ${GeckoExtManager.installed.size}"; ad.notifyDataSetChanged() } }
                    })
                } else {
                    val (slug, name, desc) = catalog[p - instCount]
                    val col = LinearLayout(a).apply { orientation = 1; layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { rightMargin = d(8) } }
                    col.addView(TextView(a).apply { text = name; setTextColor(-1); textSize = 13f; setTypeface(null, 1) })
                    col.addView(TextView(a).apply { text = desc; setTextColor(GalaxyColors.TEXT_SECONDARY); textSize = 11f; maxLines = 2 })
                    row.addView(col)
                    row.addView(ProxyDialogViews.pill(a, "INSTALAR", 0xFF1E293B.toInt(), -1, sz = 10f).apply {
                        setPadding(d(10), d(6), d(10), d(6))
                        setOnClickListener {
                            stTv.text = "Instalando $name..."
                            GeckoExtManager.install(slug) { ok, msg -> stTv.text = if (ok) "Instalada: $msg" else msg; ad.notifyDataSetChanged() }
                        }
                    })
                }
                return row
            }
        }
        lv.adapter = ad
        uBtn.setOnClickListener {
            val s = uEt.text.toString().trim(); if (s.isEmpty()) return@setOnClickListener
            stTv.text = "Descargando $s..."
            GeckoExtManager.install(s) { ok, msg -> stTv.text = if (ok) "Instalada: $msg" else msg; if (ok) uEt.setText(""); ad.notifyDataSetChanged() }
        }
        val amoBtn = ProxyDialogViews.pill(a, "Explorar más en Firefox Add-ons", 0xFF141B2D.toInt(), -1, sz = 11f).apply {
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = d(8) }; setPadding(d(12), d(10), d(12), d(10))
            setOnClickListener { dlg.dismiss(); onOpenUrl("https://addons.mozilla.org/es/android/") }
        }
        root.addView(top); root.addView(uRow); root.addView(stTv); root.addView(lv); root.addView(amoBtn)
        dlg.setContentView(root); dlg.window?.setLayout((a.resources.displayMetrics.widthPixels * 0.94).toInt(), -2); dlg.show()
    }
}
