package com.galaxy.navi

import android.app.Activity
import kotlinx.coroutines.*
import okhttp3.Request
import org.json.JSONObject
import java.io.File

object ExtInstallerNet {
    suspend fun fetchXpi(a: Activity, slugOrUrl: String): File? = withContext(Dispatchers.IO) {
        try {
            var u = slugOrUrl
            if (!u.startsWith("http") && !u.startsWith("file:")) {
                val req = Request.Builder().url("https://addons.mozilla.org/api/v5/addons/addon/$slugOrUrl/")
                    .header("User-Agent", "Mozilla/5.0 (Android; Mobile; rv:130.0) Gecko/130.0 Firefox/130.0").build()
                u = JSONObject(ProxySources.baseClient.newCall(req).execute().use { it.body?.string().orEmpty() })
                    .optJSONObject("current_version")?.optJSONObject("file")?.optString("url") ?: ""
            }
            if (u.startsWith("file:")) return@withContext File(u.removePrefix("file://"))
            val f = File(a.filesDir, "ext_${System.currentTimeMillis()}.xpi")
            val req = Request.Builder().url(u)
                .header("User-Agent", "Mozilla/5.0 (Android; Mobile; rv:130.0) Gecko/130.0 Firefox/130.0")
                .header("Referer", "https://addons.mozilla.org/").build()
            ProxySources.baseClient.newCall(req).execute().use { r ->
                if (r.isSuccessful && r.body != null) { f.outputStream().use { o -> r.body!!.byteStream().copyTo(o) }; if (f.length() > 500) f else null }
                else null
            }
        } catch (_: Exception) { null }
    }
}
