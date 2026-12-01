package app.expressivecalendar.testing

import app.expressivecalendar.data.calendar.EventInstance
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

private var nextId = 1L

/** A timed event from [start] to [end] on [day] (times as "HH:mm"). */
fun timed(day: LocalDate, start: String, end: String, title: String = "Event"): EventInstance =
    event(day.atTime(LocalTime.parse(start)), day.atTime(LocalTime.parse(end)), title = title)

/** An all-day event covering [first]..[last] inclusive (stored end-exclusive, like the provider). */
fun allDay(first: LocalDate, last: LocalDate = first, title: String = "All day"): EventInstance =
    event(first.atStartOfDay(), last.plusDays(1).atStartOfDay(), allDay = true, title = title)

fun event(start: LocalDateTime, end: LocalDateTime, allDay: Boolean = false, title: String = "Event"): EventInstance {
    val id = nextId++
    return EventInstance(
        eventId = id,
        calendarId = 1,
        title = title,
        location = null,
        description = null,
        allDay = allDay,
        start = start,
        end = end,
        color = 0,
        recurring = false,
        beginMillis = id
    )
}
