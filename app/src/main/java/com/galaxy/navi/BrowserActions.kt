package com.galaxy.navi

import android.app.Activity
import android.view.View
import android.widget.Toast
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.StorageController

object BrowserActions {
    fun openControls(
        a: Activity, rt: GeckoRuntime, ui: UiRefs, st: BrowserState,
        tabs: List<BrowserTab>, curUrl: () -> String, reloadCur: () -> Unit,
        openUrl: (String) -> Unit, onSwallow: () -> Unit
    ) {
        ControlCenterDialog.show(a, st.shields, st.darkWeb, st.blackHole, st.uaMode,
            { s -> st.shields = s; tabs.forEach { it.session.settings.useTrackingProtection = s } },
            { dk -> st.darkWeb = dk; DeviceCamouflage.applyDark(rt, dk) },
            { bh -> st.blackHole = bh; ui.home.subtitleTv.text = if (bh) "Modo Agujero Negro • Sin rastros" else "Navegación privada • Proxys & Extensiones" },
            { m -> st.uaMode = m; tabs.forEach { DeviceCamouflage.applyMode(it.session, m) }; if (curUrl() != "galaxy://home") reloadCur() },
            openUrl, onSwallow)
    }

    fun swallow(a: Activity, rt: GeckoRuntime, st: BrowserState, closeAll: () -> Unit, rot: Boolean, switchNext: (Boolean) -> Unit) {
        closeAll()
        rt.storageController.clearData(StorageController.ClearFlags.SITE_DATA)
        HistoryManager.clear(a)
        if (rot && st.activeProxy != null && st.workingProxies.size > 1) switchNext(false)
        Toast.makeText(a, "Rastros eliminados", Toast.LENGTH_SHORT).show()
    }

    fun updateProxyUI(ui: UiRefs, st: BrowserState, n: ProxyNode?) {
        st.activeProxy = n
        if (n != null) {
            ui.home.proxyTv.text = "${n.latencyMs}ms"
            ui.home.exitIpTv.text = "Proxy: ${n.address} • Salida: ${n.exitIp}"
            ui.home.exitIpTv.visibility = View.VISIBLE
        } else {
            ui.home.proxyTv.text = "Directo"
            ui.home.exitIpTv.visibility = View.GONE
        }
    }
}
