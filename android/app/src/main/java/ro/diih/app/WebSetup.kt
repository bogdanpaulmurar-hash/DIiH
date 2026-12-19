package ro.diih.app

import android.annotation.SuppressLint
import android.net.Uri
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import org.json.JSONObject

/** Setările comune pentru WebView-ul vizibil și cel din fundal. */
object WebSetup {
    @SuppressLint("SetJavaScriptEnabled")
    fun configure(web: WebView, bridge: PageBridge, headless: Boolean) {
        val s = web.settings
        s.javaScriptEnabled = true
        s.domStorageEnabled = true
        @Suppress("DEPRECATION")
        s.databaseEnabled = true
        s.allowFileAccess = false
        s.allowContentAccess = true
        s.mediaPlaybackRequiresUserGesture = false
        s.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        s.setSupportMultipleWindows(true)
        s.javaScriptCanOpenWindowsAutomatically = true
        s.textZoom = 100
        s.userAgentString = s.userAgentString + " DIiHAndroid/" + BuildConfig.VERSION_NAME

        // Puntea pagină → telefon: DOAR pentru pagina DIiH de pe GitHub Pages (nu și pentru alte site-uri)
        if (WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)) {
            WebViewCompat.addWebMessageListener(web, "DIiHAndroid", setOf(Config.ORIGIN)) { _, message, sourceOrigin, isMainFrame, _ ->
                if (!isMainFrame || sourceOrigin != Uri.parse(Config.ORIGIN)) return@addWebMessageListener
                val data = message.data ?: return@addWebMessageListener
                try { bridge.handle(JSONObject(data)) } catch (_: Exception) { }
            }
        }
        if (headless && WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
            WebViewCompat.addDocumentStartJavaScript(web, "window.__DIIH_HEADLESS = true;", setOf(Config.ORIGIN))
        }
    }

    fun isInApp(url: String?): Boolean {
        val u = Uri.parse(url ?: return false)
        return u.scheme == "https" && Config.IN_APP_HOSTS.contains(u.host)
    }

    /** Trimite un mesaj către pagină (DIiHApk._recv). */
    fun post(web: WebView?, json: JSONObject) {
        web ?: return
        val js = "window.DIiHApk && DIiHApk._recv(" + JSONObject.quote(json.toString()) + ");"
        web.post { try { web.evaluateJavascript(js, null) } catch (_: Exception) { } }
    }
}
