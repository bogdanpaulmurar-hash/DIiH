package ro.diih.app

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.FileProvider
import org.json.JSONArray
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Actualizarea părții native: caută în Releases o versiune „apk-vX.Y.Z” mai nouă și o instalează
 * PESTE cea existentă (aceeași cheie de semnare → datele rămân, fără dezinstalare).
 * Pagina în sine se actualizează singură, fără APK nou.
 */
object Updater {
    fun isNewer(latest: String, current: String): Boolean {
        if (latest.isEmpty()) return false
        val a = latest.split(".").map { it.toIntOrNull() ?: 0 }
        val b = current.split(".").map { it.toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }; val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }

    /** Rulează pe un fir de fundal. Întoarce un mesaj pentru utilizator. */
    fun check(ctx: Context, force: Boolean, prompt: Boolean): String {
        val store = Store(ctx)
        if (!force && System.currentTimeMillis() - store.lastUpdateCheck < 12 * 3600_000L) {
            if (prompt && isNewer(store.latestVersion, BuildConfig.VERSION_NAME)) offer(ctx)
            return ""
        }
        return try {
            val c = URL(Config.RELEASES_API).openConnection() as HttpURLConnection
            c.setRequestProperty("Accept", "application/vnd.github+json")
            c.connectTimeout = 15_000; c.readTimeout = 20_000
            val arr = JSONArray(c.inputStream.bufferedReader().use { it.readText() })
            var best = ""; var url = ""
            for (i in 0 until arr.length()) {
                val r = arr.optJSONObject(i) ?: continue
                if (r.optBoolean("draft") || r.optBoolean("prerelease")) continue
                val tag = r.optString("tag_name"); if (!tag.startsWith("apk-v")) continue
                val v = tag.removePrefix("apk-v")
                val assets = r.optJSONArray("assets") ?: continue
                var apk = ""
                for (k in 0 until assets.length()) assets.optJSONObject(k)?.let { if (it.optString("name").endsWith(".apk")) apk = it.optString("browser_download_url") }
                if (apk.isNotEmpty() && (best.isEmpty() || isNewer(v, best))) { best = v; url = apk }
            }
            store.lastUpdateCheck = System.currentTimeMillis()
            store.latestVersion = best; store.latestApkUrl = url
            if (isNewer(best, BuildConfig.VERSION_NAME)) { if (prompt) offer(ctx); "Versiune nouă disponibilă: v$best" }
            else "Ai ultima versiune (v${BuildConfig.VERSION_NAME})."
        } catch (e: Exception) { "Nu am putut verifica actualizările (fără internet?)." }
    }

    private fun offer(ctx: Context) {
        val a = (ctx as? Activity) ?: return
        val store = Store(ctx)
        a.runOnUiThread {
            if (a.isFinishing) return@runOnUiThread
            AlertDialog.Builder(a)
                .setTitle("Versiune nouă a aplicației")
                .setMessage("Este disponibilă aplicația Android v${store.latestVersion} (ai v${BuildConfig.VERSION_NAME}). Se instalează peste cea actuală; datele și setările rămân.")
                .setPositiveButton("Instalează") { _, _ -> Thread { download(a, store.latestApkUrl) }.start() }
                .setNegativeButton("Mai târziu", null)
                .show()
        }
    }

    private fun download(a: Activity, url: String) {
        if (Build.VERSION.SDK_INT >= 26 && !a.packageManager.canRequestPackageInstalls()) {
            a.runOnUiThread {
                Toast.makeText(a, "Permite „Instalare aplicații necunoscute” pentru DIiH, apoi apasă din nou Instalează.", Toast.LENGTH_LONG).show()
                a.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + a.packageName)))
            }
            return
        }
        try {
            a.runOnUiThread { Toast.makeText(a, "Se descarcă actualizarea…", Toast.LENGTH_SHORT).show() }
            val f = File(a.cacheDir, "diih-update.apk")
            var u = URL(url); var hops = 0
            var c = u.openConnection() as HttpURLConnection
            c.instanceFollowRedirects = true
            while (c.responseCode in 300..399 && hops++ < 5) { u = URL(c.getHeaderField("Location")); c = u.openConnection() as HttpURLConnection }
            c.inputStream.use { inp -> f.outputStream().use { inp.copyTo(it) } }
            val uri = FileProvider.getUriForFile(a, "ro.diih.app.files", f)
            a.runOnUiThread {
                a.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        } catch (e: Exception) {
            a.runOnUiThread { Toast.makeText(a, "Descărcarea a eșuat: ${e.message}", Toast.LENGTH_LONG).show() }
        }
    }
}
