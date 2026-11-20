package com.galaxy.navi

import android.net.Uri
import org.json.*

object GalaxyImgViewerHtml {
    fun render(imgs: List<ImgItem>, pg: Int, eq: String): String {
        if (imgs.isEmpty()) return """<div class="card"><div class="t">Sin más imágenes</div><div class="s">Intenta otro proxy o modo directo.</div></div>"""
        val list = imgs.distinctBy { it.thumb }.take(60); val arr = JSONArray()
        val cards = list.mapIndexed { i, it ->
            val dom = try { Uri.parse(it.page).host?.removePrefix("www.") ?: "" } catch (_: Exception) { "" }
            arr.put(JSONObject().apply { put("t", it.title); put("th", it.thumb); put("f", it.full); put("p", it.page); put("d", dom) })
            """<div class="imgc" onclick="openImg($i)"><img src="${GalaxySearchHtml.esc(it.thumb)}" loading="lazy"><div class="imeta"><div class="itit">${GalaxySearchHtml.esc(it.title)}</div><div class="idom">${GalaxySearchHtml.esc(dom)}</div></div></div>"""
        }.joinToString("")
        return """<div class="grid">$cards</div><a class="more" href="https://galaxy.search/?mode=img&page=${pg + 1}&q=$eq">Cargar más imágenes (Pág ${pg + 1})</a>
        <div id="vw" class="vw"><div class="vh"><span id="vdom" class="vd"></span><button class="vc" onclick="vw.style.display='none'">Cerrar</button></div>
        <img id="vimg" class="vi"><div id="vtit" class="vt"></div><div class="vb"><a id="vgo" class="vgo">Ir a la página &gt;</a><a id="vraw" class="vraw">Ver foto</a></div>
        <div class="vr">MÁS IMÁGENES RELACIONADAS</div><div id="vrel" class="grid"></div></div>
        <script>var IMGS=$arr;function openImg(i){var x=IMGS[i],vw=document.getElementById('vw'),vi=document.getElementById('vimg'),vg=document.getElementById('vgo');vw.style.display='block';vw.scrollTop=0;document.getElementById('vdom').innerText=x.d||'Imagen';vi.onerror=function(){this.src=x.th;};vi.src=x.f;document.getElementById('vtit').innerText=x.t;if(x.p){vg.href=x.p;vg.style.display='block';}else{vg.style.display='none';}document.getElementById('vraw').href=x.f;var r='';for(var j=0;j<IMGS.length&&j<18;j++){if(j===i)continue;var m=IMGS[j];r+='<div class="imgc" onclick="openImg('+j+')"><img src="'+m.th+'"><div class="imeta"><div class="idom">'+(m.d||'')+'</div></div></div>';}document.getElementById('vrel').innerHTML=r;}</script>"""
    }
}
