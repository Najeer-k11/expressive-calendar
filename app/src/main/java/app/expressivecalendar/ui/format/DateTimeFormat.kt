package app.expressivecalendar.ui.format

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import app.expressivecalendar.data.calendar.EventInstance
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun is24h(): Boolean = DateFormat.is24HourFormat(LocalContext.current)

fun formatTime(t: LocalTime, h24: Boolean): String =
    t.format(DateTimeFormatter.ofPattern(if (h24) "HH:mm" else "h:mm a", Locale.getDefault()))

fun formatShortDate(d: LocalDate): String = d.format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault()))

fun formatLongDate(d: LocalDate): String = d.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(Locale.getDefault()))

fun relativeDayLabel(d: LocalDate, today: LocalDate = LocalDate.now()): String = when (d) {
    today -> "Today"
    today.plusDays(1) -> "Tomorrow"
    today.minusDays(1) -> "Yesterday"
    else -> d.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
}

fun eventTimeLabel(e: EventInstance, day: LocalDate, h24: Boolean): String {
    if (e.allDay) {
        return if (e.firstDay == e.lastDay) {
            "All day"
        } else {
            "All day · day ${day.toEpochDay() - e.firstDay.toEpochDay() + 1} of ${e.lastDay.toEpochDay() - e.firstDay.toEpochDay() + 1}"
        }
    }
    val startsToday = e.start.toLocalDate() == day
    val endsToday = e.end.toLocalDate() == day || (e.end.toLocalTime() == LocalTime.MIDNIGHT && e.end.toLocalDate() == day.plusDays(1))
    return when {
        startsToday && endsToday -> "${formatTime(e.start.toLocalTime(), h24)} – ${formatTime(e.end.toLocalTime(), h24)}"
        startsToday -> "From ${formatTime(e.start.toLocalTime(), h24)}"
        endsToday -> "Until ${formatTime(e.end.toLocalTime(), h24)}"
        else -> "All day"
    }
}

fun formatRange(start: LocalDateTime, end: LocalDateTime, allDay: Boolean, h24: Boolean): String {
    return if (allDay) {
        val last = if (end > start) end.minusNanos(1).toLocalDate() else start.toLocalDate()
        if (last == start.toLocalDate()) {
            formatLongDate(start.toLocalDate())
        } else {
            "${formatShortDate(start.toLocalDate())} – ${formatShortDate(last)}"
        }
    } else if (start.toLocalDate() == end.toLocalDate()) {
        "${formatLongDate(start.toLocalDate())}\n${formatTime(start.toLocalTime(), h24)} – ${formatTime(end.toLocalTime(), h24)}"
    } else {
        "${formatShortDate(start.toLocalDate())}, ${formatTime(start.toLocalTime(), h24)} – " +
            "${formatShortDate(end.toLocalDate())}, ${formatTime(end.toLocalTime(), h24)}"
    }
}
