package com.galaxy.navi

import kotlinx.coroutines.Job

data class BrowserState(
    var shields: Boolean = true,
    var darkWeb: Boolean = false,
    var blackHole: Boolean = false,
    var uaMode: Int = 0,
    var defaultUa: String = "",
    var autoRotate: Boolean = false,
    var rotateJob: Job? = null,
    var activeProxy: ProxyNode? = null,
    var workingProxies: List<ProxyNode> = emptyList()
)
