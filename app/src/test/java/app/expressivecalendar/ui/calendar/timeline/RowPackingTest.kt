package app.expressivecalendar.ui.calendar.timeline

import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import org.junit.Test

class RowPackingTest {
    private data class Bar(val name: String, val first: Int, val last: Int)

    private fun pack(vararg bars: Bar, maxRows: Int = 2) =
        packIntoRows(bars.toList(), maxRows, columns = 7, first = { it.first }, last = { it.last })

    @Test fun nonOverlappingBarsShareARow() {
        val p = pack(Bar("mon", 0, 0), Bar("tue-wed", 1, 2), Bar("fri", 4, 4))
        assertEquals(1, p.usedRows)
        assertEquals(listOf("mon", "tue-wed", "fri"), p.rows[0].map { it.name })
    }

    @Test fun overlappingBarsGoToTheNextRow() {
        val p = pack(Bar("conference", 3, 5), Bar("holiday", 4, 4))
        assertEquals(2, p.usedRows)
        assertEquals("holiday", p.rows[1].single().name)
    }

    @Test fun overflowIsCountedForEveryColumnItCovers() {
        val p = pack(Bar("a", 0, 2), Bar("b", 1, 1), Bar("c", 1, 3))
        assertEquals(2, p.usedRows)
        assertContentEquals(intArrayOf(0, 1, 1, 1, 0, 0, 0), p.hiddenPerColumn)
    }

    @Test fun nothingToPack() {
        val p = pack()
        assertEquals(0, p.usedRows)
        assertContentEquals(IntArray(7), p.hiddenPerColumn)
    }
}
