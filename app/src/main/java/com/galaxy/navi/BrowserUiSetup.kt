package com.galaxy.navi

import android.app.Activity
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*

data class UiRefs(
    val rootFrame: FrameLayout,
    val topBar: LinearLayout,
    val centerBox: FrameLayout,
    val home: HomeRefs,
    val errorBanner: LinearLayout,
    val errText: TextView,
    val urlInput: EditText,
    val progressBar: ProgressBar,
    val tabCountBtn: TextView
)

object BrowserUiSetup {
    fun build(
        act: Activity,
        onH: () -> Unit,
        onBookmark: () -> Unit,
        onExt: () -> Unit,
        onT: () -> Unit,
        onMenu: () -> Unit,
        onNav: (String) -> Unit,
        onReload: () -> Unit,
        onCtrl: () -> Unit,
        onRad: (Boolean) -> Unit,
        onNext: () -> Unit,
        onDir: () -> Unit
    ): UiRefs {
        val d = { v: Int -> GalaxyColors.dp(act, v) }
        val root = FrameLayout(act).apply { fitsSystemWindows = true; setBackgroundColor(Color.BLACK) }
        root.addView(GalaxySpaceView(act), FrameLayout.LayoutParams(-1, -1))
        val col = LinearLayout(act).apply { orientation = 1; layoutParams = FrameLayout.LayoutParams(-1, -1) }

        val top = UiBars.top(act, onNav, onReload)
        top.bar.visibility = View.GONE

        val cBox = FrameLayout(act).apply { layoutParams = LinearLayout.LayoutParams(-1, 0, 1f) }
        val home = BrowserHomeView.build(act, onCtrl, onRad, { onNav("https://api.country.is/") }) { onNav(it) }

        val eTxt = TextView(act).apply { text = "Error proxy"; setTextColor(-1); textSize = 11f; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
        val eBan = LinearLayout(act).apply {
            orientation = 0; gravity = 16; visibility = View.GONE
            background = GalaxyColors.glassBox(act, 0xEE0A0E17.toInt(), -1, 12)
            setPadding(d(10), d(8), d(10), d(8))
            addView(eTxt)
            addView(Button(act).apply { text = "Otro"; textSize = 11f; setTextColor(Color.BLACK); setBackgroundColor(-1); setOnClickListener { onNext() } })
            addView(Button(act).apply { text = "Directo"; textSize = 11f; setTextColor(-1); setBackgroundColor(0xFF1E293B.toInt()); setOnClickListener { onDir() } })
        }
        cBox.addView(home.root, FrameLayout.LayoutParams(-1, -1))
        cBox.addView(eBan, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM).apply { setMargins(d(10), 0, d(10), d(10)) })

        val (bot, tCnt) = UiBars.bottom(act, onH, onBookmark, onExt, onT, onMenu)

        col.addView(top.bar)
        col.addView(cBox)
        col.addView(bot)
        root.addView(col)
        act.setContentView(root)

        return UiRefs(root, top.bar, cBox, home, eBan, eTxt, top.url, top.pb, tCnt)
    }
}
