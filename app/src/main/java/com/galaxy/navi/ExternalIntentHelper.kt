package com.galaxy.navi

import android.app.Activity
import android.content.Intent
import android.net.Uri
import org.mozilla.geckoview.GeckoSession

object ExternalIntentHelper {
    fun isExternal(u: String): Boolean {
        if (u.contains("://app.netflix.com")) return true
        if (u.contains("play.google.com/store/apps/details") && u.contains("com.netflix.mediaclient")) return true
        return !u.startsWith("http://") && !u.startsWith("https://") && !u.startsWith("about:") && !u.startsWith("data:")
    }

    fun launch(a: Activity, u: String, se: GeckoSession) {
        a.runOnUiThread {
            try {
                if (u.contains("://app.netflix.com")) {
                    a.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(u)).apply { `package` = "com.netflix.mediaclient"; addFlags(268435456) })
                    return@runOnUiThread
                }
                if (u.contains("play.google.com") && u.contains("com.netflix.mediaclient")) {
                    a.packageManager.getLaunchIntentForPackage("com.netflix.mediaclient")?.let { it.addFlags(268435456); a.startActivity(it); return@runOnUiThread }
                }
                val it = if (u.startsWith("intent://")) Intent.parseUri(u, 1).apply { addCategory(Intent.CATEGORY_BROWSABLE); component = null; selector = null; addFlags(268435456) }
                else Intent(Intent.ACTION_VIEW, Uri.parse(u)).apply { addFlags(268435456) }
                try { a.startActivity(it) } catch (_: Exception) {
                    val fb = it.getStringExtra("browser_fallback_url")
                    if (!fb.isNullOrBlank()) se.load(GeckoSession.Loader().uri(fb))
                    else if (u.startsWith("nflx://")) a.packageManager.getLaunchIntentForPackage("com.netflix.mediaclient")?.let { lp -> lp.addFlags(268435456); a.startActivity(lp) }
                }
            } catch (_: Exception) {}
        }
    }
}
