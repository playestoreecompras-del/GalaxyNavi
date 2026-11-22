package com.galaxy.navi

import android.app.Activity
import android.widget.FrameLayout
import org.mozilla.geckoview.GeckoRuntime
import java.util.concurrent.atomic.AtomicInteger

object TabFlow {
    fun make(a: Activity, rt: GeckoRuntime, ui: UiRefs, st: BrowserState, blk: AtomicInteger, tabs: MutableList<BrowserTab>, id: Int, getAct: () -> Int, nav: (String) -> Unit, onShow: (BrowserTab) -> Unit) {
        GeckoBoot.newTab(a, rt, ui, st, blk, tabs, id, getAct, nav, onShow)
    }

    fun close(a: Activity, tb: BrowserTab, tabs: MutableList<BrowserTab>, ui: UiRefs, getAct: () -> Int, onNew: () -> Unit, onShow: (BrowserTab) -> Unit) {
        tabs.remove(tb)
        ui.centerBox.removeView(tb.geckoView)
        tb.session.close()
        if (tabs.isEmpty()) onNew()
        else if (tb.id == getAct()) onShow(tabs.last())
        else ui.tabCountBtn.text = "${tabs.size}"
    }

    fun closeAll(tabs: MutableList<BrowserTab>, ui: UiRefs, onNew: () -> Unit) {
        tabs.forEach { ui.centerBox.removeView(it.geckoView); it.session.close() }
        tabs.clear()
        onNew()
    }
}
