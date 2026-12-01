package app.expressivecalendar.util

import java.time.DayOfWeek
import java.time.LocalDate

/** How many days this date is past the start of its week, for a week beginning on [firstDay] (0..6). */
fun LocalDate.daysIntoWeek(firstDay: DayOfWeek): Int = (dayOfWeek.value - firstDay.value + 7) % 7

/** The first day of the week containing this date, for a week beginning on [firstDay]. */
fun LocalDate.startOfWeek(firstDay: DayOfWeek): LocalDate = minusDays(daysIntoWeek(firstDay).toLong())
