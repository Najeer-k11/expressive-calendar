package app.expressivecalendar.widget

import java.time.LocalDate
import java.util.Locale
import kotlin.test.assertEquals
import org.junit.After
import org.junit.Before
import org.junit.Test

class WidgetLabelsTest {
    private val today = LocalDate.of(2026, 12, 1)
    private lateinit var saved: Locale

    @Before fun useEnglish() {
        saved = Locale.getDefault()
        Locale.setDefault(Locale.US)
    }

    @After fun restore() = Locale.setDefault(saved)

    @Test fun shortDayNamesFitTheSmallWidget() {
        assertEquals("", WidgetKit.shortDayName(today, today))
        assertEquals("Tmrw", WidgetKit.shortDayName(today.plusDays(1), today))
        assertEquals("Thu 3", WidgetKit.shortDayName(today.plusDays(2), today))
    }

    @Test fun agendaDayHeadings() {
        assertEquals("Today", WidgetKit.dayName(today, today))
        assertEquals("Tomorrow", WidgetKit.dayName(today.plusDays(1), today))
        assertEquals("Thu 3 Dec", WidgetKit.dayName(today.plusDays(2), today))
    }
}
