package com.galaxy.navi

import android.content.Context
import android.net.Uri
import java.util.Collections

object AdBlocker {
    private const val PREFS = "galaxy_adblock"; private const val KEY = "custom"
    private val params = setOf("utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content", "fbclid", "gclid", "yclid", "mc_eid", "igshid", "ref_src", "si")
    private val custom = Collections.synchronizedSet(LinkedHashSet<String>())
    private val logs = Collections.synchronizedList(mutableListOf<String>())
    @Volatile var cleanedParamsCount = 0

    fun init(c: Context) {
        custom.clear(); c.getSharedPreferences(PREFS, 0).getStringSet(KEY, emptySet())?.let { custom.addAll(it) }
    }

    fun addCustomDomain(c: Context, raw: String): Boolean {
        val cl = raw.trim().lowercase().removePrefix("https://").removePrefix("http://").substringBefore("/")
        if (cl.isBlank() || !cl.contains(".")) return false
        custom.add(cl); c.getSharedPreferences(PREFS, 0).edit().putStringSet(KEY, custom.toSet()).apply(); return true
    }

    fun getCustomCount() = custom.size
    fun isCustomBlocked(url: String?): Boolean {
        val h = Uri.parse(url ?: return false).host?.lowercase() ?: return false
        val m = synchronized(custom) { custom.any { h == it || h.endsWith(".$it") } }
        if (m) logHost(h); return m
    }

    fun logBlocked(url: String?) { Uri.parse(url ?: return).host?.let { logHost(it) } }
    private fun logHost(h: String) { synchronized(logs) { logs.add(0, h); if (logs.size > 40) logs.removeAt(logs.lastIndex) } }
    fun getRecentLogs(): List<String> = synchronized(logs) { logs.toList() }

    fun cleanUrl(raw: String): String = try {
        val u = Uri.parse(raw); val ns = u.queryParameterNames; val dirty = ns.filter { it.lowercase() in params }
        if (dirty.isEmpty()) raw else {
            cleanedParamsCount += dirty.size; val b = u.buildUpon().clearQuery()
            for (n in ns) if (n.lowercase() !in params) u.getQueryParameters(n).forEach { b.appendQueryParameter(n, it) }
            b.build().toString()
        }
    } catch (_: Exception) { raw }
}
