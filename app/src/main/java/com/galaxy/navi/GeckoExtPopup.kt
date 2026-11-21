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
            text = title
            textSize = 14f
            setTypeface(null, 1)
            setTextColor(-1)
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        })
        top.addView(
            ProxyDialogViews.pill(
                a,
                "Cerrar",
                0xFF141B2D.toInt(),
                GalaxyColors.TEXT_SECONDARY,
                sz = 11f
            ).apply {
                setPadding(d(12), d(6), d(12), d(6))
                setOnClickListener { dlg.dismiss() }
            }
        )

        val dm = a.resources.displayMetrics
        val hPx = (dm.heightPixels * 0.82).toInt()

        val gv = GeckoView(a).apply {
            setViewBackend(GeckoView.BACKEND_TEXTURE_VIEW)
            setSession(s)
            layoutParams = LinearLayout.LayoutParams(-1, hPx)
        }
        dlg.setOnDismissListener {
            try { s.close() } catch (_: Exception) {}
        }
        root.addView(top)
        root.addView(gv)
        dlg.setContentView(root)
        dlg.window?.setLayout(
            (dm.widthPixels * 0.96).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dlg.show()
        return GeckoResult.fromValue(s)
    }

    fun openUrl(a: Activity, rt: GeckoRuntime, title: String, url: String) {
        val res = openSession(a, rt, title)
        res.accept({ s ->
            s?.load(GeckoSession.Loader().uri(url))
        }, {})
    }
}
