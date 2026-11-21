package com.galaxy.navi

import android.net.Uri
import okhttp3.Request
import org.json.JSONObject

data class StoreExt(val slug: String, val name: String, val desc: String, val xpi: String = "", val icon: String = "")

object AmoCatalog {
    val featured = listOf(
        StoreExt("cookie-editor", "Cookie-Editor", "Ver, editar, importar y exportar cookies reales"),
        StoreExt("ublock-origin", "uBlock Origin", "Bloqueador avanzado de anuncios y rastreadores"),
        StoreExt("darkreader", "Dark Reader", "Modo oscuro inteligente para cualquier web"),
        StoreExt("tampermonkey", "Tampermonkey", "Gestor oficial de scripts .user.js de terceros")
    )

    private fun pick(o: JSONObject?, k: String): String {
        val raw = o?.opt(k) ?: return ""
        if (raw is String) return raw
        if (raw is JSONObject) {
            for (lang in listOf("es", "en-US", "en")) { val v = raw.optString(lang); if (v.isNotBlank()) return v }
            val ks = raw.keys(); if (ks.hasNext()) return raw.optString(ks.next())
        }
        return ""
    }

    fun search(q: String): List<StoreExt> {
        val out = mutableListOf<StoreExt>()
        try {
            val u = "https://addons.mozilla.org/api/v5/addons/search/?q=${Uri.encode(q)}&app=android&type=extension&page_size=15"
            val body = ProxySources.baseClient.newCall(Request.Builder().url(u).header("User-Agent", "Mozilla/5.0").build()).execute().use { it.body?.string().orEmpty() }
            val arr = JSONObject(body).optJSONArray("results") ?: return out
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i); val slug = o.optString("slug")
                val name = pick(o, "name").ifBlank { slug }
                val desc = pick(o, "summary").replace(Regex("<[^>]*>"), "")
                val xpi = o.optJSONObject("current_version")?.optJSONObject("file")?.optString("url").orEmpty()
                val icon = o.optString("icon_url")
                if (slug.isNotBlank()) out.add(StoreExt(slug, name, desc, xpi, icon))
            }
        } catch (_: Exception) {}
        return out
    }
}
