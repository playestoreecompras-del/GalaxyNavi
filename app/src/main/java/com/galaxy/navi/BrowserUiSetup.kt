package com.galaxy.navi

import android.app.Activity
import android.graphics.Color
import android.view.*
import android.view.inputmethod.InputMethodManager
import android.widget.*

data class UiRefs(
    val centerBox: FrameLayout,
    val home: HomeRefs,
    val errorBanner: LinearLayout,
    val errText: TextView,
    val urlInput: EditText,
    val progressBar: ProgressBar,
    val shieldBtn: ImageView,
    val proxyBtn: TextView,
    val tabCountBtn: TextView
)

object BrowserUiSetup {
    fun build(
        act: Activity,
        onH: () -> Unit,
        onFav: () -> Unit,
        onSearchTap: () -> Unit,
        onT: () -> Unit,
        onMenu: () -> Unit,
        onNav: (String) -> Unit,
        onCtrl: () -> Unit,
        onRad: (Boolean) -> Unit,
        onNext: () -> Unit,
        onDir: () -> Unit
    ): UiRefs {
        val d = { v: Int -> GalaxyColors.dp(act, v) }
        val root = FrameLayout(act).apply { fitsSystemWindows = true; setBackgroundColor(Color.BLACK) }
        root.addView(GalaxySpaceView(act), FrameLayout.LayoutParams(-1, -1))
        val col = LinearLayout(act).apply { orientation = 1; layoutParams = FrameLayout.LayoutParams(-1, -1) }

        // Barra superior fina para cuando navegas dentro de una web
        val top = UiBars.top(act, onCtrl, onNav, onRad)
        val cBox = FrameLayout(act).apply { layoutParams = LinearLayout.LayoutParams(-1, 0, 1f) }

        val home = BrowserHomeView.build(act, onCtrl, onRad, { onNav("https://ipinfo.io/json") }) { onNav(it) }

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

        // BARRA DE NAVEGACIÓN INFERIOR (5 BOTONES ESTILO MODERNO)
        val bot = LinearLayout(act).apply {
            orientation = 0
            gravity = 16
            background = GalaxyColors.glassBox(act, 0xFA05070C.toInt(), 0x22FFFFFF, 0)
            setPadding(d(6), d(6), d(6), d(6))
        }

        fun barBtn(iconName: String, fn: () -> Unit) = ImageView(act).apply {
            setImageDrawable(GalaxyIcons.draw(act, iconName, -1, 20))
            scaleType = ImageView.ScaleType.CENTER
            layoutParams = LinearLayout.LayoutParams(0, d(40), 1f)
            setOnClickListener { fn() }
        }

        // 1. Inicio
        bot.addView(barBtn("home") { onH() })

        // 2. Favoritos / Proxys VIP
        bot.addView(barBtn("history") { onFav() })

        // 3. Buscar (Lupa central)
        bot.addView(ImageView(act).apply {
            setImageDrawable(GalaxyIcons.draw(act, "ext", -1, 20))
            scaleType = ImageView.ScaleType.CENTER
            layoutParams = LinearLayout.LayoutParams(0, d(40), 1f)
            setOnClickListener { onSearchTap() }
        })

        // 4. Pestañas con contador
        val tCnt = TextView(act).apply {
            text = "1"
            textSize = 11f
            setTypeface(null, 1)
            setTextColor(-1)
            gravity = Gravity.CENTER
            background = GalaxyColors.glassBox(act, 0, -1, 6, 1)
            layoutParams = LinearLayout.LayoutParams(d(24), d(22))
        }
        val tWrap = FrameLayout(act).apply {
            layoutParams = LinearLayout.LayoutParams(0, d(40), 1f)
            addView(tCnt, FrameLayout.LayoutParams(d(24), d(22), Gravity.CENTER))
            setOnClickListener { onT() }
        }
        bot.addView(tWrap)

        // 5. Menú de 3 puntos (⋮)
        val menuBtn = TextView(act).apply {
            text = "⋮"
            textSize = 20f
            setTypeface(null, 1)
            setTextColor(-1)
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, d(40), 1f)
            setOnClickListener { onMenu() }
        }
        bot.addView(menuBtn)

        col.addView(top.bar)
        col.addView(cBox)
        col.addView(bot)
        root.addView(col)
        act.setContentView(root)

        return UiRefs(cBox, home, eBan, eTxt, top.url, top.pb, top.sh, top.px, tCnt)
    }
}
