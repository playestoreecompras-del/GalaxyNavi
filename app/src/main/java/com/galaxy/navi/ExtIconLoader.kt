package com.galaxy.navi

import android.graphics.*
import android.widget.ImageView
import kotlinx.coroutines.*
import okhttp3.Request
import org.json.JSONObject
import org.mozilla.geckoview.WebExtension
import java.util.concurrent.ConcurrentHashMap

object ExtIconLoader {
    private val cache = ConcurrentHashMap<String, Bitmap>()
    private val sc = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun loadLocal(iv: ImageView, ext: WebExtension) {
        iv.tag = ext.id; cache[ext.id]?.let { iv.setImageBitmap(it); return }
        try {
            ext.metaData.icon.getBitmap(96).accept({ b ->
                if (b != null) { cache[ext.id] = b; if (iv.tag == ext.id) iv.post { iv.setImageBitmap(b) } }
            }, {})
        } catch (_: Exception) {}
    }

    fun loadRemote(iv: ImageView, slug: String, iconUrl: String) {
        iv.tag = slug; cache[slug]?.let { iv.setImageBitmap(it); return }
        sc.launch {
            try {
                val u = iconUrl.ifBlank {
                    val j = ProxySources.baseClient.newCall(Request.Builder().url("https://addons.mozilla.org/api/v5/addons/addon/$slug/").build()).execute().use { it.body?.string().orEmpty() }
                    JSONObject(j).optString("icon_url")
                }
                if (u.startsWith("http")) {
                    val bmp = ProxySources.baseClient.newCall(Request.Builder().url(u).build()).execute().use { r ->
                        if (r.isSuccessful) r.body?.byteStream()?.let { BitmapFactory.decodeStream(it) } else null
                    }
                    if (bmp != null) { cache[slug] = bmp; withContext(Dispatchers.Main) { if (iv.tag == slug) iv.setImageBitmap(bmp) } }
                }
            } catch (_: Exception) {}
        }
    }
}
