package com.galaxy.navi

import android.app.Activity
import android.graphics.Color
import android.view.View
import android.widget.*
import kotlinx.coroutines.*

object ProxyDialog {
    fun show(a: Activity, sc: CoroutineScope, cur: ProxyNode?, work: List<ProxyNode>, autoStart: Boolean, autoRot: Boolean, onRot: (Boolean) -> Unit, onWork: (List<ProxyNode>) -> Unit, onApply: (ProxyNode?) -> Unit) {
        var list = work; var vip = false; var act = cur; var scan = false; var rot = autoRot
        val r = ProxyDialogViews.build(a, act, rot)
        fun items() = if (vip) ProxyManager.getVipProxies(a) else list
        fun tabs() {
            r.radarTab.background = GalaxyColors.glassBox(a, if (!vip) -1 else 0xFF0F172A.toInt(), 0x33FFFFFF, 10); r.radarTab.setTextColor(if (!vip) Color.BLACK else -1)
            r.vipTab.background = GalaxyColors.glassBox(a, if (vip) -1 else 0xFF0F172A.toInt(), 0x33FFFFFF, 10); r.vipTab.setTextColor(if (vip) Color.BLACK else -1); r.vipTab.text = "Favoritos (${ProxyManager.getVipProxies(a).size})"
        }
        tabs(); lateinit var ad: BaseAdapter
        fun applyNode(n: ProxyNode) = ProxyManager.applyProxy(n) { ok, msg -> if (ok) { act = n; r.disconnectBtn.visibility = View.VISIBLE; r.statusTv.text = "Conectado: ${n.address}"; ad.notifyDataSetChanged(); onApply(n) } else Toast.makeText(a, msg, Toast.LENGTH_LONG).show() }
        ad = ProxyListAdapter.make(a, { items() }, { act }, { tabs() }, { applyNode(it) }); r.listView.adapter = ad
        fun runScan(auto: Boolean) {
            if (scan) return; scan = true; vip = false; tabs(); val t = r.countryEt.text.toString().trim()
            val c = if (t.isNotEmpty()) ProxyManager.resolveCountryCode(t) else r.countries[r.spinner.selectedItemPosition].second
            ProxyScanner.scan(sc, r, c, auto, onWork, { list = it; ad.notifyDataSetChanged() }, { applyNode(it) }) { scan = false }
        }
        r.radarTab.setOnClickListener { vip = false; tabs(); ad.notifyDataSetChanged() }; r.vipTab.setOnClickListener { vip = true; tabs(); ad.notifyDataSetChanged() }
        r.rotateBtn.setOnClickListener { rot = !rot; onRot(rot); r.rotateBtn.text = "Auto-rotar (3m): ${if (rot) "ON" else "OFF"}"; r.rotateBtn.background = GalaxyColors.glassBox(a, if (rot) -1 else 0xFF0D1322.toInt(), 0x33FFFFFF, 10); r.rotateBtn.setTextColor(if (rot) Color.BLACK else -1) }
        r.autoBtn.setOnClickListener { runScan(true) }; r.scanBtn.setOnClickListener { runScan(false) }
        r.disconnectBtn.setOnClickListener { ProxyManager.clearProxy { act = null; r.disconnectBtn.visibility = View.GONE; r.statusTv.text = "Directo"; ad.notifyDataSetChanged(); onApply(null) } }
        r.manualBtn.setOnClickListener {
            val ps = r.manualEt.text.toString().trim().split(":"); val pt = ps.getOrNull(1)?.toIntOrNull()
            if ((ps.size == 2 || ps.size == 4) && pt != null) sc.launch {
                r.statusTv.text = "Probando ${ps[0]}:$pt..."
                val res = ProxyManager.testSingleProxy(ProxyNode(ps[0], pt, user = ps.getOrNull(2) ?: "", pass = ps.getOrNull(3) ?: ""))
                if (res.isWorking) { list = (listOf(res) + list).distinctBy { it.address }; onWork(list); ad.notifyDataSetChanged(); applyNode(res); r.manualEt.setText("") } else r.statusTv.text = "Sin respuesta HTTPS."
            }
        }
        r.dlg.show(); if (autoStart) runScan(true)
    }
}
