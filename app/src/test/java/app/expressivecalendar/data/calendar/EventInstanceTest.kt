package app.expressivecalendar.data.calendar

import app.expressivecalendar.testing.allDay
import app.expressivecalendar.testing.event
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Test

class EventInstanceTest {
    private val day = LocalDate.of(2026, 12, 1)

    @Test fun allDayEventEndsTheDayBeforeItsExclusiveEnd() {
        val e = allDay(day, day.plusDays(2))
        assertEquals(day, e.firstDay)
        assertEquals(day.plusDays(2), e.lastDay)
        assertTrue(e.occursOn(day.plusDays(1)))
        assertFalse(e.occursOn(day.plusDays(3)))
    }

    @Test fun timedEventEndingAtMidnightDoesNotSpillIntoTheNextDay() {
        val e = event(day.atTime(20, 0), day.plusDays(1).atStartOfDay())
        assertEquals(day, e.lastDay)
        assertFalse(e.occursOn(day.plusDays(1)))
    }

    @Test fun zeroLengthEventAtMidnightStillHasADay() {
        val e = event(day.atStartOfDay(), day.atStartOfDay())
        assertEquals(day, e.lastDay)
    }
}
