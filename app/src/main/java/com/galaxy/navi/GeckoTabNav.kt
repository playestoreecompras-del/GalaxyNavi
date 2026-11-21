package com.galaxy.navi

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.view.View
import android.widget.Toast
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
                    val uri = Uri.parse(u); val q = uri.getQueryParameter("q").orEmpty(); val m = uri.getQueryParameter("mode")
                    val pg = uri.getQueryParameter("page") ?: "1"
                    if (q.isNotBlank()) onNav("${if (m == "img") "img" else "web"}:$pg:$q")
                    return GeckoResult.fromValue(AllowOrDeny.DENY)
                }
                if (isSh() && AdBlocker.isCustomBlocked(u)) {
                    val c = blk.incrementAndGet(); act.runOnUiThread { ui.home.blockedTv.text = "$c" }
                    return GeckoResult.fromValue(AllowOrDeny.DENY)
                }
                if (u.contains("netflix.com/app") || u.contains("app.netflix.com")) {
                    val it = Intent(Intent.ACTION_VIEW, Uri.parse(u)).apply { `package` = "com.netflix.mediaclient"; addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                    if (it.resolveActivity(act.packageManager) != null) {
                        act.runOnUiThread { act.startActivity(it); Toast.makeText(act, "Enlace enviado a Netflix", Toast.LENGTH_SHORT).show() }
                        return GeckoResult.fromValue(AllowOrDeny.DENY)
                    }
                }
                if (u.contains("play.google.com/store/apps/details") && u.contains("com.netflix.mediaclient")) {
                    ExternalIntentHelper.launch(act, u, se); return GeckoResult.fromValue(AllowOrDeny.DENY)
                }
                if (!u.startsWith("http://") && !u.startsWith("https://") && !u.startsWith("about:") && !u.startsWith("data:")) {
                    ExternalIntentHelper.launch(act, u, se); return GeckoResult.fromValue(AllowOrDeny.DENY)
                }
                return GeckoResult.fromValue(AllowOrDeny.ALLOW)
            }
            override fun onLoadError(se: GeckoSession, uri: String?, err: WebRequestError): GeckoResult<String>? {
                if (hasPx() && isAct(id)) act.runOnUiThread { ui.errText.text = LocalProxyBridge.statusSummary(); ui.errorBanner.visibility = View.VISIBLE }
                return null
            }
        }
    }
}
