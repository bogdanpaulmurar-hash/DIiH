package ro.diih.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.text.SpannableString
import android.text.style.StyleSpan
import android.view.View
import android.widget.RemoteViews
import androidx.core.widget.RemoteViewsCompat
import org.json.JSONObject
import ro.diih.app.MainActivity
import ro.diih.app.R
import ro.diih.app.Store
import ro.diih.app.work.Jobs
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

/**
 * Widgeturile DIiH. Conținutul vine din pagină (apk.js → snapshot): titlu, insignă, pagini de rânduri, butoane.
 * Aici doar se desenează; navigarea între pagini (◀ ▶, Azi/Urmează) e instantă, fără rețea.
 */
object Widgets {
    val PROVIDERS: Map<Class<out BaseWidget>, String> = linkedMapOf(
        SfintiWidget::class.java to "sfinti",
        PsaltireWidget::class.java to "psaltire",
        BibliaWidget::class.java to "biblia360",
        ScripturaWidget::class.java to "scriptura",
        AniversariWidget::class.java to "anniversaries",
        PomelnicWidget::class.java to "pomelnic",
        ComasatWidget::class.java to "comasat",
        ScoalaWidget::class.java to "school",
        CumparaturiWidget::class.java to "shopping",
        NotiteWidget::class.java to "notite",
        GandulWidget::class.java to "gandul_zilei",
        InventarWidget::class.java to "inventory"
    )

    fun updateAll(ctx: Context) {
        val mgr = AppWidgetManager.getInstance(ctx)
        PROVIDERS.forEach { (cls, key) ->
            mgr.getAppWidgetIds(ComponentName(ctx, cls)).forEach { render(ctx, mgr, it, key) }
        }
    }

    fun updateKey(ctx: Context, key: String) {
        val mgr = AppWidgetManager.getInstance(ctx)
        PROVIDERS.filterValues { it == key }.keys.forEach { cls ->
            mgr.getAppWidgetIds(ComponentName(ctx, cls)).forEach { render(ctx, mgr, it, key) }
        }
    }

    fun clearBusy(ctx: Context) {
        val s = Store(ctx)
        PROVIDERS.values.forEach { if (s.widgetBusy(it).startsWith("⏳")) s.setWidgetBusy(it, "") }
    }

    private fun color(s: String?, def: Int): Int = try { if (s.isNullOrEmpty()) def else Color.parseColor(s) } catch (e: Exception) { def }

    private fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun render(ctx: Context, mgr: AppWidgetManager, id: Int, key: String) {
        val store = Store(ctx)
        val snap = store.snapshot
        val rv = RemoteViews(ctx.packageName, R.layout.widget_base)
        val opts: Bundle = mgr.getAppWidgetOptions(id)
        val sc = store.widgetScale()
        val sp = android.util.TypedValue.COMPLEX_UNIT_SP
        rv.setTextViewTextSize(R.id.w_title, sp, 13f * sc)
        rv.setTextViewTextSize(R.id.w_badge, sp, 11f * sc)
        rv.setTextViewTextSize(R.id.w_page_label, sp, 11f * sc)
        rv.setTextViewTextSize(R.id.w_empty, sp, 13f * sc)
        val widthDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250)
        val w: JSONObject? = snap.optJSONObject("widgets")?.optJSONObject(key)

        rv.removeAllViews(R.id.w_buttons)
        rv.setOnClickPendingIntent(R.id.w_header, openPi(ctx, id, w?.optString("link") ?: "today"))

        if (!snap.optBoolean("loggedIn") || w == null) {
            rv.setTextViewText(R.id.w_title, ctx.getString(titleRes(key)))
            rv.setTextViewText(R.id.w_badge, "")
            rv.setViewVisibility(R.id.w_badge, View.GONE)
            showEmpty(rv, if (snap.length() == 0) "Deschide DIiH o dată ca să apară datele." else "Deschide DIiH și conectează-te.")
            rv.setOnClickPendingIntent(R.id.w_empty, openPi(ctx, id, "today"))
            mgr.updateAppWidget(id, rv)
            return
        }
        rv.setTextViewText(R.id.w_title, w.optString("title"))
        rv.setTextColor(R.id.w_title, color(w.optString("accent"), 0xFF6EE7B7.toInt()))

        if (!w.optBoolean("allowed", true)) {
            rv.setViewVisibility(R.id.w_badge, View.GONE)
            showEmpty(rv, "Profilul tău nu are acces la acest modul.")
            mgr.updateAppWidget(id, rv)
            return
        }

        // insignă (sau starea unei acțiuni: „⏳ Se trimite…”, „⚠️ …”)
        val busy = store.widgetBusy(key)
        val stale = snap.optString("day") != today()
        val badge = when { busy.isNotEmpty() -> busy; stale -> "⟳ se actualizează"; else -> w.optString("badge") }
        rv.setTextViewText(R.id.w_badge, badge)
        rv.setViewVisibility(R.id.w_badge, if (badge.isEmpty() || (widthDp < 140 && busy.isEmpty())) View.GONE else View.VISIBLE)
        if (stale) Jobs.refresh(ctx)

