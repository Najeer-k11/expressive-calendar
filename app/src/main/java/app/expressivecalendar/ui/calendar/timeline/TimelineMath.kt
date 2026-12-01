package app.expressivecalendar.ui.calendar.timeline

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import app.expressivecalendar.data.calendar.EventInstance
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlinx.coroutines.delay

/** Minutes in a day; the bottom edge of the hour grid. */
const val MINUTES_PER_DAY = 24 * 60

/** A stretch of one day in minutes from midnight; [end] is exclusive. */
data class MinuteSpan(val start: Int, val end: Int)

/**
 * The part of this event that falls on [day], as minutes from midnight.
 * Events that started before [day] begin at 0 and events that run past it end at [MINUTES_PER_DAY].
 */
fun EventInstance.minutesOn(day: LocalDate): MinuteSpan {
    val startMin = if (start.toLocalDate() < day) 0 else start.hour * 60 + start.minute
    val endMin = if (end.toLocalDate() > day) MINUTES_PER_DAY else end.hour * 60 + end.minute
    return MinuteSpan(startMin, endMin)
}

/**
 * The time a long-press at [yPx] on [day]'s hour grid stands for, snapped down to the half hour.
 * Presses below 23:30 clamp to 23:30 so a new event never starts on the next day.
 */
fun timeAtOffset(day: LocalDate, yPx: Float, hourHeightPx: Float): LocalDateTime {
    val minutes = (yPx / hourHeightPx * 60).toInt().coerceIn(0, 23 * 60 + 30)
    return day.atTime(minutes / 60, (minutes % 60) / 30 * 30)
}

/** The current time, updated every 30 seconds, for the "now" line. */
@Composable
fun rememberCurrentTime(): LocalTime {
    var now by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            now = LocalTime.now()
        }
    }
    return now
}
