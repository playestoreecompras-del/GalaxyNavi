package com.galaxy.navi

import android.app.Activity
import android.view.View
import android.widget.Toast
import kotlinx.coroutines.*

object ProxyRadarCtrl {
    fun manageRot(
        a: Activity, sc: CoroutineScope, ui: UiRefs, st: BrowserState,
        cur: () -> BrowserTab, openRad: (Boolean) -> Unit
    ) {
        st.rotateJob?.cancel()
        if (!st.autoRotate) return
        st.rotateJob = sc.launch {
            while (isActive && st.autoRotate) {
                delay(180_000L)
                if (st.activeProxy != null && st.workingProxies.size > 1) {
                    switchNext(a, ui, st, cur, false, openRad)
                }
            }
        }
    }

    fun switchNext(
        a: Activity, ui: UiRefs, st: BrowserState,
        cur: () -> BrowserTab, rel: Boolean, openRad: (Boolean) -> Unit
    ) {
        if (st.workingProxies.size <= 1) {
            if (rel) openRad(false)
            return
        }
        val idx = st.workingProxies.indexOfFirst { it.address == st.activeProxy?.address }
        val nxt = st.workingProxies[(idx + 1) % st.workingProxies.size]
        ProxyManager.applyProxy(nxt) { ok, _ ->
            if (ok) {
                BrowserActions.updateProxyUI(ui, st, nxt)
                ui.errorBanner.visibility = View.GONE
                Toast.makeText(a, "Proxy: ${nxt.address}", Toast.LENGTH_SHORT).show()
                if (rel && cur().url != "galaxy://home") cur().session.reload()
            }
        }
    }

    fun open(
        a: Activity, sc: CoroutineScope, ui: UiRefs, st: BrowserState,
        cur: () -> BrowserTab, auto: Boolean
    ) {
        ProxyDialog.show(
            a, sc, st.activeProxy, st.workingProxies, auto, st.autoRotate,
            { st.autoRotate = it; manageRot(a, sc, ui, st, cur) { f -> open(a, sc, ui, st, cur, f) } },
            { st.workingProxies = it }
        ) { n ->
            BrowserActions.updateProxyUI(ui, st, n)
            if (n != null && cur().url != "galaxy://home") cur().session.reload()
        }
    }
}