        // pagina curentă
        val pages = w.optJSONArray("pages")
        val n = pages?.length() ?: 0
        var page = store.widgetPage(id, key)
        if (page < 0 || page >= n) page = w.optInt("page", 0).coerceIn(0, maxOf(0, n - 1))
        val pg = pages?.optJSONObject(page)
        val label = pg?.optString("label").orEmpty()
        if (n > 1 && label.isNotEmpty()) {
            rv.setViewVisibility(R.id.w_page_label, View.VISIBLE)
            rv.setTextViewText(R.id.w_page_label, if (key == "gandul_zilei") "$label  •  ${page + 1}/$n" else label)
        } else rv.setViewVisibility(R.id.w_page_label, View.GONE)

        // butoane: pe widget îngust, doar primele
        val btns = w.optJSONArray("buttons")
        val maxBtn = when { widthDp < 150 -> 2; widthDp < 220 -> 3; else -> 6 }
        var shown = 0
        if (btns != null) for (i in 0 until btns.length()) {
            if (shown >= maxBtn) break
            val b = btns.optJSONObject(i) ?: continue
            val brv = RemoteViews(ctx.packageName, R.layout.widget_btn)
            brv.setTextViewText(R.id.b_text, b.optString("l"))
            brv.setTextViewTextSize(R.id.b_text, sp, 13f * sc)
            brv.setOnClickPendingIntent(R.id.b_text, actionPi(ctx, id, key, b.optString("a"), w.optString("link")))
            rv.addView(R.id.w_buttons, brv)
            shown++
        }
        rv.setViewVisibility(R.id.w_buttons, if (shown > 0) View.VISIBLE else View.GONE)

