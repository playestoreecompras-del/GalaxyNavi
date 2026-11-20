package com.galaxy.navi

import android.app.Activity
import android.net.Uri
import android.view.View
import android.view.inputmethod.InputMethodManager
import kotlinx.coroutines.*
import org.mozilla.geckoview.GeckoSession

object NavHelper {
    private const val LD = "<meta charset='utf-8'><body style='background:#000;color:#94A3B8;text-align:center;padding-top:35vh;font-family:sans-serif'>Buscando en Galaxia...</body>"

    fun go(
        a: Activity, sc: CoroutineScope, ui: UiRefs, st: BrowserState,
        tb: BrowserTab, raw: String, onHome: () -> Unit, onShow: (BrowserTab) -> Unit
    ) {
        (a.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(ui.urlInput.windowToken, 0)
        val t = raw.trim()
        if (t.isEmpty() || t == "galaxy://home") { onHome(); return }
        val mImg = Regex("""^img:(\d+):(.*)$""").matchEntire(t)
