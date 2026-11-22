package com.galaxy.navi

import android.net.Uri

object GalaxySearchHtml {
    fun esc(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

    fun renderWeb(q: String, p: ProxyNode?, items: List<SearchItem>, pg: Int = 1, inc: Boolean = false): String {
        val eq = Uri.encode(q)
        val body = if (items.isEmpty()) """<div class="card"><div class="t">Sin más resultados</div><div class="s">Cambia de proxy o prueba otra búsqueda.</div></div>"""
        else items.distinctBy { it.url }.take(60).joinToString("") {
            """<a class="card" href="${esc(it.url)}"><div class="u">${esc(it.url)}</div><div class="t">${esc(it.title)}</div><div class="s">${esc(it.snippet)}</div></a>"""
        } + """<a class="more" href="https://galaxy.search/?page=${pg + 1}&q=$eq">Cargar más (Pág ${pg + 1})</a>"""
        return wrap(q, p, false, pg, body, inc)
    }

    fun renderImages(q: String, p: ProxyNode?, imgs: List<ImgItem>, pg: Int = 1, inc: Boolean = false) =
        wrap(q, p, true, pg, GalaxyImgViewerHtml.render(imgs, pg, Uri.encode(q)), inc)

    private fun wrap(q: String, p: ProxyNode?, isImg: Boolean, pg: Int, body: String, inc: Boolean): String {
        val eq = Uri.encode(q); val m = if (isImg) "mode=img&" else ""
        return """<!DOCTYPE html><html><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><style>${GalaxySearchCss.get(inc)}</style></head><body>
        <div class="top"><div class="logo">GALAXY SEARCH</div><div class="sub">${if (p != null) "Proxy ${esc(p.address)} • Pág $pg" else "Motor independiente • Pág $pg"}</div>
        <form onsubmit="location.href='https://galaxy.search/?${m}q='+encodeURIComponent(document.getElementById('q').value);return false;">
        <input id="q" value="${esc(q)}" placeholder="Buscar..."><button type="submit">Ir</button></form></div>
        <div class="tabs"><a class="tab ${if (!isImg) "on" else ""}" href="https://galaxy.search/?q=$eq">Web</a>
        <a class="tab ${if (isImg) "on" else ""}" href="https://galaxy.search/?mode=img&q=$eq">Imágenes</a></div>$body</body></html>"""
    }
}
