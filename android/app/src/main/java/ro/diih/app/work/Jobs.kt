package ro.diih.app.work

import android.content.Context
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.ForegroundInfo
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.CompletableDeferred
import org.json.JSONObject
import ro.diih.app.notif.Notif
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/** Lucrul din fundal: verificarea notificărilor (15 min), reîmprospătarea widgeturilor, acțiunile din widgeturi. */
object Jobs {
    private val waiting = ConcurrentHashMap<String, CompletableDeferred<Pair<Boolean, String>>>()

    fun schedulePeriodic(ctx: Context) {
        val net = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
        val wm = WorkManager.getInstance(ctx)
        wm.enqueueUniquePeriodicWork("inbox", ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<InboxWorker>(15, TimeUnit.MINUTES).setConstraints(net).build())
        wm.enqueueUniquePeriodicWork("refresh", ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<RefreshWorker>(4, TimeUnit.HOURS).setConstraints(net).build())
    }

    /** Reîmprospătare completă în fundal (pagina rulează ascuns, recalculează widgeturile și notificările). */
    fun refresh(ctx: Context) {
        WorkManager.getInstance(ctx).enqueueUniqueWork("refresh_now", ExistingWorkPolicy.KEEP,
            OneTimeWorkRequestBuilder<RefreshWorker>().build())
    }

    /** Acțiune din widget / notificare, rulată prin funcțiile paginii. */
    fun action(ctx: Context, widgetKey: String, action: String, args: JSONObject) {
        val data = Data.Builder().putString("key", widgetKey).putString("action", action).putString("args", args.toString()).build()
        WorkManager.getInstance(ctx).enqueueUniqueWork("action_" + System.nanoTime(), ExistingWorkPolicy.APPEND,
            OneTimeWorkRequestBuilder<ActionWorker>().setInputData(data)
                .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST).build())
    }

    fun register(jobId: String): CompletableDeferred<Pair<Boolean, String>> = CompletableDeferred<Pair<Boolean, String>>().also { waiting[jobId] = it }
    fun complete(jobId: String, ok: Boolean, err: String) { waiting.remove(jobId)?.complete(Pair(ok, err)) }
    fun forget(jobId: String) { waiting.remove(jobId) }

    fun foregroundInfo(ctx: Context): ForegroundInfo =
        if (Build.VERSION.SDK_INT >= 29) ForegroundInfo(7100, Notif.syncNotification(ctx), ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        else ForegroundInfo(7100, Notif.syncNotification(ctx))
}

abstract class BaseWorker(ctx: Context, p: WorkerParameters) : CoroutineWorker(ctx, p) {
    override suspend fun getForegroundInfo(): ForegroundInfo = Jobs.foregroundInfo(applicationContext)
}
