package com.galaxy.navi

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.*

data class HomeRefs(
    val root: LinearLayout,
    val subtitleTv: TextView,
    val blockedTv: TextView,
    val proxyTv: TextView,
    val exitIpTv: TextView,
    val centerSearchEt: EditText
)

object BrowserHomeView {
    fun build(
        activity: Activity,
        onOpenControls: () -> Unit,
        onOpenRadar: (Boolean) -> Unit,
        onCheckIp: () -> Unit,
        onSearch: (String) -> Unit
    ): HomeRefs {
        val d = { v: Int -> GalaxyColors.dp(activity, v) }
        val c = LinearLayout(activity).apply {
            orientation = 1
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(d(24), d(16), d(24), d(16))
        }

        // Espacio para la corona del eclipse animado del fondo
        c.addView(View(activity).apply { layoutParams = LinearLayout.LayoutParams(d(140), d(165)) })

        c.addView(TextView(activity).apply {
            text = "GALA
