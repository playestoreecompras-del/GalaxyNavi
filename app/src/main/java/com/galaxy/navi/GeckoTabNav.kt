package com.galaxy.navi

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.view.View
import org.mozilla.geckoview.*
import java.util.concurrent.atomic.AtomicInteger

object GeckoTabNav {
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
                    updTab(id, null, url)
                    if (isAct(id)) { ui.errorBanner.visibility = View.GONE; ui.urlInput.setText(url) }
                }
            }
            override fun onLoadRequest(se: GeckoSession, req: GeckoSession.NavigationDelegate.LoadRequest): GeckoResult<AllowOrDeny>? {
                val u = req.uri
                if (u.startsWith("https://galaxy.search")) {
                    val uri = Uri.parse(u)
                    val q = uri.getQueryParameter("q").orEmpty()
                    val m = uri.getQueryParameter("mode")
                    val pg = uri.getQueryParameter("page") ?: "1"
                    if (q.isNotBlank()) onNav("${if (m == "img") "img" else "web"}:$pg:$q")
                    return GeckoResult.fromValue(AllowOrDeny.DENY)
                }
                if (isSh() && AdBlocker.isCustomBlocked(u)) {
                    val c = blk.incrementAndGet()
                    act.runOnUiThread { ui.home.blockedTv.text = "$c" }
                    return GeckoResult.fromValue(AllowOrDeny.DENY)
                }

                // Intercepta enlaces de Netflix y evita la pantalla de NotFound
                if (u.contains("app.netflix.com") || u.startsWith("nflx://") || (u.contains("netflix.com") && (u.contains("market://") || u.contains("play.google.com")))) {
                    val lp = act.packageManager.getLaunchIntentForPackage("com.netflix.mediaclient")
                    if (lp != null) {
                        act.startActivity(lp)
                        return GeckoResult.fromValue(AllowOrDeny.DENY)
                    }
                }

                if (!u.startsWith("http://") && !u.startsWith("https://") && !u.startsWith("about:") && !u.startsWith("data:")) {
                    try {
                        val it = Intent.parseUri(u, Intent.URI_INTENT_SCHEME).apply {
                            addCategory(Intent.CATEGORY_BROWSABLE)
                            component = null
                            selector = null
                        }
                        val pkg = it.`package`
                        if (!pkg.isNullOrBlank()) {
                            val lp = act.packageManager.getLaunchIntentForPackage(pkg)
                            if (lp != null) {
                                act.startActivity(lp)
                                return GeckoResult.fromValue(AllowOrDeny.DENY)
                            }
                        }
                        if (it.resolveActivity(act.packageManager) != null) {
                            act.startActivity(it)
                            return GeckoResult.fromValue(AllowOrDeny.DENY)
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
