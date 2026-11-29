package com.galaxy.navi

import android.app.Activity
import android.app.DownloadManager
import android.content.Intent
import android.net.Uri

object MenuActions {
    fun openMenu(
        a: Activity,
        st: BrowserState,
        curTab: () -> BrowserTab,
        onToggleIncognito: () -> Unit,
        onClearAll: () -> Unit,
        onExtensions: () -> Unit,
        onBookmarks: () -> Unit,
        onHistory: () -> Unit,
        onTogglePcWin: () -> Unit,
        onShield: () -> Unit,
        onNav: (String) -> Unit
    ) {
        GalaxyMenuDialog.show(
            a = a,
            incognitoOn = st.blackHole,
            pcWinOn = st.uaMode == 2,
            onToggleIncognito = onToggleIncognito,
            onClearAll = onClearAll,
            onExtensions = onExtensions,
            onBookmarks = onBookmarks,
            onHistory = onHistory,
            onDownloads = {
                try { a.startActivity(Intent(DownloadManager.ACTION_VIEW_DOWNLOADS)) } catch (_: Exception) {}
            },
            onTogglePcWin = onTogglePcWin,
            onShield = onShield
        )
    }

    fun focus(a: Activity, ui: UiRefs, curUrl: String) {
        val imm = a.getSystemService(Activity.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
        val et = if (curUrl == "galaxy://home") ui.home.centerSearchEt else ui.urlInput
        et.requestFocus()
        imm.showSoftInput(et, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT)
    }
}
