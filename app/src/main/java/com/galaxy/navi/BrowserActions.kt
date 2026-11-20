package com.galaxy.navi

import android.app.Activity
import android.graphics.Color
import android.view.View
import android.widget.Toast
import kotlinx.coroutines.*
import org.mozilla.geckoview.*

data class BrowserState(
    var shields: Boolean = true, var darkWeb: Boolean = false, var blackHole: Boolean = false,
    var uaMode: Int = 0, var autoRotate: Boolean = false,
    var rotateJob: Job? = null, var activeProxy: ProxyNode? = null, var workingProxies: List<ProxyNode> = emptyList()
)

object BrowserActions {
    fun openControls(a: Activity, rt: GeckoRuntime, ui: UiRefs, st: BrowserState, tabs: List<BrowserTab>, curUrl: () -> String, reloadCur: () -> Unit, openUrl: (String) -> Unit, onSwallow: () -> Unit) {
        ControlCenterDialog.show(a, st.shields, st.darkWeb, st.blackHole, st.uaMode,
            { s -> st.shields = s; tabs.forEach { it.session.settings.useTrackingProtection = s }; ui.shieldBtn.background = GalaxyColors.glassBox(a, if (s) 0x1AFFFFFF else 0x0DFFFFFF, if (s) 0x66FFFFFF else Color.GRAY, 20) },
            { dk -> st.darkWeb = dk; DeviceCamouflage.applyDark(rt, dk) },
            { bh -> st.blackHole = bh; ui.shieldBtn.setImageDrawable(GalaxyIcons.draw(a, if (bh) "hole" else "shield", -1, 20)); ui.home.subtitleTv.text = if (bh) "Modo Agujero Negro • Sin rastros" else "Navegación privada • Proxys & Extensiones" },
            { m -> st.uaMode = m; tabs.forEach { DeviceCamouflage.applyMode(it.session, m) }; if (curUrl() != "galaxy://home") reloadCur() },
            openUrl, onSwallow)
    }

    fun swallow(a: Activity, rt: GeckoRuntime, st: BrowserState, closeAll: () -> Unit, rot: Boolean, switchNext: (Boolean) -> Unit) {
        closeAll(); rt.storageController.clearData(StorageController.ClearFlags.SITE_DATA); HistoryManager.clear(a)
        if (rot && st.activeProxy != null && st.workingProxies.size > 1) switchNext(false)
        Toast.makeText(a, "Rastros eliminados", Toast.LENGTH_SHORT).show()
    }

    fun updateProxyUI(a: Activity, ui: UiRefs, st: BrowserState, n: ProxyNode?) {
        st.activeProxy = n
        if (n != null) { ui.proxyBtn.text = "ON"; ui.proxyBtn.setTextColor(Color.BLACK); ui.proxyBtn.background = GalaxyColors.glassBox(a, -1, -1, 14); ui.home.proxyTv.text = "${n.latencyMs}ms"; ui.home.exitIpTv.text = "Proxy: ${n.address} • Salida: ${n.exitIp}"; ui.home.exitIpTv.visibility = View.VISIBLE }
        else { ui.proxyBtn.text = "PROXY"; ui.proxyBtn.setTextColor(-1); ui.proxyBtn.background = GalaxyColors.glassBox(a, 0xFF141B2D.toInt(), 0x66FFFFFF, 14); ui.home.proxyTv.text = "Directo"; ui.home.exitIpTv.visibility = View.GONE }
    }
}
