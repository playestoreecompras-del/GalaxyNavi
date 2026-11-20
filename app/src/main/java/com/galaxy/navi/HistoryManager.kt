package com.galaxy.navi

import android.app.*
import android.content.Context
import android.graphics.drawable.ColorDrawable
import android.text.TextUtils
import android.view.*
import android.widget.*
import org.json.*
import java.text.SimpleDateFormat
import java.util.*

data class HistoryEntry(val title: String, val url: String, val timestamp: Long)

object HistoryManager {
    private const val PREFS = "galaxy_history"; private const val KEY = "items"

    fun add(context: Context, title: String, url: String) {
        if (url.isBlank() || url == "galaxy://home" || url == "about:blank") return
        val clean = title.ifBlank { url }.take(80)
        val cur = getAll(context).filterNot { it.url == url }.toMutableList()
        cur.add(0, HistoryEntry(clean, url, System.currentTimeMillis())); save(context, cur.take(100))
    }

    fun getAll(context: Context): List<HistoryEntry> {
        val raw = context.getSharedPreferences(PREFS, 0).getString(KEY, "[]") ?: "[]"; val out = mutableListOf<HistoryEntry>()
        try { val arr = JSONArray(raw); for (i in 0 until arr.length()) { val o = arr.getJSONObject(i); out.add(HistoryEntry(o.optString("t"), o.optString("u"), o.optLong("ts"))) } } catch (_: Exception) {}
        return out
    }

    fun clear(context: Context) { context.getSharedPreferences(PREFS, 0).edit().remove(KEY).apply() }

    private fun save(context: Context, list: List<HistoryEntry>) {
        val arr = JSONArray(); list.forEach { arr.put(JSONObject().apply { put("t", it.title); put("u", it.url); put("ts", it.timestamp) }) }
        context.getSharedPreferences(PREFS, 0).edit().putString(KEY, arr.toString()).apply()
    }

    fun showDialog(a: Activity, onSelectUrl: (String) -> Unit) {
        val d = { v: Int -> GalaxyColors.dp(a, v) }; var items = getAll(a); val fmt = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
        val dlg = Dialog(a).apply { requestWindowFeature(1); window?.setBackgroundDrawable(ColorDrawable(0)) }
        val root = LinearLayout(a).apply { orientation = 1; setPadding(d(16), d(16), d(16), d(16)); background = GalaxyColors.glassBox(a, 0xF5060911.toInt(), 0x44FFFFFF, 20) }
        val top = LinearLayout(a).apply { orientation = 0; gravity = 16; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(12) } }
        top.addView(TextView(a).apply { text = "HISTORIAL"; textSize = 15f; setTypeface(null, 1); setTextColor(-1); layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
        val clearBtn = ProxyDialogViews.pill(a, "Borrar Todo", 0xFF450A0A.toInt(), -1, 0xFF991B1B.toInt(), 11f).apply { setPadding(d(12), d(6), d(12), d(6)); layoutParams = LinearLayout.LayoutParams(-2, -2).apply { rightMargin = d(6) } }
        top.addView(clearBtn)
        top.addView(ProxyDialogViews.pill(a, "Cerrar", 0xFF141B2D.toInt(), GalaxyColors.TEXT_SECONDARY, sz = 11f).apply { setPadding(d(12), d(6), d(12), d(6)); setOnClickListener { dlg.dismiss() } })
        val emptyTv = TextView(a).apply { text = "No hay páginas en tu historial."; setTextColor(GalaxyColors.TEXT_SECONDARY); textSize = 13f; gravity = Gravity.CENTER
