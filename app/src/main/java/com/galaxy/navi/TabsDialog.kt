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
        val d = { v: Int -> GalaxyColors.dp(a, v) }
        val dlg = Dialog(a).apply { requestWindowFeature(1); window?.setBackgroundDrawable(ColorDrawable(0)) }
        val root = LinearLayout(a).apply { orientation = 1; setPadding(d(14), d(14), d(14), d(14)); background = GalaxyColors.glassBox(a, 0xF5060911.toInt(), 0x44FFFFFF, 20) }
        val top = LinearLayout(a).apply { orientation = 0; gravity = 16; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(10) } }
        val tit = TextView(a).apply { text = "PESTAÑAS (${tabs.size})"; textSize = 15f; setTypeface(null, 1); setText
