package com.galaxy.navi

import android.net.Uri
import okhttp3.Request
import org.json.JSONObject

data class StoreExt(val slug: String, val name: String, val desc: String, val xpi: String = "", val icon: String = "")

object AmoCatalog {
    val featured = listOf(
        StoreExt(
            "cookie-editor", "Cookie-Editor", "Ver, editar, importar y exportar cookies reales",
            "https://addons.mozilla.org/firefox/downloads/file/4230195/cookie_editor-1.13.0.xpi",
            "https://addons.mozilla.org/user-media/addon_icons/1019/1019189-64.png"
        ),
        StoreExt(
            "ublock-origin", "uBlock Origin", "Bloqueador avanzado de anuncios y rastreadores",
            "https://addons.mozilla.org/firefox/downloads/file/4389650/ublock_origin-1.61.2.xpi",
            "https://addons.mozilla.org/user-media/addon_icons/607/607454-64.png"
        ),
        StoreExt(
            "darkreader", "Dark Reader", "Modo oscuro inteligente para cualquier web",
            "https://addons.mozilla.org/firefox/downloads/file/4397127/darkreader-4.9.96.xpi",
            "https://addons.mozilla.org/user-media/addon_icons/989/989230-64.png"
        ),
        StoreExt(
            "tampermonkey", "Tampermonkey", "Gestor oficial de scripts .user.js de terceros",
            "https://addons.mozilla.org/firefox/downloads/file/4399719/tampermonkey-5.3.2.xpi",
            "https://addons.mozilla.org/user-media/addon_icons/683/683886-64.png"
        )
    )

    fun search(q: String): List<StoreExt> {
        val out = mutableListOf<StoreExt>()
        try {
            val u = "https://addons.mozilla.org/api/v5/addons/search/?q=${Uri.encode(q)}&app=android&type=extension&page_size=15"
            val body = ProxySources.baseClient.newCall(Request.Builder().url(u).build()).execute().use { it.body?.string().orEmpty() }
            val arr = JSONObject(body).optJSONArray("results") ?: return out
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i); val slug = o.optString("slug")
                val nObj = o.opt("name"); val name = if (nObj is JSONObject) nObj.optString("es", nObj.optString("en-US", slug)) else nObj?.toString() ?: slug
                val sObj = o.opt("summary"); val desc = if (sObj is JSONObject) sObj.optString("es", sObj.optString("en-US", "")) else sObj?.toString() ?: ""
                val cv = o.optJSONObject("current_version")
                val xpi = cv?.optJSONObject("file")?.optString("url").orEmpty()
                val icon = o.optString("icon_url")
                if (slug.isNotBlank() && xpi.startsWith("http")) out.add(StoreExt(slug, name, desc.replace(Regex("<[^>]*>"), ""), xpi, icon))
            }
        } catch (_: Exception) {}
        return out
    }
}
