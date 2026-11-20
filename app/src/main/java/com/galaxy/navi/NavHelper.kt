package com.galaxy.navi

import android.app.Activity
import android.net.Uri
import android.view.View
import android.view.inputmethod.InputMethodManager
import kotlinx.coroutines.*
import org.mozilla.geckoview.GeckoSession

object NavHelper {
    private const val LD = "<!DOCTYPE html><html><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'><style>body{margin:0;background:#000;color:#94A3B8;font-family:sans-serif;display:flex;align-items:center;justify-content:center;height:80vh}</style></head><body>Buscando en Galaxia...</body></html>"

    fun go(a: Activity, sc: CoroutineScope, ui: UiRefs, st: BrowserState, tb: BrowserTab, raw: String, onHome: () -> Unit, onShow: (BrowserTab) -> Unit) {
        (a.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow(ui.urlInput.windowToken, 0)
        val t = raw.trim(); if (t.isEmpty() || t == "galaxy://home") { onHome(); return }
        val mImg = Regex("""^img:(\d+):(.*)$""").matchEntire(t); val mWeb = Regex("""^web:(\d+):(.*)$""").matchEntire(t)
        val isImg = mImg != null || t.startsWith("img:")
        val pg = (mImg?.groupValues?.get(1) ?: mWeb?.groupValues?.get(1))?.toIntOrNull() ?: 1
        val q = mImg?.groupValues?.get(2) ?: mWeb?.groupValues?.get(2) ?: if (t.startsWith("img:")) t.removePrefix("img:") else t
        if (!isImg && mWeb == null && (t.startsWith("http://") || t.startsWith("https://") || (t.contains(".") && !t.contains(" "
