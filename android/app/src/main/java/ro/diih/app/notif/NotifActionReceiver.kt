package ro.diih.app.notif

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat

/** Butoanele din notificare: Gata, Amână 10 min, și repunerea unei persistente glisate. */
class NotifActionReceiver : BroadcastReceiver() {
    companion object {
        const val ACT_DONE = "ro.diih.app.NOTIF_DONE"
        const val ACT_SNOOZE = "ro.diih.app.NOTIF_SNOOZE"
        const val ACT_SWIPED = "ro.diih.app.NOTIF_SWIPED"
    }

    override fun onReceive(ctx: Context, i: Intent) {
        val nid = i.getIntExtra("nid", 0)
        val key = i.getStringExtra("key") ?: return
        val title = i.getStringExtra("title") ?: ""
        val body = i.getStringExtra("body") ?: ""
        val cat = i.getStringExtra("cat")
        val link = i.getStringExtra("link")
        when (i.action) {
            ACT_DONE -> NotificationManagerCompat.from(ctx).cancel(nid)
            ACT_SNOOZE -> {
                NotificationManagerCompat.from(ctx).cancel(nid)
                Alarms.scheduleOne(ctx, "snooze_${key}_${System.currentTimeMillis()}", System.currentTimeMillis() + 10 * 60_000L, title, body, cat, link)
            }
            ACT_SWIPED -> Notif.show(ctx, key, title, body, cat, link, reposted = true)
        }
    }
}
