package ro.diih.app.work

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import ro.diih.app.Config
import ro.diih.app.MainActivity
import ro.diih.app.PageBridge
import ro.diih.app.Store
import ro.diih.app.WebSetup

/**
 * Rulează pagina DIiH ascuns (fără ecran), ca acțiunile din widgeturi și reîmprospătarea
 * să folosească exact codul aplicației. Dacă aplicația e deschisă în față, folosește ecranul ei.
 */
object Headless {
    private val lock = Mutex()

    /** @return Pair(ok, mesaj) */
    suspend fun run(ctx: Context, action: String?, args: JSONObject?): Pair<Boolean, String> = lock.withLock {
        val jobId = "j" + System.nanoTime()
        // 1. aplicația e în față: acțiunea rulează direct în pagina vizibilă
        if (action != null) {
            val fg = withContext(Dispatchers.Main) { MainActivity.foregroundWeb() }
            if (fg != null) {
                val d = Jobs.register(jobId)
                withContext(Dispatchers.Main) { evalRun(fg.first, action, args, jobId) }
                return@withLock withTimeoutOrNull(45_000) { d.await() } ?: Pair(false, "Timp depășit").also { Jobs.forget(jobId) }
            }
        }
        // 2. pagina ascunsă
        val done = CompletableDeferred<Pair<Boolean, String>>()
        val actionDone = if (action != null) Jobs.register(jobId) else null
        var web: WebView? = null
        val main = Handler(Looper.getMainLooper())
        withContext(Dispatchers.Main) {
            val w = WebView(ctx.applicationContext)
            web = w
            val bridge = PageBridge(ctx.applicationContext, w, null) { type, _ ->
                when (type) {
                    "hello" -> if (action != null) evalRun(w, action, args, jobId)
                    "headlessReady" -> if (action == null) main.postDelayed({ done.complete(Pair(true, "")) }, 2500)
                }
            }
            WebSetup.configure(w, bridge, headless = true)
            w.webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, req: WebResourceRequest) = !WebSetup.isInApp(req.url.toString())
            }
            w.loadUrl(Config.APP_URL)
        }
        val result = if (actionDone != null) {
            withTimeoutOrNull(60_000) { actionDone.await() } ?: Pair(false, "Timp depășit").also { Jobs.forget(jobId) }
        } else {
            withTimeoutOrNull(40_000) { done.await() } ?: Pair(true, "")
        }
        withContext(Dispatchers.Main) { try { web?.stopLoading(); web?.destroy() } catch (_: Exception) { } }
        if (action != null) Store(ctx).headlessActionSinceResume = true
        result
    }

    private fun evalRun(w: WebView, action: String, args: JSONObject?, jobId: String) {
        val js = "window.DIiHApk && DIiHApk.run(" + JSONObject.quote(action) + "," + (args ?: JSONObject()).toString() + "," + JSONObject.quote(jobId) + ");"
        w.evaluateJavascript(js, null)
    }
}
