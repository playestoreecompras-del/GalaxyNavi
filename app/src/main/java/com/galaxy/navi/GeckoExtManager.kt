package com.galaxy.navi

import android.app.Activity
import android.os.*
import kotlinx.coroutines.*
import okhttp3.Request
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

    fun install(s: String, onDone: (Boolean, String) -> Unit) {
        val rt = rtR ?: return
        sc.launch {
            val u = if (s.startsWith("http") || s.startsWith("file:")) s else withContext(Dispatchers.IO) {
                try { val j = ProxySources.baseClient.newCall(Request.Builder().url("https://addons.mozilla.org/api/v5/addons/addon/$s/").build()).execute().use { it.body?.string().orEmpty() }
                    Regex(""""url"\s*:\s*"(https://addons\.mozilla\.org/firefox/downloads/file/[^"]+\.xpi)"""").find(j)?.groupValues?.get(1) ?: ""
                } catch (_: Exception) { "" }
            }
            if (u.isBlank()) { onDone(false, "No encontrado"); return@launch }
            rt.webExtensionController.install(u).accept({ refresh { onDone(true, it?.metaData?.name ?: "Instalada") } }, { e -> main.post { onDone(false, e?.message ?: "Error") } })
        }
    }

    fun openPopup(ext: WebExtension): Boolean {
        val act = sesA[ext.id]?.let { s -> defA[ext.id]?.let { s.withDefault(it) } ?: s } ?: defA[ext.id]
        if (act != null) { act.click(); return true }
        val opt = ext.metaData.optionsPageUrl; val a = aR?.get(); val r = rtR
        if (!opt.isNullOrBlank() && a != null && r != null) { GeckoExtPopup.openUrl(a, r, ext.metaData.name ?: "Opciones", opt); return true }
        return false
    }

    fun uninstall(ext: WebExtension, onDone: () -> Unit) { rtR?.webExtensionController?.uninstall(ext)?.accept({ refresh(onDone) }, {}) }
                          }
