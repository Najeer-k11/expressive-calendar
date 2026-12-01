package app.expressivecalendar.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.widget.RemoteViews
import app.expressivecalendar.R
import app.expressivecalendar.data.calendar.EventInstance
import app.expressivecalendar.widget.WidgetKit.ellipsize
import app.expressivecalendar.widget.WidgetKit.firstFitting
import app.expressivecalendar.widget.WidgetKit.setThemedBitmap
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.min

/**
 * "Up next": today's date on a cookie badge, then the next events, soonest first. Tapping opens
 * the very next event (or the app when the calendar is clear).
 */
internal class UpNextWidgetProvider : AsyncWidgetProvider() {

    override suspend fun build(context: Context, manager: AppWidgetManager, id: Int): RemoteViews {
        val today = LocalDate.now()
        val now = LocalDateTime.now()
        val upcoming = WidgetKit.events(context, today, today.plusDays(8)).filter { it.end > now }
        val (w, h) = WidgetKit.sizePx(context, manager.getAppWidgetOptions(id), 180, 180, 110, 110)
        return RemoteViews(context.packageName, R.layout.widget_image).apply {
            setThemedBitmap(R.id.widget_image, R.id.widget_image_night) { dark -> draw(context, today, upcoming, w, h, dark) }
            setOnClickPendingIntent(
                R.id.widget_root,
                upcoming.firstOrNull()?.let { WidgetKit.openEvent(context, it) } ?: WidgetKit.openApp(context)
            )
        }
    }

    private fun draw(ctx: Context, today: LocalDate, events: List<EventInstance>, w: Int, h: Int, dark: Boolean): Bitmap {
        val c = WidgetKit.colors(ctx, dark)
        val f = WidgetKit.fonts(ctx)
        fun dp(v: Float) = WidgetKit.dp(ctx, v)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)

        p.color = c.surface
        canvas.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), dp(28f), dp(28f), p)

        val pad = dp(14f)
        // Date badge
        val badge = min(dp(56f), min(w, h) * .34f)
        val bx = pad + badge / 2
        val by = pad + badge / 2
        p.color = c.primary
        canvas.drawPath(WidgetKit.cookie(bx, by, badge / 2, 9), p)
        p.typeface = f.bold
        p.textSize = badge * .44f
        p.color = c.onPrimary
        val num = today.dayOfMonth.toString()
        canvas.drawText(num, bx - p.measureText(num) / 2, by + p.textSize * .36f, p)

        val tx = pad + badge + dp(10f)
        val textW = w - tx - pad
        p.typeface = f.bold
        p.textSize = badge * .34f
        p.color = c.onSurface
        canvas.drawText(
            p.firstFitting(
                textW,
                today.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault()),
                today.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
            ),
            tx,
            by - dp(2f),
            p
        )
        p.typeface = f.medium
        p.textSize = badge * .27f
        p.color = c.primary
        canvas.drawText(
            p.firstFitting(
                textW,
                today.month.getDisplayName(TextStyle.FULL, Locale.getDefault()),
                today.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())
            ),
            tx,
            by + p.textSize + dp(1f),
            p
        )

        // Event rows
        var y = pad + badge + dp(12f)
        val rowH = dp(46f)
        val gap = dp(6f)
        if (events.isEmpty()) {
            p.typeface = f.medium
            p.textSize = dp(14f)
            p.color = c.onSurfaceVariant
            canvas.drawText("Nothing coming up", pad + dp(4f), y + dp(20f), p)
            p.typeface = f.regular
            p.textSize = dp(12f)
            canvas.drawText(p.ellipsize("Enjoy the free time", w - pad * 2), pad + dp(4f), y + dp(38f), p)
            return bmp
        }
        val now = LocalDateTime.now()
        for (e in events) {
            if (y + rowH > h - pad + dp(2f)) break
            val rect = RectF(pad, y, w - pad, y + rowH)
            p.color = c.surfaceHigh
            canvas.drawRoundRect(rect, rowH / 2, rowH / 2, p)
            // Colour pill on the left, in the event's own colour.
            p.color = e.color or 0xFF000000.toInt()
            val pillW = dp(5f)
            canvas.drawRoundRect(RectF(rect.left + dp(12f), y + dp(10f), rect.left + dp(12f) + pillW, y + rowH - dp(10f)), pillW, pillW, p)
            val x = rect.left + dp(24f)
            val maxW = rect.right - x - dp(14f)
            p.typeface = f.medium
            p.textSize = dp(14f)
            p.color = c.onSurface
            canvas.drawText(p.ellipsize(e.title.ifBlank { "(No title)" }, maxW), x, y + dp(20f), p)
            p.typeface = f.regular
            p.textSize = dp(12f)
            p.color = c.onSurfaceVariant
            val day = if (e.start <= now) today else e.start.toLocalDate()
            // Longest wording first; narrow launcher grids fall back to the compact forms so the
            // time itself is never the part that gets cut off.
            val short = WidgetKit.shortDayName(day, today)
            val whenText = when {
                e.start <= now && !e.allDay -> p.firstFitting(
                    maxW,
                    "Now · until ${WidgetKit.time(ctx, e.end)}",
                    "Until ${WidgetKit.time(ctx, e.end)}"
                )

                e.allDay -> p.firstFitting(maxW, "${WidgetKit.dayName(day, today)} · All day", "$short All day".trim(), "All day")

                else -> p.firstFitting(
                    maxW,
                    "${WidgetKit.dayName(day, today)} · ${WidgetKit.time(ctx, e.start)}",
                    "$short ${WidgetKit.time(ctx, e.start)}".trim(),
                    WidgetKit.time(ctx, e.start)
                )
            }
            canvas.drawText(whenText, x, y + dp(36f), p)
            y += rowH + gap
        }
        return bmp
    }
}
