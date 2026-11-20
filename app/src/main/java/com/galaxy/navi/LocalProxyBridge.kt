package com.galaxy.navi

import android.util.Base64
import java.net.*
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

object LocalProxyBridge {
    private val pool = Executors.newCachedThreadPool()
    private var server: ServerSocket? = null
    @Volatile private var nodes: List<ProxyNode> = emptyList()
    var localPort: Int = 0
        private set

    private val connCount = AtomicInteger(0); private val okCount = AtomicInteger(0); private val failCount = AtomicInteger(0)
    @Volatile var lastDetail: String = "Sin trafico"

    fun statusSummary() = "Con:${connCount.get()} OK:${okCount.get()} Err:${failCount.get()} ($lastDetail)"

    fun start(primary: ProxyNode, fallbacks: List<ProxyNode>): Int {
        stop(); connCount.set(0); okCount.set(0); failCount.set(0); lastDetail = "Listo"
        nodes = (listOf(primary)
