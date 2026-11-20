package com.galaxy.navi

import android.net.Uri
import org.json.*

object GalaxyImgViewerHtml {
    fun render(imgs: List<ImgItem>, pg: Int, eq: String): String {
        if (imgs.isEmpty()) return """<div class="card"><div class="t">Sin más imágenes</div><div class="s">Intenta otro proxy o modo directo.</div></div>"""
        val list = imgs.distinctBy { it.thumb }.take(60); val arr = JSONArray()
        fun domOf(u: String) = try { Uri.parse(u).host?.removePrefix("www.") ?: "" } catch (_: Exception) { "" }
        list.forEach { arr.put(JSONObject().apply { put("t", it.title); put("th", it.thumb); put("f", it.full); put("p", it.page); put("d", domOf(it.page)) }) }
        val cards = list.mapIndexed { i, it ->
            """<div class="imgc" onclick="oI($i)"><img src="${GalaxySearchHtml.esc(it.thumb)}" loading="lazy"><div class="imeta"><div class="itit">${GalaxySearchHtml.esc(it.title)}</div><div class="idom">${GalaxySearchHtml.esc(domOf(it.page))}</div></div></div>"""
        }.joinToString("")
        return """<div class="grid">$cards</div><a class="more" href="https://galaxy.search/?mode=img&page=${pg + 1}&q=$eq">Cargar más imágenes (Página ${pg + 1})</a>
        <div id="vw" style="dis
