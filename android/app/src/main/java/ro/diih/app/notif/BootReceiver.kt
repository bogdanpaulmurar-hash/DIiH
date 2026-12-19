package ro.diih.app.notif

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import ro.diih.app.widget.Widgets
import ro.diih.app.work.Jobs

/** După repornire, actualizarea aplicației sau schimbarea orei: se reprogramează tot. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, i: Intent) {
        Alarms.applyPlan(ctx)
        Jobs.schedulePeriodic(ctx)
        Widgets.updateAll(ctx)
    }
}
