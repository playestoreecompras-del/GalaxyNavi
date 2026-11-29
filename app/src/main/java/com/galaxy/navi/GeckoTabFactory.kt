package com.galaxy.navi

import android.app.Activity
import android.view.View
import org.mozilla.geckoview.*
import java.util.concurrent.atomic.AtomicInteger

object GeckoTabFactory {
    fun create(
        act: Activity, rt: GeckoRuntime, id: Int, ui: UiRefs, blk: AtomicInteger,
        isAct: (Int) -> Boolean, updTab: (Int, String?, String?) -> Unit, updNav: (Int, Boolean?, Boolean?) -> Unit,
        isSh: () -> Boolean, isBh: () -> Boolean, hasPx: (() -> Boolean)? = null, onNav: (String) -> Unit
    ): BrowserTab {
        val s = GeckoSession().apply { settings.useTrackingProtection = isSh() }
        val gv = GeckoView(act).apply { visibility = View.GONE }
        val tb = BrowserTab(id, "Inicio", "galaxy://home", s, gv)
        GeckoTabNav.attach(act, id, s, ui, blk, isAct, updTab, updNav, isSh, onNav)
        s.progressDelegate = object : GeckoSession.ProgressDelegate {
            override fun onPageStart(se: GeckoSession, url: String) { if (isAct(id)) ui.progressBar.visibility = View.VISIBLE }
            override fun onProgressChange(se: GeckoSession, p: Int) { if (isAct(id)) ui.progressBar.progress = p }
            override fun onPageStop(se: GeckoSession, ok: Boolean) {
                if (isAct(id)) ui.progressBar.visibility = View.GONE
                if (!isBh() && tb.url.startsWith("http") && ok) HistoryManager.add(act, tb.title, tb.url)
            }
        }
        s.contentDelegate = object : GeckoSession.ContentDelegate { override fun onTitleChange(se: GeckoSession, title: String?) { if (!title.isNullOrBlank()) updTab(id, title, null) } }
        s.contentBlockingDelegate = object : ContentBlocking.Delegate { override fun onContentBlocked(se: GeckoSession, ev: ContentBlocking.BlockEvent) { AdBlocker.logBlocked(ev.uri); val c = blk.incrementAndGet(); act.runOnUiThread { ui.home.blockedTv.text = "$c rastreadores bloqueados" } } }
        GeckoExtManager.attachSession(s); s.open(rt); gv.setSession(s); return tb
    }
}
