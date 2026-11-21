package com.galaxy.navi

import android.app.Activity
import android.app.Dialog
import android.graphics.drawable.ColorDrawable
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView

object GeckoExtPopup {
    fun openSession(
        a: Activity,
        rt: GeckoRuntime,
        title: String
    ): GeckoResult<GeckoSession> {
        val d = { v: Int -> GalaxyColors.dp(a, v) }
        val s = GeckoSession().apply { open(rt) }
        val dlg = Dialog(a).apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            window?.setBackgroundDrawable(ColorDrawable(0))
            window?.setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
            )
        }
        s.contentDelegate = object : GeckoSession.ContentDelegate {
            override fun onCloseRequest(se: GeckoSession) {
                a.runOnUiThread { dlg.dismiss() }
            }
        }
        val root = LinearLayout(a).apply {
            orientation = 1
            setPadding(d(8), d(8), d(8), d(8))
            background = GalaxyColors.glassBox(
                a,
                0xF5060911.toInt(),
                0x44FFFFFF,
                16
            )
        }
        val top = LinearLayout(a).apply {
            orientation = 0
            gravity = 16
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = d(6)
            }
        }
        top.addView(TextView(a).apply {
            text = ti
