package ro.diih.app.widget

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import ro.diih.app.MainActivity

/** Atingere pe un rând din widget: deschide, rulează acțiunea sau trece pagina, apoi dispare. */
class WidgetTapActivity : Activity() {
    companion object {
        const val EXTRA_ACTION = "w_action"
        const val EXTRA_KEY = "w_key"
        const val EXTRA_ID = "w_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val action = intent.getStringExtra(EXTRA_ACTION) ?: "open:today"
        val key = intent.getStringExtra(EXTRA_KEY) ?: ""
        val id = intent.getIntExtra(EXTRA_ID, 0)
        try {
            when {
                action.startsWith("url:") -> startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(action.removePrefix("url:"))))
                action.startsWith("open:") -> startActivity(Intent(this, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP).putExtra("link", action.removePrefix("open:")))
                action.startsWith("quick:") -> startActivity(Intent(this, QuickAddActivity::class.java).putExtra("kind", action.removePrefix("quick:")).putExtra("key", key))
                else -> Widgets.handle(this, id, key, action)
            }
        } catch (_: Exception) { }
        finish()
        overridePendingTransition(0, 0)
    }
}
