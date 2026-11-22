package com.galaxy.navi

import kotlinx.coroutines.*
import okhttp3.*
import java.net.*

object GalaxySearch {
    private fun clientFor(p: ProxyNode?): OkHttpClient {
        val b = ProxySources.baseClient.newBuilder()
        if (p != null) {
            b.proxy(Proxy(if (p.protocol == "socks5") Proxy.Type.SOCKS else Proxy.Type.HTTP, InetSocketAddress(p.host, p.port)))
            if (p.user.isNotBlank()) {
                val cr = Credentials.basic(p.user, p.pass)
                b.proxyAuthenticator { _, r -> if (r.request.header("Proxy-Authorization") != null) null else r.request.newBuilder().header("Proxy-Authorization", cr).build() }
            }
        }
        return b.build()
    }

    suspend fun buildSearchPage(query: String, proxy: ProxyNode?, imgMode: Boolean = false, page: Int = 1, inc: Boolean = false): String = withContext(Dispatchers.IO) {
        val tryNodes = if (proxy == null) listOf(null) else (listOf(proxy) + ProxyManager.lastWorkingList.filter { it.address != proxy.address }.take(2))
        if (imgMode) {
            val imgs = mutableListOf<ImgItem>()
            for (n in tryNodes) { imgs.addAll(GalaxyImageSearch.fetch(clientFor(n), query, page)); if (imgs.isNotEmpty()) break }
            GalaxySearchHtml.renderImages(query, proxy, imgs, page, inc)
        } else {
            val items = mutableListOf<SearchItem>()
            for (n in tryNodes) { val c = clientFor(n); items.addAll(GalaxySearchEngines.bing(c, query, page)); items.addAll(GalaxySearchEngines.ddg(c, query, page)); if (items.isNotEmpty()) break }
            GalaxySearchHtml.renderWeb(query, proxy, items, page, inc)
        }
    }
}
