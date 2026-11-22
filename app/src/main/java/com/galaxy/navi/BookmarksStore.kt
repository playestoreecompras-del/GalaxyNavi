package com.galaxy.navi

import android.content.Context
import org.json.*

data class BookmarkItem(val title: String, val url: String)

object BookmarksStore {
    private const val PREFS = "galaxy_bookmarks"; private const val KEY = "items"

    fun getAll(c: Context): List<BookmarkItem> {
        val raw = c.getSharedPreferences(PREFS, 0).getString(KEY, "[]") ?: "[]"
        val out = mutableListOf<BookmarkItem>()
        try {
            val a = JSONArray(raw)
            for (i in 0 until a.length()) {
                val o = a.getJSONObject(i)
                out.add(BookmarkItem(o.optString("t"), o.optString("u")))
            }
        } catch (_: Exception) {}
        return out
    }

    fun add(c: Context, title: String, url: String): Boolean {
        if (url.isBlank() || url == "galaxy://home") return false
        val cur = getAll(c).filterNot { it.url == url }.toMutableList()
        cur.add(0, BookmarkItem(title.ifBlank { url }.take(80), url))
        val a = JSONArray()
        cur.take(100).forEach { a.put(JSONObject().apply { put("t", it.title); put("u", it.url) }) }
        c.getSharedPreferences(PREFS, 0).edit().putString(KEY, a.toString()).apply()
        return true
    }

    fun remove(c: Context, url: String) {
        val cur = getAll(c).filterNot { it.url == url }
        val a = JSONArray()
        cur.forEach { a.put(JSONObject().apply { put("t", it.title); put("u", it.url) }) }
        c.getSharedPreferences(PREFS, 0).edit().putString(KEY, a.toString()).apply()
    }
}
