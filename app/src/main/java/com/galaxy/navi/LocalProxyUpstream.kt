package com.galaxy.navi

import android.util.Base64
import java.io.*
import java.net.*

object LocalProxyUpstream {
    fun openConnect(n: ProxyNode, host: String, port: Int, onInfo: (String) -> Unit): Socket? {
        val s = Socket()
        return try {
            s.connect(InetSocketAddress(n.host, n.port), 2500); s.soTimeout = 3500
            val uIn = s.getInputStream(); val uOut = s.getOutputStream()
            if (n.protocol == "socks5") {
                val u = n.user.toByteArray(); val p = n.pass.toByteArray()
                uOut.write(if (u.isNotEmpty()) byteArrayOf(5, 2, 0, 2) else byteArrayOf(5, 1, 0)); uOut.flush()
                val g = ByteArray(2); if (uIn.read(g) != 2 || g[0] != 5.toByte()) throw Exception("S5")
                if (g[1] == 2.toByte()) {
                    uOut.write(byteArrayOf(1, u.size.toByte()) + u + byteArrayOf(p.size.toByte()) + p); uOut.flush()
                    val ar = ByteArray(2); if (uIn.read(ar) != 2 || ar[1] != 0.toByte()) throw Exception("Auth")
                } else if (g[1] != 0.toByte()) throw Exception("Meth")
                val hb = host.toByteArray()
                uOut.write(byteArrayOf(5, 1, 0, 3, hb.size.toByte()) + hb + byteArrayOf((port shr 8).toByte(), (port and 0xFF).toByte())); uOut.flush()
                val rep = ByteArray(4); if (uIn.read(rep) != 4 || rep[1] != 0.toByte()) throw Exception("Rep")
                val skip = when (rep[3].toInt()) { 1 -> 6; 3 -> uIn.read() + 2; 4 -> 18; else -> throw Exception("At") }
                repeat(skip) { if (uIn.read() == -1) throw Exception("Eof") }
                s.soTimeout = 45000; s
            } else {
                val sb = StringBuilder("CONNECT $host:$port HTTP/1.1\r\nHost: $host:$port\r\nProxy-Connection: Keep-Alive\r\nUser-Agent: Mozilla/5.0\r\n")
                if (n.user.isNotBlank()) sb.append("Proxy-Authorization: Basic ${Base64.encodeToString("${n.user}:${n.pass}".toByteArray(), Base64.NO_WRAP)}\r\n")
                sb.append("\r\n"); uOut.write(sb.toString().toByteArray(Charsets.ISO_8859_1)); uOut.flush()
                val st = readStatus(uIn) ?: throw Exception("NoResp")
                if (st.contains(" 200")) { s.soTimeout = 45000; s } else { onInfo(st.take(22)); s.close(); null }
            }
        } catch (e: Exception) { onInfo("${n.host}:${e.javaClass.simpleName.take(8)}"); try { s.close() } catch (_: Exception) {}; null }
    }

    private fun readStatus(inp: InputStream): String? {
        val sb = StringBuilder(); var first: String? = null
        while (sb.length < 4096) {
            val b = inp.read(); if (b == -1) return first
            if (b == 10) { val l = sb.toString().trimEnd('\r'); sb.setLength(0); if (first == null) { if (l.isNotEmpty()) first = l } else if (l.isEmpty()) return first }
            else sb.append(b.toChar())
        }
        return first
    }
}
