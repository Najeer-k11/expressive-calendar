package app.expressivecalendar.widget

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import app.expressivecalendar.R
import app.expressivecalendar.data.calendar.CalendarRepository
import app.expressivecalendar.data.holidays.HolidayKind
import app.expressivecalendar.data.holidays.HolidayRepository
import app.expressivecalendar.data.settings.SettingsStore
import app.expressivecalendar.util.daysIntoWeek
import app.expressivecalendar.widget.WidgetKit.setThemedBitmap
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.min
import kotlinx.coroutines.flow.first

/**
 * A month-at-a-glance widget. Drawn to a bitmap rather than built from 42 RemoteViews cells, the
 * same approach Expressive Clock takes for its dial: it is the only way to get the cookie-shaped
 * "today" marker and the app's own font on a home screen.
 */
internal class MonthWidgetProvider : AsyncWidgetProvider() {

    override suspend fun build(context: Context, manager: AppWidgetManager, id: Int): RemoteViews {
        val data = load(context)
        val (w, h) = WidgetKit.sizePx(context, manager.getAppWidgetOptions(id), defW = 250, defH = 180, minW = 180, minH = 110)
        return RemoteViews(context.packageName, R.layout.widget_month).apply {
            setThemedBitmap(R.id.month_image, R.id.month_image_night) { dark -> draw(context, data, w, h, dark) }
            setOnClickPendingIntent(R.id.widget_root, WidgetKit.openApp(context))
        }
    }

    private data class Data(
        val month: YearMonth,
        val firstDay: DayOfWeek,
        val eventDays: Set<LocalDate>,
        val publicHolidays: Set<LocalDate>,
        val observances: Set<LocalDate>
    )

    private suspend fun load(context: Context): Data {
        val settings = SettingsStore(context).settings.first()
        val month = YearMonth.now()
        val from = month.atDay(1).minusDays(7)
        val to = month.plusMonths(1).atDay(1).plusDays(14)
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED
        val eventDays = if (!granted) {
            emptySet()
        } else {
            runCatching {
                CalendarRepository(context).instances(from, to)
                    .filter { it.calendarId !in settings.hiddenCalendarIds }
                    .flatMap { e ->
                        generateSequence(maxOf(e.firstDay, from)) {
                            it.plusDays(1)
                        }.takeWhile { !it.isAfter(minOf(e.lastDay, to)) }.toList()
                    }
                    .toSet()
            }.getOrDefault(emptySet())
        }
        val holidays = if (!settings.showHolidays) {
            emptyList()
        } else {
            val repo = HolidayRepository(context)
            settings.effectiveCountries.flatMap { cc -> (from.year..to.year).flatMap { repo.cachedHolidays(cc, it) } }
        }
        return Data(
            month,
            settings.weekStart.firstDay(),
            eventDays,
            holidays.filter { it.kind == HolidayKind.PUBLIC }.map { it.date }.toSet(),
            holidays.filter { it.kind == HolidayKind.OBSERVANCE }.map { it.date }.toSet()
        )
    }

    private fun draw(context: Context, d: Data, w: Int, h: Int, dark: Boolean): Bitmap {
        val c = WidgetKit.colors(context, dark)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val bold = WidgetKit.typeface(context, 600, Typeface.BOLD)
        val regular = WidgetKit.typeface(context, 450, Typeface.NORMAL)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Card
        val radius = WidgetKit.dp(context, 28f)
        paint.color = c.surface
        canvas.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), radius, radius, paint)

        val pad = WidgetKit.dp(context, 14f)
        val titleSize = min(w, h) * .10f
        paint.typeface = bold
        paint.textSize = titleSize
        paint.color = c.onSurface
        canvas.drawText(d.month.month.getDisplayName(TextStyle.FULL_STANDALONE, Locale.getDefault()), pad + 4, pad + titleSize, paint)
        paint.color = c.primary
        paint.typeface = regular
        paint.textSize = titleSize * .62f
        val yearText = d.month.year.toString()
        canvas.drawText(yearText, w - pad - paint.measureText(yearText) - 4, pad + titleSize, paint)

        val top = pad + titleSize * 1.55f
        val cellW = (w - pad * 2) / 7f
        val order = (0..6).map { d.firstDay.plus(it.toLong()) }
        paint.textSize = cellW * .28f
        paint.typeface = bold
        order.forEachIndexed { i, dow ->
            val weekend = dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY
            paint.color = if (weekend) c.tertiary else c.onSurfaceVariant
            val s = dow.getDisplayName(TextStyle.NARROW_STANDALONE, Locale.getDefault())
            canvas.drawText(s, pad + cellW * i + (cellW - paint.measureText(s)) / 2, top + paint.textSize, paint)
        }

        val gridTop = top + paint.textSize * 1.8f
        val first = d.month.atDay(1)
        val lead = first.daysIntoWeek(d.firstDay)
        // Only the weeks this month touches (4–6 rows), not a fixed six-week grid.
        val rows = (lead + d.month.lengthOfMonth() + 6) / 7
        val cellH = (h - gridTop - pad) / rows
        val start = first.minusDays(lead.toLong())
        val today = LocalDate.now()
        val numSize = min(cellW, cellH) * .40f
        for (i in 0 until rows * 7) {
            val day = start.plusDays(i.toLong())
            val cx = pad + cellW * (i % 7) + cellW / 2
            val cy = gridTop + cellH * (i / 7) + cellH / 2
            // Days from the neighbouring months stay blank.
            if (day.month != d.month.month) continue
            val r = min(cellW, cellH) * .44f
            if (day in d.publicHolidays) {
                paint.color = c.tertiaryContainer
                canvas.drawRoundRect(
                    RectF(cx - cellW / 2 + 2, cy - cellH / 2 + 2, cx + cellW / 2 - 2, cy + cellH / 2 - 2),
                    r * .5f,
                    r * .5f,
                    paint
                )
            }
            if (day == today) {
                paint.color = c.primary
                canvas.drawPath(WidgetKit.cookie(cx, cy, r, 9), paint)
            }
            paint.typeface = if (day == today) bold else regular
            paint.textSize = numSize
            paint.color = when {
                day == today -> c.onPrimary
                day in d.publicHolidays -> c.onTertiaryContainer
                else -> c.onSurface
            }
            paint.alpha = 255
            val s = day.dayOfMonth.toString()
            canvas.drawText(s, cx - paint.measureText(s) / 2, cy + numSize * .35f, paint)
            val dots = listOfNotNull(
                if (day in d.eventDays) (if (day == today) c.onPrimary else c.primary) else null,
                if (day in d.observances && day !in d.publicHolidays) c.tertiary else null
            )
            dots.forEachIndexed { k, col ->
                paint.color = col
                paint.alpha = 255
                val dx = (k - (dots.size - 1) / 2f) * numSize * .4f
                canvas.drawCircle(cx + dx, cy + numSize * .78f, numSize * .1f, paint)
            }
            paint.alpha = 255
        }
        return bmp
    }
}
