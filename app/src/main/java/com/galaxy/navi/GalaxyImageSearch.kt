package com.galaxy.navi

import android.net.Uri
import okhttp3.*
import org.json.JSONObject

data class ImgItem(val title: String, val thumb: String, val full: String, val page: String = "")

object GalaxyImageSearch {
    private const val UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/126.0.0.0 Safari/537.36"

    fun fetch(c: OkHttpClient, q: String, page: Int = 1): List<ImgItem> {
        val out = LinkedHashMap<String, ImgItem>(); val eq = Uri.encode(q); val first = (page - 1) * 35 + 1
        fun get(u: String, ref: String = "") = c.newCall(Request.Builder().url(u).header("User-Agent", UA).header("Accept-Language", "es-ES,es;q=0.9").apply { if (ref.isNotEmpty()) header("Referer", ref) }.build()).execute().use { it.body?.string().orEmpty() }
        try {
            val vqd = Regex("""vqd[=:]\s*['"]?([0-9-]+)['"]?""").find(get("https://duckduckgo.com/?q=$eq&iax=images&ia=images"))?.groupValues?.get(1)
            if (!vqd.isNullOrBlank()) {
                val arr = JSONObject(get("https://duckduckgo.com/i.js?l=es-es&o=json&q=$eq&vqd=$vqd&s=${(page - 1) * 35}", "https://duckduckgo.com/")).optJSONArray("results")
                if (arr != null) for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i); val th = o.optString("thumbnail"); val im = o.optString("image")
                    if (th.startsWith("http")) out.putIfAbsent(th, ImgItem(o.optString("title", q), th, im.ifBlank { th }, o.optString("url")))
                }
            }
        } catch (_: Exception) {}
        try {
            val raw = get("https://www.bing.com/images/search?q=$eq&form=HDRSC2&first=$first&count=35", "https://www.bing.com/")
            Regex("""m="([^"]+)"""").findAll(raw).forEach {
                try {
                    val o = JSONObject(it.groupValues[1].replace("&quot;", "\"").replace("&amp;", "&"))
                    val t = o.optString("turl"); val m = o.optString("murl"); val p = o.optString("purl"); val ti = o.optString("t", q)
                    if (t.startsWith("http")) out.putIfAbsent(t, ImgItem(ti, t, m.ifBlank { t }, p))
                } catch (_: Exception) {}
            }
        } catch (_: Exception) {}
        val kws = q.lowercase().split(Regex("\\s+")).filter { it.length > 2 && it !in setOf("para", "con", "los", "las", "del", "una") }
        return out.values.sortedByDescending { val h = "${it.title} ${it.page}".lowercase(); kws.count { k -> h.contains(k) } }
    }
                  }
