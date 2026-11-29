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
    fun show(a: Activity, tabs: List<BrowserTab>, actId: Int, onSel: (BrowserTab) -> Unit, onNew: () -> Unit, onClose: (BrowserTab) -> Unit, onAll: () -> Unit) {
        val d = { v: Int -> GalaxyColors.dp(a, v) }
        val dlg = Dialog(a).apply { requestWindowFeature(1); window?.setBackgroundDrawable(ColorDrawable(0)) }
        val root = LinearLayout(a).apply {
            orientation = 1; setPadding(d(14), d(14), d(14), d(14))
            background = GalaxyColors.box(a, GalaxyColors.BG, GalaxyColors.BORDER, 20)
        }

        // Barra superior: [+] [Tabs Count] [Cerrar todas]
        val top = LinearLayout(a).apply {
            orientation = 0; gravity = 16; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(10) }
        }
        val addBtn = ImageView(a).apply {
            setImageDrawable(GalaxyIcons.draw(a, "add", GalaxyColors.BLUE, 22))
            layoutParams = LinearLayout.LayoutParams(d(34), d(34)).apply { rightMargin = d(8) }
            setOnClickListener { dlg.dismiss(); onNew() }
        }
        val tit = TextView(a).apply {
            text = "${tabs.size} pestañas"; textSize = 15f; setTypeface(null, 1)
            setTextColor(GalaxyColors.TEXT); layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        }
        val clrBtn = TextView(a).apply {
            text = "Cerrar todas"; textSize = 12f; setTextColor(Color.parseColor("#EF4444"))
            setPadding(d(8), d(6), d(8), d(6)); setOnClickListener { dlg.dismiss(); onAll() }
        }
        top.addView(addBtn); top.addView(tit); top.addView(clrBtn); root.addView(top)

        // Cuadrícula de 2 columnas estilo Startpage
        val gv = GridView(a).apply { numColumns = 2; horizontalSpacing = d(10); verticalSpacing = d(10); layoutParams = LinearLayout.LayoutParams(-1, d(340)) }
        lateinit var ad: BaseAdapter
        ad = object : BaseAdapter() {
            override fun getCount() = tabs.size; override fun getItem(p: Int) = tabs[p]; override fun getItemId(p: Int) = p.toLong()
            override fun getView(p: Int, cv: View?, g: ViewGroup?): View {
                val tb = tabs[p]; val isAct = tb.id == actId
                val card = LinearLayout(a).apply {
                    orientation = 1; setPadding(d(6), d(6), d(6), d(6))
                    val stCol = if (isAct) GalaxyColors.BLUE else GalaxyColors.BORDER
                    background = GalaxyColors.box(a, GalaxyColors.SURFACE, stCol, 12, if (isAct) 2 else 1)
                    setOnClickListener { dlg.dismiss(); onSel(tb) }
                }
                val hdr = LinearLayout(a).apply { orientation = 0; gravity = 16; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(4) } }
                hdr.addView(TextView(a).apply {
                    text = if (tb.url == "galaxy://home") "Inicio" else tb.title.ifBlank { tb.url }
                    setTextColor(GalaxyColors.TEXT); textSize = 11f; setTypeface(null, 1); maxLines = 1; ellipsize = TextUtils.TruncateAt.END
                    layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
                })
                hdr.addView(TextView(a).apply {
                    text = "×"; textSize = 16f; setTextColor(GalaxyColors.MUTED); setPadding(d(6), 0, d(2), 0)
                    setOnClickListener { onClose(tb); tit.text = "${tabs.size} pestañas"; if (tabs.isEmpty()) dlg.dismiss() else ad.notifyDataSetChanged() }
                })
                val img = ImageView(a).apply {
                    scaleType = ImageView.ScaleType.CENTER_CROP; setBackgroundColor(GalaxyColors.BG)
                    layoutParams = LinearLayout.LayoutParams(-1, d(120))
                    if (tb.preview != null) setImageBitmap(tb.preview) else setImageDrawable(GalaxyIcons.draw(a, "home", GalaxyColors.MUTED, 26))
                }
                card.addView(hdr); card.addView(img); return card
            }
        }
        gv.adapter = ad; root.addView(gv)

        dlg.setContentView(root)
        dlg.window?.setLayout((a.resources.displayMetrics.widthPixels * 0.94).toInt(), -2); dlg.show()
    }
}
