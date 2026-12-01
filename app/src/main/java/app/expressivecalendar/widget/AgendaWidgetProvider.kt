package app.expressivecalendar.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import app.expressivecalendar.R
import app.expressivecalendar.data.calendar.EventInstance
import app.expressivecalendar.data.holidays.Holiday
import app.expressivecalendar.widget.WidgetKit.ellipsize
import app.expressivecalendar.widget.WidgetKit.setThemedBitmap
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.runBlocking

/**
 * A scrolling agenda for the next two weeks, grouped by day. Rows are bitmaps so they keep the
 * app's font and pill shapes; tapping an event opens it, tapping a day heading opens that day.
 */
internal class AgendaWidgetProvider : AsyncWidgetProvider() {

    override suspend fun build(context: Context, manager: AppWidgetManager, id: Int): RemoteViews {
        val (w, _) = WidgetKit.sizePx(context, manager.getAppWidgetOptions(id), 280, 220, 220, 160)
        val adapter = Intent(context, AgendaWidgetService::class.java)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
        // Distinct data per widget, or the system reuses one factory for all of them.
        adapter.data = Uri.parse(adapter.toUri(Intent.URI_INTENT_SCHEME))

        return RemoteViews(context.packageName, R.layout.widget_agenda).apply {
            setThemedBitmap(R.id.agenda_header, R.id.agenda_header_night) { dark -> header(context, w, dark) }
            setOnClickPendingIntent(R.id.agenda_header_box, WidgetKit.openApp(context))
            @Suppress("DEPRECATION")
            setRemoteAdapter(R.id.agenda_list, adapter)
            setPendingIntentTemplate(R.id.agenda_list, WidgetKit.listTemplate(context))
        }
    }

    private fun header(ctx: Context, w: Int, dark: Boolean): Bitmap {
        val c = WidgetKit.colors(ctx, dark)
        val f = WidgetKit.fonts(ctx)
        fun dp(v: Float) = WidgetKit.dp(ctx, v)
        val h = dp(HEADER_DP).toInt()
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val today = LocalDate.now()
        val pad = dp(16f)

        val r = dp(20f)
        val cx = pad + r
        val cy = h / 2f + dp(2f)
        p.color = c.primary
        canvas.drawPath(WidgetKit.cookie(cx, cy, r, 9), p)
        p.typeface = f.bold
        p.textSize = dp(17f)
        p.color = c.onPrimary
        val num = today.dayOfMonth.toString()
        canvas.drawText(num, cx - p.measureText(num) / 2, cy + dp(6f), p)

        val x = cx + r + dp(12f)
        p.typeface = f.bold
        p.textSize = dp(20f)
        p.color = c.onSurface
        canvas.drawText("Agenda", x, cy - dp(1f), p)
        p.typeface = f.medium
        p.textSize = dp(13f)
        p.color = c.primary
        val loc = Locale.getDefault()
        canvas.drawText(
            p.ellipsize(
                today.dayOfWeek.getDisplayName(TextStyle.FULL, loc) + ", " +
                    today.month.getDisplayName(TextStyle.FULL, loc) + " " + today.dayOfMonth,
                w - x - pad
            ),
            x,
            cy + dp(16f),
            p
        )
        return bmp
    }

    companion object {
        const val HEADER_DP = 68f
        const val DAYS = 14L
    }
}

internal class AgendaWidgetService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory =
        AgendaFactory(applicationContext, intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0))
}

private sealed interface AgendaRow {
    data class Day(val date: LocalDate, val holidays: List<Holiday>) : AgendaRow
    data class Event(val e: EventInstance, val day: LocalDate) : AgendaRow
    data object Empty : AgendaRow
}

private class AgendaFactory(private val ctx: Context, private val widgetId: Int) : RemoteViewsService.RemoteViewsFactory {
    private var rows: List<AgendaRow> = emptyList()

    override fun onCreate() = Unit
    override fun onDestroy() = Unit
    override fun getCount() = rows.size
    override fun getViewTypeCount() = 1
    override fun hasStableIds() = false
    override fun getItemId(position: Int) = position.toLong()
    override fun getLoadingView(): RemoteViews? = null

    override fun onDataSetChanged() {
        val today = LocalDate.now()
        val end = today.plusDays(AgendaWidgetProvider.DAYS)
        rows = runBlocking {
            val events = WidgetKit.events(ctx, today, end)
            val holidays = WidgetKit.holidays(ctx, today, end)
            buildList {
                var d = today
                while (d.isBefore(end)) {
                    val day = d
                    val todays = events.filter { day in it.firstDay..it.lastDay }
                    val hs = holidays[day].orEmpty()
                    // Today always shows; other days only when something is on.
                    if (todays.isNotEmpty() || hs.isNotEmpty() || day == today) {
                        add(AgendaRow.Day(day, hs))
                        if (todays.isEmpty() && day == today) add(AgendaRow.Empty)
                        todays.forEach { add(AgendaRow.Event(it, day)) }
                    }
                    d = d.plusDays(1)
                }
            }
        }
    }

