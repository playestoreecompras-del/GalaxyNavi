package com.galaxy.navi

import java.net.*
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

object LocalProxyBridge {
    private val pool = Executors.newCachedThreadPool()
    private var server: ServerSocket? = null
    @Volatile private var nodes: List<ProxyNode> = emptyList()
    var localPort = 0; private set
    private val cCnt = AtomicInteger(0); private val oCnt = AtomicInteger(0); private val fCnt = AtomicInteger(0)
    @Volatile var lastDetail = "Sin trafico"

    fun statusSummary() = "Con:${cCnt.get()} OK:${oCnt.get()} Err:${fCnt.get()} ($lastDetail)"
    fun stop() { try { server?.close() } catch (_: Exception) {}; server = null; localPort = 0 }

    fun start(p: ProxyNode, fb: List<ProxyNode>): Int {
        stop(); cCnt.set(0); oCnt.set(0); fCnt.set(0); lastDetail = "Listo"
        nodes = (listOf(p) + fb.filter { it.address != p.address }).take(3)
        val ss = ServerSocket(0, 64, InetAddress.getByName("127.0.0.1"))
        server = ss; localPort = ss.localPort
        pool.execute {
            while (!ss.isClosed) try {
                val c = ss.accept(); cCnt.incrementAndGet()
                pool.execute { LocalProxyHandler.handle(c, pool, nodes) { ok, msg -> if (ok) oCnt.incrementAndGet() else fCnt.incrementAndGet(); lastDetail = msg } }
            } catch (_: Exception) { break }
        }
        return localPort
    }
}
