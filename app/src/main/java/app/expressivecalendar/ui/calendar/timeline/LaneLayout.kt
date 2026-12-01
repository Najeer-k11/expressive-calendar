package app.expressivecalendar.ui.calendar.timeline

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.expressivecalendar.data.calendar.EventInstance
import app.expressivecalendar.data.holidays.Holiday
import app.expressivecalendar.data.holidays.HolidayKind
import app.expressivecalendar.data.settings.WeekStart
import app.expressivecalendar.ui.calendar.RoundNavButton
import app.expressivecalendar.ui.designsystem.elasticClickable
import app.expressivecalendar.ui.designsystem.luminousElasticClickable
import app.expressivecalendar.ui.format.formatTime
import app.expressivecalendar.ui.format.is24h
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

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
