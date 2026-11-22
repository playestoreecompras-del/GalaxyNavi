package com.galaxy.navi

import android.app.Activity
import android.view.View
import android.widget.FrameLayout
import org.mozilla.geckoview.*
import java.io.File
import java.util.concurrent.atomic.AtomicInteger

object GeckoBoot {
    var rt: GeckoRuntime? = null

    fun runtime(a: Activity): GeckoRuntime {
        rt?.let { GeckoExtManager.init(a, it); return it }
        val cfg = File(a.filesDir, "gecko-cfg.yaml").apply {
            writeText("env:\n  MOZ_REQUIRE_SIGNING: \"0\"\nprefs:\n  xpinstall.signatures.required: false\n  extensions.experiments.enabled: true\n")
        }
        val cb = ContentBlocking.Settings.Builder()
            .antiTracking(ContentBlocking.AntiTracking.DEFAULT or ContentBlocking.AntiTracking.STP)
            .safeBrowsing(ContentBlocking.SafeBrowsing.DEFAULT)
            .cookieBehavior(ContentBlocking.CookieBehavior.ACCEPT_NON_TRACKERS).build()
        val s = GeckoRuntimeSettings.Builder()
            .configFilePath(cfg.absolutePath)
            .contentBlocking(cb)
            .javaScriptEnabled(true).build()
        return GeckoRuntime.create(a.applicationContext, s).also {
            rt = it; ProxyManager.attachRuntime(it); GeckoExtManager.init(a, it)
        }
    }

    fun newTab(a: Activity, rt: GeckoRuntime, ui: UiRefs, st: BrowserState, blk: AtomicInteger, tabs: MutableList<BrowserTab>, id: Int, getAct: () -> Int, nav: (String) -> Unit, onShow: (BrowserTab) -> Unit) {
        val tb = GeckoTabFactory.create(a, rt, id, ui, blk, { it == getAct() },
            { tid, t, u -> tabs.find { it.id == tid }?.let { x -> if (t != null) x.title = t; if (u != null && x.url != "galaxy://home") x.url = u } },
            { tid, b, f -> tabs.find { it.id == tid }?.let { x -> if (b != null) x.canBack = b; if (f != null) x.canFwd = f } },
            { st.shields }, { st.blackHole }, { st.activeProxy != null }, nav)
        if (st.uaMode != 0) DeviceCamouflage.applyMode(tb.session, st.uaMode)
        ui.centerBox.addView(tb.geckoView, 0, FrameLayout.LayoutParams(-1, -1)); tabs.add(tb); onShow(tb)
    }

    fun showTab(ui: UiRefs, tabs: List<BrowserTab>, tb: BrowserTab, setAct: (Int) -> Unit) {
        setAct(tb.id); ui.tabCountBtn.text = "${tabs.size}"
        val r = rt
        tabs.forEach {
            val isTarget = it.id == tb.id
            it.session.setActive(isTarget)
            if (isTarget && r != null) r.webExtensionController.setTabActive(it.session, true)
            it.geckoView.visibility = View.GONE
        }
        ui.errorBanner.visibility = View.GONE; ui.progressBar.visibility = View.GONE
        if (tb.url == "galaxy://home") {
            ui.topBar.visibility = View.GONE
            ui.home.root.visibility = View.VISIBLE
            ui.urlInput.setText("")
        } else {
            ui.topBar.visibility = View.VISIBLE
            ui.home.root.visibility = View.GONE
            tb.geckoView.visibility = View.VISIBLE
            ui.urlInput.setText(tb.url)
        }
    }
}
