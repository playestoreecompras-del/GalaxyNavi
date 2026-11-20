package com.galaxy.navi

import okhttp3.*
import java.util.concurrent.TimeUnit

object ProxySources {
    val baseClient = OkHttpClient.Builder().connectTimeout(6, TimeUnit.SECONDS).readTimeout(6, TimeUnit.SECONDS).build()

    fun fetch(max: Int = 120, country: String = "all"): List<ProxyNode> {
        val found = LinkedHashMap<String, ProxyNode>()
        val code = if (country.equals("all", true)) "all" else country.uppercase()
        val limit = if (code == "all") max else maxOf(max, 140)
        val cq = if (code != "all") "&country=$code" else ""
        val sources = if (code == "all") listOf(
            "http" to "https://raw.githubusercontent.com/monosans/proxy-list/main/proxies_anonymous/http.txt",
            "http" to "https://cdn.jsdelivr.net/gh/proxifly/free-proxy-list@main/proxies/protocols/http/data.txt",
            "http" to "https://api.proxyscrape.com/v4/free-proxy-list/get?request=display_proxies&protocol=http&proxy_format=ipport&format=text",
            "http" to "https://raw.githubusercontent.com/iplocate/free-proxy-list/main/protocols/http.txt"
        ) else listOf(
            "http" to "https://cdn.jsdelivr.net/gh/proxifly/free-proxy-list@main/proxies/countries/$code/data.txt",
            "http" to "https://api.proxyscrape.com/v4/free-proxy-list/get?request=display_proxies&protocol=http&proxy_format=ipport&format=text&country=$code",
            "http" to "https://api.proxyscrape.com/v2/?request=displayproxies&protocol=http&timeout=5000&country=$code&ssl=yes&anonymity=all",
            "http" to "https://proxylist.geonode.com/api/proxy-list?limit=80&page=1&sort_by=lastChecked&sort_type=desc&protocols=http%2Chttps%2Csocks5$cq"
        )
        val ipRx = Regex("""(?:(https?|socks5)://)?(\d{1,3}(?:\.\d{1,3}){3}):(\d{2,5})""")
        val jRx = Regex(""""ip"\s*:\s*"(\d{1,3}(?:\.\d{1,3}){3})"[^}]*?"port"\s*:\s*"(\d{2,5})"""")
        for ((dp, url) in sources) {
            if (found.size >= limit) break; var add = 0; val cap = if (code == "all") 35 else 75
            try {
                baseClient.newCall(Request.Builder().url(url).build()).execute().use { res ->
                    if (res.isSuccessful) {
                        val b = res.body?.string().orEmpty()
