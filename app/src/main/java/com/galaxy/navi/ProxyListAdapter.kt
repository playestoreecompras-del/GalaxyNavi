package com.galaxy.navi

import android.app.Activity
import android.graphics.Color
import android.text.TextUtils
import android.view.*
import android.widget.*

object ProxyListAdapter {
    fun make(a: Activity, items: () -> List<ProxyNode>, getAct: () -> ProxyNode?, onVip: () -> Unit, onPick: (ProxyNode) -> Unit): BaseAdapter {
        val d = { v: Int -> GalaxyColors.dp(a, v) }
        return object : BaseAdapter() {
            override fun getCount() = items().size; override fun getItem(p: Int) = items()[p]; override fun getItemId(p: Int) = p.toLong()
            override fun getView(p: Int, cv: View?, g: ViewGroup?): View {
                val n = items()[p]; val sel = getAct()?.address == n.address; val iv = ProxyManager.isVip(a, n)
                val row = LinearLayout(a).apply { orientation = 0; gravity = 16; setPadding(d(12), d(9), d(10), d(9)); background = GalaxyColors.glassBox(a, if (sel) 0x1AFFFFFF else 0xFF0D1322.toInt(), if (sel) -1 else 0x22FFFFFF, 12); setOnClickListener { onPick(n) } }
                val coInfo = if (n.country.isNotBlank()) "${n.country} • " else ""
                row.addView(TextView(a).apply { text = "${n.address} • ${n.latencyMs}ms\n${coInfo}Salida: ${n.exitIp}"; setTextColor(-1); textSize = 12f; ellipsize = TextUtils.TruncateAt.END; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
                row.addView(ProxyDialogViews.pill(a, if (iv) "VIP" else "+VIP", if (iv) -1 else 0xFF141B2D.toInt(), if (iv) Color.BLACK else GalaxyColors.TEXT_SECONDARY, sz = 10f).apply {
                    setPadding(d(10), d(5), d(10), d(5)); setOnClickListener { ProxyManager.toggleVip(a, n); onVip(); notifyDataSetChanged() }
                })
                return row
            }
        }
    }
}
