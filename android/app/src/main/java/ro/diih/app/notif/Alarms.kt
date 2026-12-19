package ro.diih.app.notif

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import org.json.JSONArray
import ro.diih.app.Store
import java.util.Calendar

/** Programarea notificărilor la oră exactă (AlarmManager), și cu aplicația închisă. */
object Alarms {
    const val ACT_FIRE = "ro.diih.app.ALARM_FIRE"
    const val ACT_MIDNIGHT = "ro.diih.app.MIDNIGHT"

    fun canExact(ctx: Context): Boolean {
        val am = ctx.getSystemService(AlarmManager::class.java)
        return Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()
    }

    private fun pi(ctx: Context, id: String, extras: Intent.() -> Unit, flags: Int): PendingIntent? {
        val i = Intent(ctx, AlarmReceiver::class.java).apply {
            action = ACT_FIRE
            data = Uri.parse("diih://alarm/" + Uri.encode(id))
            putExtra("id", id)
            extras()
        }
        return PendingIntent.getBroadcast(ctx, id.hashCode(), i, flags or PendingIntent.FLAG_IMMUTABLE)
    }

    private fun setAt(ctx: Context, at: Long, p: PendingIntent) {
        val am = ctx.getSystemService(AlarmManager::class.java)
        try {
            if (canExact(ctx)) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p)
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p)
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p)
        }
    }

    fun scheduleOne(ctx: Context, id: String, at: Long, title: String, body: String, cat: String?, link: String?) {
        val p = pi(ctx, id, {
            putExtra("title", title); putExtra("body", body); putExtra("cat", cat); putExtra("link", link)
        }, PendingIntent.FLAG_UPDATE_CURRENT) ?: return
        setAt(ctx, at, p)
    }

    /** Reprogramează tot planul salvat: anulează ce a dispărut, (re)pune ce e în viitor. */
    fun applyPlan(ctx: Context, plan: JSONArray = Store(ctx).plan) {
        val store = Store(ctx)
        val now = System.currentTimeMillis()
        val fired = store.firedIds
        val newIds = HashSet<String>()
        for (k in 0 until plan.length()) {
            val o = plan.optJSONObject(k) ?: continue
            val id = o.optString("id"); val at = o.optLong("at")
            if (id.isEmpty() || at < now - 60_000 || fired.contains(id)) continue
            newIds.add(id)
            scheduleOne(ctx, id, at, o.optString("title"), o.optString("body"), o.optString("cat"), o.optString("link"))
        }
        val am = ctx.getSystemService(AlarmManager::class.java)
        (store.scheduledIds - newIds).forEach { old ->
            pi(ctx, old, {}, PendingIntent.FLAG_NO_CREATE)?.let { am.cancel(it); it.cancel() }
        }
        store.scheduledIds = newIds
        scheduleMidnight(ctx)
    }

    /** La 00:01: widgeturile trec pe ziua nouă și se reface planul (în fundal). */
    fun scheduleMidnight(ctx: Context) {
        val c = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1); set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 1); set(Calendar.SECOND, 0)
        }
        val i = Intent(ctx, AlarmReceiver::class.java).apply { action = ACT_MIDNIGHT }
        val p = PendingIntent.getBroadcast(ctx, 7001, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        setAt(ctx, c.timeInMillis, p)
    }
}
