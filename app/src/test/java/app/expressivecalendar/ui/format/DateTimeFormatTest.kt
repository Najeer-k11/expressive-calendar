package app.expressivecalendar.ui.format

import app.expressivecalendar.testing.allDay
import app.expressivecalendar.testing.event
import app.expressivecalendar.testing.timed
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale
import kotlin.test.assertEquals
import org.junit.After
import org.junit.Before
import org.junit.Test

class DateTimeFormatTest {
    private val day = LocalDate.of(2026, 12, 1) // a Tuesday
    private lateinit var saved: Locale

    @Before fun useEnglish() {
        saved = Locale.getDefault()
        Locale.setDefault(Locale.US)
    }

    @After fun restore() = Locale.setDefault(saved)

    @Test fun timeIn12And24HourStyles() {
        assertEquals("9:05 PM", formatTime(LocalTime.of(21, 5), h24 = false))
        assertEquals("21:05", formatTime(LocalTime.of(21, 5), h24 = true))
    }

    @Test fun relativeDays() {
        assertEquals("Today", relativeDayLabel(day, today = day))
        assertEquals("Tomorrow", relativeDayLabel(day.plusDays(1), today = day))
        assertEquals("Yesterday", relativeDayLabel(day.minusDays(1), today = day))
        assertEquals("Friday", relativeDayLabel(day.plusDays(3), today = day))
    }

    @Test fun timedEventLabel() {
        assertEquals("09:00 – 10:30", eventTimeLabel(timed(day, "09:00", "10:30"), day, h24 = true))
    }

    @Test fun multiDayAllDayEventCountsItsDays() {
        val trip = allDay(day, day.plusDays(2))
        assertEquals("All day · day 1 of 3", eventTimeLabel(trip, day, h24 = true))
        assertEquals("All day · day 3 of 3", eventTimeLabel(trip, day.plusDays(2), h24 = true))
        assertEquals("All day", eventTimeLabel(allDay(day), day, h24 = true))
    }

    @Test fun overnightEventLabelsBothEnds() {
        val e = event(day.atTime(22, 0), day.plusDays(2).atTime(1, 0))
        assertEquals("From 22:00", eventTimeLabel(e, day, h24 = true))
        assertEquals("All day", eventTimeLabel(e, day.plusDays(1), h24 = true))
        assertEquals("Until 01:00", eventTimeLabel(e, day.plusDays(2), h24 = true))
    }

    @Test fun eventEndingAtMidnightEndsThatDay() {
        val e = event(day.atTime(20, 0), day.plusDays(1).atStartOfDay())
        assertEquals("20:00 – 00:00", eventTimeLabel(e, day, h24 = true))
    }

    @Test fun allDayRangeUsesTheLastIncludedDay() {
        assertEquals(
            "Tue, 1 Dec – Thu, 3 Dec",
            formatRange(day.atStartOfDay(), day.plusDays(3).atStartOfDay(), allDay = true, h24 = true)
        )
    }
}
