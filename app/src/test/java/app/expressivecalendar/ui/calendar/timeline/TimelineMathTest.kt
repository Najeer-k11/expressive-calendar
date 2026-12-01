package app.expressivecalendar.ui.calendar.timeline

import app.expressivecalendar.testing.event
import app.expressivecalendar.testing.timed
import java.time.LocalDate
import kotlin.test.assertEquals
import org.junit.Test

class TimelineMathTest {
    private val day = LocalDate.of(2026, 12, 1)

    @Test fun eventWithinTheDay() {
        assertEquals(MinuteSpan(9 * 60 + 30, 11 * 60), timed(day, "09:30", "11:00").minutesOn(day))
    }

    @Test fun overnightEventIsSplitAcrossBothDays() {
        val e = event(day.atTime(22, 0), day.plusDays(1).atTime(2, 0))
        assertEquals(MinuteSpan(22 * 60, MINUTES_PER_DAY), e.minutesOn(day))
        assertEquals(MinuteSpan(0, 2 * 60), e.minutesOn(day.plusDays(1)))
    }

    @Test fun middleDayOfAMultiDayEventFillsTheDay() {
        val e = event(day.atTime(10, 0), day.plusDays(2).atTime(10, 0))
        assertEquals(MinuteSpan(0, MINUTES_PER_DAY), e.minutesOn(day.plusDays(1)))
    }

    @Test fun longPressSnapsDownToTheHalfHour() {
        val hour = 100f
        assertEquals(day.atTime(9, 0), timeAtOffset(day, 9 * hour + 29, hour))
        assertEquals(day.atTime(9, 30), timeAtOffset(day, 9 * hour + 51, hour))
    }

    @Test fun longPressIsClampedToTheDay() {
        val hour = 100f
        assertEquals(day.atTime(0, 0), timeAtOffset(day, -40f, hour))
        assertEquals(day.atTime(23, 30), timeAtOffset(day, 24 * hour + 300, hour))
    }
}
