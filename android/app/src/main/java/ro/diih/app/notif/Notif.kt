package ro.diih.app.notif

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import org.json.JSONObject
import ro.diih.app.MainActivity
import ro.diih.app.R
import ro.diih.app.Store
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Afișarea notificărilor: un canal Android pentru fiecare categorie DIiH, cu setările din APK. */
object Notif {
    val CATS = linkedMapOf(
        "psaltire" to "Citirea Psaltirii",
        "birth" to "Zile de naștere",
        "death" to "Adormiți / pomenire",
        "rotatie" to "Pomenire de rotație",
        "individualAnniversary" to "Aniversare pe persoană",
        "school" to "Școală",
        "misc" to "Gânduri și cumpărături",
        "note" to "Remindere din notițe",
        "shopping" to "Produs adăugat de altcineva",
        "remindere" to "Remindere programate",
        "familie" to "Evenimente și mesaje"
    )
    const val CH_SYNC = "sync"

    fun createChannels(ctx: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val nm = ctx.getSystemService(NotificationManager::class.java)
        CATS.forEach { (id, name) ->
            val ch = NotificationChannel("cat_$id", name, NotificationManager.IMPORTANCE_HIGH)
            ch.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            ch.enableVibration(true)
            ch.vibrationPattern = longArrayOf(0, 250, 100, 250, 100, 250)
            nm.createNotificationChannel(ch)
        }
        val sync = NotificationChannel(CH_SYNC, "Actualizare în fundal", NotificationManager.IMPORTANCE_MIN)
        sync.setShowBadge(false)
        nm.createNotificationChannel(sync)
    }

    fun normCat(cat: String?): String = if (cat != null && CATS.containsKey(cat)) cat else "familie"

    /** Afișează o notificare. [key] = cheie stabilă (aceeași notificare nu apare de două ori). */
    @SuppressLint("MissingPermission")
    fun show(ctx: Context, key: String, title: String, body: String, catIn: String?, link: String?, reposted: Boolean = false) {
        val store = Store(ctx)
        val cat = normCat(catIn)
        if (store.off.optBoolean(cat, false)) return
        if (!NotificationManagerCompat.from(ctx).areNotificationsEnabled()) return
        val s: JSONObject = store.catSetting(cat)
        val persistent = s.optBoolean("persistent", false)
        val lock = s.optString("lock", "public")
        val wake = s.optBoolean("wake", false)
        val nid = key.hashCode()

        val open = Intent(ctx, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("link", link ?: "today")
            putExtra("notifId", nid)
        }
        val piOpen = PendingIntent.getActivity(ctx, nid, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val b = NotificationCompat.Builder(ctx, "cat_$cat")
            .setSmallIcon(R.drawable.ic_notif)
            .setColor(0xFF10B981.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(piOpen)
            .setAutoCancel(!persistent)
            .setOngoing(persistent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(if (cat == "remindere" || cat == "note") NotificationCompat.CATEGORY_REMINDER else NotificationCompat.CATEGORY_EVENT)
            .setVisibility(when (lock) { "secret" -> NotificationCompat.VISIBILITY_SECRET; "private" -> NotificationCompat.VISIBILITY_PRIVATE; else -> NotificationCompat.VISIBILITY_PUBLIC })
            .setWhen(System.currentTimeMillis())
            .setShowWhen(true)

        if (lock == "private") {
            b.setPublicVersion(NotificationCompat.Builder(ctx, "cat_$cat").setSmallIcon(R.drawable.ic_notif)
                .setContentTitle("Notificare nouă").setContentText(CATS[cat] ?: "").build())
        }
        // Butoane: „Gata” (închide) și „Amână 10 min”
        b.addAction(0, "Gata", actionPi(ctx, NotifActionReceiver.ACT_DONE, nid, key, title, body, cat, link))
        b.addAction(0, "Amână 10 min", actionPi(ctx, NotifActionReceiver.ACT_SNOOZE, nid, key, title, body, cat, link))
        if (persistent && !reposted) {
            // Android 14+ permite glisarea și la persistente: o repunem O SINGURĂ DATĂ
            b.setDeleteIntent(actionPi(ctx, NotifActionReceiver.ACT_SWIPED, nid, key, title, body, cat, link))
        }
        try {
            NotificationManagerCompat.from(ctx).notify(nid, b.build())
        } catch (e: SecurityException) { return }

        if (wake) wakeScreenBriefly(ctx)
        rememberForInbox(store, title, body)
    }

    private fun actionPi(ctx: Context, act: String, nid: Int, key: String, title: String, body: String, cat: String, link: String?): PendingIntent {
        val i = Intent(ctx, NotifActionReceiver::class.java).apply {
            action = act
            putExtra("nid", nid); putExtra("key", key); putExtra("title", title); putExtra("body", body)
            putExtra("cat", cat); putExtra("link", link)
        }
        return PendingIntent.getBroadcast(ctx, (act + key).hashCode(), i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    /** Aprinde ecranul ~4 secunde, apoi îl lasă să se stingă singur (fără să-l țină pornit). */
    @Suppress("DEPRECATION")
    private fun wakeScreenBriefly(ctx: Context) {
        try {
            val pm = ctx.getSystemService(Context.POWER_SERVICE) as PowerManager
            if (pm.isInteractive) return
            val wl = pm.newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP or PowerManager.ON_AFTER_RELEASE, "diih:wake")
            wl.acquire(4000)
        } catch (_: Exception) { }
    }

    private fun rememberForInbox(store: Store, title: String, body: String) {
        try {
            val a = store.firedForInbox
            val o = JSONObject().put("title", title).put("body", body)
                .put("creat", SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date()))
            a.put(o)
            val trimmed = org.json.JSONArray()
            val from = maxOf(0, a.length() - 40)
            for (i in from until a.length()) trimmed.put(a.get(i))
            store.firedForInbox = trimmed
        } catch (_: Exception) { }
    }

    fun syncNotification(ctx: Context): Notification =
        NotificationCompat.Builder(ctx, CH_SYNC)
            .setSmallIcon(R.drawable.ic_notif)
            .setContentTitle("Se actualizează…")
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setSilent(true)
            .build()
}
