package com.galaxy.navi

object GalaxySearchCss {
    fun get(inc: Boolean): String {
        val bg = if (inc) "#FFFFFF" else "#000000"
        val fg = if (inc) "#000000" else "#FFFFFF"
        val sub = if (inc) "#475569" else "#94A3B8"
        val cBg = if (inc) "#F1F5F9" else "#080C16"
        val cBr = if (inc) "#CBD5E1" else "#1E293B"
        val btnBg = if (inc) "#000000" else "#FFFFFF"
        val btnFg = if (inc) "#FFFFFF" else "#000000"
        val sCol = if (inc) "#334155" else "#CBD5E1"

        return "body{margin:0;padding:14px;background:$bg;color:$fg;font-family:sans-serif}" +
            ".top{text-align:center;margin-bottom:12px}.logo{font-weight:800;letter-spacing:2px;font-size:15px}.sub{font-size:11px;color:$sub;margin-top:2px}" +
            "form{display:flex;gap:8px;margin-top:10px}input{flex:1;padding:10px 14px;border-radius:20px;border:1px solid $cBr;background:$cBg;color:$fg;font-size:14px;outline:none}" +
            "button{padding:10px 16px;border-radius:20px;border:none;background:$btnBg;color:$btnFg;font-weight:bold}" +
            ".tabs{display:flex;gap:8px;margin:10px 0 12px}.tab{flex:1;text-align:center;padding:8px;border-radius:10px;text-decoration:none;font-size:12px;font-weight:bold;background:$cBg;color:$sub;border:1px solid $cBr}" +
            ".on{background:$btnBg;color:$btnFg;border-color:$btnBg}.card{display:block;text-decoration:none;background:$cBg;border:1px solid $cBr;border-radius:14px;padding:12px;margin-bottom:10px}" +
            ".u{font-size:11px;color:$sub;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;margin-bottom:4px}.t{font-size:15px;font-weight:bold;color:$fg;margin-bottom:4px}.s{font-size:12px;color:$sCol}" +
            ".grid{display:grid;grid-template-columns:1fr 1fr;gap:8px}.imgc{background:$cBg;border:1px solid $cBr;border-radius:12px;overflow:hidden}" +
            ".imgc img{width:100%;height:155px;object-fit:cover;display:block}.imeta{padding:6px 8px}.itit{font-size:11px;color:$fg;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}.idom{font-size:10px;color:$sub}" +
            ".more{display:block;text-align:center;margin:14px 0;padding:12px;border-radius:12px;background:$btnBg;color:$btnFg;text-decoration:none;font-weight:bold;font-size:13px}" +
            ".vw{display:none;position:fixed;inset:0;background:$bg;z-index:99;overflow-y:auto;padding:14px}.vh{display:flex;align-items:center;justify-content:space-between;margin-bottom:10px}.vd{font-size:13px;font-weight:bold;color:$sub}" +
            ".vc{background:$cBg;color:$fg;border:1px solid $cBr;border-radius:10px;padding:6px 12px}.vi{width:100%;max-height:55vh;object-fit:contain;border-radius:12px;background:$cBg}.vt{font-size:15px;font-weight:bold;margin:10px 0;color:$fg}" +
            ".vb{display:flex;gap:8px;margin-bottom:16px}.vgo{flex:1;text-align:center;padding:11px;border-radius:12px;background:$btnBg;color:$btnFg;font-weight:bold;text-decoration:none;font-size:13px}" +
            ".vraw{padding:11px 14px;border-radius:12px;background:$cBg;color:$fg;border:1px solid $cBr;text-decoration:none;font-size:12px}.vr{font-size:12px;color:$sub;margin-bottom:8px;font-weight:bold}"
    }
}
