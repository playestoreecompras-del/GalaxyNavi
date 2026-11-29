package com.galaxy.navi

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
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
        val p = getSharedPreferences("lumen_crash", 0)
        val err = p.getString("last_error", null)
        val def = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            p.edit().putString("last_error", Log.getStackTraceString(e)).commit()
            def?.uncaughtException(t, e)
        }
        if (err != null) { p.edit().remove("last_error").commit(); showCrash(err); return }

        try {
            applySystemBars(false)
            rt = GeckoBoot.runtime(this)
            ui = BrowserUiSetup.build(
                act = this,
                onH = { goHome() },
                onBookmark = { BookmarksManager.show(this, cur().title, cur().url) { nav(it) } },
                onExt = { ExtensionsStore.show(this) { nav(it) } },
                onT = { openTabs() },
                onMenu = { openMenu() },
                onNav = { nav(it) },
                onReload = { cur().session.reload() },
                onShield = { openShield() },
                onZap = { zapAll() }
            )
            createTab()
            intent?.dataString?.let { if (it.startsWith("http")) nav(it) }
        } catch (t: Throwable) { showCrash(Log.getStackTraceString(t)) }
    }

    private fun showCrash(err: String) {
        val r = LinearLayout(this).apply { orientation = 1; setBackgroundColor(Color.BLACK); setPadding(40, 80, 40, 40) }
        r.addView(TextView(this).apply { text = "Diagnóstico Lumen:"; setTextColor(Color.RED); textSize = 16f })
        r.addView(Button(this).apply { text = "Reintentar"; setOnClickListener { recreate() } })
        val sc = ScrollView(this).apply { layoutParams = LinearLayout.LayoutParams(-1, 0, 1f) }
        sc.addView(TextView(this).apply { text = err; setTextColor(Color.WHITE); textSize = 11f; setTextIsSelectable(true) })
        r.addView(sc); setContentView(r)
    }

    private fun cur() = tabs.find { it.id == actId } ?: tabs.first()

    private fun createTab() {
        val id = nextId++
        val tb = GeckoTabFactory.create(this, rt, id, ui, blk, { it == actId },
            { tid, t, u -> tabs.find { it.id == tid }?.let { x -> if (t != null) x.title = t; if (u != null && x.url != "galaxy://home") x.url = u } },
            { tid, b, f -> tabs.find { it.id == tid }?.let { x -> if (b != null) x.canBack = b; if (f != null) x.canFwd = f } },
            { st.shields }, { st.blackHole }, { false }, { nav(it) })
        if (st.uaMode != 0) DeviceCamouflage.applyMode(tb.session, st.uaMode)
        ui.centerBox.addView(tb.geckoView, 0, FrameLayout.LayoutParams(-1, -1)); tabs.add(tb); showTab(tb)
    }

    private fun showTab(tb: BrowserTab) {
        actId = tb.id; ui.tabCountBtn.text = "${tabs.size}"
        tabs.forEach {
            val isTarget = it.id == tb.id
            it.session.setActive(isTarget)
            GeckoBoot.rt?.webExtensionController?.setTabActive(it.session, isTarget)
            it.geckoView.visibility = View.GONE
        }
        ui.progressBar.visibility = View.GONE
        if (tb.url == "galaxy://home") {
            ui.topBar.visibility = View.GONE; ui.home.root.visibility = View.VISIBLE
        } else {
            ui.topBar.visibility = View.VISIBLE; ui.home.root.visibility = View.GONE
            tb.geckoView.visibility = View.VISIBLE; ui.urlInput.setText(tb.url)
        }
    }

    private fun closeTab(tb: BrowserTab) {
        tabs.remove(tb); ui.centerBox.removeView(tb.geckoView); tb.session.close()
        if (tabs.isEmpty()) createTab() else if (tb.id == actId) showTab(tabs.last()) else ui.tabCountBtn.text = "${tabs.size}"
    }

    private fun closeAll() {
        tabs.forEach { ui.centerBox.removeView(it.geckoView); it.session.close() }; tabs.clear(); createTab()
    }

    private fun openTabs() = TabSnap.capture(cur()) { runOnUiThread { TabsDialog.show(this, tabs, actId, { showTab(it) }, { createTab() }, { closeTab(it) }, { closeAll() }) } }

    private fun openMenu() = MenuActions.openMenu(
        this, { cur() }, st.blackHole, st.uaMode == 2,
        onNewTab = { createTab() },
        onIncognito = { toggleIncognito() },
        onZap = { zapAll() },
        onExtStore = { ExtensionsStore.show(this) { nav(it) } },
        onBookmarks = { BookmarksManager.show(this, cur().title, cur().url) { nav(it) } },
        onHistory = { HistoryManager.showDialog(this) { nav(it) } },
        onTogglePc = {
            st.uaMode = if (st.uaMode == 2) 0 else 2
            tabs.forEach { DeviceCamouflage.applyMode(it.session, st.uaMode) }
            if (cur().url != "galaxy://home") cur().session.reload()
        },
        onNav = { nav(it) }
    )

    private fun openShield() {
        ControlCenterDialog.show(this, st.shields, st.darkWeb, st.blackHole, st.uaMode,
            { s -> st.shields = s; tabs.forEach { it.session.settings.useTrackingProtection = s } },
            { dk -> st.darkWeb = dk; DeviceCamouflage.applyDark(rt, dk) },
            { bh -> toggleIncognito() },
            { m -> st.uaMode = m; tabs.forEach { DeviceCamouflage.applyMode(it.session, m) }; if (cur().url != "galaxy://home") cur().session.reload() },
            { nav(it) }, { zapAll() })
    }

    private fun toggleIncognito() {
        st.blackHole = !st.blackHole
        GalaxyColors.isIncognito = st.blackHole
        applySystemBars(st.blackHole)
        recreate()
    }

    private fun applySystemBars(inc: Boolean) {
        window.statusBarColor = GalaxyColors.BG
        window.navigationBarColor = GalaxyColors.BG
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = if (!inc) View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
                (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR else 0) else 0
        }
    }

    private fun zapAll() {
        closeAll()
        rt.storageController.clearData(StorageController.ClearFlags.ALL)
        HistoryManager.clear(this); goHome()
        Toast.makeText(this, "Pestañas y datos eliminados", Toast.LENGTH_SHORT).show()
    }

    private fun goHome() { cur().url = "galaxy://home"; cur().title = "Inicio"; showTab(cur()) }
    private fun nav(raw: String) = NavHelper.go(this, sc, ui, st, cur(), raw, { goHome() }, { showTab(it) })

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
