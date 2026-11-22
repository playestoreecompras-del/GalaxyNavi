package com.galaxy.navi

import android.content.Context
import android.graphics.*
import android.graphics.drawable.*

object GalaxyIcons {
    fun draw(ctx: Context, name: String, color: Int = Color.WHITE, dpSize: Int = 22): Drawable {
        val px = GalaxyColors.dp(ctx, dpSize).coerceAtLeast(24)
        val bmp = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp); val s = px / 24f
        val p = Paint(1).apply {
            this.color = color; style = Paint.Style.STROKE
            strokeWidth = 1.8f * s; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
        }
        val path = Path()
        when (name) {
            "home" -> {
                path.moveTo(4f * s, 11f * s); path.lineTo(12f * s, 4f * s); path.lineTo(20f * s, 11f * s)
                path.moveTo(6f * s, 10f * s); path.lineTo(6f * s, 19f * s); path.lineTo(18f * s, 19f * s); path.lineTo(18f * s, 10f * s)
            }
            "bookmark" -> {
                path.moveTo(6.5f * s, 4f * s); path.lineTo(17.5f * s, 4f * s); path.lineTo(17.5f * s, 20f * s)
                path.lineTo(12f * s, 15.5f * s); path.lineTo(6.5f * s, 20f * s); path.close()
            }
            "ext" -> {
                path.moveTo(5f * s, 7f * s); path.lineTo(9.5f * s, 7f * s); path.quadTo(9.5f * s, 3.5f * s, 12f * s, 3.5f * s); path.quadTo(14.5f * s, 3.5f * s, 14.5f * s, 7f * s)
                path.lineTo(18f * s, 7f * s); path.lineTo(18f * s, 10.5f * s); path.quadTo(21.5f * s, 10.5f * s, 21.5f * s, 13f * s); path.quadTo(21.5f * s, 15.5f * s, 18f * s, 15.5f * s)
                path.lineTo(18f * s, 19.5f * s); path.lineTo(5f * s, 19.5f * s); path.close()
            }
            "galaxy_shield", "shield" -> {
                // Escudo hexagonal espacial con círculo interior y anillo orbital (Foto 1)
                path.moveTo(12f * s, 3.8f * s); path.lineTo(18.5f * s, 6.5f * s); path.lineTo(18.5f * s, 14f * s)
                path.lineTo(12f * s, 21.2f * s); path.lineTo(5.5f * s, 14f * s); path.lineTo(5.5f * s, 6.5f * s); path.close()
                path.addCircle(12f * s, 12f * s, 4.3f * s, Path.Direction.CW)
                // Soportes laterales
                path.moveTo(3.6f * s, 7f * s); path.lineTo(3.6f * s, 14f * s); path.lineTo(5.5f * s, 17f * s)
                path.moveTo(20.4f * s, 7f * s); path.lineTo(20.4f * s, 14f * s); path.lineTo(18.5f * s, 17f * s)
                // Anillo orbital cruzado
                path.moveTo(1.5f * s, 15f * s); path.cubicTo(3.5f * s, 20f * s, 20.5f * s, 11f * s, 22.5f * s, 7f * s)
                path.cubicTo(24f * s, 5f * s, 16f * s, 9f * s, 1.5f * s, 15f * s)
            }
            "proxy_shield" -> {
                path.moveTo(12f * s, 3f * s); path.lineTo(19.5f * s, 6.5f * s); path.lineTo(19.5f * s, 13f * s)
                path.quadTo(19.5f * s, 18.5f * s, 12f * s, 21.5f * s); path.quadTo(4.5f * s, 18.5f * s, 4.5f * s, 13f * s)
                path.lineTo(4.5f * s, 6.5f * s); path.close()
                path.moveTo(4f * s, 12f * s); path.lineTo(10.5f * s, 12f * s)
                path.addCircle(12f * s, 12f * s, 1.8f * s, Path.Direction.CW)
                path.moveTo(13.2f * s, 10.8f * s); path.lineTo(18f * s, 7f * s)
                path.moveTo(16.2f * s, 7f * s); path.lineTo(18f * s, 7f * s); path.lineTo(18f * s, 8.8f * s)
                path.moveTo(11f * s, 13.5f * s); path.lineTo(7.5f * s, 17f * s)
                path.moveTo(7.5f * s, 15f * s); path.lineTo(7.5f * s, 17f * s); path.lineTo(9.5f * s, 17f * s)
            }
            "incognito" -> {
                path.moveTo(4f * s, 10f * s); path.lineTo(20f * s, 10f * s)
                path.moveTo(7f * s, 10f * s); path.lineTo(8f * s, 4.5f * s); path.lineTo(16f * s, 4.5f * s); path.lineTo(17f * s, 10f * s)
                path.addCircle(8f * s, 15f * s, 2.6f * s, Path.Direction.CW)
                path.addCircle(16f * s, 15f * s, 2.6f * s, Path.Direction.CW)
                path.moveTo(10.6f * s, 15f * s); path.lineTo(13.4f * s, 15f * s)
            }
            "desktop" -> {
                path.addRect(RectF(4f * s, 4f * s, 20f * s, 16f * s), Path.Direction.CW)
                path.moveTo(12f * s, 16f * s); path.lineTo(12f * s, 19.5f * s)
                path.moveTo(8f * s, 19.5f * s); path.lineTo(16f * s, 19.5f * s)
            }
            "translate" -> {
                path.moveTo(4f * s, 6f * s); path.lineTo(14f * s, 6f * s); path.moveTo(9f * s, 4f * s); path.lineTo(9f * s, 6f * s)
                path.moveTo(6.5f * s, 6f * s); path.quadTo(7.5f * s, 11f * s, 12f * s, 12.5f * s)
                path.moveTo(11.5f * s, 8f * s); path.quadTo(9f * s, 11f * s, 5f * s, 13f * s)
                path.moveTo(14f * s, 19f * s); path.lineTo(17.5f * s, 11f * s); path.lineTo(21f * s, 19f * s); path.moveTo(15.2f * s, 16.5f * s); path.lineTo(19.8f * s, 16.5f * s)
            }
            "download" -> {
                path.moveTo(12f * s, 4f * s); path.lineTo(12f * s, 15f * s)
                path.moveTo(7.5f * s, 11f * s); path.lineTo(12f * s, 15.5f * s); path.lineTo(16.5f * s, 11f * s)
                path.moveTo(5f * s, 19f * s); path.lineTo(19f * s, 19f * s)
            }
            "forward" -> { path.moveTo(9f * s, 5f * s); path.lineTo(16f * s, 12f * s); path.lineTo(9f * s, 19f * s) }
        }
        c.drawPath(path, p); return BitmapDrawable(ctx.resources, bmp)
    }
}
