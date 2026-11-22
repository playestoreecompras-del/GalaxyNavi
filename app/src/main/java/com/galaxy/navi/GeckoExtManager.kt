package com.galaxy.navi

import android.app.Activity
import android.os.*
import kotlinx.coroutines.*
import okhttp3.Request
import org.json.JSONObject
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
            main.post { installed.clear(); list?.filter { it.id != "proxy@galaxynavi.app" }?.forEach { installed.add(it); it.setActionDelegate(del(false)); sR?.get()?.webExtensionController?.setActionDelegate(it, del(true)) }; onDone() }
        }, {})
    }

    fun install(slugOrUrl: String, onDone: (Boolean, String) -> Unit) {
        val rt = rtR ?: return; val a = aR?.get() ?: return
        sc.launch {
            val xpiFile = withContext(Dispatchers.IO) {
                try {
                    var u = slugOrUrl
                    if (!u.startsWith("http") && !u.startsWith("file:")) {
                        val req = Request.Builder().url("https://addons.mozilla.org/api/v5/addons/addon/$slugOrUrl/").header("User-Agent", "Mozilla/5.0 (Android; Mobile; rv:130.0) Gecko/130.0 Firefox/130.0").build()
                        u = JSONObject(ProxySources.baseClient.newCall(req).execute().use { it.body?.string().orEmpty() }).optJSONObject("current_version")?.optJSONObject("file")?.optString("url") ?: ""
                    }
                    if (u.startsWith("file:")) return@withContext File(u.removePrefix("file://"))
                    val f = File(a.filesDir, "ext_${System.currentTimeMillis()}.xpi")
                    val req = Request.Builder().url(u).header("User-Agent", "Mozilla/5.0 (Android; Mobile; rv:130.0) Gecko/130.0 Firefox/130.0").header("Referer", "https://addons.mozilla.org/").build()
                    ProxySources.baseClient.newCall(req).execute().use { r -> if (r.isSuccessful && r.body != null) { f.outputStream().use { o -> r.body!!.byteStream().copyTo(o) }; if (f.length() > 500) f else null } else null }
                } catch (_: Exception) { null }
            }
            if (xpiFile == null || !xpiFile.exists()) { main.post { onDone(false, "Error descarga") }; return@launch }
            rt.webExtensionController.install("file://${xpiFile.absolutePath}").accept(
                { ext -> refresh { onDone(true, ext?.metaData?.name ?: "Instalada") } },
                { e ->
                    val code = (e as? WebExtension.InstallException)?.code
                    val msg = when (code) {
                        WebExtension.InstallException.ErrorCodes.ERROR_SIGNEDSTATE_REQUIRED -> "Requiere firma Mozilla ($code)"
                        WebExtension.InstallException.ErrorCodes.ERROR_CORRUPT_XPI -> "ZIP/Manifest incompatible ($code)"
                        WebExtension.InstallException.ErrorCodes.ERROR_INCOMPATIBLE -> "Extensión incompatible ($code)"
                        else -> "Err(${code ?: "?"}): ${e?.message ?: "Fallo"}"
                    }
                    main.post { onDone(false, msg) }
                }
            )
        }
    }

    fun openPopup(ext: WebExtension): Boolean {
        val act = sesA[ext.id]?.let { s -> defA[ext.id]?.let { s.withDefault(it) } ?: s } ?: defA[ext.id]
        if (act != null) { act.click(); return true }
        val base = ext.metaData.baseUrl; val a = aR?.get(); val r = rtR
        if (!base.isNullOrBlank() && a != null && r != null) {
            val popup = if (ext.metaData.name.orEmpty().contains("Cookie", true) || ext.id.contains("5610edea", true)) "${base}interface/popup/cookie-list.html" else ext.metaData.optionsPageUrl.orEmpty()
            if (popup.isNotBlank()) { GeckoExtPopup.openUrl(a, r, ext.metaData.name ?: "Extensión", popup); return true }
        }
        return false
    }

    fun uninstall(ext: WebExtension, onDone: () -> Unit) { rtR?.webExtensionController?.uninstall(ext)?.accept({ refresh(onDone) }, {}) }
}
