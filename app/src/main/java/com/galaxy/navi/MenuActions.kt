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
        onCtrl: () -> Unit,
        onRad: () -> Unit,
        onToggleIncognito: () -> Unit,
        onReload: () -> Unit,
        onNav: (String) -> Unit
    ) {
        GalaxyMenuDialog.show(
            a = a,
            incognitoOn = st.blackHole,
            pcWinOn = st.uaMode == 2,
            onOpenControlCenter = onCtrl,
            onOpenProxies = onRad,
            onToggleIncognito = onToggleIncognito,
            onReload = onReload,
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
}
