package ro.diih.app

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast

/** Permisiuni și scurtături spre setările Android. */
object Perms {
    fun batteryUnrestricted(ctx: Context): Boolean {
        val pm = ctx.getSystemService(Context.POWER_SERVICE) as PowerManager
        return pm.isIgnoringBatteryOptimizations(ctx.packageName)
    }

    /** Deschide lista „Optimizare baterie” din Android (fără permisiunea REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
     *  pe care Play Protect o semnalează). Utilizatorul alege DIiH → „Fără restricții”. */
    fun openBattery(a: Activity) {
        Toast.makeText(a, "Caută DIiH în listă și alege „Fără restricții” / „Nu optimiza”.", Toast.LENGTH_LONG).show()
        try {
            a.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        } catch (e: Exception) {
            try { a.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + a.packageName))) } catch (_: Exception) { }
        }
    }

    fun openExactAlarms(a: Activity) {
        if (Build.VERSION.SDK_INT >= 31) {
            try { a.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:" + a.packageName))); return } catch (_: Exception) { }
        }
        openNotif(a)
    }

    fun openNotif(a: Activity) {
        try {
            a.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, a.packageName))
        } catch (e: Exception) {
            a.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + a.packageName)))
        }
    }
}
