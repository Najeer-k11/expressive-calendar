package app.expressivecalendar.ui.calendar.timeline

/** Result of [packIntoRows]: the rows that were filled, and how many items each column had to hide. */
class RowPacking<T>(val rows: List<List<T>>, val hiddenPerColumn: IntArray) {
    val usedRows: Int get() = rows.count { it.isNotEmpty() }
}

/**
 * Greedily packs items spanning columns `first(item)..last(item)` into at most [maxRows] rows so
 * that no two items in a row overlap. Items are placed in the given order; an item that fits no row
 * is counted in [RowPacking.hiddenPerColumn] for every column it covers (shown as "+n").
 */
fun <T> packIntoRows(items: List<T>, maxRows: Int, columns: Int, first: (T) -> Int, last: (T) -> Int): RowPacking<T> {
    val rows = List(maxRows) { mutableListOf<T>() }
    val hidden = IntArray(columns)
    items.forEach { item ->
        val row = rows.firstOrNull { r -> r.none { first(it) <= last(item) && first(item) <= last(it) } }
        if (row != null) row += item else for (c in first(item)..last(item)) hidden[c]++
    }
    return RowPacking(rows, hidden)
}
