package com.galaxy.navi

import android.app.Activity
import android.app.DownloadManager
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import kotlinx.coroutines.*
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.StorageController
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
        rt = GeckoBoot.runtime(this)

        ui = BrowserUiSetup.build(
            act = this,
            onH = { goHome() },
            onBookmark = { BookmarksManager.show(this, cur().title, cur().url) { nav(it) } },
            onExt = { ExtensionsStore.show(this) { nav(it) } },
            onT = { openTabs() },
            onMenu = { openMainMenu() },
            onNav = { nav(it) },
            onReload = { cur().session.reload() },
            onCtrl = { openControls() }
        )
        applyTheme()
        createTab(); intent?.dataString?.let { if (it.startsWith("http")) nav(it) }
    }

    private fun openMainMenu() {
        GalaxyMenuDialog.show(
            a = this,
            incognitoOn = GalaxyColors.isIncognito,
            pcWinOn = st.uaMode == 2,
            onToggleIncognito = { toggleIncognito() },
            onClearAll = { zapAll() },
            onExtensions = { ExtensionsStore.show(this) { nav(it) } },
            onBookmarks = { BookmarksManager.show(this, cur().title, cur().url) { nav(it) } },
            onHistory = { HistoryManager.showDialog(this) { nav(it) } },
            onDownloads = { try { startActivity(Intent(DownloadManager.ACTION_VIEW_DOWNLOADS)) } catch (_: Exception) {} },
            onTogglePcWin = { togglePcWin() },
            onShield = { openControls() }
        )
    }

    private fun toggleIncognito() {
        GalaxyColors.isIncognito = !GalaxyColors.isIncognito
        st.blackHole = GalaxyColors.isIncognito
        applyTheme()
        Toast.makeText(this, if (GalaxyColors.isIncognito) "Modo Incógnito: Azul y Negro" else "Modo Normal: Azul y Blanco", Toast.LENGTH_SHORT).show()
    }

    private fun applyTheme() {
        val isInc = GalaxyColors.isIncognito
        window.statusBarColor = GalaxyColors.BG
        window.navigationBarColor = GalaxyColors.BG
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = if (isInc) 0 else View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
                (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR else 0)
        }
        ui.rootFrame.setBackgroundColor(GalaxyColors.BG)
    }

    private fun togglePcWin() {
        st.uaMode = if (st.uaMode == 2) 0 else 2
        tabs.forEach { DeviceCamouflage.applyMode(it.session, st.uaMode) }
        if (cur().url != "galaxy://home") cur().session.reload()
        Toast.makeText(this, if (st.uaMode == 2) "Sitio para computadoras: ON" else "Sitio para computadoras: OFF", Toast.LENGTH_SHORT).show()
    }

    private fun zapAll() {
        tabs.forEach { ui.centerBox.removeView(it.geckoView); it.session.close() }
        tabs.clear()
        rt.storageController.clearData(StorageController.ClearFlags.ALL)
        HistoryManager.clear(this)
        createTab(); goHome()
        Toast.makeText(this, "Todas las pestañas y datos eliminados 🪐", Toast.LENGTH_SHORT).show()
    }

    private fun cur() = tabs.find { it.id == actId } ?: tabs.first()
    private fun createTab() = TabFlow.make(this, rt, ui, st, blk, tabs, nextId++, { actId }, { nav(it) }) { showTab(it) }
    private fun showTab(tb: BrowserTab) = GeckoBoot.showTab(ui, tabs, tb) { actId = it }
    private fun closeTab(tb: BrowserTab) = TabFlow.close(this, tb, tabs, ui, { actId }, { createTab() }) { showTab(it) }
    private fun closeAll() = TabFlow.closeAll(tabs, ui) { createTab() }
    private fun openTabs() = TabSnap.capture(cur()) { runOnUiThread { TabsDialog.show(this, tabs, actId, { showTab(it) }, { createTab() }, { closeTab(it) }, { closeAll() }) } }
    private fun openControls() = ControlCenterDialog.show(this, st.shields, st.darkWeb, st.blackHole, st.uaMode,
        { s -> st.shields = s; tabs.forEach { it.session.settings.useTrackingProtection = s } },
        { dk -> st.darkWeb = dk; DeviceCamouflage.applyDark(rt, dk) },
        { bh -> toggleIncognito() },
        { m -> st.uaMode = m; tabs.forEach { DeviceCamouflage.applyMode(it.session, m) }; if (cur().url != "galaxy://home") cur().session.reload() },
        { nav(it) }, { zapAll() })

    private fun nav(raw: String) = NavHelper.go(this, sc, ui, st, cur(), raw, { goHome() }, { showTab(it) })
    private fun goHome() { cur().url = "galaxy://home"; cur().title = "Inicio"; showTab(cur()) }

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
