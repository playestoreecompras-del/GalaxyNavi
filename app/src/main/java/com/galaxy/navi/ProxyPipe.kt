package com.galaxy.navi

import java.io.*
import java.net.Socket
import java.util.concurrent.ExecutorService

object ProxyPipe {
    fun relay(pool: ExecutorService, a: Socket, b: Socket) {
        val done = { try { a.close() } catch (_: Exception) {}; try { b.close() } catch (_: Exception) {} }
        pool.execute { pipe(a.getInputStream(), b.getOutputStream(), done) }
        pipe(b.getInputStream(), a.getOutputStream(), done)
    }

    private fun pipe(inp: InputStream, out: OutputStream, done: () -> Unit) {
        val buf = ByteArray(16384)
        try { while (true) { val n = inp.read(buf); if (n <= 0) break; out.write(buf, 0, n); out.flush() } }
        catch (_: Exception) {} finally { done() }
    }

    fun readHeaders(inp: InputStream): String? {
        val baos = ByteArrayOutputStream(); var st = 0
        while (baos.size() < 16384) {
            val b = inp.read(); if (b == -1) return null; baos.write(b)
            st = when { st == 0 && b == 13 -> 1; st == 1 && b == 10 -> 2; st == 2 && b == 13 -> 3; st == 3 && b == 10 -> 4; b == 13 -> 1; else -> 0 }
            if (st == 4) return String(baos.toByteArray(), Charsets.ISO_8859_1)
        }
        return null
    }
}
