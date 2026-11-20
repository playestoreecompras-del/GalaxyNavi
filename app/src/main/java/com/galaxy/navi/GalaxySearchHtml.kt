package com.galaxy.navi

import android.net.Uri

object GalaxySearchHtml {
    fun esc(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

    fun renderWeb(q: String, p: ProxyNode?, items: List<SearchItem>, pg: Int = 1): String {
        val eq = Uri.encode(q)
        val body = if (items.isEmpty()) """<div class="card"><div class="t">Sin más resultados</div><div class="s">Cambia de proxy en ON/PROXY o prueba otra búsqueda.</div></div>"""
        else items.distinctBy { it.url }.take(60).joinToString("") {
            """<a class="card" href="${esc(it.url)}"><div class="u">${esc(it.url)}</div><div class="t">${esc(it.title)}</div><div class="s">${esc(it.snippet)}</div></a>"""
        } + """<a class="more" href="https://galaxy.search/?page=${pg + 1}&q=$eq">Cargar más resultados (Pág ${pg + 1})</a>"""
        return wrap(q, p, false, pg, body)
    }

    fun renderImages(q: String, p: ProxyNode?, imgs: List<ImgItem>, pg: Int = 1) =
        wrap(q, p, true, pg, GalaxyImgViewerHtml.render(imgs, pg, Uri.encode(q)))

    private fun wrap(q: String, p: ProxyNode?, isImg: Boolean, pg: Int, body: String): String {
        val eq = Uri.encode(q); val m = if (isImg) "mode=img&" else ""
        return """<!DOCTYPE html><html><head><meta name="viewport" content="width=device-width,initial-scale=1"><style>
          body{margin:0;padding:14px;background:#000;color:#FFF;font-family:sans-serif}.top{text-align:center;margin-bottom:12px}
          .logo{font-weight:800;letter-spacing:2px;font-size:15px}.sub{font-size:11px;color:#94A3B8;margin-top:2px}
          form{display:flex;gap:8px;margin-top:10px}input{flex:1;padding:10px 14px;border-radius:20px;border:1px solid #444;background:#080C16;color:#FFF;font-size:14px;outline:none}
          button{padding:10px 16px;border-radius:20px;border:none;background:#FFF;color:#000;font-weight:bold}
          .tabs{display:flex;gap:8px;margin:10px 0 12px}.tab{flex:1;text-align:center;padding:8px;border-radius:10px;text-decoration:none;font-size:12px;font-weight:bold;background:#080C16;color:#94A3B8;border:1px solid #1E293B}
          .on{background:#FFF;color:#000;border-color:#FFF}.card{display:block;text-decoration:none;background:#080C16;border:1px solid #1E293B;border-radius:14px;padding:12px;margin-bottom:10px}
          .u{font-size:11px;color:#94A3B8;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;margin-bottom:4px}.t{font-size:15px;font-weight:bold;color:#FFF;margin-bottom:4px}.s{font-size:12px;color:#CBD5E1}
          .grid{display:grid;grid-template-columns:1fr 1fr;gap:8px}.imgc{background:#080C16;border:1px solid #1E293B;border-radius:12px;overflow:hidden}
          .imgc img{width:100%;height:155px;object-fit:cover;display:block}.imeta{padding:6px 8px}.itit{font-size:11px;color:#FFF;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}.idom{font-size:10px;color:#94A3B8}
          .more{display:block;text-align:center;margin:14px 0;padding:12px;border-radius:12px;background:#FFF;color:#000;text-decoration:none;font-weight:bold;font-size:13px}
          .vw{display:none;position:fixed;inset:0;background:#000;z-index:99;overflow-y:auto;padding:14px}.vh{display:flex;align-items:center;justify-content:space-between;margin-bottom:10px}
          .vd{font-size:13px;font-weight:bold;color:#94A3B8}.vc{background:#141B2D;color:#FFF;border:1px solid #334155;border-radius:10px;padding:6px 12px}
          .vi{width:100%;max-height:55vh;object-fit:contain;border-radius:12px;background:#080C16}.vt{font-size:15px;font-weight:bold;margin:10px 0}
          .vb{display:flex;gap:8px;margin-bottom:16px}.vgo{flex:1;text-align:center;padding:11px;border-radius:12