    override fun getViewAt(position: Int): RemoteViews {
        val row = rows.getOrNull(position) ?: return RemoteViews(ctx.packageName, R.layout.widget_agenda_row)
        val manager = AppWidgetManager.getInstance(ctx)
        val (w, _) = WidgetKit.sizePx(ctx, manager.getAppWidgetOptions(widgetId), 280, 220, 220, 160)
        val today = LocalDate.now()
        return RemoteViews(ctx.packageName, R.layout.widget_agenda_row).apply {
            setThemedBitmap(R.id.row_image, R.id.row_image_night) { dark -> draw(row, w, today, dark) }
            when (row) {
                is AgendaRow.Day -> setOnClickFillInIntent(R.id.row_root, WidgetKit.dayExtras(row.date))
                is AgendaRow.Event -> setOnClickFillInIntent(R.id.row_root, WidgetKit.eventExtras(row.e))
                AgendaRow.Empty -> setOnClickFillInIntent(R.id.row_root, WidgetKit.dayExtras(today))
            }
        }
    }

    private fun draw(row: AgendaRow, w: Int, today: LocalDate, dark: Boolean): Bitmap {
        val c = WidgetKit.colors(ctx, dark)
        val f = WidgetKit.fonts(ctx)
        fun dp(v: Float) = WidgetKit.dp(ctx, v)
        val pad = dp(12f)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        return when (row) {
            is AgendaRow.Day -> {
                val bmp = Bitmap.createBitmap(w, dp(36f).toInt(), Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                val name = WidgetKit.dayName(row.date, today)
                p.typeface = f.bold
                p.textSize = dp(14f)
                p.color = if (row.date == today) c.primary else c.onSurface
                canvas.drawText(name, pad + dp(6f), dp(25f), p)
                var x = pad + dp(6f) + p.measureText(name) + dp(8f)
                if (row.date == today || row.date == today.plusDays(1)) {
                    p.typeface = f.regular
                    p.textSize = dp(12f)
                    p.color = c.onSurfaceVariant
                    val sub = row.date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()) + " " + row.date.dayOfMonth
                    canvas.drawText(sub, x, dp(25f), p)
                    x += p.measureText(sub) + dp(8f)
                }
                // Holiday as a small tertiary pill.
                row.holidays.firstOrNull()?.let { hday ->
                    p.typeface = f.medium
                    p.textSize = dp(11f)
                    val label = p.ellipsize(hday.name, w - x - pad - dp(16f))
                    if (label.length > 1) {
                        val pw = p.measureText(label) + dp(16f)
                        p.color = c.tertiaryContainer
                        canvas.drawRoundRect(RectF(x, dp(10f), x + pw, dp(30f)), dp(10f), dp(10f), p)
                        p.color = c.onTertiaryContainer
                        canvas.drawText(label, x + dp(8f), dp(24f), p)
                    }
                }
                bmp
            }

            is AgendaRow.Event -> {
                val rowH = dp(56f)
                val bmp = Bitmap.createBitmap(w, (rowH + dp(6f)).toInt(), Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                val e = row.e
                val rect = RectF(pad, 0f, w - pad, rowH)
                p.color = c.surfaceHigh
                canvas.drawRoundRect(rect, rowH / 2, rowH / 2, p)
                p.color = e.color or 0xFF000000.toInt()
                canvas.drawRoundRect(RectF(rect.left + dp(14f), dp(12f), rect.left + dp(19f), rowH - dp(12f)), dp(3f), dp(3f), p)
                val x = rect.left + dp(28f)
                val maxW = rect.right - x - dp(18f)
                p.typeface = f.medium
                p.textSize = dp(15f)
                p.color = c.onSurface
                canvas.drawText(p.ellipsize(e.title.ifBlank { "(No title)" }, maxW), x, dp(24f), p)
                p.typeface = f.regular
                p.textSize = dp(12f)
                p.color = c.onSurfaceVariant
                val sub = WidgetKit.timeOn(ctx, e, row.day) + (e.location?.takeIf { it.isNotBlank() }?.let { "  ·  $it" } ?: "")
                canvas.drawText(p.ellipsize(sub, maxW), x, dp(42f), p)
                bmp
            }

            AgendaRow.Empty -> {
                val bmp = Bitmap.createBitmap(w, dp(40f).toInt(), Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                p.typeface = f.regular
                p.textSize = dp(13f)
                p.color = c.onSurfaceVariant
                canvas.drawText("Nothing today", pad + dp(6f), dp(22f), p)
                bmp
            }
        }
    }
}
