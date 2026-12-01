package app.expressivecalendar.util

import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.SATURDAY
import java.time.DayOfWeek.SUNDAY
import java.time.LocalDate
import kotlin.test.assertEquals
import org.junit.Test

class WeeksTest {
    private val wednesday = LocalDate.of(2026, 12, 2)

    @Test fun mondayStart() {
        assertEquals(LocalDate.of(2026, 11, 30), wednesday.startOfWeek(MONDAY))
        assertEquals(2, wednesday.daysIntoWeek(MONDAY))
    }

    @Test fun sundayStart() {
        assertEquals(LocalDate.of(2026, 11, 29), wednesday.startOfWeek(SUNDAY))
        assertEquals(3, wednesday.daysIntoWeek(SUNDAY))
    }

    @Test fun saturdayStart() {
        assertEquals(LocalDate.of(2026, 11, 28), wednesday.startOfWeek(SATURDAY))
    }

    @Test fun firstDayIsItsOwnWeekStart() {
        val sunday = LocalDate.of(2026, 11, 29)
        assertEquals(sunday, sunday.startOfWeek(SUNDAY))
        assertEquals(0, sunday.daysIntoWeek(SUNDAY))
        assertEquals(6, sunday.daysIntoWeek(MONDAY))
    }

    @Test fun crossesYearBoundary() {
        assertEquals(LocalDate.of(2026, 12, 28), LocalDate.of(2027, 1, 1).startOfWeek(MONDAY))
    }
}
