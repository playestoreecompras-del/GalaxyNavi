package com.galaxy.navi

import android.content.Context
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.*
import okhttp3.*
import org.json.JSONObject
import org.mozilla.geckoview.*
import java.net.*
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

object ProxyManager {
    var lastWorkingList: List<ProxyNode> = emptyList()
    @Volatile var geckoPort: WebExtension.Port? = null
    @Volatile var activeNode: ProxyNode? = null

    fun attachRuntime(rt: GeckoRuntime) {
        val md = object : WebExtension.MessageDelegate {
            override fun onConnect(port: WebExtension.Port) {
                geckoPort = port
                activeNode?.let { sendToGecko(port, it) }
            }
        }
        rt.webExtensionController.ensureBuiltIn("resource://android/assets/proxy_ext/", "proxy@galaxynavi.app")
            .accept({ ext -> ext?.setMessageDelegate(md, "galaxynavi") }, {})
    }

    private fun sendToGecko(port: WebExtension.Port, n: ProxyNode) {
        port.postMessage(JSONObject().apply {
            put("host", n.host); put("port", n.port); put("protocol", n.protocol)
            put("user", n.user); put("pass", n.pass)
        })
    }

    fun getVipProxies(c: Context) = VipProxyStore.getAll(c)
    fun isVip(c: Context, n: ProxyNode) = VipProxyStore.isVip(c, n)
    fun toggleVip(c: Context, n: ProxyNode) = VipProxyStore.toggle(c, n)
    fun resolveCountryCode(r: String) = CountryCodes.resolve(r)
    suspend fun fetchCandidates(m: Int = 120, code: String = "all") = withContext(Dispatchers.IO) { ProxySources.fetch(m, code) }

    suspend fun testProxies(cands: List<ProxyNode>, onP: (Int, Int, ProxyNode?) -> Unit): List<ProxyNode> = coroutineScope {
        val sem = Semaphore(20); val cnt = AtomicInteger(0); val tot = cands.size
        val res = cands.map { n ->
            async(Dispatchers.IO) {
                sem.withPermit {
                    val r = testSingleProxy(n); val c = cnt.incrementAndGet()
                    withContext(Dispatchers.Main) { onP(c, tot, if (r.isWorking) r else null) }; r
                }
            }
        }.awaitAll().filter { it.isWorking }.sortedBy { it.latencyMs }
        lastWorkingList = res; res
    }

    private fun cl(n: ProxyNode, ms: Long): OkHttpClient {
        val b = ProxySources.baseClient.newBuilder().proxy(Proxy(if (n.protocol == "socks5") Proxy.Type.SOCKS else Proxy.Type.HTTP, InetSocketAddress(n.host, n.port))).connectTimeout(ms, TimeUnit.MILLISECONDS).readTimeout(ms, TimeUnit.MILLISECONDS)
        if (n.user.isNotBlank()) {
            val cr = Credentials.basic(n.user, n.pass)
            b.proxyAuthenticator { _, r -> if (r.request.header("Proxy-Authorization") != null) null else r.request.newBuilder().header("Proxy-Authorization", cr).build() }
        }
        return b.build()
    }

    suspend fun testSingleProxy(n: ProxyNode): ProxyNode = withContext(Dispatchers.IO) {
        try {
            val t0 = System.currentTimeMillis()
            val req = Request.Builder().url("https://cloudflare.com/cdn-cgi/trace").header("User-Agent", "Mozilla/5.0").build()
            cl(n, 3500).newCall(req).execute().use { r ->
                val ms = System.currentTimeMillis() - t0
                if (r.isSuccessful && ms <= 2400) {
                    val body = r.body?.string().orEmpty()
                    if (body.contains("h=cloudflare.com")) {
                        val ip = Regex("""ip=([^\r\n]+)""").find(body)?.groupValues?.get(1)?.trim().orEmpty()
                        val loc = Regex("""loc=([^\r\n]+)""").find(body)?.groupValues?.get(1)?.trim().orEmpty()
                        val co = CountryCodes.toName(loc)
                        if (Regex("""^\d{1,3}(\.\d{1,3}){3}$""").matches(ip)) {
                            return@withContext n.copy(latencyMs = ms, exitIp = ip, country = co, isWorking = true)
                        }
                    }
                }
            }
        } catch (_: Exception) {}
        n.copy(isWorking = false)
    }

    suspend fun findCleanest(nodes: List<ProxyNode>): ProxyNode? = nodes.firstOrNull()

    fun applyProxy(node: ProxyNode, onDone: (Boolean, String) -> Unit) {
        activeNode = node
        val gp = geckoPort
        if (gp != null) sendToGecko(gp, node)
        onDone(true, "OK")
    }

    fun clearProxy(onDone: () -> Unit) {
        activeNode = null
        geckoPort?.postMessage(JSONObject().put("clear", true))
        onDone()
    }
}
