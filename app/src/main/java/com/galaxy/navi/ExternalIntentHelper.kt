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
                        Toast.makeText(a, "Netflix redirigió a Play Store (sin token)", Toast.LENGTH_LONG).show()
                        return@runOnUiThread
                    }
                }
                val it = if (u.startsWith("intent://")) {
                    Intent.parseUri(u, Intent.URI_INTENT_SCHEME).apply {
                        component = null; selector = null; addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                } else {
                    Intent(Intent.ACTION_VIEW, Uri.parse(u)).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                }
                try {
                    a.startActivity(it)
                    Toast.makeText(a, "Enviado: ${u.take(45)}", Toast.LENGTH_LONG).show()
                } catch (_: Exception) {
                    val fb = it.getStringExtra("browser_fallback_url")
                    if (!fb.isNullOrBlank()) se.load(GeckoSession.Loader().uri(fb))
                    else a.packageManager.getLaunchIntentForPackage("com.netflix.mediaclient")?.let { lp ->
                        lp.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); a.startActivity(lp)
                        Toast.makeText(a, "Sin soporte URI: ${u.take(35)}", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (_: Exception) {}
        }
    }
}
