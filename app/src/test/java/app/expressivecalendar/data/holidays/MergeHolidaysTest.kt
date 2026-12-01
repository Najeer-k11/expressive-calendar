package app.expressivecalendar.data.holidays

import java.time.LocalDate
import kotlin.test.assertEquals
import org.junit.Test

class MergeHolidaysTest {
    private val xmas = LocalDate.of(2026, 12, 25)

    private fun h(name: String, cc: String, kind: HolidayKind = HolidayKind.PUBLIC, date: LocalDate = xmas) =
        Holiday(date, name, name, kind, cc)

    @Test fun sameHolidayInTwoCountriesBecomesOne() {
        val merged = mergeHolidays(listOf(h("Christmas Day", "GB"), h("christmas day ", "US")))
        assertEquals(1, merged.size)
        assertEquals(listOf("GB", "US"), merged.single().countries)
    }

    @Test fun publicInAnyCountryWins() {
        val merged = mergeHolidays(listOf(h("Christmas Day", "IN", HolidayKind.OBSERVANCE), h("Christmas Day", "GB")))
        assertEquals(HolidayKind.PUBLIC, merged.single().kind)
    }

    @Test fun differentNamesOrDatesStaySeparateAndSorted() {
        val merged = mergeHolidays(
            listOf(
                h("Boxing Day", "GB", date = xmas.plusDays(1)),
                h("Christmas Day", "GB"),
                h("Christmas Eve", "DE", date = xmas.minusDays(1))
            )
        )
        assertEquals(listOf("Christmas Eve", "Christmas Day", "Boxing Day"), merged.map { it.name })
    }
}
