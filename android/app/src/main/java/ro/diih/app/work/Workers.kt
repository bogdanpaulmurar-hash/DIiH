package ro.diih.app.work

import android.content.Context
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import ro.diih.app.Store
import ro.diih.app.notif.Notif
import ro.diih.app.widget.Widgets
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** Reîmprospătare completă (widgeturi + notificări programate). */
class RefreshWorker(ctx: Context, p: WorkerParameters) : BaseWorker(ctx, p) {
    override suspend fun doWork(): Result {
        if (Store(applicationContext).session.isEmpty()) return Result.success()
        Headless.run(applicationContext, null, null)
        return Result.success()
    }
}

/** Butoanele din widgeturi care schimbă date (Am citit, bifă, adaugă). */
class ActionWorker(ctx: Context, p: WorkerParameters) : BaseWorker(ctx, p) {
    override suspend fun doWork(): Result {
        val key = inputData.getString("key") ?: ""
        val action = inputData.getString("action") ?: return Result.failure()
        val args = try { JSONObject(inputData.getString("args") ?: "{}") } catch (e: Exception) { JSONObject() }
        val (ok, err) = Headless.run(applicationContext, action, args)
        val store = Store(applicationContext)
        store.setWidgetBusy(key, if (ok) "" else "⚠️ ${err.ifEmpty { "Nu s-a putut trimite" }}")
        Widgets.updateAll(applicationContext)
        return if (ok || runAttemptCount >= 2) Result.success() else Result.retry()
    }
}

/**
 * Verifică centrul de notificări (notifList, existent în backend) și anunță ce au trimis ceilalți:
 * produse la cumpărături, evenimente, notițe, mesaje.
 */
class InboxWorker(ctx: Context, p: WorkerParameters) : BaseWorker(ctx, p) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val store = Store(applicationContext)
        val sess = store.session; val api = store.apiUrl
        if (sess.isEmpty() || api.isEmpty()) return@withContext Result.success()
        try {
            val url = URL("$api?action=notifList&session=" + URLEncoder.encode(sess, "UTF-8") + "&callback=diihcb&_r=" + System.currentTimeMillis())
            val c = url.openConnection() as HttpURLConnection
            c.connectTimeout = 20_000; c.readTimeout = 30_000; c.instanceFollowRedirects = true
            val body = c.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body.substring(body.indexOf('{'), body.lastIndexOf('}') + 1))
            val list = json.optJSONArray("notificari") ?: return@withContext Result.success()
            val seen = store.inboxSeen.toMutableSet()
            val firstTime = !store.inboxPrimed
            for (i in 0 until list.length()) {
                val n = list.optJSONObject(i) ?: continue
                val id = n.optString("id"); if (id.isEmpty() || seen.contains(id)) continue
                seen.add(id)
                if (firstTime || n.optBoolean("citit")) continue // la prima verificare nu anunțăm tot istoricul
                val cat = when (n.optString("tip")) { "cumparaturi" -> "shopping"; "reminder" -> "remindere"; else -> "familie" }
                val tab = n.optString("tab").ifEmpty { "notifcenter" }
                Notif.show(applicationContext, "inbox_$id", n.optString("titlu"), n.optString("mesaj"), cat, if (tab == "remindere") "remindere" else "notifcenter")
            }
            store.inboxSeen = seen
            store.inboxPrimed = true
            Result.success()
        } catch (e: Exception) { Result.retry() }
    }
}
