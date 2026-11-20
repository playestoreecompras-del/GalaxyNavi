package com.galaxy.navi

import android.net.Uri
import android.util.Base64
import okhttp3.*

data class SearchItem(val title: String, val url: String, val snippet: String)

object BingSearch {
    const val UA = "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/126.0.0.0 Mobile Safari/537.36"
    fun cl(s: String) = s.replace(Regex("<[^>]*>"), "").replace("&amp;", "&").replace("&quot;", "\"").replace("&#39;", "'").replace("&nbsp;", " ").replace(Regex("\\s+"), " ").trim()

    private fun dec(u: String): String {
        if (!u.contains("bing.com/ck/a")) return u
        return try {
            val enc = Uri.parse(u.replace("&amp;", "&")).getQueryParameter("u")?.removePrefix("a1") ?: return u
            String(Base64.decode(enc, 11))
        } catch (_: Exception) { u }
    }

    fun fetch(c: OkHttpClient, q: String, pg: Int): List<SearchItem> {
        val out = mutableListOf<SearchItem>()
        try {
            c.newCall(Request.Builder().url("https://www.bing.com/search?q=${Uri.encode(q)}&first=${(pg - 1) * 20 + 1}&count=25").header("User-Agent", UA).build()).execute().use { r ->
                val h = r.body?.string().orEmpty(); val fl = setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
                val aRx = Regex("""<h2[^>]*><a[^>]*href="([^"]+)"[^>]*>(.*?)</a></h2>""", fl); val pRx = Regex("""<p[^>]*>(.*?)</p>""", fl)
                Regex("""<li[^>]*class="[^"]*b_algo[^"]*"[^>]*>(.*?)</li>""", fl).findAll(h).forEach { m ->
                    val b = m.groupValues[1]; val am = aRx.find(b) ?: return@forEach
                    val u = dec(am.groupValues[1].replace("&amp;", "&")); val t = cl(am.groupValues[2])
                    if (u.startsWith("http") && t.isNotBlank()) out.add(SearchItem(t, u, cl(pRx.find(b)?.groupValues?.get(1).orEmpty())))
                }
            }
        } catch (_: Exception) {}
        return out
    }
}
