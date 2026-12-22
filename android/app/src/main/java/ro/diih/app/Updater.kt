package ro.diih.app

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import java.net.HttpURLConnection
import java.net.URL

/**
 * Actualizarea părții native: citește apk/latest.json de pe GitHub Pages și, dacă e o versiune mai nouă, oferă descărcarea
 * (din browser) și instalarea PESTE cea existentă (aceeași cheie de semnare → datele rămân, fără dezinstalare).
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
            val c = URL(Config.UPDATE_JSON + "?t=" + System.currentTimeMillis()).openConnection() as HttpURLConnection
            c.useCaches = false
            c.connectTimeout = 15_000; c.readTimeout = 20_000
            val j = org.json.JSONObject(c.inputStream.bufferedReader().use { it.readText() })
            val best = j.optString("version"); val url = j.optString("url")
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
                .setPositiveButton("Descarcă") { _, _ -> download(a, store.latestApkUrl) }
                .setNegativeButton("Mai târziu", null)
                .show()
        }
    }

    /** Fără REQUEST_INSTALL_PACKAGES: APK-ul nou se deschide în browser, care îl descarcă;
     *  instalarea se face din notificarea de descărcare (peste cea actuală, aceeași cheie → datele rămân). */
    private fun download(a: Activity, url: String) {
        a.runOnUiThread {
            try {
                Toast.makeText(a, "Se descarcă în browser. Apoi deschide fișierul și alege Instalează.", Toast.LENGTH_LONG).show()
                a.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (e: Exception) {
                Toast.makeText(a, "Nu am putut deschide linkul: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
