package com.galaxy.navi

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import org.mozilla.geckoview.GeckoSession

object ExternalIntentHelper {
    fun launch(a: Activity, u: String, se: GeckoSession) {
        a.runOnUiThread {
            if (u.contains("play.google.com") && u.contains("com.netflix.mediaclient")) {
                a.packageManager.getLaunchIntentForPackage("com.netflix.mediaclient")?.let {
                    it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); a.startActivity(it); return@runOnUiThread
                }
            }
            val intents = mutableListOf<Intent>()
            if (u.startsWith("intent://")) {
                try {
                    intents.add(Intent.parseUri(u, Intent.URI_INTENT_SCHEME).apply {
                        component = null; selector = null; addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    })
                } catch (_: Exception) {}
            } else {
                intents.add(Intent(Intent.ACTION_VIEW, Uri.parse(u)).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
                if (u.startsWith("nflx://")) {
                    intents.add(Intent(Intent.ACTION_VIEW, Uri.parse(u.replaceFirst("nflx://", "https://"))).apply {
                        `package` = "com.netflix.mediaclient"; addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    })
                }
            }
            var lastErr = "none"
            for (it in intents) {
                try {
                    a.startActivity(it)
                    Toast.makeText(a, "Abriendo: ${u.take(32)}", Toast.LENGTH_SHORT).show()
                    return@runOnUiThread
                } catch (e: Exception) { lastErr = e.javaClass.simpleName }
            }
            val fb = intents.firstOrNull()?.getStringExtra("browser_fallback_url")
            if (!fb.isNullOrBlank()) { se.load(GeckoSession.Loader().uri(fb)); return@runOnUiThread }
            if (u.startsWith("nflx://") || u.contains("netflix", true)) {
                a.packageManager.getLaunchIntentForPackage("com.netflix.mediaclient")?.let {
                    it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); a.startActivity(it)
                    Toast.makeText(a, "Sin token ($lastErr): ${u.take(28)}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
