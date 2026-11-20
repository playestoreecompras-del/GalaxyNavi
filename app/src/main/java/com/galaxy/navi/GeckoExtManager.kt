package com.galaxy.navi

import android.app.Activity
import android.os.*
import kotlinx.coroutines.*
import okhttp3.Request
import org.mozilla.geckoview.*
import java.lang.ref.WeakReference

object GeckoExtManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var rtRef: GeckoRuntime? = null; private var actRef: WeakReference<Activity>? = null
    val installed = mutableListOf<WebExtension>(); val actions = HashMap<String, WebExtension.Action>()

    fun init(a: Activity, rt: GeckoRuntime) {
        rtRef = rt; actRef = WeakReference(a)
        rt.webExtensionController.promptDelegate = object : WebExtensionController.PromptDelegate {
            override fun onInstallPromptRequest(ext: WebExtension, p: Array<String>, o: Array<String>, dp: Array<String>) =
                GeckoResult.fromValue(WebExtension.PermissionPromptResponse(true, true, false))
        }
        refresh()
    }

    fun attachSession(s: GeckoSession) { installed.forEach { s.webExtensionController.setActionDelegate(it, actionDel(it)) } }

    private fun actionDel(ext: WebExtension) = object : WebExtension.ActionDelegate {
        override fun onBrowserAction(e: WebExtension, s: GeckoSession?, act: WebExtension.Action) { actions[e.id] = act }
        override fun onTogglePopup(e: WebExtension, act: WebExtension.Action): GeckoResult<GeckoSession>? {
            val a = actRef?.get() ?: return null; val r = rtRef ?: return null
            return GeckoExtPopup.openSession(a, r, e.metaData.name ?: "Extensión")
        }
    }

    fun refresh(onDone: () -> Unit = {}) {
        rtRef?.webExtensionController?.list()?.accept({ list ->
            installed.clear(); list?.filter { it.id != "proxy@galaxynavi.app" }?.forEach { installed.add(it); it.setActionDelegate(actionDel(it)) }
            Handler(Looper.getMainLooper()).post { onDone() }
        }, {})
    }

    fun installFolder(uri: String, onDone: (Boolean, String) -> Unit) {
        rtRef?.webExtensionController?.installBuiltIn(uri)?.accept(
            { ext -> refresh { onDone(true, ext?.metaData?.name ?: "Extensión .zip instalada") } },
            { err -> Handler(Looper.getMainLooper()).post { onDone(false, err?.message ?: "Error al instalar .zip") } }
        )
    }

    fun install(slugOrUrl: String, onDone: (Boolean, String) -> Unit) {
        val rt = rtRef ?: return
        scope.launch {
            val u = if (slugOrUrl.startsWith("http") || slugOrUrl.startsWith("file:")) slugOrUrl else withContext(Dispatchers.IO) {
                try {
                    val j = ProxySources.baseClient.newCall(Request.Builder().url("https://addons.mozilla.org/api/v5/addons/addon/$slugOrUrl/").build()).execute().use { it.body?.string().orEmpty() }
                    Regex(""""url"\s*:\s*"(https://addons\.mozilla\.org/firefox/downloads/file/[^"]+\.xpi)"""").find(j)?.groupValues?.get(1) ?: ""
                } catch (_: Exception) { "" }
            }
            if (u.isBlank()) { onDone(false, "No se encontró el paquete"); return@launch }
            rt.webExtensionController.install(u).accept({ ext -> refresh { onDone(true, ext?.metaData?.name ?: "Instalada") } }, { e -> Handler(Looper.getMainLooper()).post { onDone(false, e?.message ?: "Error") } })
        }
    }

    fun openPopup(ext: WebExtension): Boolean { val act = actions[ext.id] ?: return false; act.click(); return true }
    fun uninstall(ext: WebExtension, onDone: () -> Unit) { rtRef?.webExtensionController?.uninstall(ext)?.accept({ refresh(onDone) }, {}) }
                          }
