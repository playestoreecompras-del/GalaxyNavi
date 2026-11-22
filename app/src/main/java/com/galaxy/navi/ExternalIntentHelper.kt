package com.galaxy.navi

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import org.mozilla.geckoview.GeckoSession

object ExternalIntentHelper {
    fun launch(a: Activity, u: String, se: GeckoSession) {
        a.runOnUiThread {
            try {
                Toast.makeText(a, "Enlace: ${u.take(60)}", Toast.LENGTH_LONG).show()
                if (u.contains("play.google.com") && u.contains("com.netflix.mediaclient")) {
                    a.packageManager.getLaunchIntentForPackage("com.netflix.mediaclient")?.let {
                        it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); a.startActivity(it)
                    }
                    return@runOnUiThread
                }
                val parsed = if (u.startsWith("intent://")) {
                    Intent.parseUri(u, Intent.URI_INTENT_SCHEME).apply {
                        component = null; selector = null; addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                } else {
                    Intent(Intent.ACTION_VIEW, Uri.parse(u)).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                }
                try {
                    a.startActivity(parsed)
                } catch (_: Exception) {
                    val dataUri = parsed.data
                    if (dataUri != null && dataUri.scheme == "nflx") {
                        try {
                            a.startActivity(Intent(Intent.ACTION_VIEW, dataUri).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
                            return@runOnUiThread
                        } catch (_: Exception) {}
                    }
                    val fb = parsed.getStringExtra("browser_fallback_url")
                    if (!fb.isNullOrBlank()) se.load(GeckoSession.Loader().uri(fb))
                }
            } catch (_: Exception) {}
        }
    }
}
