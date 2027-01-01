package ro.diih.app

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.webkit.WebView
import androidx.core.app.NotificationManagerCompat
import org.json.JSONArray
import org.json.JSONObject
import ro.diih.app.notif.Alarms
import ro.diih.app.notif.Notif
import ro.diih.app.widget.Widgets
import ro.diih.app.work.Jobs
import java.io.File

/** Ce poate face doar ecranul vizibil (permisiuni, tipărire, login). În fundal lipsesc. */
interface PageHost {
    fun requestNotifPermission(reqId: String)
    fun keepScreenOn(on: Boolean)
    fun print(html: String?, title: String)
    fun googleLogin(reqId: String, clientId: String)
    fun openExactAlarmSettings()
    fun openBatterySettings()
    fun openNotifSettings()
}

/** Primește mesajele din apk.js și le execută pe telefon. */
class PageBridge(private val ctx: Context, var web: WebView?, private val host: PageHost?, private val onEvent: (String, JSONObject) -> Unit = { _, _ -> }) {
    private val store = Store(ctx)

    fun reply(reqId: String, result: Any?, error: String? = null) {
        val o = JSONObject().put("reqId", reqId)
        if (error != null) o.put("error", error) else o.put("result", result ?: JSONObject.NULL)
        WebSetup.post(web, o)
    }

    fun sendInfo() {
        val info = JSONObject()
            .put("version", BuildConfig.VERSION_NAME)
            .put("versionCode", BuildConfig.VERSION_CODE)
            .put("notifPermission", notifPermission())
            .put("exactAlarms", Alarms.canExact(ctx))
            .put("batteryUnrestricted", Perms.batteryUnrestricted(ctx))
            .put("settings", store.settings)
            .put("latestVersion", store.latestVersion)
            .put("updateAvailable", Updater.isNewer(store.latestVersion, BuildConfig.VERSION_NAME))
        WebSetup.post(web, JSONObject().put("type", "info").put("info", info))
    }

    private fun notifPermission(): String =
        if (NotificationManagerCompat.from(ctx).areNotificationsEnabled()) "granted" else if (store.firstRunDone) "denied" else "default"

    fun handle(m: JSONObject) {
        val type = m.optString("type")
        val reqId = m.optString("reqId")
        when (type) {
            "hello" -> {
                if (host != null) {
                    sendInfo()
                    val fired = store.firedForInbox
                    if (fired.length() > 0) { WebSetup.post(web, JSONObject().put("type", "fired").put("items", fired)); store.firedForInbox = JSONArray() }
                }
            }
            "snapshot" -> {
                val snap = m.optJSONObject("snap") ?: return
                // sesiunea și adresa backend-ului rămân doar în memoria privată a aplicației
                val sess = snap.optString("session", ""); if (sess.isNotEmpty()) store.session = sess
                val api = snap.optString("api", ""); if (api.isNotEmpty()) store.apiUrl = api
                snap.remove("session")
                if (!snap.optBoolean("loggedIn")) store.session = ""
                store.snapshot = snap
                Widgets.clearBusy(ctx)
                Widgets.updateAll(ctx)
            }
            "plan" -> {
                store.plan = m.optJSONArray("items") ?: JSONArray()
                store.off = m.optJSONObject("off") ?: JSONObject()
                Alarms.applyPlan(ctx)
            }
            "inboxSeen" -> {
                val ids = m.optJSONArray("ids") ?: return
                val set = store.inboxSeen.toMutableSet()
                for (i in 0 until ids.length()) set.add(ids.optString(i))
                store.inboxSeen = set
                store.inboxPrimed = true
            }
            "notify" -> {
                val title = m.optString("title"); val body = m.optString("body")
                val key = "now_" + (title + "|" + body + "|" + System.currentTimeMillis() / 60_000).hashCode()
                Notif.show(ctx, key, title, body, m.optString("cat"), "notifcenter")
            }
            "saveSettings" -> {
                store.settings = m.optJSONObject("settings") ?: JSONObject()
                Widgets.updateAll(ctx)
            }
            "saveFile" -> {
                try { reply(reqId, saveDownload(m.optString("name"), m.optString("mime"), m.optString("base64"))) }
                catch (e: Exception) { reply(reqId, null, e.message ?: "Eroare la salvare") }
            }
            "checkUpdate" -> {
                Thread {
                    val msg = Updater.check(ctx, force = true, prompt = host != null)
                    reply(reqId, msg); sendInfo()
                }.start()
            }
            "requestNotifPermission" -> if (host != null) host.requestNotifPermission(reqId) else reply(reqId, notifPermission())
            "keepScreenOn" -> host?.keepScreenOn(m.optBoolean("on"))
            "print" -> host?.print(if (m.isNull("html")) null else m.optString("html"), m.optString("title", "DIiH"))
            "googleLogin" -> if (host != null) host.googleLogin(reqId, m.optString("clientId")) else reply(reqId, null, "Deschide aplicația.")
            "openExactAlarmSettings" -> host?.openExactAlarmSettings()
            "openBatterySettings" -> host?.openBatterySettings()
            "openNotifSettings" -> host?.openNotifSettings()
            "actionDone" -> Jobs.complete(m.optString("jobId"), m.optBoolean("ok"), m.optString("error"))
        }
        onEvent(type, m)
    }

    private fun saveDownload(nameIn: String, mime: String, b64: String): String {
        val name = nameIn.replace(Regex("[\\\\/:*?\"<>|]"), "_").ifEmpty { "fisier" }
        val bytes = Base64.decode(b64, Base64.DEFAULT)
        if (Build.VERSION.SDK_INT >= 29) {
            val v = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, name)
                put(MediaStore.Downloads.MIME_TYPE, mime.ifEmpty { "application/octet-stream" })
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val r = ctx.contentResolver
            val uri = r.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v) ?: throw IllegalStateException("Nu pot crea fișierul")
            r.openOutputStream(uri)?.use { it.write(bytes) }
            v.clear(); v.put(MediaStore.Downloads.IS_PENDING, 0); r.update(uri, v, null, null)
        } else {
            val dir = ctx.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: ctx.filesDir
            File(dir, name).writeBytes(bytes)
        }
        return name
    }
}
