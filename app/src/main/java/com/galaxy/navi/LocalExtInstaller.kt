package com.galaxy.navi

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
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
                var xpiFile: File? = null
                a.contentResolver.openInputStream(uri)?.use { i -> ZipInputStream(BufferedInputStream(i)).use { z ->
                    var e = z.nextEntry
                    while (e != null) {
                        if (!e.isDirectory && e.name.lowercase().endsWith(".xpi")) {
                            xpiFile = File(base, "z_$ts.xpi").also { f -> f.outputStream().use { z.copyTo(it) } }; break
                        }
                        z.closeEntry(); e = z.nextEntry
                    }
                } }
                if (xpiFile != null) GeckoExtManager.install("file://${xpiFile!!.absolutePath}", onDone)
                else onDone(false, "Este .zip no trae .xpi firmado. Instala directo desde la Tienda del rompecabezas.")
            }
        } catch (e: Exception) { onDone(false, "Error archivo: ${e.message}") }
    }

    private fun fname(a: Activity, u: Uri): String {
        a.contentResolver.query(u, null, null, null, null)?.use { c -> val i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME); if (i >= 0 && c.moveToFirst()) return c.getString(i) }
        return u.lastPathSegment ?: "ext.xpi"
    }
}
