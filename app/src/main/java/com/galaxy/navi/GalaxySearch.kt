package com.galaxy.navi

import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.*
import okhttp3.*
import java.net.*
import java.util.concurrent.TimeUnit

data class SearchItem(val title: String, val url: String, val snippet: String)

object GalaxySearch {
    private val base = OkHttpClient.Builder().connectTimeout(6, TimeUnit.SECONDS).readTimeout(6, TimeUnit.SECONDS).build()
    private const val UA = "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/126.0.0.0 Mobile Safari/537.36"
    private fun cl(s: String) = s.replace(Regex("<[^>]*>"), "").replace("&amp;", "&").replace("&quot;", "\"").replace("&#39;", "'").replace("&nbsp;", " ").replace(Regex("\\s+"), " ").trim()

    private fun clientFor(p: ProxyNode?): OkHttpClient {
        val b = base.newBuilder()
        if (p != null) {
            b.proxy(Proxy(if (p.protocol == "socks5") Proxy.Type.SOCKS else Proxy.Type.HTTP, InetSocketAddress(p.host, p.port)))
            if (p.user.isNotBlank()) { val cr = Credentials.basic(p.user, p.pass); b.proxyAuthenticator { _, r -> if (r.request.header("Proxy-Authorization") != null) null else r.request.newBuilder().header("Proxy-Authorization", cr).build() } }
        }
        return b.build()
    }

    private fun decBing(u: String): String {
        if (!u.contains("bing.com/ck/a")) return u
        return try { val e = Uri.parse(u.replace("&amp;", "&")).getQueryParameter("u")?.removePrefix("a1") ?: return u; String(Base64.decode(e, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)) } catch (_: Exception) { u }
    }

    private fun bing(c: OkHttpClient, q: String, pg: Int): List<SearchItem> {
        val out = mutableListOf<Sea
