package com.galaxy.navi

import android.app.Activity
import android.app.DownloadManager
import android.content.Intent
import android.net.Uri
import android.view.inputmethod.InputMethodManager

object MenuActions {
    fun openMenu(
        a: Activity,
        st: BrowserState,
        curTab: () -> BrowserTab,
        onCtrl: () -> Unit,
        onRad: () -> Unit,
        onReload: () -> Unit,
        onNav: (String) -> Unit
    ) {
        GalaxyMenuDialog.show(
            a = a,
            incognitoOn = st.blackHole,
            pcWinOn = st.uaMode == 2,
            onOpenControlCenter = onCtrl,
            onOpenProxies = onRad,
            onToggleIncognito = { st.blackHole = !st.blackHole },
            onTranslate = {
                val u = curTab().url
                if (u.startsWith("http")) onNav("https://translate.google.com/translate?sl=auto&tl=es&u=" + Uri.encode(u))
            },
            onDownloads = {
                try { a.startActivity(Intent(DownloadManager.ACTION_VIEW_DOWNLOADS)) } catch (_: Exception) {}
            },
            onTogglePcWin = {
                st.uaMode = if (st.uaMode == 2) 0 else 2
                DeviceCamouflage.applyMode(curTab().session, st.uaMode)
                if (curTab().url != "galaxy://home") onReload()
            },
            onHistory = {
                HistoryManager.showDialog(a) { onNav(it) }
            }
        )
    }

    fun focus(a: Activity, ui: UiRefs, curUrl: String) {
        val imm = a.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
        val et = if (curUrl == "galaxy://home") ui.home.centerSearchEt else ui.urlInput
        et.requestFocus()
        imm.showSoftInput(et, InputMethodManager.SHOW_IMPLICIT)
    }
}
