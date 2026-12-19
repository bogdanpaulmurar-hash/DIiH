package ro.diih.app.notif

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import ro.diih.app.Store
import ro.diih.app.widget.Widgets
import ro.diih.app.work.Jobs

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, i: Intent) {
        when (i.action) {
            Alarms.ACT_FIRE -> {
                val id = i.getStringExtra("id") ?: return
                val store = Store(ctx)
                if (store.firedIds.contains(id)) return
                store.firedIds = store.firedIds + id
                Notif.show(ctx, id, i.getStringExtra("title") ?: "", i.getStringExtra("body") ?: "", i.getStringExtra("cat"), i.getStringExtra("link"))
            }
            Alarms.ACT_MIDNIGHT -> {
                Widgets.updateAll(ctx)
                Jobs.refresh(ctx)
                Alarms.scheduleMidnight(ctx)
            }
        }
    }
}
