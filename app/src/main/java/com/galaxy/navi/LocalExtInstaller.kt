package com.galaxy.navi

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import org.json.JSONObject
import java.io.*
import java.util.zip.ZipInputStream

object LocalExtInstaller {
    const val REQ = 778

    fun pick(a: Activity) = a.startActivityForResult(
        Intent(Intent.ACTION_OPEN_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type = "*/*" }, REQ
    )

    fun onResult(a: Activity, req: Int, res: Int, data: Intent?, onDone: (Boolean, String) -> Unit) {
        if (req != REQ || res != Activity.RESULT_OK) return
        val uri = data?.data ?: return
        val name = fname(a, uri).lowercase(); val base = File(a.filesDir, "exts").apply { mkdirs() }; val ts = System.currentTimeMillis()
        try {
            if (name.endsWith(".xpi")) {
                val f = File(base, "e_$ts.xpi")
                a.contentResolver.openInputStream(uri)?.use { i -> f.outputStream().use { i.copyTo(it) } }
                GeckoExtManager.install("file://${f.absolutePath}", onDone)
            } else {
                val dir = File(base, "z_$ts").apply { mkdirs() }
                a.contentResolver.openInputStream(uri)?.use { i -> ZipInputStream(BufferedInputStream(i)).use { z ->
                    var e = z.nextEntry
                    while (e != null) {
                        val out = File(dir, e.name)
                        if (out.canonicalPath.startsWith(dir.canonicalPath + File.separator)) {
                            if (e.isDirectory) out.mkdirs() else { out.parentFile?.mkdirs(); out.outputStream().use { z.copyTo(it) } }
                        }
                        z.closeEntry(); e = z.nextEntry
                    }
                } }
                val mf = dir.walkTopDown().maxDepth(3).firstOrNull { it.name == "manifest.json" }
                    ?: run { onDone(false, "El .zip no tiene manifest.json"); return }
                fixManifest(mf); GeckoExtManager.installFolder("file://${mf.parentFile!!.absolutePath}/", onDone)
            }
        } catch (e: Exception) { onDone(false, "Error archivo: ${e.message}") }
    }

    private fun fixManifest(mf: File) {
        try {
            val j = JSONObject(mf.readText())
            val b = j.optJSONObject("browser_specific_settings") ?: JSONObject().also { j.put("browser_specific_settings", it) }
            val g = b.optJSONObject("gecko") ?: JSONObject().also { b.put("gecko", it) }
            if (g.optString("id").isBlank()) { g.put("id", "ext_${System.currentTimeMillis()}@galaxynavi.app"); mf.writeText(j.toString()) }
        } catch (_: Exception) {}
    }

    private fun fname(a: Activity, u: Uri): String {
        a.contentResolver.query(u, null, null, null, null)?.use { c -> val i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME); if (i >= 0 && c.moveToFirst()) return c.getString(i) }
        return u.lastPathSegment ?: "ext.zip"
    }
}
