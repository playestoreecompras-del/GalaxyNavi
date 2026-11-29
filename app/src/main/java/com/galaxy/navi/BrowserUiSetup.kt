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
    val urlInput: EditText,
    val progressBar: ProgressBar,
    val tabCountBtn: TextView,
    val errorBanner: LinearLayout = LinearLayout(rootFrame.context)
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
        onReload: () -> Unit
    ): UiRefs {
        val d = { v: Int -> GalaxyColors.dp(act, v) }
        val root = FrameLayout(act).apply { fitsSystemWindows = true; setBackgroundColor(GalaxyColors.BG) }
        root.addView(GalaxySpaceView(act), FrameLayout.LayoutParams(-1, -1))
        val col = LinearLayout(act).apply { orientation = 1; layoutParams = FrameLayout.LayoutParams(-1, -1) }

        val top = UiBars.top(act, onNav, onReload)
        top.bar.visibility = View.GONE

        val cBox = FrameLayout(act).apply { layoutParams = LinearLayout.LayoutParams(-1, 0, 1f) }
        val home = BrowserHomeView.build(act, { onNav(it) }, { onNav("https://api.country.is/") }, onExt)
        cBox.addView(home.root, FrameLayout.LayoutParams(-1, -1))

        val (bot, tCnt) = UiBars.bottom(act, onH, onBookmark, onExt, onT, onMenu)

        col.addView(top.bar)
        col.addView(cBox)
        col.addView(bot)
        root.addView(col)
        act.setContentView(root)

        return UiRefs(root, top.bar, cBox, home, top.url, top.pb, tCnt)
    }
}
