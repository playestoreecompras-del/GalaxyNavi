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
        val mWeb = Regex("""^web:(\d+):(.*)$""").matchEntire(t)
        val isImg = mImg != null || t.startsWith("img:")
        val pg = (mImg?.groupValues?.get(1) ?: mWeb?.groupValues?.get(1))?.toIntOrNull() ?: 1
        val q = mImg?.groupValues?.get(2) ?: mWeb?.groupValues?.get(2)
            ?: if (t.startsWith("img:")) t.removePrefix("img:") else t
        val hasHttp = t.startsWith("http://") || t.startsWith("https://")
        val isUrl = !isImg && mWeb == null && (hasHttp || (t.contains(".") && !t.contains(" ")))
        if (isUrl) {
            val u = AdBlocker.cleanUrl(if (hasHttp) t else "https://$t")
            tb.url = u; onShow(tb); tb.session.load(GeckoSession.Loader().uri(u))
        } else {
            val fu = "https://galaxy.search/?${if (isImg) "mode=img&" else ""}page=$pg&q=${Uri.encode(q)}"
            tb.url = fu; tb.title = (if (isImg) "Img: " else "Buscar: ") + q
            onShow(tb); ui.urlInput.setText(q)
            ui.progressBar.visibility = View.VISIBLE; ui.progressBar.progress = 35
            tb.session.load(GeckoSession.Loader().data(LD.toByteArray(Charsets.UTF_8), "text/html"))
            if (!st.blackHole && pg == 1) HistoryManager.add(a, tb.title, t)
            sc.launch {
                val h = GalaxySearch.buildSearchPage(q, st.activeProxy, isImg, pg)
                ui.progressBar.visibility = View.GONE
                tb.session.load(GeckoSession.Loader().data(h.toByteArray(Charsets.UTF_8), "text/html"))
            }
        }
    }
}
