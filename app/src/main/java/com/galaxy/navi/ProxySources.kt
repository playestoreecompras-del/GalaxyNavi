package com.galaxy.navi

import okhttp3.*
import java.util.concurrent.TimeUnit

object ProxySources {
    val baseClient = OkHttpClient.Builder().connectTimeout(6, TimeUnit.SECONDS).readTimeout(6, TimeUnit.SECONDS).build()

    fun fetch(max: Int = 120, country: String = "all"): List<ProxyNode> {
        val out = LinkedHashMap<String, ProxyNode>()
        val code = if (country.equals("all", true)) "all" else country.uppercase()
        val lim = if (code == "all") max else maxOf(max, 140)
        val rx = Regex("""(?:(https?|socks5)://)?(\d{1,3}(?:\.\d{1,3}){3}):(\d{2,5})""")
        for (u in ProxyFeeds.urls(code)) {
            if (out.size >= lim) break; var add = 0; val cap = if (code == "all") 35 else 75
            try {
                baseClient.newCall(Request.Builder().url(u).build()).execute().use { r ->
                    if (r.isSuccessful) r.body?.string()?.lineSequence()?.forEach { l ->
                        if (out.size < lim && add < cap && !l.trim().startsWith("socks4://")) {
                            rx.find(l)?.let { m ->
                                val pr = if (m.groupValues[1] == "socks5") "socks5" else "http"
                                val h = m.groupValues[2]; val p = m.groupValues[3].toIntOrNull()
                                if (p != null && p in 1..65535 && out.putIfAbsent("$h:$p", ProxyNode(h, p, protocol = pr)) == null) add++
                            }
                        }
                    }
                }
            } catch (_: Exception) {}
        }
        return out.values.toList()
    }
}
