package ro.diih.app.widget

import android.app.TimePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import ro.diih.app.Store
import ro.diih.app.work.Jobs

/** Fereastra mică din widget: „+ Adaugă” la cumpărături sau „+ Notiță” (cu oră de reminder opțională). */
class QuickAddActivity : AppCompatActivity() {
    private var time = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val kind = intent.getStringExtra("kind") ?: "shop"
        val key = intent.getStringExtra("key") ?: if (kind == "shop") "shopping" else "notite"
        val dp = resources.displayMetrics.density
        val pad = (16 * dp).toInt()

        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(pad, pad, pad, pad) }
        root.addView(TextView(this).apply {
            text = if (kind == "shop") "🛒 Ce cumpărăm?" else "📝 Notiță rapidă"
            setTextColor(Color.parseColor("#6EE7B7")); textSize = 16f; setTypeface(typeface, android.graphics.Typeface.BOLD)
        })
        val input = EditText(this).apply {
            hint = if (kind == "shop") "Produs" else "Scrie notița…"
            setTextColor(Color.WHITE); setHintTextColor(Color.parseColor("#64748B"))
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES or (if (kind == "shop") 0 else InputType.TYPE_TEXT_FLAG_MULTI_LINE)
            imeOptions = EditorInfo.IME_ACTION_DONE
        }
        root.addView(input, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        var spinner: Spinner? = null
        var timeBtn: Button? = null
        if (kind == "shop") {
            val stores = ArrayList<String>()
            Store(this).snapshot.optJSONObject("widgets")?.optJSONObject("shopping")?.optJSONArray("stores")?.let { a ->
                for (i in 0 until a.length()) a.optString(i).takeIf { it.isNotEmpty() }?.let { stores.add(it) }
            }
            if (stores.isEmpty()) stores.add("Oriunde")
            spinner = Spinner(this).apply { adapter = ArrayAdapter(this@QuickAddActivity, android.R.layout.simple_spinner_dropdown_item, stores) }
            root.addView(spinner)
        } else {
            timeBtn = Button(this).apply {
                text = "⏰ Reminder (opțional)"
                setOnClickListener {
                    val c = java.util.Calendar.getInstance()
                    TimePickerDialog(this@QuickAddActivity, { _, h, m ->
                        time = String.format("%02d:%02d", h, m); text = "⏰ $time (azi, sau mâine dacă a trecut)"
                    }, c.get(java.util.Calendar.HOUR_OF_DAY), c.get(java.util.Calendar.MINUTE), true).show()
                }
            }
            root.addView(timeBtn)
        }

        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.END }
        row.addView(Button(this).apply { text = "Renunță"; setOnClickListener { finish() } })
        val ok = Button(this).apply { text = "Adaugă" }
        row.addView(ok)
        root.addView(row)
        setContentView(root)

        val submit = {
            val t = input.text.toString().trim()
            if (t.isEmpty()) Toast.makeText(this, "Scrie ceva mai întâi.", Toast.LENGTH_SHORT).show()
            else {
                val args = JSONObject()
                if (kind == "shop") { args.put("produs", t); args.put("magazin", spinner?.selectedItem?.toString() ?: "Oriunde") }
                else { args.put("text", t); args.put("time", time) }
                Store(this).setWidgetBusy(key, "⏳ Se adaugă…")
                Widgets.updateKey(this, key)
                Jobs.action(this, key, if (kind == "shop") "shop.add" else "note.add", args)
                Toast.makeText(this, "Se adaugă…", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
        ok.setOnClickListener { submit() }
        input.setOnEditorActionListener { _, id, _ -> if (id == EditorInfo.IME_ACTION_DONE && kind == "shop") { submit(); true } else false }
        input.requestFocus()
    }
}
