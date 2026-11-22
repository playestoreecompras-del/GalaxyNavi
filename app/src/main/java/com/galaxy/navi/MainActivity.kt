package com.galaxy.navi

import android.app.Activity
import android.app.DownloadManager
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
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

        ui = BrowserUiSetup.build(
            act = this,
            onH = { goHome() },
            onFav = { openRadar(false) },
            onSearchTap = { focusSearch() },
            onT = { openTabs() },
            onMenu = { openThreeDotsMenu() },
            onNav = { nav(it) },
            onCtrl = { openControls() },
            onRad = { openRadar(it) },
            onNext = { switchNext(true) },
            onDir = { ProxyManager.clearProxy { BrowserActions.updateProxyUI(this, ui, st, null); ui.errorBanner.visibility = android.view.View.GONE; cur().session.reload() } }
        )
        createTab(); intent?.dataString?.let { if (it.startsWith("http")) nav(it) }
    }

    private fun cur() = tabs.find { it.id == actId } ?: tabs.first()
    private fun createTab() = GeckoBoot.newTab(this, rt, ui, st, blk, tabs, nextId++, {
