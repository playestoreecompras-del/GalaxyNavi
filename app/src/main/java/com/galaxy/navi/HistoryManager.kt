package com.galaxy.navi

import android.app.*
import android.content.Context
import android.graphics.drawable.ColorDrawable
import android.view.*
import android.widget.*
import java.text.SimpleDateFormat
import java.util.*

object HistoryManager {
    fun add(c: Context, t: String, u: String) = HistoryStore.add(c, t, u)
    fun clear(c: Context) = HistoryStore.clearRange(c, 0L)

    fun showDialog(a: Activity, onSel: (String) -> Unit) {
        val d = { v: Int -> GalaxyColors.dp(a, v) }
        var items = HistoryStore.getAll(a)
        val fmt = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
        val dlg = Dialog(a).apply { requestWindowFeature(1); window?.setBackgroundDrawable(ColorDrawable(0)) }
        val root = LinearLayout(a).apply {
            orientation = 1; setPadding(d(16), d(16), d(16), d(16))
            background = GalaxyColors.glassBox(a, 0xF5060911.toInt(), 0x44FFFFFF, 20)
        }

        val top = LinearLayout(a).apply { orientation = 0; gravity = 16; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(10) } }
        top.addView(TextView(a).apply { text = "HISTORIAL"; textSize = 15f; setTypeface(null, 1); setTextColor(-1); layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
        top.addView(ProxyDialogViews.pill(a, "Cerrar", 0xFF141B2D.toInt(), GalaxyColors.TEXT_SECONDARY, sz = 11f).apply { setOnClickListener { dlg.dismiss() } })

        val filterRow = LinearLayout(a).apply { orientation = 0; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(10) } }
        val lv = ListView(a).apply { divider = ColorDrawable(0); dividerHeight = d(6); layoutParams = LinearLayout.LayoutParams(-1, d(270)) }
        val ad = object : BaseAdapter() {
            override fun getCount() = items.size; override fun getItem(p: Int) = items[p]; override fun getItemId(p: Int) = p.toLong()
            override fun getView(p: Int, cv: View?, g: ViewGroup?) = TextView(a).apply {
                val e = items[p]
                text = "${e.title}\n${e.url}  •  ${fmt.format(Date(e.timestamp))}"; setTextColor(-1); textSize = 12f
                maxLines = 2; setPadding(d(12), d(8), d(12), d(8)); background = GalaxyColors.glassBox(a, 0xFF0D1322.toInt(), 0x22FFFFFF, 10)
                setOnClickListener { dlg.dismiss(); onSel(e.url) }
            }
        }
        lv.adapter = ad

        fun addFilterBtn(txt: String, ms: Long) {
            filterRow.addView(ProxyDialogViews.pill(a, txt, 0xFF1E293B.toInt(), -1, 0x33FFFFFF, 10f).apply {
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { rightMargin = d(4) }
                setPadding(d(4), d(6), d(4), d(6))
                setOnClickListener {
                    HistoryStore.clearRange(a, ms)
                    items = HistoryStore.getAll(a)
                    ad.notifyDataSetChanged()
                    Toast.makeText(a, "Historial eliminado", Toast.LENGTH_SHORT).show()
                }
            })
        }

        addFilterBtn("15 min", 15 * 60 * 1000L)
        addFilterBtn("1 hora", 60 * 60 * 1000L)
        addFilterBtn("7 horas", 7 * 60 * 60 * 1000L)
        addFilterBtn("Todo", 0L)

        root.addView(top)
        root.addView(filterRow)
        root.addView(lv)
        dlg.setContentView(root)
        dlg.window?.setLayout((a.resources.displayMetrics.widthPixels * 0.94).toInt(), -2)
        dlg.show()
    }
}
