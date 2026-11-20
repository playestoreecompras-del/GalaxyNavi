package com.galaxy.navi

import android.content.Context
import org.json.*

data class ProxyNode(
    val host: String, val port: Int, val latencyMs: Long = -1L, val exitIp: String = "",
    val isWorking: Boolean = false, val protocol: String = "http", val user: String = "", val pass: String = ""
) { val address: String get() = "$host:$port" }

object VipProxyStore {
    private const val PREFS = "galaxy_vip"; private const val KEY = "vip_list"

    fun getAll(c: Context): List<ProxyNode> {
        val raw = c.getSharedPreferences(PREFS, 0).getString(KEY, "[]") ?: "[]"
        val out = mutableListOf<ProxyNode>()
        try {
            val a = JSONArray(raw)
            for (i in 0 until a.length()) { val o = a.getJSONObject(i); out.add(ProxyNode(o.optString("h"), o.optInt("p")
