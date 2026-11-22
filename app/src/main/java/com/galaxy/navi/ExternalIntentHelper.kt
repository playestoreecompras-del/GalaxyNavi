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
                if (u.contains("play.google.com") && u.contains("com.netflix.mediaclient")) {
                    a.packageManager.getLaunchIntentForPackage("com.netflix.mediaclient")?.let {
                        it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); a.startActivity(it)
                        Toast.makeText(a, "Netflix abierto sin enlace token", Toast.LENGTH_SHORT).show()
                        return@runOnUiThread
                    }
                }
                val it = if (u.startsWith("intent://")) {
                    Intent.parseUri(u, Intent.URI_INTENT_SCHEME).apply {
                        addCategory(Intent.CATEGORY_BROWSABLE); component = null; selector = null
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                } else {
                    Intent(Intent.ACTION_VIEW, Uri.parse(u)).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                }
                try {
                    a.startActivity(it)
                    Toast.makeText(a, "Abriendo: ${u.take(36)}", Toast.LENGTH_SHORT).show()
                } catch (_: Exception) {
                    val fb = it.getStringExtra("browser_fallback_url")
                    if (!fb.isNullOrBlank()) se.load(GeckoSession.Loader().uri(fb))
                    else if (u.startsWith("nflx://")) {
                        a.packageManager.getLaunchIntentForPackage("com.netflix.mediaclient")?.let { lp ->
                            lp.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); a.startActivity(lp)
                            Toast.makeText(a, "Fallo nflx://, abierto sin token", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } catch (_: Exception) {}
        }
    }
}
