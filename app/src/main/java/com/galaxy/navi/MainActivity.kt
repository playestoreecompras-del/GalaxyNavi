package com.galaxy.navi

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.*
import kotlinx.coroutines.*
import org.mozilla.geckoview.GeckoRuntime
import java.util.concurrent.atomic.AtomicInteger

class MainActivity : Activity() {
    private val sc = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var ui: UiRefs; private lateinit var rt: GeckoRuntime
    private val tabs = mutableListOf<BrowserTab>(); private var actId = 0; private var nextId = 1
    private val st = BrowserState(); private val blk = AtomicInteger(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState); AdBlocker.init(this)
        val p = getSharedPreferences("galaxy_crash", 0); val err = p.getString("last_error", null)
        val def = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { t, e -> p.edit().putString("last_error", e.stackTraceToString()).commit(); def?.uncaughtException(t, e) }
        if (err != null) { setContentView(TextView(this).apply { text = err; setTextColor(-1); setBackgroundColor(Color.BLACK); setPadding(30, 80, 30, 30) }); p.edit().remove("last_error").commit(); return }
        window.statusBarColor = Color.BLACK; window.navigationBarColor = Color.BLACK; rt = GeckoBoot.runtime(this)
        ui = BrowserUiSetup.build(this, { cur().url }, { cur().canBack }, { cur().canFwd }, { cur().session.goBack() }, { cur().session.goForward() },
            { goHome() }, { openTabs() }, { ExtensionsStore.show(this) { nav(it) } }, { HistoryManager.showDialog(this) { nav(it) } },
            { cur().session.reload() }, { swallow(false) }, { nav(it) }, { openControls() }, { openRadar(it) }, { switchNext(true) },
            { ProxyManager.clearProxy { BrowserActions.updateProxyUI(this, ui, st, null); ui.errorBanner.visibility = View.GONE; cur().session.reload() } })
        createTab()
        handleIncomingIntent(intent)
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(it: Intent?) {
        val u = it?.dataString ?: return
        if (GeckoTabNav.isNflxAppUrl(u)) {
            GeckoTabNav.launchNflx(this, u)
        } else if (u.startsWith("http://") || u.startsWith("https://")) {
            nav(u)
        }
    }

    private fun cur() = tabs.find { it.id == actId } ?: tabs.first()
    private fun createTab() = GeckoBoot.newTab(this, rt, ui, st, blk, tabs, nextId++, { actId }, { nav(it) }) { showTab(it) }
    private fun showTab(tb: BrowserTab) = GeckoBoot.showTab(ui, tabs, tb) { actId = it }
    private fun closeTab(tb: BrowserTab) { tabs.remove(tb); ui.centerBox.removeView(tb.geckoView); tb.session.close(); if (tabs.isEmpty()) createTab() else if (tb.id == actId) showTab(tabs.last()) else ui.tabCountBtn.text = "${tabs.size}" }
    private fun closeAll() { tabs.forEach { ui.centerBox.removeView(it.geckoView); it.session.close() }; tabs.clear(); createTab() }
    private fun openTabs() = TabSnap.capture(cur()) { runOnUiThread { TabsDialog.show(this, tabs, actId, { showTab(it) }, { createTab() }, { closeTab(it) }, { closeAll() }) } }
    private fun openControls() = BrowserActions.openControls(this, rt, ui, st, tabs, { cur().url }, { cur().session.reload() }, { nav(it) }, { swallow(true) })
    private fun swallow(rot: Boolean) = BrowserActions.swallow(this, rt, st, { closeAll() }, rot) { switchNext(it) }
    private fun nav(raw: String) = NavHelper.go(this, sc, ui, st, cur(), raw, { goHome() }, { showTab(it) })
    private fun goHome() { cur().url = "galaxy://home"; cur().title = "Inicio Galaxia"; showTab(cur()) }
    private fun switchNext(rel: Boolean) = ProxyRadarCtrl.switchNext(this, ui, st, { cur() }, rel) { openRadar(it) }
    private fun openRadar(auto: Boolean) = ProxyRadarCtrl.open(this, sc, ui, st, { cur() }, auto)

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(req: Int, res: Int, data: Intent?) {
        super.onActivityResult(req, res, data)
        LocalExtInstaller.onResult(this, req, res, data) { ok, msg -> Toast.makeText(this, msg, Toast.LENGTH_LONG).show(); if (ok) ExtensionsStore.show(this) { nav(it) } }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() { val t = cur(); if (t.url != "galaxy://home") { if (t.canBack) t.session.goBack() else goHome() } else super.onBackPressed() }
    override fun onDestroy() { super.onDestroy(); sc.cancel() }
}
