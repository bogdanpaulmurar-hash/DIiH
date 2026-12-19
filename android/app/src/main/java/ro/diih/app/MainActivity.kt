package ro.diih.app

import android.Manifest
import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Message
import android.print.PrintAttributes
import android.print.PrintManager
import android.provider.MediaStore
import android.view.View
import android.view.WindowManager
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.lifecycle.lifecycleScope
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch
import org.json.JSONObject
import ro.diih.app.notif.Alarms
import ro.diih.app.work.Jobs
import java.io.File
import java.lang.ref.WeakReference

/** Ecranul aplicației: pagina DIiH live, cu puntea spre funcțiile telefonului. */
class MainActivity : AppCompatActivity(), PageHost {
    companion object {
        private var current: WeakReference<MainActivity>? = null
        /** WebView-ul vizibil, dacă aplicația e în față (acțiunile din widgeturi rulează direct aici). */
        fun foregroundWeb(): Pair<WebView, PageBridge>? {
            val a = current?.get() ?: return null
            return if (a.resumed && a.pageLoaded) Pair(a.web, a.bridge) else null
        }
    }

    private lateinit var web: WebView
    private lateinit var bridge: PageBridge
    private val store by lazy { Store(this) }
    private var resumed = false
    private var pageLoaded = false
    private var pendingLink: String? = null
    private var fileCallback: ValueCallback<Array<Uri>>? = null
    private var cameraUri: Uri? = null
    private var notifReqId: String? = null

