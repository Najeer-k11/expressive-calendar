package app.expressivecalendar.ui.calendar.timeline

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import app.expressivecalendar.data.calendar.EventInstance
import java.time.LocalDate
import java.time.LocalDateTime

/** Greedy column assignment for overlapping events. Returns (event, lane, laneCountInCluster). */
internal fun layoutLanes(events: List<EventInstance>, day: LocalDate): List<Triple<EventInstance, Int, Int>> {
    fun s(e: EventInstance) = if (e.start.toLocalDate() < day) day.atStartOfDay() else e.start
    fun en(e: EventInstance) = maxOf(if (e.end.toLocalDate() > day) day.plusDays(1).atStartOfDay() else e.end, s(e).plusMinutes(20))
    val sorted = events.sortedWith(compareBy({ s(it) }, { en(it) }))
    val out = mutableListOf<Triple<EventInstance, Int, Int>>()
    var cluster = mutableListOf<Pair<EventInstance, Int>>()
    val laneEnds = mutableListOf<LocalDateTime>()
    var clusterEnd: LocalDateTime? = null
    fun flush() {
        val n = (cluster.maxOfOrNull { it.second } ?: -1) + 1
        cluster.forEach { out += Triple(it.first, it.second, n) }
        cluster = mutableListOf()
        laneEnds.clear()
    }
    for (e in sorted) {
        if (clusterEnd != null && s(e) >= clusterEnd) flush()
        var lane = laneEnds.indexOfFirst { it <= s(e) }
        if (lane == -1) {
            laneEnds += en(e)
            lane = laneEnds.lastIndex
        } else {
            laneEnds[lane] = en(e)
        }
        cluster += e to lane
        clusterEnd = if (clusterEnd == null || en(e) > clusterEnd) en(e) else clusterEnd
    }
    flush()
    return out
}
