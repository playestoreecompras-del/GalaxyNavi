package com.galaxy.navi

import android.app.*
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.text.TextUtils
import android.view.*
import android.widget.*

object BookmarksManager {
    fun show(a: Activity, curTitle: String, curUrl: String, onOpen: (String) -> Unit) {
        val d = { v: Int -> GalaxyColors.dp(a, v) }
        var list = BookmarksStore.getAll(a)
        val dlg = Dialog(a).apply { requestWindowFeature(1); window?.setBackgroundDrawable(ColorDrawable(0)) }
        val root = LinearLayout(a).apply {
            orientation = 1; setPadding(d(16), d(16), d(16), d(16))
            background = GalaxyColors.glassBox(a, 0xF5060911.toInt(), 0x44FFFFFF, 20)
        }

        val top = LinearLayout(a).apply { orientation = 0; gravity = 16; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(10) } }
        top.addView(TextView(a).apply { text = "PÁGINAS GUARDADAS"; textSize = 14f; setTypeface(null, 1); setTextColor(-1); layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
        top.addView(ProxyDialogViews.pill(a, "Cerrar", 0xFF141B2D.toInt(), GalaxyColors.TEXT_SECONDARY, sz = 11f).apply { setOnClickListener { dlg.dismiss() } })

        val addBtn = ProxyDialogViews.pill(a, "Guardar página actual", -1, Color.BLACK, -1, 12f).apply {
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(8) }
            setPadding(d(12), d(10), d(12), d(10))
            visibility = if (curUrl != "galaxy://home" && curUrl.startsWith("http")) View.VISIBLE else View.GONE
        }

        val empty = TextView(a).apply {
            text = "No tienes páginas guardadas."; setTextColor(GalaxyColors.TEXT_SECONDARY); textSize = 12f
            gravity = Gravity.CENTER; setPadding(0, d(30), 0, d(30))
            visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }

        val lv = ListView(a).apply { divider = ColorDrawable(0); dividerHeight = d(6); layoutParams = LinearLayout.LayoutParams(-1, d(250)) }
        lateinit var ad: BaseAdapter
        ad = object : BaseAdapter() {
            override fun getCount() = list.size; override fun getItem(p: Int) = list[p]; override fun getItemId(p: Int) = p.toLong()
            override fun getView(p: Int, cv: View?, g: ViewGroup?): View {
                val item = list[p]
                val row = LinearLayout(a).apply {
                    orientation = 0; gravity = 16; setPadding(d(12), d(9), d(10), d(9))
                    background = GalaxyColors.glassBox(a, 0xFF0D1322.toInt(), 0x22FFFFFF, 12)
                    setOnClickListener { dlg.dismiss(); onOpen(item.url) }
                }
                val col = LinearLayout(a).apply { orientation = 1; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
                col.addView(TextView(a).apply { text = item.title; setTextColor(-1); textSize = 13f; setTypeface(null, 1); maxLines = 1; ellipsize = TextUtils.TruncateAt.END })
                col.addView(TextView(a).apply { text = item.url; setTextColor(GalaxyColors.TEXT_SECONDARY); textSize = 11f; maxLines = 1; ellipsize = TextUtils.TruncateAt.END })
                row.addView(col)
                row.addView(TextView(a).apply {
                    text = "×"; textSize = 18f; setTextColor(GalaxyColors.TEXT_SECONDARY); setPadding(d(10), d(2), d(6), d(2))
                    setOnClickListener {
                        BookmarksStore.remove(a, item.url)
                        list = BookmarksStore.getAll(a); ad.notifyDataSetChanged()
                        empty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                    }
                })
                return row
            }
        }
        lv.adapter = ad

        addBtn.setOnClickListener {
            BookmarksStore.add(a, curTitle, curUrl)
            list = BookmarksStore.getAll(a); ad.notifyDataSetChanged(); empty.visibility = View.GONE
            Toast.makeText(a, "Página guardada", Toast.LENGTH_SHORT).show()
        }

        root.addView(top); root.addView(addBtn); root.addView(empty); root.addView(lv)
        dlg.setContentView(root); dlg.window?.setLayout((a.resources.displayMetrics.widthPixels * 0.94).toInt(), -2); dlg.show()
    }
}
