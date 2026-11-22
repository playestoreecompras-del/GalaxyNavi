package com.galaxy.navi

import android.app.Activity
import android.graphics.*
import android.os.Build
import android.view.View

object ThemeInverter {
    private val invertMatrix = ColorMatrix(floatArrayOf(
        -1f,  0f,  0f, 0f, 255f,
         0f, -1f,  0f, 0f, 255f,
         0f,  0f, -1f, 0f, 255f,
         0f,  0f,  0f, 1f,   0f
    ))
    private val invertPaint = Paint().apply { colorFilter = ColorMatrixColorFilter(invertMatrix) }

    fun apply(a: Activity, root: View, isIncognito: Boolean) {
        if (isIncognito) {
            root.setLayerType(View.LAYER_TYPE_HARDWARE, invertPaint)
            a.window.statusBarColor = Color.WHITE
            a.window.navigationBarColor = Color.WHITE
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                @Suppress("DEPRECATION")
                a.window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR else 0
            }
        } else {
            root.setLayerType(View.LAYER_TYPE_NONE, null)
            a.window.statusBarColor = Color.BLACK
            a.window.navigationBarColor = Color.BLACK
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                @Suppress("DEPRECATION")
                a.window.decorView.systemUiVisibility = 0
            }
        }
    }
}
