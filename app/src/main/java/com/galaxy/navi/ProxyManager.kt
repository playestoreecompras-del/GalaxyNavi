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
    @Volatile var bridgeStatus = "Sin conectar"

    fun attachRuntime(rt: GeckoRuntime) {
        val md = object : WebExtension.MessageDelegate {
            override fun onConnect(port: WebExtension.Port) {
                geckoPort = port; bridgeStatus = "OK"; port.postMessage(JSONObject().put("port", LocalProxyBridge.localPort))
            }
        }
        rt.webExtensionController.ensureBuiltIn("resource://android/assets/proxy_ext/", "proxy@galaxynavi.app")
            .accept({ ext -> ext?.setMessageDelegate(md, "galaxynavi"); bridgeStatus = "Esperando" }, { e -> bridgeStatus = "Err: ${e?.message}" })
    }

    fun getVipProxies(c: Context) = VipProxyStore.getAll(c)
    fun isVip(c: Context, n: ProxyNode) = VipProxyStore.isVip(c, n)
    fun toggleVip(c: Context, n: ProxyNode) = VipProxyStore.toggle(c, n)
    fun resolveCountryCode(r: String) = VipProxyStore.resolveCountry(r)
    suspend fun fetchCandidates(m: Int = 120, code: String = "all") = withContext(Dispatchers.IO) { ProxySources.fetch(m, code) }

    suspend fun testProxies(cands: List<ProxyNode>, onP: (Int, Int, ProxyNode?) -> Unit): List<ProxyNode> = coroutineScope {
        val sem = Semaphore(20); val cnt = AtomicInteger(0); val tot = cands.size
        val res = cands.map { n -> async(Dispatchers.IO) { sem.withPermit { val r = testSingleProxy(n); val c = cnt.incrementAndGet(); withContext(Dispatchers.Main) { onP(c, tot, if (r.isWorking) r else null) }; r } } }.awaitAll().filter { it.isWorking }.sortedBy { it.latencyMs }
        lastWorkingList = res; res
    }

    private fun cl(n: ProxyNode, ms: Long): OkHttpClient {
        val b = ProxySources.baseClient.newBuilder().proxy(Proxy(if (n.protocol == "socks5") Proxy.Type.SOCKS else Proxy.Type.HTTP, InetSocketAddress(n.host, n.port))).connectTimeout(ms, TimeUnit.MILLISECONDS).readTimeout(ms, TimeUnit.MILLISECONDS)
        if (n.user.isNotBlank()) { val cr = Credentials.basic(n.user, n.pass); b.proxyAuthenticator { _, r -> if (r.request.header("Proxy-Authorization") != null) null else r.request.newBuilder().header("Proxy-Authorization", cr).build() } }
        return b.build()
    }

    suspend fun testSingleProxy(n: ProxyNode): ProxyNode = withContext(Dispatchers.IO) {
        try {
            val t0 = System.currentTimeMillis()
            val req = Request.Builder().url("https://api.country.is/").header("User-Agent", "Mozilla/5.0").build()
            cl(n, 3500).newCall(req).execute().use { r ->
                val ms = System.currentTimeMillis() - t0
                if (r.isSuccessful && ms <= 2500) {
                    val j = JSONObject(r.body?.string().orEmpty())
                    val ip = j.optString("ip").trim()
                    val co = CountryCodes.toName(j.optString("country"))
                    if (Regex("""^\d{1,3}(\.\d{1,3}){3}$""").matches(ip)) {
                        return@withContext n.copy(latencyMs = ms, exitIp = ip, country = co, isWorking = true)
                    }
                }
            }
        } catch (_: Exception) {}
        n.copy(isWorking = false)
    }

    suspend fun findCleanest(nodes: List<ProxyNode>): ProxyNode? {
        for (n in nodes.take(10)) {
            try {
                val c = cl(n, 4000)
                val ok = withContext(Dispatchers.IO) {
                    c.newCall(Request.Builder().url("https://example.com").build()).execute().use { it.isSuccessful } &&
                        c.newCall(Request.Builder().url("https://www.google.com/generate_204").build()).execute().use { it.code == 204 || it.isSuccessful }
                }; if (ok) return n
            } catch (_: Exception) {}
        }; return nodes.firstOrNull()
    }

    fun applyProxy(node: ProxyNode, onDone: (Boolean, String) -> Unit) {
        val port = LocalProxyBridge.start(node, if (node.user.isBlank()) lastWorkingList else emptyList())
        val gp = geckoPort
        if (gp == null) { onDone(false, "Proxy bridge: $bridgeStatus"); return }
        gp.postMessage(JSONObject().put("port", port)); onDone(true, "OK")
    }

    fun clearProxy(onDone: () -> Unit) { LocalProxyBridge.stop(); geckoPort?.postMessage(JSONObject().put("port", 0)); onDone() }
}
