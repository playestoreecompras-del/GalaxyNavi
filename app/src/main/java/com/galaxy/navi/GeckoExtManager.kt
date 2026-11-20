package com.galaxy.navi

import android.app.Activity
import android.os.*
import kotlinx.coroutines.*
import okhttp3.Request
import org.mozilla.geckoview.*
import java.lang.ref.WeakReference

object GeckoExtManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var rtRef: GeckoRuntime? = null
    private var actRef: WeakReference<Activity>? = null
    val installed = mutableListOf<WebExtension>()
    val actions = HashMap<String, WebExtension.Action>()

    fun init(a: Activity, rt: GeckoRuntime) {
        rtRef = rt; actRef = WeakReference(a)
        rt.webExtensionController.promptDelegate = object : WebExtensionController.PromptDelegate {
            override fun onInstallPromptRequest(ext: WebExtension, perms: Array<String>, origins: Array<String>, dataPerms: Array<String>) =
                GeckoResult.fromValue(WebExtension.PermissionPromptResponse(true, true, false))
        }
        refresh()
    }

    fun attachSession(s: GeckoSession) {
        installed.forEach { ext ->
            s.webExtensionController.setActionDelegate(ext, actionDel(ext))
        }
    }

    private fun actionDel(ext: WebExtension) = object : WebExtension.ActionDelegate {
        override fun onBrowserAction(e: WebExtension, s: GeckoSession?, act: WebExtension.Action) { actions[e.id] = act }
        override fun onTogglePopup(e: WebExtension, act: WebExtension.Action): GeckoResult<GeckoSession>? {
            val a = actRef?.get() ?: return null; val r = rtRef ?: return null
            return GeckoExtPopup.openSession(a, r, e.metaData.name ?: "Extensión")
        }
    }

    fun refresh(onDone: () -> Unit = {}) {
        val rt = rtRef ?: return
        rt.webExtensionController.list().accept({ list ->
            installed.clear()
            list?.filter { it.id != "proxy@galaxynavi.app" }?.forEach { ext ->
                installed.add(ext); ext.setActionDelegate(actionDel(ext))
            }
            Handler(Looper.getMainLooper()).post { onDone() }
        }, {})
    }

    fun install(slugOrUrl: String, onDone: (Boolean, String) -> Unit) {
        val rt = rtRef ?: return
        scope.launch {
            val xpiUrl = if (slugOrUrl.startsWith("http")) slugOrUrl else withContext(Dispatchers.IO) {
                try {
                    val json = ProxySources.baseClient.newCall(Request.Builder().url("https://addons.mozilla.org/api/v5/addons/addon/$slugOrUrl/").build()).execute().use { it.body?.string().orEmpty() }
                    Regex(""""url"\s*:\s*"(https://addons\.mozilla\.org/firefox/downloads/file/[^"]+\.xpi)"""").find(json)?.groupValues?.get(1) ?: ""
                } catch (_: Exception) { "" }
            }
            if (xpiUrl.isBlank()) { onDone(false, "No se encontró el .xpi"); return@launch }
            rt.webExtensionController.install(xpiUrl).accept(
                { ext -> refresh { onDone(true, ext?.metaData?.name ?: "Instalada") } },
                { err -> Handler(Looper.getMainLooper()).post { onDone(false, err?.message ?: "Error al instalar") } }
            )
        }
    }

    fun openPopup(ext: WebExtension): Boolean { val act = actions[ext.id] ?: return false; act.click(); return true }
    fun uninstall(ext: WebExtension, onDone: () -> Unit) { rtRef?.webExtensionController?.uninstall(ext)?.accept({ refresh(onDone) }, {}) }
                          }
