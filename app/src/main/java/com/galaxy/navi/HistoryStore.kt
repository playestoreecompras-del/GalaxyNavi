package com.galaxy.navi

import android.content.Context
import org.json.*

data class HistoryEntry(val title: String, val url: String, val timestamp: Long)

object HistoryStore {
    private const val PREFS = "galaxy_history"
    private const val KEY = "items"

    fun add(c: Context, title: String, url: String) {
        if (url.isBlank() || url == "galaxy://home" || url == "about:blank") return
        val cur = getAll(c).filterNot { it.url == url }.toMutableList()
        cur.add(0, HistoryEntry(title.ifBlank { url }.take(80), url, System.currentTimeMillis()))
        save(c, cur.take(150))
    }

    fun getAll(c: Context): List<HistoryEntry> {
        val out = mutableListOf<HistoryEntry>()
        try {
            val a = JSONArray(c.getSharedPreferences(PREFS, 0).getString(KEY, "[]") ?: "[]")
            for (i in 0 until a.length()) {
                val o = a.getJSONObject(i)
                out.add(HistoryEntry(o.optString("t"), o.optString("u"), o.optLong("ts")))
            }
        } catch (_: Exception) {}
        return out
    }

    fun clearRange(c: Context, durationMs: Long) {
        if (durationMs <= 0) {
            c.getSharedPreferences(PREFS, 0).edit().remove(KEY).apply()
            return
        }
        val cutoff = System.currentTimeMillis() - durationMs
        val remaining = getAll(c).filter { it.timestamp < cutoff }
        save(c, remaining)
    }

    private fun save(c: Context, list: List<HistoryEntry>) {
        val arr = JSONArray()
        list.forEach { arr.put(JSONObject().apply { put("t", it.title); put("u", it.url); put("ts", it.timestamp) }) }
        c.getSharedPreferences(PREFS, 0).edit().putString(KEY, arr.toString()).apply()
    }
}
