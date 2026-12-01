package app.expressivecalendar.ui.calendar.timeline

import app.expressivecalendar.testing.event
import app.expressivecalendar.testing.timed
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import org.junit.Test

class LaneLayoutTest {
    private val day = LocalDate.of(2026, 12, 1)

    private fun lanes(vararg events: app.expressivecalendar.data.calendar.EventInstance) =
        layoutLanes(events.toList(), day).associate { (e, lane, count) -> e.title to (lane to count) }

    @Test fun separateEventsEachGetTheFullWidth() {
        val r = lanes(timed(day, "09:00", "10:00", "a"), timed(day, "11:00", "12:00", "b"))
        assertEquals(0 to 1, r["a"])
        assertEquals(0 to 1, r["b"])
    }

    @Test fun backToBackEventsDoNotOverlap() {
        val r = lanes(timed(day, "09:00", "10:00", "a"), timed(day, "10:00", "11:00", "b"))
        assertEquals(0 to 1, r["a"])
        assertEquals(0 to 1, r["b"])
    }

    @Test fun threeOverlappingEventsShareThreeLanes() {
        val r = lanes(
            timed(day, "09:00", "11:00", "a"),
            timed(day, "09:30", "10:30", "b"),
            timed(day, "10:00", "12:00", "c")
        )
        assertEquals(setOf(0, 1, 2), r.values.map { it.first }.toSet())
        r.values.forEach { assertEquals(3, it.second) }
    }

    @Test fun freedLaneIsReusedWithinACluster() {
        // a 9-12 spans the cluster; b 9-10 and then c 10-11 can share the other lane.
        val r = lanes(
            timed(day, "09:00", "12:00", "a"),
            timed(day, "09:00", "10:00", "b"),
            timed(day, "10:00", "11:00", "c")
        )
        assertEquals(r.getValue("b").first, r.getValue("c").first)
        assertNotEquals(r.getValue("a").first, r.getValue("b").first)
        r.values.forEach { assertEquals(2, it.second) }
    }

    @Test fun shortEventsAreTreatedAsTwentyMinutesTall() {
        // a is 5 minutes, but drawn 20 minutes tall, so b at 9:10 must not sit on top of it.
        val r = lanes(timed(day, "09:00", "09:05", "a"), timed(day, "09:10", "09:40", "b"))
        assertEquals(2, r.getValue("a").second)
    }

    @Test fun eventFromYesterdayIsClippedToMidnight() {
        val overnight = event(day.minusDays(1).atTime(22, 0), day.atTime(1, 0), title = "night")
        val r = lanes(overnight, timed(day, "02:00", "03:00", "later"))
        assertEquals(0 to 1, r["night"])
        assertEquals(0 to 1, r["later"])
    }
}
