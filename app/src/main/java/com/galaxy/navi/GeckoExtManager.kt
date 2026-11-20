package com.galaxy.navi

import android.app.Activity
import android.os.*
import kotlinx.coroutines.*
import okhttp3.Request
import org.mozilla.geckoview.*
import java.io.File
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
        }; refresh()
    }

    fun attachSession(s: GeckoSession) { sR = WeakReference(s); installed.forEach { s.webExtensionController.setActionDelegate(it, del(true)) } }

    private fun del(ses: Boolean) = object : WebExtension.ActionDelegate {
        override fun onBrowserAction(e: WebExtension, s: GeckoSession?, act: WebExtension.Action) { if (ses && s != null) sesA[e.id] = act else defA[e.id] = act }
        override fun onPageAction(e: WebExtension, s: GeckoSession?, act: WebExtension.Action) { if (ses && s != null) sesA[e.id] = act else defA[e.id] = act }
        override fun onTogglePopup(e: WebExtension, act: WebExtension.Action) = pop(e)
        override fun onOpenPopup(e: WebExtension, act: WebExtension.Action) = pop(e)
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
                    installed.add(it); it.setActionDelegate(del(false)); sR?.get()?.webExtensionController?.setActionDelegate(it, del(true))
                }; onDone()
            }
        }, {})
    }

    fun install(urlOrPath: String, onDone: (Boolean, String) -> Unit) {
        val rt = rtR ?: return; val a = aR?.get() ?: return
        val target = AmoCatalog.featured.find { it.slug == urlOrPath }?.xpi ?: urlOrPath
        sc.launch {
            val localPath = if (target.startsWith("file:")) target else withContext(Dispatchers.IO) {
                try {
                    val f = File(a.filesDir, "dl_${System.currentTimeMillis()}.xpi")
                    val req = Request.Builder().url(target).header("User-Agent", "Mozilla/5.0").build()
                    ProxySources.baseClient.newCall(req).execute().use { r ->
                        if (r.isSuccessful) { f.outputStream().use { o -> r.body?.byteStream()?.copyTo(o) }; "file://${f.absolutePath}" } else ""
                    }
                } catch (_: Exception) { "" }
            }
            if (localPath.isBlank()) { main.post { onDone(false, "No se pudo descargar") }; return@launch }
            rt.webExtensionController.install(localPath).accept(
                { ext -> refresh { onDone(true, ext?.metaData?.name ?: "Instalada con éxito") } },
                { e -> main.post { onDone(false, e?.message ?: "Error al instalar") } }
            )
        }
    }

    fun openPopup(ext: WebExtension): Boolean {
        val act = sesA[ext.id]?.let { s -> defA[ext.id]?.let { s.withDefault(it) } ?: s } ?: defA[ext.id]
        if (act != null) { act.click(); return true }
        val base = ext.metaData.baseUrl
        val a = aR?.get(); val r = rtR
        if (!base.isNullOrBlank() && a != null && r != null) {
            val popup = if (ext.id.contains("cookie-editor", true)) "${base}interface.html" else base
            GeckoExtPopup.openUrl(a, r, ext.metaData.name ?: "Extensión", popup); return true
        }
        return false
    }

    fun uninstall(ext: WebExtension, onDone: () -> Unit) { rtR?.webExtensionController?.uninstall(ext)?.accept({ refresh(onDone) }, {}) }
}
