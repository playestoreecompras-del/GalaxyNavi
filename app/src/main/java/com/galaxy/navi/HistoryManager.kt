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
    fun clear(c: Context) = HistoryStore.clear(c)

    fun showDialog(a: Activity, onSel: (String) -> Unit) {
        val d = { v: Int -> GalaxyColors.dp(a, v) }; var items = HistoryStore.getAll(a)
        val fmt = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
        val dlg = Dialog(a).apply { requestWindowFeature(1); window?.setBackgroundDrawable(ColorDrawable(0)) }
        val root = LinearLayout(a).apply { orientation = 1; setPadding(d(16), d(16), d(16), d(16)); background = GalaxyColors.glassBox(a, 0xF5060911.toInt(), 0x44FFFFFF, 20) }
        val top = LinearLayout(a).apply { orientation = 0; gravity = 16; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(10) } }
        top.addView(TextView(a).apply { text = "HISTORIAL"; textSize = 15f; setTypeface(null, 1); setTextColor(-1); layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
        val clr = ProxyDialogViews.pill(a, "Borrar", 0xFF450A0A.toInt(), -1, 0xFF991B1B.toInt(), 11f).apply { layoutParams = LinearLayout.LayoutParams(-2, -2).apply { rightMargin = d(6) } }
        top.addView(clr); top.addView(ProxyDialogViews.pill(a, "Cerrar", 0xFF141B2D.toInt(), GalaxyColors.TEXT_SECONDARY, sz = 11f).apply { setOnClickListener { dlg.dismiss() } })
        val lv = ListView(a).apply { divider = ColorDrawable(0); dividerHeight = d(6); layoutParams = LinearLayout.LayoutParams(-1, d(280)) }
        val ad = object : BaseAdapter() {
            override fun getCount() = items.size; override fun getItem(p: Int) = items[p]; override fun getItemId(p: Int) = p.toLong()
            override fun getView(p: Int, cv: View?, g: ViewGroup?) = TextView(a).apply {
                val e = items[p]; text = "${e.title}\n${e.url} (${fmt.format(Date(e.timestamp))})"; setTextColor(-1); textSize = 12f
                maxLines = 2; setPadding(d(12), d(9), d(12), d(9)); background = GalaxyColors.glassBox(a, 0xFF0D1322.toInt(), 0x22FFFFFF, 10)
                setOnClickListener { dlg.dismiss(); onSel(e.url) }
            }
        }
        lv.adapter = ad; clr.setOnClickListener { clear(a); items = emptyList(); ad.notifyDataSetChanged() }
        root.addView(top); root.addView(lv); dlg.setContentView(root); dlg.window?.setLayout((a.resources.displayMetrics.widthPixels * 0.94).toInt(), -2); dlg.show()
    }
}
