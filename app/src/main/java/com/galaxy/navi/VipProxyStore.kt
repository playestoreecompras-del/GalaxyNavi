package com.galaxy.navi

import android.content.Context
import org.json.*

data class ProxyNode(
    val host: String, val port: Int, val latencyMs: Long = -1L,
    val exitIp: String = "", val isWorking: Boolean = false,
    val protocol: String = "http", val user: String = "", val pass: String = "",
    val country: String = ""
) { val address: String get() = "$host:$port" }

object VipProxyStore {
    private const val PREFS = "galaxy_vip"; private const val KEY = "vip_list"

    fun getAll(c: Context): List<ProxyNode> {
        val raw = c.getSharedPreferences(PREFS, 0).getString(KEY, "[]") ?: "[]"
        val out = mutableListOf<ProxyNode>()
        try {
            val a = JSONArray(raw)
            for (i in 0 until a.length()) {
                val o = a.getJSONObject(i)
                out.add(ProxyNode(o.optString("h"), o.optInt("p"), o.optLong("ms", 100),
                    o.optString("ip", "VIP"), true, o.optString("pr", "http"),
                    o.optString("u", ""), o.optString("pw", ""), o.optString("co", "")))
            }
        } catch (_: Exception) {}
        return out
    }

    fun isVip(c: Context, n: ProxyNode) = getAll(c).any { it.address == n.address }

    fun toggle(c: Context, n: ProxyNode): Boolean {
        val cur = getAll(c).toMutableList()
        val ex = cur.any { it.address == n.address }
        if (ex) cur.removeAll { it.address == n.address } else cur.add(0, n)
        val a = JSONArray()
        cur.take(30).forEach { x ->
            a.put(JSONObject().apply {
                put("h", x.host); put("p", x.port); put("ms", x.latencyMs)
                put("ip", x.exitIp); put("pr", x.protocol); put("u", x.user); put("pw", x.pass); put("co", x.country)
            })
        }
        c.getSharedPreferences(PREFS, 0).edit().putString(KEY, a.toString()).apply()
        return !ex
    }

    fun resolveCountry(raw: String) = CountryCodes.resolve(raw)
}
