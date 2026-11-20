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

    fun init(a: Activity, rt: GeckoRuntime) {
        rtR = rt; aR = WeakReference(a)
        rt.webExtensionController.promptDelegate = object : WebExtensionController.PromptDelegate {
            override fun onInstallPromptRequest(e: WebExtension, p: Array<String>, o: Array<String>, dp: Array<String>) =
                GeckoResult.fromValue(WebExtension.PermissionPromptResponse(true, true, false))
        }
        refresh()
    }

    fun attachSession(s: GeckoSession) {
        sR = WeakReference(s)
        installed.forEach { s.webExtensionController.setActionDelegate(it, del(it, true)) }
    }

    private fun del(ext: WebExtension, ses: Boolean) = object : WebExtension.ActionDelegate {
        override fun onBrowserAction(e: WebExtension, s: GeckoSession?, act: WebExtension.Action) { if (ses && s != null) sesA[e.id] = act else defA[e.id] = act }
        override fun onPageAction(e: WebExtension, s: GeckoSession?, act: WebExtension.Action) { if (ses && s != null) sesA[e.id] = act else defA[e.id] = act }
        override fun onTogglePopup(e: WebExtension, act: WebExtension.Action): GeckoResult<GeckoSession>? = pop(e)
        override fun onOpenPopup(e: WebExtension, act: WebExtension.Action): GeckoResult<GeckoSession>? = pop(e)
    }

    private fun pop(e: WebExtension): GeckoResult<GeckoSession>? {
        val a = aR?.get() ?: return null; val r = rtR ?: return null
        return GeckoExtPopup.openSession(a, r, e.metaData.name ?: "Extensión")
    }

    fun refresh(onDone: () -> Unit = {}) {
        rtR?.webExtensionController?.list()?.accept({ list ->
            main.post {
                installed.clear()
                list?.filter { it.id != "proxy@galaxynavi.app" }?.forEach {
                    installed.add(it)
                    it.setActionDelegate(del(it, false))
                    sR?.get()?.webExtensionController?.setActionDelegate(it, del(it, true))
                }
                onDone()
            }
        }, {})
    }

    fun install(urlOrPath: String, onDone: (Boolean, String) -> Unit) {
        val rt = rtR ?: return
        val item = AmoCatalog.featured.find { it.slug == urlOrPath }
        val targetUrl = item?.xpi ?: urlOrPath
        sc.launch {
            rt.webExtensionController.install(targetUrl).accept(
                { ext -> refresh { onDone(true, ext?.metaData?.name ?: "Instalada con éxito") } },
                { e -> main.post { onDone(false, e?.message ?: "Error al instalar") } }
            )
        }
    }

    fun openPopup(ext: WebExtension): Boolean {
        val act = sesA[ext.id] ?: defA[ext.id]
        if (act != null) { act.click(); return true }
        val base = ext.metaData.baseUrl
        val a = aR?.get(); val r = rtR
        if (!base.isNullOrBlank() && a != null && r != null) {
            val popup = if (ext.id.contains("cookie-editor", true)) "${base}interface.html" else base
            GeckoExtPopup.openUrl(a, r, ext.metaData.name ?: "Extensión", popup)
            return true
        }
        return false
    }

    fun uninstall(ext: WebExtension, onDone: () -> Unit) {
        rtR?.webExtensionController?.uninstall(ext)?.accept({ refresh(onDone) }, {})
    }
}
