package com.galaxy.navi

import android.app.*
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.text.TextUtils
import android.view.*
import android.widget.*

object ControlCenterDialog {
    fun show(
        a: Activity, shOn: Boolean, dkOn: Boolean, bhOn: Boolean, uaMode: Int,
        onSh: (Boolean) -> Unit, onDk: (Boolean) -> Unit, onBh: (Boolean) -> Unit,
        onUa: (Int) -> Unit, onOpenUrl: (String) -> Unit, onSwallow: () -> Unit
    ) {
        val d = { v: Int -> GalaxyColors.dp(a, v) }; val dk = 0xFF0D1322.toInt()
        var sh = shOn; var dkV = dkOn; var bh = bhOn; var ua = uaMode
        val dlg = Dialog(a).apply { requestWindowFeature(1); window?.setBackgroundDrawable(ColorDrawable(0)) }
        val root = LinearLayout(a).apply { orientation = 1; setPadding(d(16), d(16), d(16), d(16)); background = GalaxyColors.glassBox(a, 0xF5060911.toInt(), 0x44FFFFFF, 20) }
        val top = LinearLayout(a).apply { orientation = 0; gravity = 16 }
        top.addView(TextView(a).apply { text = "CENTRO DE CONTROL"; textSize = 15f; setTypeface(null, 1); setTextColor(-1); layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
        top.addView(ProxyDialogViews.pill(a, "Cerrar", 0xFF141B2D.toInt(), GalaxyColors.TEXT_SECONDARY, sz = 11f).apply { setPadding(d(12), d(6), d(12), d(6)); setOnClickListener { dlg.dismiss() } })
        val sub = TextView(a).apply { text = "Links limpiados: ${AdBlocker.cleanedParamsCount}  •  Reglas: ${AdBlocker.getCustomCount()}"; textSize = 11f; setTextColor(GalaxyColors.TEXT_SECONDARY); setPadding(0, d(4), 0, d(8)) }

        fun tBtn(lbl: String, s: Boolean, fn: (TextView) -> Unit) = ProxyDialogViews.pill(a, "$lbl: ${if (s) "ACTIVO" else "APAGADO"}", if (s) -1 else dk, if (s) Color.BLACK else -1, 0x33FFFFFF, 11f).apply { layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(6) }; setPadding(d(12), d(9), d(12), d(9)); setOnClickListener { fn(this) } }
        fun stBtn(b: TextView, lbl: String, s: Boolean) { b.text = "$lbl: ${if (s) "ACTIVO" else "APAGADO"}"; b.setTextColor(if (s) Color.BLACK else -1); b.background = GalaxyColors.glassBox(a, if (s) -1 else dk, 0x33FFFFFF, 10) }
        val b1 = tBtn("Escudos Anti-Rastreo", sh) { sh = !sh; onSh(sh); stBtn(it, "Escudos Anti-Rastreo", sh) }
        val b2 = tBtn("Modo Oscuro", dkV) { dkV = !dkV; onDk(dkV); stBtn(it, "Modo Oscuro", dkV) }
        val b3 = tBtn("Modo Agujero Negro", bh) { bh = !bh; onBh(bh); stBtn(it, "Modo Agujero Negro", bh) }

        val extBtn = ProxyDialogViews.pill(a, "Tienda de Extensiones (.XPI)", -1, Color.BLACK, -1, 11f).apply {
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(8) }; setPadding(d(12), d(10), d(12), d(10))
            setOnClickListener { dlg.dismiss(); ExtensionsStore.show(a, onOpenUrl) }
        }
        val uaRow = LinearLayout(a).apply { orientation = 0; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(8) } }
        val uaBs = mutableListOf<TextView>()
        fun stUa() = uaBs.forEachIndexed { i, b -> b.setTextColor(if (i == ua) Color.BLACK else -1); b.background = GalaxyColors.glassBox(a, if (i == ua) -1 else dk, 0x33FFFFFF, 10) }
        listOf("Android", "iPhone", "PC Win").forEachIndexed { i, n ->
            val b = ProxyDialogViews.pill(a, n, dk, -1, sz = 11f).apply { layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { if (i < 2) rightMargin = d(6) }; setPadding(d(8), d(8), d(8), d(8)); setOnClickListener { ua = i; stUa(); onUa(i) } }
            uaBs.add(b); uaRow.addView(b)
        }; stUa()

        val dRow = LinearLayout(a).apply { orientation = 0; gravity = 16; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(6) } }
        val dEt = EditText(a).apply { hint = "Bloquear dominio"; setHintTextColor(GalaxyColors.TEXT_SECONDARY); setTextColor(-1); textSize = 11f; isSingleLine = true; setPadding(d(10), d(8), d(10), d(8)); background = GalaxyColors.glassBox(a, dk, 0x33FFFFFF, 10); layoutParams = LinearLayout.LayoutParams(0, d(36), 1f).apply { rightMargin = d(6) } }
        val dBtn = ProxyDialogViews.pill(a, "Bloquear", 0xFF1E293B.toInt(), -1, sz = 11f).apply { setPadding(d(12), d(8), d(12), d(8)) }
        dRow.addView(dEt); dRow.addView(dBtn)
        dBtn.setOnClickListener { if (AdBlocker.addCustomDomain(a, dEt.text.toString())) { Toast.makeText(a, "Bloqueado", Toast.LENGTH_SHORT).show(); dEt.setText("") } }

        val logs = AdBlocker.getRecentLogs().ifEmpty { listOf("Sin rastreadores interceptados.") }
        val lv = ListView(a).apply { divider = ColorDrawable(0); dividerHeight = d(4); layoutParams = LinearLayout.LayoutParams(-1, d(80)); adapter = object : BaseAdapter() { override fun getCount() = logs.size; override fun getItem(p: Int) = logs[p]; override fun getItemId(p: Int) = p.toLong(); override fun getView(p: Int, cv: View?, g: ViewGroup?) = TextView(a).apply { text = logs[p]; setTextColor(0xFFCBD5E1.toInt()); textSize = 11f; maxLines = 1; ellipsize = TextUtils.TruncateAt.END; setPadding(d(10), d(5), d(10), d(5)); background = GalaxyColors.glassBox(a, 0xFF0A0F1C.toInt(), 0x1AFFFFFF, 8) } } }
        val swBtn = ProxyDialogViews.pill(a, "Limpiar Todo y Rotar Proxy", 0xFF450A0A.toInt(), -1, 0xFF991B1B.toInt(), 11f).apply { layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = d(8) }; setPadding(d(12), d(10), d(12), d(10)); setOnClickListener { dlg.dismiss(); onSwallow() } }
        listOf(top, sub, b1, b2, b3, extBtn, uaRow, dRow, lv, swBtn).forEach { root.addView(it) }
        dlg.setContentView(root); dlg.window?.setLayout((a.resources.displayMetrics.widthPixels * 0.94).toInt(), -2); dlg.show()
    }
}
