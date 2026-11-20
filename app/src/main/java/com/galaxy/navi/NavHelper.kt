package com.galaxy.navi

import android.app.Activity
import android.net.Uri
import android.view.View
import android.view.inputmethod.InputMethodManager
import kotlinx.coroutines.*
import org.mozilla.geckoview.GeckoSession

object NavHelper {
    fun go(a: Activity, sc: CoroutineScope, ui: UiRefs, st: BrowserState, tb: BrowserTab, raw: String, onHome: () -> Unit, onShow: (BrowserTab) -> Unit) {
        (a.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow(ui.urlInput.windowToken, 0)
        val t = raw.trim(); if (t.isEmpty() || t == "galaxy://home") { onHome(); return }
        val mImg = Regex("""^img:(\d+):(.*)$""").matchEntire(t); val mWeb = Regex("""^web:(\d+):(.*)$""").matchEntire(t)
        val isImg = mImg != null || t.startsWith("img:")
        val pg = (mImg?.groupValues?.get(1) ?: mWeb?.groupValues?.get(1))?.toIntOrNull() ?: 1
        val q = mImg?.groupValues?.get(2) ?: mWeb?.groupValues?.get(2) ?: if (t.startsWith("img:")) t.removePrefix("img:") else t
        if (!isImg && mWeb == null && (t.startsWith("http://") || t.startsWith("https://") || (t.contains(".") && !t.contains(" ")))) {
            val u = AdBlocker.cleanUrl(if (t.startsWith("http://") || t.startsWith("https://")) t else "https://$t")
            tb.url = u; onShow(tb); tb.session.load(GeckoSession.Loader().uri(u))
        } else {
            val fu = "https://galaxy.search/?${if (isImg) "mode=img&" else ""}page=$pg&q=${Uri.encode(q)}"
            tb.url = fu; tb.title = (if (isImg) "Img: " else "Buscar: ") + q; onShow(tb)
            if (!st.blackHole && pg == 1) HistoryManager.add(a, tb.title, t)
            ui.progressBar.visibility = View.VISIBLE; ui.progressBar.progress = 35
            sc.launch {
                val h = GalaxySearch.buildSearchPage(q, st.activeProxy, isImg, pg)
                ui.progressBar.visibility = View.GONE
                tb.session.load(GeckoSession.Loader().data(h.toByteArray(Charsets.UTF_8), "text/html"))
            }
        }
    }
}
