package com.galaxy.navi

import android.app.Activity
import android.os.*
import kotlinx.coroutines.*
import org.mozilla.geckoview.*
import java.lang.ref.WeakReference

object GeckoExtManager {
    private val sc = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val main = Handler(Looper.getMainLooper())
    private var rtR: GeckoRuntime? = null; private var aR: WeakReference<Activity>? = null; private var sR: WeakReference<GeckoSession>? = null
    val installed = mutableListOf<WebExtension>(); val defA = HashMap<String, WebExtension.Action>(); val sesA = HashMap<String, WebExtension.Action>()
    @Volatile private var popOpened = false

    fun init(a: Activity, rt: GeckoRuntime) {
        rtR = rt; aR = WeakReference(a)
        rt.webExtensionController.promptDelegate = object : WebExtensionController.PromptDelegate {
            override fun onInstallPromptRequest(e: WebExtension, p: Array<String>, o: Array<String>, dp: Array<String>) =
                GeckoResult.fromValue(WebExtension.PermissionPromptResponse(true, true, false))
        }; refresh()
    }

    fun attachSession(s: GeckoSession) { sR = WeakReference(s); installed.forEach { s.webExtensionController.setActionDelegate(it, del(true)) } }

    private fun del(ses: Boolean) = object : WebExtension.ActionDelegate {
        override fun onBrowserAction(e: WebExtension, s: GeckoSession?, act: WebExtension.Action) { if (ses && s != null) sesA[e.id] = act else defA[e.id] = act }
        override fun onPageAction(e: WebExtension, s: GeckoSession?, act: WebExtension.Action) { if (ses && s != null) sesA[e.id] = act else defA[e.id] = act }
        override fun onTogglePopup(e: WebExtension, act: WebExtension.Action) = pop(e)
        override fun onOpenPopup(e: WebExtension, act: WebExtension.Action) = pop(e)
    }

    private val tabDel = object : WebExtension.TabDelegate {
        override fun onNewTab(src: WebExtension, d: WebExtension.CreateTabDetails): GeckoResult<GeckoSession>? {
            val a = aR?.get() ?: return null; popOpened = true
            return GeckoExtPopup.openNewTabSession(a, src.metaData.name ?: "Extensión")
        }
    }

    private fun pop(e: WebExtension): GeckoResult<GeckoSession>? {
        val a = aR?.get() ?: return null; val r = rtR ?: return null
        popOpened = true; return GeckoExtPopup.openSession(a, r, e.metaData.name ?: "Extensión")
    }

    fun refresh(onDone: () -> Unit = {}) {
        rtR?.webExtensionController?.list()?.accept({ list ->
            main.post {
                installed.clear(); list?.filter { it.id != "proxy@galaxynavi.app" }?.forEach {
                    installed.add(it); it.setActionDelegate(del(false)); it.setTabDelegate(tabDel)
                    sR?.get()?.webExtensionController?.setActionDelegate(it, del(true))
                }; onDone()
            }
        }, {})
    }

    fun install(slugOrUrl: String, onDone: (Boolean, String) -> Unit) {
        val rt = rtR ?: return; val a = aR?.get() ?: return
        sc.launch {
            val f = ExtInstallerNet.fetchXpi(a, slugOrUrl)
            if (f == null || !f.exists()) { main.post { onDone(false, "Error descarga") }; return@launch }
            rt.webExtensionController.install("file://${f.absolutePath}").accept(
                { ext -> refresh { onDone(true, ext?.metaData?.name ?: "Instalada") } },
                { e -> val c = (e as? WebExtension.InstallException)?.code; main.post { onDone(false, "Err($c): ${e?.message ?: "Fallo"}") } }
            )
        }
    }

    fun openPopup(ext: WebExtension): Boolean {
        val act = sesA[ext.id]?.let { s -> defA[ext.id]?.let { s.withDefault(it) } ?: s } ?: defA[ext.id]
        if (act != null) { popOpened = false; act.click(); main.postDelayed({ if (!popOpened) fallbackOpen(ext) }, 350); return true }
        return fallbackOpen(ext)
    }

    private fun fallbackOpen(ext: WebExtension): Boolean {
        val base = ext.metaData.baseUrl ?: return false; val a = aR?.get() ?: return false; val r = rtR ?: return false
        val saved = a.getSharedPreferences("ext_popups", 0).getString(ext.id, null)
        val rel = when {
            !saved.isNullOrBlank() -> saved
            ext.metaData.name.orEmpty().contains("Cookie", true) || ext.id.contains("5610edea", true) -> "interface/popup/cookie-list.html"
            !ext.metaData.optionsPageUrl.isNullOrBlank() -> ext.metaData.optionsPageUrl!!
            else -> return false
        }
        val url = if (rel.startsWith("moz-extension:") || rel.startsWith("http")) rel else "$base$rel"
        GeckoExtPopup.openUrl(a, r, ext.metaData.name ?: "Extensión", url); return true
    }

    fun uninstall(ext: WebExtension, onDone: () -> Unit) { rtR?.webExtensionController?.uninstall(ext)?.accept({ refresh(onDone) }, {}) }
}
