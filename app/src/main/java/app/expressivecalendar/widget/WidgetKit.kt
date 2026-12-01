package app.expressivecalendar.widget

import android.Manifest
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.text.format.DateFormat
import android.util.TypedValue
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import app.expressivecalendar.MainActivity
import app.expressivecalendar.R
import app.expressivecalendar.data.calendar.CalendarRepository
import app.expressivecalendar.data.calendar.EventInstance
import app.expressivecalendar.data.holidays.Holiday
import app.expressivecalendar.data.holidays.HolidayKind
import app.expressivecalendar.data.holidays.HolidayRepository
import app.expressivecalendar.data.settings.SettingsStore
import app.expressivecalendar.notify.ReminderNotifications
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Shared pieces for the bitmap-drawn widgets: colours, the app font, expressive shapes, data
 * loading and tap intents. Widgets are drawn to bitmaps (like the month widget) because that's the
 * only way to get Google Sans Flex and MaterialShapes onto a home screen.
 */
internal object WidgetKit {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** Epoch day to open in the Day view. */
    const val EXTRA_OPEN_DAY = "app.expressivecalendar.extra.OPEN_DAY"

    fun dp(ctx: Context, v: Float): Float = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, ctx.resources.displayMetrics)

    fun dpi(ctx: Context, v: Int): Int = dp(ctx, v.toFloat()).toInt()

    /** Widget size in px. Portrait launchers report min width / max height. */
    fun sizePx(ctx: Context, opts: Bundle, defW: Int, defH: Int, minW: Int, minH: Int): Pair<Int, Int> {
        val wDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, defW).coerceAtLeast(minW)
        val hDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, defH).coerceAtLeast(minH)
        return dpi(ctx, wDp) to dpi(ctx, hDp)
    }

    class Fonts(val bold: Typeface, val medium: Typeface, val regular: Typeface)

    fun fonts(ctx: Context): Fonts = Fonts(
        typeface(ctx, 650, Typeface.BOLD),
        typeface(ctx, 550, Typeface.NORMAL),
        typeface(ctx, 430, Typeface.NORMAL)
    )

    /** The app font at [weight] (API 28+), or the nearest [fallbackStyle] on older Android. */
    fun typeface(ctx: Context, weight: Int, fallbackStyle: Int): Typeface {
        val font = runCatching { ResourcesCompat.getFont(ctx, R.font.google_sans_flex) }.getOrNull() ?: Typeface.DEFAULT
        return if (Build.VERSION.SDK_INT >= 28) Typeface.create(font, weight, false) else Typeface.create(font, fallbackStyle)
    }

    fun isDark(ctx: Context) = (ctx.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

    class Colors(
        val surface: Int,
        val surfaceHigh: Int,
        val onSurface: Int,
        val onSurfaceVariant: Int,
        val primary: Int,
        val onPrimary: Int,
        val primaryContainer: Int,
        val onPrimaryContainer: Int,
        val tertiary: Int,
        val tertiaryContainer: Int,
        val onTertiaryContainer: Int
    )

    /** Material You roles from the system palette on Android 12+, the app's teal scheme before that. */
    fun colors(ctx: Context, dark: Boolean): Colors {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            fun c(id: Int) = ctx.getColor(id)
            return if (dark) {
                Colors(
                    c(android.R.color.system_neutral1_900), c(android.R.color.system_neutral1_800),
                    c(android.R.color.system_neutral1_100), c(android.R.color.system_neutral2_200),
                    c(android.R.color.system_accent1_200), c(android.R.color.system_accent1_800),
                    c(android.R.color.system_accent1_700), c(android.R.color.system_accent1_100),
                    c(android.R.color.system_accent3_200), c(android.R.color.system_accent3_700), c(android.R.color.system_accent3_100)
                )
            } else {
                Colors(
                    c(android.R.color.system_neutral1_10), c(android.R.color.system_neutral2_100),
                    c(android.R.color.system_neutral1_900), c(android.R.color.system_neutral2_700),
                    c(android.R.color.system_accent1_600), c(android.R.color.system_accent1_0),
                    c(android.R.color.system_accent1_100), c(android.R.color.system_accent1_900),
                    c(android.R.color.system_accent3_600), c(android.R.color.system_accent3_100), c(android.R.color.system_accent3_900)
                )
            }
        }
        return if (dark) {
            Colors(
                0xFF0E1415.toInt(), 0xFF252B2C.toInt(), 0xFFDEE3E5.toInt(), 0xFFBFC8CA.toInt(),
                0xFF4FD8EB.toInt(), 0xFF00363D.toInt(), 0xFF004F58.toInt(), 0xFF97F0FF.toInt(),
                0xFFB5CCC5.toInt(), 0xFF374A45.toInt(), 0xFFD1E8E1.toInt()
            )
        } else {
            Colors(
                0xFFF5FAFB.toInt(), 0xFFE3E9EA.toInt(), 0xFF171D1E.toInt(), 0xFF3F484A.toInt(),
                0xFF006874.toInt(), 0xFFFFFFFF.toInt(), 0xFF97F0FF.toInt(), 0xFF001F24.toInt(),
                0xFF4F635D.toInt(), 0xFFD1E8E1.toInt(), 0xFF0C1F1B.toInt()
            )
        }
    }

    /**
     * Bitmaps can't follow the system theme, so every widget image is drawn twice: [dayId] shows
     * in light mode and [nightId] in dark mode (layout-night hides the other). The launcher swaps
     * them itself when the theme changes, with no update needed from us.
     */
    fun RemoteViews.setThemedBitmap(dayId: Int, nightId: Int, draw: (dark: Boolean) -> android.graphics.Bitmap) {
        setImageViewBitmap(dayId, draw(false))
        setImageViewBitmap(nightId, draw(true))
    }

    /** Material's "cookie": a circle with n gentle scallops. */
    fun cookie(cx: Float, cy: Float, r: Float, n: Int): Path {
        val p = Path()
        val steps = n * 24
        for (i in 0..steps) {
            val a = 2 * PI * i / steps
            val rad = r * (0.92f + 0.08f * cos(n * a).toFloat())
            val x = cx + rad * cos(a - PI / 2).toFloat()
            val y = cy + rad * sin(a - PI / 2).toFloat()
            if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        p.close()
        return p
    }

    fun Paint.ellipsize(text: String, maxWidth: Float): String {
        if (measureText(text) <= maxWidth) return text
        var t = text
        while (t.isNotEmpty() && measureText("$t…") > maxWidth) t = t.dropLast(1)
        return "${t.trimEnd()}…"
    }

    /** The first of [options] (longest first) that fits [maxWidth]; the last one ellipsized if none do. */
    fun Paint.firstFitting(maxWidth: Float, vararg options: String): String =
        options.firstOrNull { measureText(it) <= maxWidth } ?: ellipsize(options.last(), maxWidth)

    /** "Tmrw" / "Wed 3" style label for tight spaces; empty for today. */
    fun shortDayName(date: LocalDate, today: LocalDate): String = when (date) {
        today -> ""
        today.plusDays(1) -> "Tmrw"
        else -> date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()) + " " + date.dayOfMonth
    }

    // ---- data ----

    private fun granted(ctx: Context) =
        ContextCompat.checkSelfPermission(ctx, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED

    /** Visible event instances overlapping [from, toExclusive), soonest first. */
    suspend fun events(ctx: Context, from: LocalDate, toExclusive: LocalDate): List<EventInstance> {
        if (!granted(ctx)) return emptyList()
        val hidden = SettingsStore(ctx).settings.first().hiddenCalendarIds
        return runCatching { CalendarRepository(ctx).instances(from, toExclusive) }
            .getOrDefault(emptyList())
            .filter { it.calendarId !in hidden }
            .sortedWith(compareBy({ !it.allDay }, { it.start }))
            .sortedBy { it.firstDay }
    }

    /** Cached public holidays (never hits the network from a widget). */
    suspend fun holidays(ctx: Context, from: LocalDate, toExclusive: LocalDate): Map<LocalDate, List<Holiday>> {
        val s = SettingsStore(ctx).settings.first()
        if (!s.showHolidays) return emptyMap()
        val repo = HolidayRepository(ctx)
        return s.effectiveCountries
            .flatMap { cc -> (from.year..toExclusive.year).flatMap { repo.cachedHolidays(cc, it) } }
            .filter { it.kind == HolidayKind.PUBLIC && !it.date.isBefore(from) && it.date.isBefore(toExclusive) }
            .distinctBy { it.date to it.name }
            .groupBy { it.date }
    }

    suspend fun firstDayOfWeek(ctx: Context) = SettingsStore(ctx).settings.first().weekStart.firstDay()

    // ---- labels ----

    private fun timeFormat(ctx: Context): DateTimeFormatter =
        DateTimeFormatter.ofPattern(if (DateFormat.is24HourFormat(ctx)) "H:mm" else "h:mm a", Locale.getDefault())

    fun time(ctx: Context, t: LocalDateTime): String = t.format(timeFormat(ctx))

    fun timeRange(ctx: Context, e: EventInstance): String = if (e.allDay) "All day" else "${time(ctx, e.start)} – ${time(ctx, e.end)}"

    /**
     * What [e] looks like on [day]: plain range for one-day events; for events spanning days,
     * "From 10:00 PM", "Until 1:00 AM" or "All day · Day 2 of 3", so repeats read as continuations.
     */
    fun timeOn(ctx: Context, e: EventInstance, day: LocalDate): String {
        if (e.firstDay == e.lastDay) return timeRange(ctx, e)
        val n = java.time.temporal.ChronoUnit.DAYS.between(e.firstDay, day).toInt() + 1
        val total = java.time.temporal.ChronoUnit.DAYS.between(e.firstDay, e.lastDay).toInt() + 1
        return when {
            e.allDay -> "All day · Day $n of $total"
            day == e.firstDay -> "From ${time(ctx, e.start)}"
            day == e.lastDay -> "Until ${time(ctx, e.end)}"
            else -> "All day · Day $n of $total"
        }
    }

    fun dayName(date: LocalDate, today: LocalDate): String = when (date) {
        today -> "Today"

        today.plusDays(1) -> "Tomorrow"

        else -> date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()) + " " + date.dayOfMonth + " " +
            date.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())
    }

    // ---- intents ----

    private fun base(ctx: Context) = Intent(ctx, MainActivity::class.java)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)

    fun openApp(ctx: Context): PendingIntent =
        PendingIntent.getActivity(ctx, 0, base(ctx), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

    fun eventExtras(e: EventInstance, into: Intent = Intent()): Intent = into
        .putExtra(ReminderNotifications.EXTRA_EVENT_ID, e.eventId)
        .putExtra(ReminderNotifications.EXTRA_BEGIN, e.beginMillis)
        .putExtra(ReminderNotifications.EXTRA_ALL_DAY, e.allDay)

    fun dayExtras(date: LocalDate, into: Intent = Intent()): Intent = into.putExtra(EXTRA_OPEN_DAY, date.toEpochDay())

    fun openEvent(ctx: Context, e: EventInstance): PendingIntent = PendingIntent.getActivity(
        ctx,
        10_000 + (e.eventId xor e.beginMillis).toInt().and(0xFFFFF),
        eventExtras(e, base(ctx)),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    fun openDay(ctx: Context, date: LocalDate): PendingIntent = PendingIntent.getActivity(
        ctx,
        2_000_000 + date.toEpochDay().toInt().and(0xFFFFF),
        dayExtras(date, base(ctx)),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    /** Template for list items; each item fills in its own extras, so it must be mutable. */
    fun listTemplate(ctx: Context): PendingIntent = PendingIntent.getActivity(
        ctx,
        1,
        base(ctx),
        PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0)
    )

    // ---- refresh ----

    private val providers = listOf(
        MonthWidgetProvider::class.java,
        UpNextWidgetProvider::class.java,
        WeekWidgetProvider::class.java,
        AgendaWidgetProvider::class.java
    )

    /** Redraw every placed widget, e.g. after an event is saved or deleted. */
    fun refreshAll(ctx: Context) {
        val manager = AppWidgetManager.getInstance(ctx)
        providers.forEach { cls ->
            val ids = manager.getAppWidgetIds(ComponentName(ctx, cls))
            if (ids.isEmpty()) return@forEach
            ctx.sendBroadcast(
                Intent(ctx, cls).setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            )
            if (cls == AgendaWidgetProvider::class.java) {
                @Suppress("DEPRECATION")
                manager.notifyAppWidgetViewDataChanged(ids, R.id.agenda_list)
            }
        }
    }
}

/**
 * Base for widgets that rebuild their RemoteViews off the main thread on every update, resize,
 * date change and time-zone change.
 */
internal abstract class AsyncWidgetProvider : AppWidgetProvider() {
    abstract suspend fun build(context: Context, manager: AppWidgetManager, id: Int): RemoteViews

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) = render(context, ids)

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, newOptions: Bundle) =
        render(context, intArrayOf(id))

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            Intent.ACTION_DATE_CHANGED, Intent.ACTION_TIMEZONE_CHANGED, Intent.ACTION_TIME_CHANGED -> {
                val manager = AppWidgetManager.getInstance(context)
                render(context, manager.getAppWidgetIds(ComponentName(context, javaClass)))
            }
        }
    }

    private fun render(context: Context, ids: IntArray) {
        if (ids.isEmpty()) return
        val pending = goAsync()
        WidgetKit.scope.launch {
            try {
                withTimeoutOrNull(8_000) {
                    val manager = AppWidgetManager.getInstance(context)
                    ids.forEach { id -> runCatching { manager.updateAppWidget(id, build(context, manager, id)) } }
                }
            } finally {
                pending.finish()
            }
        }
    }
}
