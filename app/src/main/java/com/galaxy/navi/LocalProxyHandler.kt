package com.galaxy.navi

import android.util.Base64
import java.net.*
import java.util.concurrent.ExecutorService

object LocalProxyHandler {
    fun handle(cl: Socket, pool: ExecutorService, nodes: List<ProxyNode>, onSt: (Boolean, String) -> Unit) {
        var up: Socket? = null
        try {
            cl.soTimeout = 45000; val cIn = cl.getInputStream(); val cOut = cl.getOutputStream()
            val raw = ProxyPipe.readHeaders(cIn) ?: run { cl.close(); return }
            val ps = raw.substringBefore("\r\n").split(" "); if (ps.size < 2) { cl.close(); return }
            if (ps[0].equals("CONNECT", true)) {
                val hp = ps[1].split(":"); val h = hp[0]; val pt = hp.getOrNull(1)?.toIntOrNull() ?: 443
                var used: ProxyNode? = null; var err = "Fail"
                for (n in nodes) { up = LocalProxyUpstream.openConnect(n, h, pt) { err = it }; if (up != null) { used = n; break } }
                val u = up ?: run { onSt(false, err); cOut.write("HTTP/1.1 502 Bad\r\n\r\n".toByteArray()); cl.close(); return }
                onSt(true, "OK ${used?.host}"); cOut.write("HTTP/1.1 200 Connection Established\r\n\r\n".toByteArray()); cOut.flush(); ProxyPipe.relay(pool, cl, u)
            } else {
                val n = nodes.firstOrNull() ?: run { cl.close(); return }
                val u = Socket().apply { connect(InetSocketAddress(n.host, n.port), 3000); soTimeout = 45000 }; up = u
                val oh = if (n.user.isNotBlank()) raw.replaceFirst("\r\n", "\r\nProxy-Authorization: Basic ${Base64.encodeToString("${n.user}:${n.pass}".toByteArray(), 2)}\r\n") else raw
                u.getOutputStream().apply { write(oh.toByteArray(Charsets.ISO_8859_1)); flush() }
                onSt(true, "HTTP ${n.host}"); ProxyPipe.relay(pool, cl, u)
            }
        } catch (e: Exception) { onSt(false, e.javaClass.simpleName); try { cl.close() } catch (_: Exception) {}; try { up?.close() } catch (_: Exception) {} }
    }
}
