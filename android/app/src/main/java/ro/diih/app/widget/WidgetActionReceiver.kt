package ro.diih.app.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class WidgetActionReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, i: Intent) {
        Widgets.handle(ctx, i.getIntExtra("id", 0), i.getStringExtra("key") ?: return, i.getStringExtra("action") ?: return)
    }
}
