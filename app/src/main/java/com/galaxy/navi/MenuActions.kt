package com.galaxy.navi

import android.app.Activity
import android.app.DownloadManager
import android.content.Intent
import android.net.Uri

object MenuActions {
    fun openMenu(
        a: Activity,
        curTab: () -> BrowserTab,
        incOn: Boolean,
        pcOn: Boolean,
        onNewTab: () -> Unit,
        onIncognito: () -> Unit,
        onZap: () -> Unit,
        onExtStore: () -> Unit,
        onBookmarks: () -> Unit,
        onHistory: () -> Unit,
        onTogglePc: () -> Unit,
        onShield: () -> Unit,
        onNav: (String) -> Unit
    ) {
        GalaxyMenuDialog.show(
            a = a,
            canBack = curTab().canBack,
            canFwd = curTab().canFwd,
            incOn = incOn,
            pcOn = pcOn,
            onBack = { curTab().session.goBack() },
            onFwd = { curTab().session.goForward() },
            onBookmark = { onBookmarks() },
            onDownloads = {
                try { a.startActivity(Intent(DownloadManager.ACTION_VIEW_DOWNLOADS)) } catch (_: Exception) {}
            },
            onReload = { curTab().session.reload() },
            onNewTab = onNewTab,
            onIncognito = onIncognito,
            onZap = onZap,
            onExtStore = onExtStore,
            onBookmarks = onBookmarks,
            onHistory = onHistory,
            onTogglePc = onTogglePc,
            onShield = onShield
        )
    }
}
