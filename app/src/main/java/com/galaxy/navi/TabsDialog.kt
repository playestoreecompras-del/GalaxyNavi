package com.galaxy.navi

import android.app.*
import android.graphics.*
import android.graphics.drawable.ColorDrawable
import android.text.TextUtils
import android.view.*
import android.widget.*
import org.mozilla.geckoview.*

data class BrowserTab(
    val id: Int, var title: String, var url: String, val session: GeckoSession,
    val geckoView: GeckoView, var canBack: Boolean = false, var canFwd: Boolean = false, var preview: Bitmap? = null
)

object TabsDialog {
    fun show(a: Activity, tabs: List<BrowserTab>, activeId: Int, onSel: (BrowserTab) -> Unit, onNew: () -> Unit, onClose: (BrowserTab) -> Unit, onAll: () -> Unit) {
        val d = { v: Int -> GalaxyColors.dp(a, v) }; val dk = 0xFF0D1322.toInt()
        val dlg = Dialog(a).apply { requestWindowFeature(1); window?.setBackgroundDrawable(ColorDrawable(0)) }
        val root = LinearLayout(a).apply { orientation = 1; setPadding(d(14), d(14), d(14), d(14)); background = GalaxyColors.glassBox(a, 0xF5060911.toInt(), 0x44FFFFFF, 20) }
        val top = LinearLayout(a).apply { orientation = 0; gravity = 16; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(10) } }
        val tit = TextView(a).apply { text = "PESTAÑAS (${tabs.size})"; textSize = 15f; setTypeface(null, 1); setTextColor(-1); layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
        top.addView(tit); top.addView(ProxyDialogViews.pill(a, "Cerrar", 0xFF141B2D.toInt(), GalaxyColors.TEXT_SECONDARY, sz = 11f).apply { setOnClickListener { dlg.dismiss() } })
        val gv = GridView(a).apply { numColumns = 2; horizontalSpacing = d(10); verticalSpacing = d(10); layoutParams = LinearLayout.LayoutParams(-1, d(300)) }
        lateinit var ad: BaseAdapter
        ad = object : BaseAdapter() {
            override fun getCount() = tabs.size; override fun getItem(p: Int) = tabs[p]; override fun getItemId(p: Int) = tabs[p].id.toLong()
            override fun getView(p: Int, cv: View?, g: ViewGroup?): View {
                val tb = tabs[p]; val act = tb.id == activeId
                val card = LinearLayout(a).apply { orientation = 1; setPadding(d(6), d(6), d(6), d(6)); background = GalaxyColors.glassBox(a, if (act) 0x1AFFFFFF else dk, if (act) -1 else 0x33FFFFFF, 12); setOnClickListener { dlg.dismiss(); onSel(tb) } }
                val hdr = LinearLayout(a).apply { orientation = 0; gravity = 16; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(4) } }
                hdr.addView(TextView(a).apply { text = if (tb.url == "galaxy://home") "Inicio" else tb.title.ifBlank { tb.url }; setTextColor(-1); textSize = 11f; setTypeface(null, 1); maxLines = 1; ellipsize = TextUtils.TruncateAt.END; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
                hdr.addView(TextView(a).apply { text = "×"; textSize = 16f; setTextColor(GalaxyColors.TEXT_SECONDARY); setPadding(d(6), 0, d(2), 0); setOnClickListener { onClose(tb); tit.text = "PESTAÑAS (${tabs.size})"; if (tabs.isEmpty()) dlg.dismiss() else ad.notifyDataSetChanged() } })
                val img = ImageView(a).apply { scaleType = ImageView.ScaleType.CENTER_CROP; setBackgroundColor(0xFF05070C.toInt()); layoutParams = LinearLayout.LayoutParams(-1, d(115)); if (tb.preview != null) setImageBitmap(tb.preview) else setImageDrawable(GalaxyIcons.draw(a, "home", 0x55FFFFFF, 26)) }
                card.addView(hdr); card.addView(img); return card
            }
        }
        gv.adapter = ad
        val btns = LinearLayout(a).apply { orientation = 0; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = d(10) } }
        btns.addView(ProxyDialogViews.pill(a, "+ Nueva Pestaña", -1, Color.BLACK, -1, 12f).apply { layoutParams = LinearLayout.LayoutParams(0, -2, 1.3f).apply { rightMargin = d(8) }; setOnClickListener { dlg.dismiss(); onNew() } })
        btns.addView(ProxyDialogViews.pill(a, "Cerrar Todas", 0xFF141B2D.toInt(), -1, sz = 11f).apply { layoutParams = LinearLayout.LayoutParams(0, -2, 0.9f); setOnClickListener { dlg.dismiss(); onAll() } })
        root.addView(top); root.addView(gv); root.addView(btns)
        dlg.setContentView(root); dlg.window?.setLayout((a.resources.displayMetrics.widthPixels * 0.94).toInt(), -2); dlg.show()
    }
}
