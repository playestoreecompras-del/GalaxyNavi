package com.galaxy.navi

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import org.json.*
import java.io.*
import java.util.zip.*

object LocalExtInstaller {
    const val REQ = 778

    fun pick(a: Activity) = a.startActivityForResult(
        Intent(Intent.ACTION_OPEN_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type = "*/*" }, REQ
    )

    fun onResult(a: Activity, req: Int, res: Int, data: Intent?, onDone: (Boolean, String) -> Unit) {
        if (req != REQ || res != Activity.RESULT_OK) return
        val uri = data?.data ?: return
        val name = fname(a, uri).lowercase(); val base = File(a.filesDir, "exts").apply { mkdirs() }; val ts = System.currentTimeMillis()
        val xpi = File(base, "ext_$ts.xpi")
        try {
            if (name.endsWith(".xpi")) {
                a.contentResolver.openInputStream(uri)?.use { i -> xpi.outputStream().use { i.copyTo(it) } }
            } else {
                val tmp = File(base, "tmp_$ts").apply { mkdirs() }
                a.contentResolver.openInputStream(uri)?.use { i -> ZipInputStream(BufferedInputStream(i)).use { z ->
                    var e = z.nextEntry
                    while (e != null) {
                        val f = File(tmp, e.name)
                        if (f.canonicalPath.startsWith(tmp.canonicalPath)) {
                            if (e.isDirectory) f.mkdirs() else { f.parentFile?.mkdirs(); f.outputStream().use { z.copyTo(it) } }
                        }
                        z.closeEntry(); e = z.nextEntry
                    }
                } }
                val mf = tmp.walkTopDown().maxDepth(3).firstOrNull { it.name.equals("manifest.json", true) }
                    ?: run { onDone(false, "El .zip no tiene manifest.json"); return }
                patch(a, mf); zip(mf.parentFile ?: tmp, xpi); tmp.deleteRecursively()
            }
            GeckoExtManager.install("file://${xpi.absolutePath}", onDone)
        } catch (e: Exception) { onDone(false, "Err zip: ${e.message}") }
    }

    private fun patch(a: Activity, mf: File) {
        try {
            val j = JSONObject(mf.readText())
            j.remove("update_url"); j.remove("key"); j.remove("minimum_chrome_version")
            j.optJSONObject("background")?.let { bg ->
                val sw = bg.optString("service_worker")
                if (sw.isNotBlank() && !bg.has("scripts")) { bg.remove("service_worker"); bg.put("scripts", JSONArray().put(sw)) }
            }
            val b = j.optJSONObject("browser_specific_settings") ?: JSONObject().also { j.put("browser_specific_settings", it) }
            val g = b.optJSONObject("gecko") ?: JSONObject().also { b.put("gecko", it) }
            if (g.optString("id").isBlank()) g.put("id", "ext_${System.currentTimeMillis()}@galaxynavi.app")
            val pop = j.optJSONObject("action")?.optString("default_popup").orEmpty()
                .ifBlank { j.optJSONObject("browser_action")?.optString("default_popup").orEmpty() }
                .ifBlank { j.optJSONObject("page_action")?.optString("default_popup").orEmpty() }
                .ifBlank { j.optJSONObject("options_ui")?.optString("page").orEmpty() }
                .ifBlank { j.optString("options_page") }
            if (pop.isNotBlank()) a.getSharedPreferences("ext_popups", 0).edit().putString(g.optString("id"), pop.trimStart('/')).apply()
            mf.writeText(j.toString())
        } catch (_: Exception) {}
    }

    private fun zip(src: File, dst: File) = ZipOutputStream(BufferedOutputStream(FileOutputStream(dst))).use { out ->
        src.walkTopDown().filter { it.isFile }.forEach { f ->
            val rel = src.toURI().relativize(f.toURI()).path.replace("\\", "/")
            if (rel.isNotEmpty()) { out.putNextEntry(ZipEntry(rel)); f.inputStream().use { it.copyTo(out) }; out.closeEntry() }
        }
    }

    private fun fname(a: Activity, u: Uri): String {
        a.contentResolver.query(u, null, null, null, null)?.use { c -> val i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME); if (i >= 0 && c.moveToFirst()) return c.getString(i) }
        return u.lastPathSegment ?: "ext.zip"
    }
}
