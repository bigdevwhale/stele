package app.stele.notify

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import app.stele.MainActivity
import app.stele.R
import app.stele.container
import app.stele.data.Find
import app.stele.localized
import kotlinx.coroutines.launch

/**
 * A find on the home screen (#3): one of your words with its meaning, a new one every hour, and the next one on a
 * tap of the arrow. A tap on the card opens a cleaning.
 */
class WordWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) = draw(context)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == NEXT) {
            val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            p.edit().putInt("offset", p.getInt("offset", 0) + 1).apply()
            draw(context)
        } else super.onReceive(context, intent)
    }

    private fun draw(context: Context) {
        val result = goAsync()
        context.container.scope.launch {
            try { render(context) } finally { result.finish() }
        }
    }

    companion object {
        private const val NEXT = "app.stele.widget.NEXT"
        private const val PREFS = "word_widget"

        /** Redraws the widgets, if any are placed: after every change to the finds. */
        fun refresh(context: Context) {
            val ids = AppWidgetManager.getInstance(context).getAppWidgetIds(ComponentName(context, WordWidget::class.java))
            if (ids.isNotEmpty()) context.container.scope.launch { render(context) }
        }

        /** Which find shows: the ones already met first, turning once an hour and on each tap of the arrow. */
        fun pick(finds: List<Find>, hour: Long, offset: Int): Find? {
            val labelled = finds.filter { it.back.isNotBlank() }.sortedBy { it.id }
            val pool = labelled.filter { it.reps > 0 }.ifEmpty { labelled }
            if (pool.isEmpty()) return null
            return pool[(((hour * 7919) + offset) % pool.size).toInt().let { if (it < 0) it + pool.size else it }]
        }

        /** A phrase's gaps are shown filled: «[el] perro» reads as «el perro». */
        fun plain(s: String) = s.replace("[", "").replace("]", "").trim()

        private suspend fun render(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, WordWidget::class.java))
            if (ids.isEmpty()) return
            val ctx = context.localized()
            val db = context.container.db
            val finds = db.dao().finds()
            val offset = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("offset", 0)
            val f = pick(finds, System.currentTimeMillis() / 3_600_000L, offset)
            val dig = f?.let { x -> db.dao().digs().firstOrNull { it.id == x.digId } }
            val v = RemoteViews(context.packageName, R.layout.widget_word)
            if (f == null) {
                v.setTextViewText(R.id.w_label, ctx.getString(R.string.widget_label))
                v.setTextViewText(R.id.w_front, ctx.getString(R.string.widget_empty))
                v.setViewVisibility(R.id.w_back, View.GONE)
                v.setViewVisibility(R.id.w_next, View.GONE)
            } else {
                v.setTextViewText(R.id.w_label, listOfNotNull(ctx.getString(R.string.widget_label), dig?.name?.uppercase()).joinToString(" · "))
                v.setTextViewText(R.id.w_front, plain(f.front))
                v.setTextViewText(R.id.w_back, plain(f.back))
                v.setViewVisibility(R.id.w_back, View.VISIBLE)
                v.setViewVisibility(R.id.w_next, View.VISIBLE)
            }
            val open = Intent(context, MainActivity::class.java).setAction(MainActivity.CLEAN).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            v.setOnClickPendingIntent(R.id.w_root, PendingIntent.getActivity(context, 31, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            val next = Intent(context, WordWidget::class.java).setAction(NEXT)
            v.setOnClickPendingIntent(R.id.w_next, PendingIntent.getBroadcast(context, 32, next, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            manager.updateAppWidget(ids, v)
        }
    }
}
