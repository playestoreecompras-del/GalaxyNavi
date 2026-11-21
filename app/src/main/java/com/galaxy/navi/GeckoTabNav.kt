package com.galaxy.navi

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.view.View
import org.mozilla.geckoview.*
import java.util.concurrent.atomic.AtomicInteger

object GeckoTabNav {
    fun launchNflx(a: Activity, u: String) {
        a.runOnUiThread {
            try {
                val nflxUri = if (u.startsWith("nflx://")) {
                    Uri.parse(u)
                } else {
                    val raw = u.substringAfter("re=", "")
                    if (raw.isNotEmpty()) {
                        val dec = Uri.decode(raw)
                        if (dec.startsWith("nflx://") || dec.startsWith("http")) Uri.parse(dec)
                        else Uri.parse("nflx://${u.removePrefix("https://").removePrefix("http://")}")
                    } else {
                        Uri.parse("nflx://${u.removePrefix("https://").removePrefix("http://")}")
                    }
                }
                val it = Intent(Intent.ACTION_VIEW, nflxUri).apply {
                    `package` = "com.netflix.mediaclient"
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                a.startActivity(it)
                return@runOnUiThread
            } catch (_: Exception) {}

            try {
                val lp = a.packageManager.getLaunchIntentForPackage("com.netflix.mediaclient")
                if (lp != null) {
                    lp.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    a.startActivity(lp)
                }
            } catch (_: Exception) {}
        }
    }

    private fun isNflxAppUrl(u: String): Boolean {
        return u.startsWith("nflx://") ||
               u.contains("netflix.com/app") ||
               u.contains("app.netflix.com") ||
               (u.contains("netflix.com") && (u.contains("market://") || u.contains("play.google.com")))
    }

    fun attach(
        act: Activity, id: Int, s: GeckoSession, ui: UiRefs, blk: AtomicInteger,
        isAct: (Int) -> Boolean, updTab: (Int, String?, String?) -> Unit,
        updNav: (Int, Boolean?, Boolean?) -> Unit, isSh: () -> Boolean,
        hasPx: () -> Boolean, onNav: (String) -> Unit
    ) {
        s.navigationDelegate = object : GeckoSession.NavigationDelegate {
            override fun onCanGoBack(se: GeckoSession, can: Boolean) = updNav(id, can, null)
            override fun onCanGoForward(se: GeckoSession, can: Boolean) = updNav(id, null, can)
            override fun onLocationChange(se: GeckoSession, url: String?, perms: MutableList<GeckoSession.PermissionDelegate.ContentPermission>, hg: Boolean) {
                if (!url.isNullOrBlank() && !url.startsWith("data:") && url != "about:blank") {
                    if (isNflxAppUrl(url)) {
                        launchNflx(act, url)
                        return
                    }
                    updTab(id, null, url)
                    if (isAct(id)) { ui.errorBanner.visibility = View.GONE; ui.urlInput.setText(url) }
                }
            }
            override fun onLoadRequest(se: GeckoSession, req: GeckoSession.NavigationDelegate.LoadRequest): GeckoResult<AllowOrDeny>? {
                val u = req.uri
                if (u.startsWith("https://galaxy.search")) {
                    val uri = Uri.parse(u); val q = uri.getQueryParameter("q").orEmpty(); val m = uri.getQueryParameter("mode")
                    val pg = uri.getQueryParameter("page") ?: "1"
                    if (q.isNotBlank()) onNav("${if (m == "img") "img" else "web"}:$pg:$q")
                    return GeckoResult.fromValue(AllowOrDeny.DENY)
                }
                if (isSh() && AdBlocker.isCustomBlocked(u)) {
                    val c = blk.incrementAndGet()
                    act.runOnUiThread { ui.home.blockedTv.text = "$c" }
                    return GeckoResult.fromValue(AllowOrDeny.DENY)
                }
                if (isNflxAppUrl(u)) {
                    launchNflx(act, u)
                    return GeckoResult.fromValue(AllowOrDeny.DENY)
                }
                if (!u.startsWith("http://") && !u.startsWith("https://") && !u.startsWith("about:") && !u.startsWith("data:")) {
                    try {
                        val it = Intent.parseUri(u, Intent.URI_INTENT_SCHEME).apply {
                            addCategory(Intent.CATEGORY_BROWSABLE); component = null; selector = null
                        }
                        act.runOnUiThread {
                            try { act.startActivity(it) } catch (_: Exception) {}
                        }
                    } catch (_: Exception) {}
                    return GeckoResult.fromValue(AllowOrDeny.DENY)
                }
                return GeckoResult.fromValue(AllowOrDeny.ALLOW)
            }
            override fun onLoadError(se: GeckoSession, uri: String?, err: WebRequestError): GeckoResult<String>? {
                if (hasPx() && isAct(id)) act.runOnUiThread {
                    ui.errText.text = LocalProxyBridge.statusSummary()
                    ui.errorBanner.visibility = View.VISIBLE
                }
                return null
            }
        }
    }
}
