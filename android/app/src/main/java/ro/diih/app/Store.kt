package ro.diih.app

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/** Memoria nativă a aplicației (privată, doar pe telefon): widgeturi, notificări, setări. */
class Store(ctx: Context) {
    private val p: SharedPreferences = ctx.applicationContext.getSharedPreferences("diih_native", Context.MODE_PRIVATE)

    var snapshot: JSONObject
        get() = obj("snapshot")
        set(v) = p.edit().putString("snapshot", v.toString()).apply()

    /** Lista notificărilor programate (venită din pagină). */
    var plan: JSONArray
        get() = arr("plan")
        set(v) = p.edit().putString("plan", v.toString()).apply()

    /** Categoriile oprite din Setări → Notificări („Ce notificări primești”). */
    var off: JSONObject
        get() = obj("off")
        set(v) = p.edit().putString("off", v.toString()).apply()

    /** Setări doar pentru APK, pe categorie: persistent, lock (public/private/secret), wake. */
    var settings: JSONObject
        get() = obj("settings")
        set(v) = p.edit().putString("settings", v.toString()).apply()

    var session: String
        get() = p.getString("session", "") ?: ""
        set(v) = p.edit().putString("session", v).apply()

    var apiUrl: String
        get() = p.getString("api", "") ?: ""
        set(v) = p.edit().putString("api", v).apply()

    var scheduledIds: Set<String>
        get() = p.getStringSet("scheduled", emptySet()) ?: emptySet()
        set(v) = p.edit().putStringSet("scheduled", v).apply()

    var inboxSeen: Set<String>
        get() = p.getStringSet("inboxSeen", emptySet()) ?: emptySet()
        set(v) = p.edit().putStringSet("inboxSeen", v.toList().takeLast(500).toSet()).apply()

    var inboxPrimed: Boolean
        get() = p.getBoolean("inboxPrimed", false)
        set(v) = p.edit().putBoolean("inboxPrimed", v).apply()

    var firedIds: Set<String>
        get() = p.getStringSet("fired", emptySet()) ?: emptySet()
        set(v) = p.edit().putStringSet("fired", v.toList().takeLast(600).toSet()).apply()

    /** Notificările afișate de telefon, de trecut în centrul din aplicație la următoarea deschidere. */
    var firedForInbox: JSONArray
        get() = arr("firedInbox")
        set(v) = p.edit().putString("firedInbox", v.toString()).apply()

    var headlessActionSinceResume: Boolean
        get() = p.getBoolean("hlAction", false)
        set(v) = p.edit().putBoolean("hlAction", v).apply()

    var lastUpdateCheck: Long
        get() = p.getLong("lastUpd", 0)
        set(v) = p.edit().putLong("lastUpd", v).apply()

    var latestVersion: String
        get() = p.getString("latestVer", "") ?: ""
        set(v) = p.edit().putString("latestVer", v).apply()

    var latestApkUrl: String
        get() = p.getString("latestUrl", "") ?: ""
        set(v) = p.edit().putString("latestUrl", v).apply()

    var firstRunDone: Boolean
        get() = p.getBoolean("firstRun", false)
        set(v) = p.edit().putBoolean("firstRun", v).apply()

    fun widgetPage(id: Int, key: String): Int = p.getInt("wp_${id}_$key", -1)
    fun setWidgetPage(id: Int, key: String, page: Int) = p.edit().putInt("wp_${id}_$key", page).apply()

    /** Starea „se trimite…” pentru un widget (cheia widgetului → mesaj). */
    fun widgetBusy(key: String): String = p.getString("busy_$key", "") ?: ""
    fun setWidgetBusy(key: String, msg: String) = p.edit().putString("busy_$key", msg).apply()

    /** Mărimea textului din widgeturi, în procente (Setări → Notificări → „Pe acest telefon”); implicit 130. */
    fun widgetScale(): Float = (settings.optJSONObject("_widget")?.optInt("scale", 130) ?: 130).coerceIn(90, 220) / 100f

    fun catSetting(cat: String): JSONObject = settings.optJSONObject(cat) ?: JSONObject()

    private fun obj(k: String): JSONObject = try { JSONObject(p.getString(k, "{}") ?: "{}") } catch (e: Exception) { JSONObject() }
    private fun arr(k: String): JSONArray = try { JSONArray(p.getString(k, "[]") ?: "[]") } catch (e: Exception) { JSONArray() }
}
