package com.galaxy.navi

import android.graphics.Bitmap

object TabSnap {
    fun capture(tab: BrowserTab, onDone: () -> Unit = {}) {
        if (tab.url == "galaxy://home") { onDone(); return }
        try {
            tab.geckoView.capturePixels().accept({ bmp ->
                if (bmp != null) tab.preview = Bitmap.createScaledBitmap(bmp, 260, 380, true)
                onDone()
            }, { onDone() })
        } catch (_: Exception) { onDone() }
    }
}
