package com.galaxy.navi

import android.net.Uri
import okhttp3.*

object GalaxySearchEngines {
    fun bing(c: OkHttpClient, q: String, pg: Int) = BingSearch.fetch(c, q, pg)

    fun ddg(c: OkHttpClient, q: String, pg: Int): List<SearchItem> {
        val out = mutableListOf<SearchItem>()
        try {
            c.newCall(Request.Builder().url("https://html.duckduckgo.com/html/?q=${Uri.encode(q)}&s=${(pg - 1) * 25}").header("User-Agent", BingSearch.UA).build()).execute().use { r ->
                val h = r.body?.string().orEmpty(); val fl = setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
                val ls = Regex("""class="result__a"[^>]*href="([^"]+)"[^>]*>(.*?)</a>""", fl).findAll(h).toList()
                val ss = Regex("""class="result__snippet"[^>]*>(.*?)</a>""", fl).findAll(h).toList()
                ls.forEachIndexed { i, m ->
                    var u = m.groupValues[1].replace("&amp;", "&"); if (u.startsWith("//")) u = "https:$u"; if (u.contains("uddg=")) u = Uri.parse(u).getQueryParameter("uddg") ?: u
                    val t = BingSearch.cl(m.groupValues[2]); if (u.startsWith("http") && t.isNotBlank()) out.add(SearchItem(t, u, if (i < ss.size) BingSearch.cl(ss[i].groupValues[1]) else ""))
                }
            }
        } catch (_: Exception) {}
        return out
    }
}
