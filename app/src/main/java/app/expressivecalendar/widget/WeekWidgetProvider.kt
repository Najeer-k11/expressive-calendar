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
import app.expressivecalendar.data.holidays.Holiday
import app.expressivecalendar.widget.WidgetKit.ellipsize
import app.expressivecalendar.widget.WidgetKit.setThemedBitmap
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

/**
 * This week as seven pill chips (today filled, the rest grey, holidays tinted) with event dots,
 * and today's events underneath. Each chip opens that day; the rest of the widget opens today.
 */
internal class WeekWidgetProvider : AsyncWidgetProvider() {

    override suspend fun build(context: Context, manager: AppWidgetManager, id: Int): RemoteViews {
        val today = LocalDate.now()
        val first = WidgetKit.firstDayOfWeek(context)
        val start = today.minusDays(((today.dayOfWeek.value - first.value + 7) % 7).toLong())
        val days = (0..6L).map { start.plusDays(it) }
        val events = WidgetKit.events(context, start, start.plusDays(7))
        val holidays = WidgetKit.holidays(context, start, start.plusDays(7))
        val (w, h) = WidgetKit.sizePx(context, manager.getAppWidgetOptions(id), 280, 150, 220, 110)

        return RemoteViews(context.packageName, R.layout.widget_week).apply {
            setThemedBitmap(R.id.widget_image, R.id.widget_image_night) { dark -> draw(context, today, days, events, holidays, w, h, dark) }
            setOnClickPendingIntent(R.id.week_body, WidgetKit.openDay(context, today))
            DAY_TARGETS.forEachIndexed { i, target -> setOnClickPendingIntent(target, WidgetKit.openDay(context, days[i])) }
        }
    }

    private fun draw(
        ctx: Context,
        today: LocalDate,
        days: List<LocalDate>,
        events: List<EventInstance>,
        holidays: Map<LocalDate, List<Holiday>>,
        w: Int,
        h: Int,
        dark: Boolean
    ): Bitmap {
        val c = WidgetKit.colors(ctx, dark)
        val f = WidgetKit.fonts(ctx)
        fun dp(v: Float) = WidgetKit.dp(ctx, v)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)

        p.color = c.surface
        canvas.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), dp(28f), dp(28f), p)

        // Chips: geometry must match widget_week.xml (12dp padding, 64dp row, 3dp gaps).
        val pad = dp(PAD_DP)
        val chipTop = pad
        val chipH = dp(CHIP_DP)
        val slot = (w - pad * 2) / 7f
        val gap = dp(3f)
        val loc = Locale.getDefault()
        days.forEachIndexed { i, d ->
            val l = pad + slot * i + gap / 2
            val r = l + slot - gap
            val isToday = d == today
            val holiday = holidays[d].orEmpty().isNotEmpty()
            p.color = when {
                isToday -> c.primary
                holiday -> c.tertiaryContainer
                else -> c.surfaceHigh
            }
            val rect = RectF(l, chipTop, r, chipTop + chipH)
            val radius = (r - l) / 2
            canvas.drawRoundRect(rect, radius, radius, p)
            val fg = when {
                isToday -> c.onPrimary
                holiday -> c.onTertiaryContainer
                else -> c.onSurface
            }
            val cx = (l + r) / 2
            p.typeface = f.medium
            p.textSize = dp(11f)
            p.color = fg
            p.alpha = 200
            val wd = d.dayOfWeek.getDisplayName(TextStyle.SHORT, loc).take(2)
            canvas.drawText(wd, cx - p.measureText(wd) / 2, chipTop + dp(21f), p)
            p.alpha = 255
            p.typeface = f.bold
            p.textSize = dp(17f)
            val num = d.dayOfMonth.toString()
            canvas.drawText(num, cx - p.measureText(num) / 2, chipTop + dp(42f), p)
            if (events.any { d in it.firstDay..it.lastDay }) {
                canvas.drawCircle(cx, chipTop + dp(52f), dp(2.5f), p)
            }
        }

        // Today's events
        var y = chipTop + chipH + dp(12f)
        val todays = events.filter { today in it.firstDay..it.lastDay }
        p.typeface = f.bold
        p.textSize = dp(13f)
        p.color = c.primary
        canvas.drawText("Today", pad + dp(4f), y + dp(12f), p)
        val holidayNames = holidays[today].orEmpty().joinToString { it.name }
        if (holidayNames.isNotEmpty()) {
            val x0 = pad + dp(4f) + p.measureText("Today") + dp(8f)
            p.typeface = f.medium
            p.textSize = dp(12f)
            p.color = c.onSurfaceVariant
            canvas.drawText(p.ellipsize("· $holidayNames", w - x0 - pad), x0, y + dp(12f), p)
        }
        y += dp(20f)
        if (todays.isEmpty()) {
            p.typeface = f.regular
            p.textSize = dp(13f)
            p.color = c.onSurfaceVariant
            canvas.drawText(if (holidayNames.isEmpty()) "No events · a free day" else "No events", pad + dp(4f), y + dp(14f), p)
            return bmp
        }
        val rowH = dp(30f)
        for ((i, e) in todays.withIndex()) {
            val remaining = todays.size - i
            if (y + rowH > h - pad) break
            // Leave room for a "+n more" line if this can't be the last row.
            if (remaining > 1 && y + rowH * 2 > h - pad) {
                p.typeface = f.medium
                p.textSize = dp(12f)
                p.color = c.primary
                canvas.drawText("+$remaining more", pad + dp(4f), y + dp(16f), p)
                break
            }
            p.color = e.color or 0xFF000000.toInt()
            canvas.drawRoundRect(RectF(pad + dp(4f), y + dp(5f), pad + dp(9f), y + rowH - dp(5f)), dp(3f), dp(3f), p)
            val time = WidgetKit.timeOn(ctx, e, today)
            p.typeface = f.regular
            p.textSize = dp(12f)
            p.color = c.onSurfaceVariant
            val timeW = p.measureText(time)
            canvas.drawText(time, w - pad - timeW - dp(4f), y + dp(19f), p)
            p.typeface = f.medium
            p.textSize = dp(14f)
            p.color = c.onSurface
            canvas.drawText(p.ellipsize(e.title.ifBlank { "(No title)" }, w - pad * 2 - dp(28f) - timeW), pad + dp(16f), y + dp(19f), p)
            y += rowH
        }
        return bmp
    }

    companion object {
        const val PAD_DP = 12f
        const val CHIP_DP = 64f
        private val DAY_TARGETS = listOf(R.id.day0, R.id.day1, R.id.day2, R.id.day3, R.id.day4, R.id.day5, R.id.day6)
    }
}
