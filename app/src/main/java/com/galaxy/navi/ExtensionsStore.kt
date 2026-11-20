package com.galaxy.navi

import android.app.*
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.*
import android.widget.*
import kotlinx.coroutines.*

object ExtensionsStore {
    private val sc = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    fun show(a: Activity, onOpenUrl: (String) -> Unit) {
        val d = { v: Int -> GalaxyColors.dp(a, v) }; val dk = 0xFF0D1322.toInt()
        var cat = AmoCatalog.featured
        val dlg = Dialog(a).apply { requestWindowFeature(1); window?.setBackgroundDrawable(ColorDrawable(0)) }
        val root = LinearLayout(a).apply { orientation = 1; setPadding(d(14), d(14), d(14), d(14)); background = GalaxyColors.glassBox(a, 0xF5060911.toInt(), 0x44FFFFFF, 20) }
        val top = LinearLayout(a).apply { orientation = 0; gravity = 16; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(8) } }
        top.addView(TextView(a).apply { text = "TIENDA GALAXY NAVi"; textSize = 15f; setTypeface(null, 1); setTextColor(-1); layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
        top.addView(ProxyDialogViews.pill(a, "Cerrar", 0xFF141B2D.toInt(), GalaxyColors.TEXT_SECONDARY, sz = 11f).apply { setOnClickListener { dlg.dismiss() } })

        val uRow = LinearLayout(a).apply { orientation = 0; gravity = 16; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(8) } }
        val uEt = EditText(a).apply { hint = "Buscar o URL .xpi"; setHintTextColor(GalaxyColors.TEXT_SECONDARY); setTextColor(-1); textSize = 11f; isSingleLine = true; setPadding(d(10), d(8), d(10), d(8)); background = GalaxyColors.glassBox(a, dk, 0x33FFFFFF, 10); layoutParams = LinearLayout.LayoutParams(0, d(38), 1f).apply { rightMargin = d(6) } }
        val uBtn = ProxyDialogViews.pill(a, "Buscar", -1, Color.BLACK, -1, 11f)
        uRow.addView(uEt); uRow.addView(uBtn)

        val stTv = TextView(a).apply { text = "Instaladas: ${GeckoExtManager.installed.size}"; textSize = 11f; setTextColor(GalaxyColors.TEXT_SECONDARY); setPadding(0, 0, 0, d(6)) }
        val lv = ListView(a).apply { divider = ColorDrawable(0); dividerHeight = d(6); layoutParams = LinearLayout.LayoutParams(-1, d(240)) }
        val ad = ExtListAdapter.make(a, dlg, { cat }) { stTv.text = it }; lv.adapter = ad

        fun search(q: String) { stTv.text = "Buscando..."; sc.launch { val r = withContext(Dispatchers.IO) { AmoCatalog.search(q) }; if (r.isNotEmpty()) cat = r; stTv.text = "Encontradas: ${cat.size}"; ad.notifyDataSetChanged() } }
        uBtn.setOnClickListener { val s = uEt.text.toString().trim(); if (s.startsWith("http")) { stTv.text = "Instalando..."; GeckoExtManager.install(s) { ok, m -> stTv.text = if (ok) "Instalada: $m" else m; ad.notifyDataSetChanged() } } else search(s) }
        val bRow = LinearLayout(a).apply { orientation = 0; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = d(8) } }
        bRow.addView(ProxyDialogViews.pill(a, "Subir .ZIP / .XPI", -1, Color.BLACK, -1, 11f).apply { layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { rightMargin = d(6) }; setOnClickListener { dlg.dismiss(); LocalExtInstaller.pick(a) } })
        bRow.addView(ProxyDialogViews.pill(a, "Populares", 0xFF141B2D.toInt(), -1, sz = 11f).apply { layoutParams = LinearLayout.LayoutParams(0, -2, 1f); setOnClickListener { search("") } })
        root.addView(top); root.addView(uRow); root.addView(stTv); root.addView(lv); root.addView(bRow)
        dlg.setContentView(root); dlg.window?.setLayout((a.resources.displayMetrics.widthPixels * 0.94).toInt(), -2); dlg.show()
    }
}