        // rândurile
        val rows = pg?.optJSONArray("rows")
        val builder = RemoteViewsCompat.RemoteCollectionItems.Builder().setHasStableIds(true).setViewTypeCount(1)
        var count = 0
        if (rows != null) for (i in 0 until rows.length()) {
            val r = rows.optJSONObject(i) ?: continue
            val t = r.optString("t"); if (t.isEmpty()) continue
            val row = RemoteViews(ctx.packageName, R.layout.widget_row)
            val header = r.optInt("h", 0) == 1
            val title = if (header) SpannableString(t.uppercase(Locale("ro"))).apply { setSpan(StyleSpan(Typeface.BOLD), 0, length, 0) } else SpannableString(t)
            row.setTextViewText(R.id.r_title, title)
            row.setTextColor(R.id.r_title, color(r.optString("c"), 0xFFE2E8F0.toInt()))
            row.setTextViewTextSize(R.id.r_title, android.util.TypedValue.COMPLEX_UNIT_SP, (if (header) 12f else 15f) * sc)
            val sub = r.optString("s")
            row.setViewVisibility(R.id.r_sub, if (sub.isNotEmpty()) View.VISIBLE else View.GONE)
            row.setTextViewText(R.id.r_sub, sub)
            row.setTextViewTextSize(R.id.r_sub, sp, 12.5f * sc)
            row.setTextViewTextSize(R.id.r_check, sp, 16f * sc)
            row.setViewVisibility(R.id.r_check, if (r.optInt("chk", 0) == 1) View.VISIBLE else View.GONE)
            val a = r.optString("a").ifEmpty { "open:" + w.optString("link") }
            val fill = Intent().putExtra(WidgetTapActivity.EXTRA_ACTION, a).putExtra(WidgetTapActivity.EXTRA_KEY, key).putExtra(WidgetTapActivity.EXTRA_ID, id)
            row.setOnClickFillInIntent(R.id.r_root, fill)
            builder.addItem((page.toLong() shl 20) + i, row)
            count++
        }
        if (count == 0) {
            showEmpty(rv, "Nimic de afișat azi.")
            rv.setOnClickPendingIntent(R.id.w_empty, openPi(ctx, id, w.optString("link")))
        } else {
            rv.setViewVisibility(R.id.w_list, View.VISIBLE)
            rv.setViewVisibility(R.id.w_empty, View.GONE)
            val tpl = Intent(ctx, WidgetTapActivity::class.java).setData(Uri.parse("diih://tap/$id"))
            rv.setPendingIntentTemplate(R.id.w_list, PendingIntent.getActivity(ctx, id, tpl,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE))
            RemoteViewsCompat.setRemoteAdapter(ctx, rv, id, R.id.w_list, builder.build())
        }
        mgr.updateAppWidget(id, rv)
    }

    private fun showEmpty(rv: RemoteViews, msg: String) {
        rv.setViewVisibility(R.id.w_list, View.GONE)
        rv.setViewVisibility(R.id.w_empty, View.VISIBLE)
        rv.setViewVisibility(R.id.w_buttons, View.GONE)
        rv.setViewVisibility(R.id.w_page_label, View.GONE)
        rv.setTextViewText(R.id.w_empty, msg)
    }

    private fun titleRes(key: String): Int = when (key) {
        "sfinti" -> R.string.w_sfinti
        "psaltire" -> R.string.w_psaltire; "biblia360" -> R.string.w_biblia360; "scriptura" -> R.string.w_scriptura
        "anniversaries" -> R.string.w_anniversaries; "pomelnic" -> R.string.w_pomelnic; "comasat" -> R.string.w_comasat
        "school" -> R.string.w_school; "shopping" -> R.string.w_shopping; "notite" -> R.string.w_notite
        "gandul_zilei" -> R.string.w_gandul_zilei; else -> R.string.w_inventory
    }

    fun openPi(ctx: Context, id: Int, link: String): PendingIntent {
        val i = Intent(ctx, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            data = Uri.parse("diih://open/$id/" + Uri.encode(link))
            putExtra("link", link)
        }
        return PendingIntent.getActivity(ctx, ("open$id$link").hashCode(), i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    /** PendingIntent pentru un buton, după tipul acțiunii. */
    private fun actionPi(ctx: Context, id: Int, key: String, action: String, link: String): PendingIntent {
        val rc = ("$id|$key|$action").hashCode()
        return when {
            action.startsWith("open:") -> openPi(ctx, id, action.removePrefix("open:"))
            action.startsWith("url:") -> PendingIntent.getActivity(ctx, rc,
                Intent(Intent.ACTION_VIEW, Uri.parse(action.removePrefix("url:"))).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), PendingIntent.FLAG_IMMUTABLE)
            action.startsWith("quick:") -> PendingIntent.getActivity(ctx, rc,
                Intent(ctx, QuickAddActivity::class.java).putExtra("kind", action.removePrefix("quick:")).putExtra("key", key)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            else -> PendingIntent.getBroadcast(ctx, rc,
                Intent(ctx, WidgetActionReceiver::class.java).setData(Uri.parse("diih://w/$id/" + Uri.encode(action)))
                    .putExtra("id", id).putExtra("key", key).putExtra("action", action), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }
    }

    /** Execută acțiunile „page:*” și „run:*” (din butoane sau din rânduri). */
    fun handle(ctx: Context, id: Int, key: String, action: String) {
        val store = Store(ctx)
        when {
            action.startsWith("page:") -> {
                val w = store.snapshot.optJSONObject("widgets")?.optJSONObject(key) ?: return
                val n = w.optJSONArray("pages")?.length() ?: 0
                if (n == 0) return
                var cur = store.widgetPage(id, key); if (cur < 0 || cur >= n) cur = w.optInt("page", 0)
                val arg = action.removePrefix("page:")
                val next = when (arg) {
                    "+1" -> (cur + 1) % n
                    "-1" -> (cur - 1 + n) % n
                    "rnd" -> Random.nextInt(n)
                    "today" -> w.optInt("today", w.optInt("page", 0))
                    else -> arg.toIntOrNull() ?: cur
                }.coerceIn(0, n - 1)
                store.setWidgetPage(id, key, next)
                render(ctx, AppWidgetManager.getInstance(ctx), id, key)
            }
            action.startsWith("run:") -> {
                val parts = action.removePrefix("run:").split(":", limit = 2)
                val args = JSONObject(); if (parts.size > 1) args.put("arg", parts[1])
                store.setWidgetBusy(key, "⏳ Se trimite…")
                updateKey(ctx, key)
                Jobs.action(ctx, key, parts[0], args)
            }
        }
    }
}

abstract class BaseWidget(private val key: String) : AppWidgetProvider() {
    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
        ids.forEach { Widgets.render(ctx, mgr, it, key) }
    }
    override fun onAppWidgetOptionsChanged(ctx: Context, mgr: AppWidgetManager, id: Int, newOptions: Bundle) {
        Widgets.render(ctx, mgr, id, key)
    }
}

class SfintiWidget : BaseWidget("sfinti")
class PsaltireWidget : BaseWidget("psaltire")
class BibliaWidget : BaseWidget("biblia360")
class ScripturaWidget : BaseWidget("scriptura")
class AniversariWidget : BaseWidget("anniversaries")
class PomelnicWidget : BaseWidget("pomelnic")
class ComasatWidget : BaseWidget("comasat")
class ScoalaWidget : BaseWidget("school")
class CumparaturiWidget : BaseWidget("shopping")
class NotiteWidget : BaseWidget("notite")
class GandulWidget : BaseWidget("gandul_zilei")
class InventarWidget : BaseWidget("inventory")
