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
        val d = { v: Int -> GalaxyColors.dp(a, v) }
        var sh = shOn; var dkV = dkOn; var bh = bhOn; var ua = uaMode
        val dlg = Dialog(a).apply { requestWindowFeature(1); window?.setBackgroundDrawable(ColorDrawable(0)) }
        val root = LinearLayout(a).apply {
            orientation = 1; setPadding(d(16), d(16), d(16), d(16))
            background = GalaxyColors.box(a, Color.parseColor("#060A14"), Color.parseColor("#00F0FF"), 22, 1)
        }
        val top = LinearLayout(a).apply { orientation = 0; gravity = 16 }
        top.addView(ImageView(a).apply {
            setImageDrawable(GalaxyIcons.draw(a, "shield", Color.parseColor("#00F0FF"), 20))
            layoutParams = LinearLayout.LayoutParams(d(24), d(24)).apply { rightMargin = d(8) }
        })
        top.addView(TextView(a).apply {
            text = "ESCUDO LUMEN"; textSize = 15f; setTypeface(null, 1); letterSpacing = 0.08f
            setTextColor(Color.WHITE); layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        })
        top.addView(ProxyDialogViews.pill(a, "Cerrar", Color.parseColor("#0F172A"), GalaxyColors.MUTED, sz = 11f).apply {
            setPadding(d(12), d(6), d(12), d(6)); setOnClickListener { dlg.dismiss() }
        })
        val sub = TextView(a).apply {
            text = "Rastreadores bloqueados: ${AdBlocker.cleanedParamsCount}  •  Reglas: ${AdBlocker.getCustomCount()}"
            textSize = 11f; setTextColor(Color.parseColor("#38BDF8")); setPadding(0, d(4), 0, d(8))
        }

        fun tBtn(lbl: String, s: Boolean, fn: (TextView) -> Unit) = TextView(a).apply {
            text = "$lbl: ${if (s) "ACTIVO" else "APAGADO"}"; textSize = 11f; setTypeface(null, 1)
            setTextColor(if (s) Color.BLACK else Color.WHITE); gravity = Gravity.CENTER
            background = GalaxyColors.box(a, if (s) Color.parseColor("#00F0FF") else Color.parseColor("#0B132B"), Color.parseColor("#1E3A8A"), 12)
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(6) }; setPadding(d(12), d(9), d(12), d(9))
            setOnClickListener { fn(this) }
        }
        fun stBtn(b: TextView, lbl: String, s: Boolean) {
            b.text = "$lbl: ${if (s) "ACTIVO" else "APAGADO"}"; b.setTextColor(if (s) Color.BLACK else Color.WHITE)
            b.background = GalaxyColors.box(a, if (s) Color.parseColor("#00F0FF") else Color.parseColor("#0B132B"), Color.parseColor("#1E3A8A"), 12)
        }
        val b1 = tBtn("Protección Anti-Rastreo", sh) { sh = !sh; onSh(sh); stBtn(it, "Protección Anti-Rastreo", sh) }
        val b2 = tBtn("Modo Oscuro Web", dkV) { dkV = !dkV; onDk(dkV); stBtn(it, "Modo Oscuro Web", dkV) }
        val b3 = tBtn("Modo Incógnito", bh) { bh = !bh; onBh(bh); stBtn(it, "Modo Incógnito", bh) }

        val uaRow = LinearLayout(a).apply { orientation = 0; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = d(2); bottomMargin = d(8) } }
        val uaBs = mutableListOf<TextView>()
        fun stUa() = uaBs.forEachIndexed { i, b ->
            b.setTextColor(if (i == ua) Color.BLACK else Color.WHITE)
            b.background = GalaxyColors.box(a, if (i == ua) Color.WHITE else Color.parseColor("#0B132B"), Color.parseColor("#1E3A8A"), 10)
        }
        listOf("Android", "iPhone", "Computadora").forEachIndexed { i, n ->
            val b = TextView(a).apply {
                text = n; textSize = 11f; setTypeface(null, 1); setTextColor(Color.WHITE); gravity = Gravity.CENTER
                background = GalaxyColors.box(a, Color.parseColor("#0B132B"), Color.parseColor("#1E3A8A"), 10)
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { if (i < 2) rightMargin = d(6) }
                setPadding(d(8), d(8), d(8), d(8)); setOnClickListener { ua = i; stUa(); onUa(i) }
            }
            uaBs.add(b); uaRow.addView(b)
        }; stUa()

        val dRow = LinearLayout(a).apply { orientation = 0; gravity = 16; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(6) } }
        val dEt = EditText(a).apply { hint = "Bloquear dominio"; setHintTextColor(GalaxyColors.MUTED); setTextColor(Color.WHITE); textSize = 11f; isSingleLine = true; setPadding(d(10), d(8), d(10), d(8)); background = GalaxyColors.box(a, Color.parseColor("#0B132B"), Color.parseColor("#1E3A8A"), 10); layoutParams = LinearLayout.LayoutParams(0, d(36), 1f).apply { rightMargin = d(6) } }
        val dBtn = ProxyDialogViews.pill(a, "Bloquear", Color.parseColor("#0284C7"), Color.WHITE, sz = 11f).apply { setPadding(d(12), d(8), d(12), d(8)) }
        dRow.addView(dEt); dRow.addView(dBtn)
        dBtn.setOnClickListener { if (AdBlocker.addCustomDomain(a, dEt.text.toString())) { Toast.makeText(a, "Bloqueado", Toast.LENGTH_SHORT).show(); dEt.setText("") } }

        val logs = AdBlocker.getRecentLogs().ifEmpty { listOf("Sin amenazas interceptadas.") }
        val lv = ListView(a).apply {
            divider = ColorDrawable(0); dividerHeight = d(4); layoutParams = LinearLayout.LayoutParams(-1, d(80)); adapter = object : BaseAdapter() { override fun getCount() = logs.size; override fun getItem(p: Int) = logs[p]; override fun getItemId(p: Int) = p.toLong(); override fun getView(p: Int, cv: View?, g: ViewGroup?) = TextView(a).apply { text = logs[p]; setTextColor(Color.parseColor("#94A3B8")); textSize = 11f; maxLines = 1; ellipsize = TextUtils.TruncateAt.END; setPadding(d(10), d(5), d(10), d(5)); background = GalaxyColors.box(a, Color.parseColor("#030712"), Color.parseColor("#1E293B"), 8) } }
        }
        val swBtn = ProxyDialogViews.pill(a, "Limpiar Datos de Navegación", Color.parseColor("#7F1D1D"), Color.WHITE, 0xFF991B1B.toInt(), 11f).apply {
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = d(8) }; setPadding(d(12), d(10), d(12), d(10)); setOnClickListener { dlg.dismiss(); onSwallow() }
        }
        listOf(top, sub, b1, b2, b3, uaRow, dRow, lv, swBtn).forEach { root.addView(it) }
        dlg.setContentView(root); dlg.window?.setLayout((a.resources.displayMetrics.widthPixels * 0.94).toInt(), -2); dlg.show()
    }
}
