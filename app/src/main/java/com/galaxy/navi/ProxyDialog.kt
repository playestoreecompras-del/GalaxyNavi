package com.galaxy.navi

import android.app.Activity
import android.graphics.Color
import android.text.TextUtils
import android.view.*
import android.widget.*
import kotlinx.coroutines.*

object ProxyDialog {
    fun show(
        a: Activity, sc: CoroutineScope, cur: ProxyNode?, work: List<ProxyNode>,
        autoStart: Boolean, autoRot: Boolean, onRot: (Boolean) -> Unit,
        onWork: (List<ProxyNode>) -> Unit, onApply: (ProxyNode?) -> Unit
    ) {
        val d = { v: Int -> GalaxyColors.dp(a, v) }
        var list = work; var vip = false; var act = cur; var scan = false; var rot = autoRot
        val r = ProxyDialogViews.build(a, act, rot)

        fun items() = if (vip) ProxyManager.getVipProxies(a) else list
        fun tabs() {
            r.radarTab.background = GalaxyColors.glassBox(a, if (!vip) -1 else 0xFF0F172A.toInt(), 0x33FFFFFF, 10)
            r.radarTab.setTextColor(if (!vip) Color.BLACK else -1)
            r.vipTab.background = GalaxyColors.glassBox(a, if (vip) -1 else 0xFF0F172A.toInt(), 0x33FFFFFF, 10)
            r.vipTab.setTextColor(if (vip) Color.BLACK else -1); r.vipTab.text = "Favoritos (${ProxyManager.getVipProxies(a).size})"
        }
        tabs()

        lateinit var ad: BaseAdapter
        fun applyNode(n: ProxyNode) {
            ProxyManager.applyProxy(n) { ok, msg ->
                if (ok) { act = n; r.disconnectBtn.text = "Desconectar (${n.address})"; r.disconnectBtn.visibility = View.VISIBLE; r.statusTv.text = "Conectado: ${n.address} (${n.exitIp})"; ad.notifyDataSetChanged(); onApply(n); Toast.makeText(a, "Conectado: ${n.address}", Toast.LENGTH_SHORT).show() }
                else Toast.makeText(a, msg, Toast.LENGTH_LONG).show()
            }
        }

        ad = object : BaseAdapter() {
            override fun getCount() = items().size; override fun getItem(p: Int) = items()[p]; override fun getItemId(p: Int) = p.toLong()
            override fun getView(p: Int, cv: View?, g: ViewGroup?): View {
                val n = items()[p]; val sel = act?.address == n.address; val iv = ProxyManager.isVip(a, n)
                val row = LinearLayout(a).apply { orientation = 0; gravity = 16; setPadding(d(12), d(9), d(10), d(9)); background = GalaxyColors.glassBox(a, if (sel) 0x1AFFFFFF else 0xFF0D1322.toInt(), if (sel) -1 else 0x22FFFFFF, 12); setOnClickListener { applyNode(n) } }
                row.addView(TextView(a).apply { text = "${n.address}  •  ${n.latencyMs}ms\nSalida: ${n.exitIp}"; setTextColor(-1); textSize = 12f; ellipsize = TextUtils.TruncateAt.END; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
                row.addView(ProxyDialogViews.pill(a, if (iv) "VIP" else "+VIP", if (iv) -1 else 0xFF141B2D.toInt(), if (iv) Color.BLACK else GalaxyColors.TEXT_SECONDARY, sz = 10f).apply {
                    setPadding(d(10), d(5), d(10), d(5)); setOnClickListener { ProxyManager.toggleVip(a, n); tabs(); notifyDataSetChanged() }
                })
                return row
            }
        }
        r.listView.adapter = ad

        fun startScan(auto: Boolean) {
            if (scan) return; vip = false; tabs()
            val typed = r.countryEt.text.toString().trim()
            val code = if (typed.isNotEmpty()) ProxyManager.resolveCountryCode(typed) else r.countries[r.spinner.selectedItemPosition].second
            sc.launch {
                scan = true; r.autoBtn.isEnabled = false; r.scanBtn.isEnabled = false; list = emptyList(); onWork(list); ad.notifyDataSetChanged()
                r.statusTv.text = "Buscando (${if (code == "all") "Global" else code})..."
                val cands = ProxyManager.fetchCandidates(100, code)
                if (cands.isEmpty()) { r.statusTv.text = "Sin proxys para $code."; scan = false; r.autoBtn.isEnabled = true; r.scanBtn.isEnabled = true; return@launch }
                val live = mutableListOf<ProxyNode>()
                val sorted = ProxyManager.testProxies(cands) { t, tot, n ->
                    if (n != null) { live.add(n); list = live.sortedBy { it.latencyMs }; onWork(list); ad.notifyDataSetChanged() }
                    r.statusTv.text = "Verificados $t/$tot ($code) • Activos: ${live.size}"
                }
                list = sorted; onWork(list); ad.notifyDataSetChanged()
                if (sorted.isEmpty()) { r.statusTv.text = "Sin respuesta en $code."; scan = false; r.autoBtn.isEnabled = true; r.scanBtn.isEnabled = true }
                else if (auto) { r.statusTv.text = "Probando proxy limpio..."; val b = ProxyManager.findCleanest(sorted) ?: sorted.first(); scan = false; r.autoBtn.isEnabled = true; r.scanBtn.isEnabled = true; applyNode(b) }
                else { r.statusTv.text = "${sorted.size} proxys activos ($code)"; scan = false; r.autoBtn.isEnabled = true; r.scanBtn.isEnabled = true }
            }
        }

        r.radarTab.setOnClickListener { vip = false; tabs(); ad.notifyDataSetChanged() }
        r.vipTab.setOnClickListener { vip = true; tabs(); ad.notifyDataSetChanged() }
        r.rotateBtn.setOnClickListener { rot = !rot; onRot(rot); r.rotateBtn.text = "Auto-rotación (3 min): ${if (rot) "ON" else "OFF"}"; r.rotateBtn.background = GalaxyColors.glassBox(a, if (rot) -1 else 0xFF0D1322.toInt(), 0x33FFFFFF, 10); r.rotateBtn.setTextColor(if (rot) Color.BLACK else -1) }
        r.autoBtn.setOnClickListener { startScan(true) }; r.scanBtn.setOnClickListener { startS
