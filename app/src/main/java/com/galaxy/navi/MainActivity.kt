package com.galaxy.navi

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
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

        ui = BrowserUiSetup.build(
            act = this,
            onH = { goHome() },
            onBookmark = { BookmarksManager.show(this, cur().title, cur().url) { nav(it) } },
            onExt = { ExtensionsStore.show(this) { nav(it) } },
            onT = { openTabs() },
            onMenu = {
                MenuActions.openMenu(
                    this, st, { cur() },
                    { openControls() },
                    { openRadar(false) },
                    { toggleIncognitoMode() },
                    { cur().session.reload() },
                    { nav(it) }
                )
            },
            onNav = { nav(it) },
            onReload = { cur().session.reload() },
            onCtrl = { openControls() },
            onRad = { openRadar(it) },
            onNext = { switchNext(true) },
            onDir = {
                ProxyManager.clearProxy {
                    BrowserActions.updateProxyUI(ui, st, null)
                    ui.errorBanner.visibility = View.GONE
                    cur().session.reload()
                }
            }
        )
        createTab(); intent?.dataString?.let { if (it.startsWith("http")) nav(it) }
    }

    private fun toggleIncognitoMode() {
        st.blackHole = !st.blackHole
        ThemeInverter.apply(this, ui.rootFrame, st.blackHole)
        ui.home.subtitleTv.text = if (st.blackHole) "Modo Incógnito • Sin historial ni rastros" else "Navegación privada • Proxys & Extensiones"
        Toast.makeText(this, if (st.blackHole) "Modo Incógnito Activado" else "Modo Normal", Toast.LENGTH_SHORT).show()
    }

    private fun cur() = tabs.find { it.id == actId } ?: tabs.first()
    private fun createTab() = TabFlow.make(this, rt, ui, st, blk, tabs, nextId++, { actId }, { nav(it) }) { showTab(it) }
    private fun showTab(tb: BrowserTab) = GeckoBoot.showTab(ui, tabs, tb) { actId = it }
    private fun closeTab(tb: BrowserTab) = TabFlow.close(this, tb, tabs, ui, { actId }, { createTab() }) { showTab(it) }
    private fun closeAll() = TabFlow.closeAll(tabs, ui) { createTab() }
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
        LocalExtInstaller.onResult(this, req, res, data) { ok, msg ->
            Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
            if (ok) ExtensionsStore.show(this) { nav(it) }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() { val t = cur(); if (t.url != "galaxy://home") { if (t.canBack) t.session.goBack() else goHome() } else super.onBackPressed() }
    override fun onDestroy() { super.onDestroy(); sc.cancel() }
}
