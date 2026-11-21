package com.galaxy.navi

import android.app.*
import android.graphics.Color
import android.text.TextUtils
import android.view.*
import android.widget.*

object ExtListAdapter {
    fun make(a: Activity, dlg: Dialog, getCat: () -> List<StoreExt>, onSt: (String) -> Unit): BaseAdapter {
        val d = { v: Int -> GalaxyColors.dp(a, v) }; val dk = 0xFF0D1322.toInt()
        lateinit var ad: BaseAdapter
        ad = object : BaseAdapter() {
            override fun getCount() = GeckoExtManager.installed.size + getCat().size
            override fun getItem(p: Int) = p; override fun getItemId(p: Int) = p.toLong()
            override fun getView(p: Int, cv: View?, g: ViewGroup?): View {
                val ic = GeckoExtManager.installed.size
                val row = LinearLayout(a).apply { orientation = 0; gravity = 16; setPadding(d(10), d(9), d(10), d(9)); background = GalaxyColors.glassBox(a, if (p < ic) 0x1AFFFFFF else dk, if (p < ic) -1 else 0x22FFFFFF, 12) }
                val ico = ImageView(a).apply { setImageDrawable(GalaxyIcons.draw(a, "ext", 0x88FFFFFF.toInt(), 20)); scaleType = ImageView.ScaleType.FIT_CENTER; layoutParams = LinearLayout.LayoutParams(d(34), d(34)).apply { rightMargin = d(10) } }
                row.addView(ico)
                if (p < ic) {
                    val ext = GeckoExtManager.installed[p]; ExtIconLoader.loadLocal(ico, ext)
                    val openFn = {
                        dlg.dismiss()
                        val url = GeckoExtManager.getExtensionUrl(ext)
                        if (url.isNotBlank()) {
                            val r = GeckoBoot.rt
                            if (r != null) GeckoExtPopup.openUrl(a, r, ext.metaData.name ?: "Cookie-Editor", url)
                        } else {
                            Toast.makeText(a, "Esta extensión actúa en segundo plano", Toast.LENGTH_SHORT).show()
                        }
                    }
                    row.setOnClickListener { openFn() }
                    row.addView(TextView(a).apply { text = ext.metaData.name ?: ext.id; setTextColor(-1); textSize = 13f; setTypeface(null, 1); maxLines = 1; ellipsize = TextUtils.TruncateAt.END; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
                    row.addView(ProxyDialogViews.pill(a, "Abrir", -1, Color.BLACK, -1, 10f).apply { layoutParams = LinearLayout.LayoutParams(-2, -2).apply { rightMargin = d(4) }; setPadding(d(10), d(6), d(10), d(6)); setOnClickListener { openFn() } })
                    row.addView(ProxyDialogViews.pill(a, "×", 0xFF450A0A.toInt(), -1, 0xFF991B1B.toInt(), 12f).apply { setPadding(d(10), d(4), d(10), d(4)); setOnClickListener { GeckoExtManager.uninstall(ext) { onSt("Instaladas: ${GeckoExtManager.installed.size}"); ad.notifyDataSetChanged() } } })
                } else {
                    val item = getCat()[p - ic]; ExtIconLoader.loadRemote(ico, item.slug, item.icon)
                    val instFn = { onSt("Instalando ${item.name}..."); GeckoExtManager.install(item.xpi.ifBlank { item.slug }) { ok, m -> onSt(if (ok) "Instalada: $m" else m); ad.notifyDataSetChanged() } }
                    row.setOnClickListener { instFn() }
                    val col = LinearLayout(a).apply { orientation = 1; layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { rightMargin = d(8) } }
                    col.addView(TextView(a).apply { text = item.name; setTextColor(-1); textSize = 13f; setTypeface(null, 1); maxLines = 1; ellipsize = TextUtils.TruncateAt.END })
                    col.addView(TextView(a).apply { text = item.desc; setTextColor(GalaxyColors.TEXT_SECONDARY); textSize = 11f; maxLines = 2; ellipsize = TextUtils.TruncateAt.END })
                    row.addView(col)
                    row.addView(ProxyDialogViews.pill(a, "INSTALAR", 0xFF1E293B.toInt(), -1, sz = 10f).apply { setPadding(d(10), d(6), d(10), d(6)); setOnClickListener { instFn() } })
                }
                return row
            }
        }
        return ad
    }
}