    private val notifPermLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        store.firstRunDone = true
        notifReqId?.let { bridge.reply(it, if (granted) "granted" else "denied") }
        notifReqId = null
        bridge.sendInfo()
    }

    private val fileLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        val cb = fileCallback ?: return@registerForActivityResult
        fileCallback = null
        var result: Array<Uri>? = null
        if (res.resultCode == RESULT_OK) {
            val data = res.data
            result = when {
                data?.clipData != null -> Array(data.clipData!!.itemCount) { data.clipData!!.getItemAt(it).uri }
                data?.data != null -> arrayOf(data.data!!)
                cameraUri != null -> arrayOf(cameraUri!!)
                else -> null
            }
        }
        cb.onReceiveValue(result)
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        current = WeakReference(this)
        web = WebView(this)
        web.setBackgroundColor(0xFF0B1020.toInt())
        setContentView(web)
        bridge = PageBridge(this, web, this) { type, _ ->
            if (type == "hello") {
                pageLoaded = true
                pendingLink?.let { openLink(it); pendingLink = null }
            }
        }
        WebSetup.configure(web, bridge, headless = false)
        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, req: WebResourceRequest): Boolean {
                val url = req.url.toString()
                if (WebSetup.isInApp(url)) return false
                openExternal(req.url)
                return true
            }
        }
        web.webChromeClient = Chrome()
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (web.canGoBack()) web.goBack() else moveTaskToBack(true)
            }
        })

        pendingLink = intent?.getStringExtra("link")
        if (savedInstanceState != null) web.restoreState(savedInstanceState) else web.loadUrl(Config.APP_URL)

        Jobs.schedulePeriodic(this)
        Alarms.applyPlan(this)
        firstRunPermissions()
        Thread { Updater.check(this, force = false, prompt = true) }.start()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.getStringExtra("link")?.let { if (pageLoaded) openLink(it) else pendingLink = it }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        web.saveState(outState)
    }

    override fun onResume() {
        super.onResume()
        resumed = true
        web.onResume()
        if (pageLoaded) {
            bridge.sendInfo()
            WebSetup.post(web, JSONObject().put("type", "resume"))
            // dacă un widget a schimbat ceva între timp, aducem datele proaspete
            if (store.headlessActionSinceResume) {
                store.headlessActionSinceResume = false
                web.evaluateJavascript("try{fetchDataFromSheet(false)}catch(e){}", null)
            }
            val fired = store.firedForInbox
            if (fired.length() > 0) { WebSetup.post(web, JSONObject().put("type", "fired").put("items", fired)); store.firedForInbox = org.json.JSONArray() }
        }
    }

    override fun onPause() {
        resumed = false
        web.onPause()
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        super.onPause()
    }

    override fun onDestroy() {
        if (current?.get() === this) current = null
        web.destroy()
        super.onDestroy()
    }

    private fun openLink(link: String) {
        WebSetup.post(web, JSONObject().put("type", "open").put("link", link))
    }

    private fun openExternal(uri: Uri) {
        try { startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        catch (e: ActivityNotFoundException) { Toast.makeText(this, "Nu am ce aplicație să deschid linkul.", Toast.LENGTH_SHORT).show() }
    }

    private fun firstRunPermissions() {
        if (store.firstRunDone) return
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else store.firstRunDone = true
        if (!Perms.batteryUnrestricted(this)) {
            AlertDialog.Builder(this)
                .setTitle("Notificări sigure în fundal")
                .setMessage("Ca notificările și widgeturile să se actualizeze și cu aplicația închisă, alege la baterie „Fără restricții” (Permite).")
                .setPositiveButton("Setează") { _, _ -> Perms.openBattery(this) }
                .setNegativeButton("Mai târziu", null)
                .show()
        }
    }

    // ---------------- PageHost ----------------
    override fun requestNotifPermission(reqId: String) {
        runOnUiThread {
            val enabled = androidx.core.app.NotificationManagerCompat.from(this).areNotificationsEnabled()
            if (enabled) { bridge.reply(reqId, "granted"); return@runOnUiThread }
            if (Build.VERSION.SDK_INT >= 33 && !(store.firstRunDone && !shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS))) {
                notifReqId = reqId
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                // refuzată definitiv (sau Android < 13): se activează din setările aplicației
                Perms.openNotif(this)
                bridge.reply(reqId, "denied")
            }
        }
    }

    override fun keepScreenOn(on: Boolean) {
        runOnUiThread {
            if (on) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    override fun print(html: String?, title: String) {
        runOnUiThread {
            val pm = getSystemService(PRINT_SERVICE) as PrintManager
            val job = "DIiH - $title"
            if (html == null) {
                pm.print(job, web.createPrintDocumentAdapter(job), PrintAttributes.Builder().build())
                return@runOnUiThread
            }
            // pagina de tipar se randează într-un WebView separat, apoi Android → Tipărire / Salvează ca PDF
            val pw = WebView(this)
            pw.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String?) {
                    pm.print(job, view.createPrintDocumentAdapter(job), PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).build())
                }
            }
            pw.loadDataWithBaseURL(Config.ORIGIN + "/DIiH/", html, "text/html", "utf-8", null)
            printWebRef = pw
        }
    }
    private var printWebRef: WebView? = null

    override fun googleLogin(reqId: String, clientId: String) {
        lifecycleScope.launch {
            try {
                val option = GetSignInWithGoogleOption.Builder(clientId).build()
                val req = GetCredentialRequest.Builder().addCredentialOption(option).build()
                val res = CredentialManager.create(this@MainActivity).getCredential(this@MainActivity, req)
                val c = res.credential
                if (c is CustomCredential && c.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    bridge.reply(reqId, GoogleIdTokenCredential.createFrom(c.data).idToken)
                } else bridge.reply(reqId, null, "Contul ales nu este un cont Google.")
            } catch (e: Exception) {
                bridge.reply(reqId, null, "Login Google nereușit (${e.javaClass.simpleName})")
            }
        }
    }

    override fun openExactAlarmSettings() = runOnUiThread { Perms.openExactAlarms(this) }
    override fun openBatterySettings() = runOnUiThread { Perms.openBattery(this) }
    override fun openNotifSettings() = runOnUiThread { Perms.openNotif(this) }

    // ---------------- ferestre noi, fișiere, cameră ----------------
    private inner class Chrome : WebChromeClient() {
        override fun onCreateWindow(view: WebView, isDialog: Boolean, isUserGesture: Boolean, resultMsg: Message): Boolean {
            // target="_blank" / window.open: aflăm adresa, apoi o deschidem în browser (sau în aplicație, dacă e DIiH)
            val tmp = WebView(this@MainActivity)
            tmp.webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(v: WebView, r: WebResourceRequest): Boolean {
                    val u = r.url.toString()
                    if (WebSetup.isInApp(u)) web.loadUrl(u) else openExternal(r.url)
                    v.destroy(); return true
                }
            }
            (resultMsg.obj as WebView.WebViewTransport).webView = tmp
            resultMsg.sendToTarget()
            return true
        }

        override fun onShowFileChooser(view: WebView, cb: ValueCallback<Array<Uri>>, params: FileChooserParams): Boolean {
            fileCallback?.onReceiveValue(null)
            fileCallback = cb
            cameraUri = null
            val pick = try { params.createIntent() } catch (e: Exception) { Intent(Intent.ACTION_GET_CONTENT).setType("*/*") }
            pick.addCategory(Intent.CATEGORY_OPENABLE)
            val extra = ArrayList<Intent>()
            val wantsImage = params.acceptTypes.any { it.startsWith("image") }
            if (wantsImage) {
                try {
                    val f = File(cacheDir, "camera_${System.currentTimeMillis()}.jpg")
                    cameraUri = FileProvider.getUriForFile(this@MainActivity, "ro.diih.app.files", f)
                    extra.add(Intent(MediaStore.ACTION_IMAGE_CAPTURE).putExtra(MediaStore.EXTRA_OUTPUT, cameraUri)
                        .addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION))
                } catch (_: Exception) { cameraUri = null }
            }
            val chooser = Intent.createChooser(pick, "Alege fișierul")
            if (extra.isNotEmpty()) chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, extra.toTypedArray())
            return try {
                if (params.isCaptureEnabled && extra.isNotEmpty()) fileLauncher.launch(extra[0]) else fileLauncher.launch(chooser)
                true
            } catch (e: Exception) { fileCallback = null; false }
        }
    }
}
