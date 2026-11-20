package com.galaxy.navi

import kotlinx.coroutines.*

object ProxyScanner {
    fun scan(sc: CoroutineScope, r: ProxyDlgRefs, code: String, auto: Boolean, onWork: (List<ProxyNode>) -> Unit, onList: (List<ProxyNode>) -> Unit, onApply: (ProxyNode) -> Unit, onDone: () -> Unit) {
        sc.launch {
            r.autoBtn.isEnabled = false; r.scanBtn.isEnabled = false; onList(emptyList()); onWork(emptyList())
            r.statusTv.text = "Buscando (${if (code == "all") "Global" else code})..."
            val cands = ProxyManager.fetchCandidates(100, code)
            if (cands.isEmpty()) { r.statusTv.text = "Sin proxys para $code."; r.autoBtn.isEnabled = true; r.scanBtn.isEnabled = true; onDone(); return@launch }
            val live = mutableListOf<ProxyNode>()
            val sorted = ProxyManager.testProxies(cands) { t, tot, n ->
                if (n != null) { live.add(n); val s = live.sortedBy { it.latencyMs }; onList(s); onWork(s) }
                r.statusTv.text = "Verificados $t/$tot ($code) • Activos: ${live.size}"
            }
            onList(sorted); onWork(sorted)
            if (sorted.isEmpty()) r.statusTv.text = "Sin respuesta en $code."
            else if (auto) { r.statusTv.text = "Probando proxy limpio..."; val b = ProxyManager.findCleanest(sorted) ?: sorted.first(); onApply(b) }
            else r.statusTv.text = "${sorted.size} proxys activos ($code)"
            r.autoBtn.isEnabled = true; r.scanBtn.isEnabled = true; onDone()
        }
    }
}
