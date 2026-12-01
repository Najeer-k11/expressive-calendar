package app.expressivecalendar.ui.format

import android.text.format.DateFormat
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.expressivecalendar.data.calendar.EventInstance
import app.expressivecalendar.data.holidays.Holiday
import app.expressivecalendar.data.holidays.HolidayKind
import app.expressivecalendar.data.holidays.countryName
import app.expressivecalendar.ui.designsystem.luminanceIsDark
import app.expressivecalendar.ui.designsystem.luminousElasticClickable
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
