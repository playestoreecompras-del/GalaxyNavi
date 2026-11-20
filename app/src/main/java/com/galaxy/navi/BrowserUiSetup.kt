package com.galaxy.navi

import android.app.Activity
import android.graphics.Color
import android.view.*
import android.view.inputmethod.InputMethodManager
import android.widget.*

data class UiRefs(
    val centerBox: FrameLayout, val home: HomeRefs, val errorBanner: LinearLayout,
    val errText: TextView, val urlInput: EditText, val progressBar: ProgressBar,
    val shieldBtn: ImageView, val proxyBtn: TextView, val tabCountBtn: TextView
)

object BrowserUiSetup {
    fun build(
        act: Activity, getCur: () -> String, canB: () -> Boolean, canF: () -> Boolean,
        onB: () -> Unit, onF: () -> Unit, onH: () -> Unit, onT: () -> Unit, onExt: () -> Unit,
        onHis: () -> Unit, onRel: () -> Unit, onClr: () -> Unit, onNav: (String) -> Unit,
        onCtrl: () -> Unit, onRad: (Boolean) -> Unit, onNext: () -> Unit, onDir: () -> Unit
    ): UiRefs {
        val d = { v: Int -> GalaxyColors.dp(act, v) }
        val root = FrameLayout(act).apply { fitsSystemWindows = true; setBackgroundColor(Color.BLACK) }
        root.addView(GalaxySpaceView(act), FrameLayout.LayoutParams(-1, -1))
        val col = LinearLayout(act).apply { orientation = 1; layoutParams = FrameLayout.LayoutParams(-1, -1) }
        val top = UiBars.top(act, onCtrl, onNav, onRad)
        val cBox = FrameLayout(act).apply { layoutParams = LinearLayout.LayoutParams(-1, 0, 1f) }
        val home = BrowserHomeView.build(act, onCtrl, onRad, { onNav("https://ipinfo.io/json") }) {
            top.url.requestFocus(); (act.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager).showSoftInput(top.url, 1)
        }
        val eTxt = TextView(act).apply { text = "Error proxy"; setTextColor(-1); textSize = 11f; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
        val eBan = LinearLayout(act).apply {
            orientation = 0; gravity = 16; visibility = View.GONE; background = GalaxyColors.glassBox(act, 0xEE0A0E17.toInt(), -1, 12); setPadding(d(10), d(8), d(10), d(8))
            addView(eTxt); addView(Button(act).apply { text = "Otro"; textSize = 11f; setTextColor(Color.BLACK); setBackgroundColor(-1); setOnClickListener { onNext() } })
            addView(Button(act).apply { text = "Directo"; textSize = 11f; setTextColor(-1); setBackgroundColor(0xFF1E293B.toInt()); setOnClickListener { onDir() } })
        }
        cBox.addView(home.root, FrameLayout.LayoutParams(-1, -1)); cBox.addView(eBan, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM).apply { setMargins(d(10), 0, d(10), d(10)) })
        val (bot, tCnt) = UiBars.bottom(act, getCur, canB, canF, onB, onF, onH, onT, onExt, onHis, onRel, onClr)
        col.addView(top.bar); col.addView(cBox); col.addView(bot); root.addView(col); act.setContentView(root)
        return UiRefs(cBox, home, eBan, eTxt, top.url, top.pb, top.sh, top.px, tCnt)
    }
}
