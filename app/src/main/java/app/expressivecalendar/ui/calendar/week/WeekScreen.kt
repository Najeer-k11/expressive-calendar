package app.expressivecalendar.ui.calendar.week

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.expressivecalendar.data.calendar.EventInstance
import app.expressivecalendar.data.holidays.Holiday
import app.expressivecalendar.data.holidays.HolidayKind
import app.expressivecalendar.data.settings.WeekStart
import app.expressivecalendar.ui.calendar.day.layoutLanes
import app.expressivecalendar.ui.calendar.month.RoundNavButton
import app.expressivecalendar.ui.designsystem.elasticClickable
import app.expressivecalendar.ui.formatTime
import app.expressivecalendar.ui.is24h
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.time.temporal.WeekFields
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

private const val WEEK_PAGES = 4000
private const val WEEK_BASE = WEEK_PAGES / 2
private val W_HOUR_HEIGHT = 56.dp
private val W_GUTTER = 40.dp
private val W_END = 8.dp
private const val ALL_DAY_MAX = 2

/** First day of the week containing [d], honouring the configured week start. */
private fun startOfWeek(d: LocalDate, weekStart: WeekStart): LocalDate =
    d.minusDays(((d.dayOfWeek.value - weekStart.firstDay().value + 7) % 7).toLong())

/**
 * Seven days side by side on one timeline. Swipes a week at a time; the selected date follows the
 * same weekday into the new week, so switching back to Day lands somewhere sensible.
 */
@Composable
fun WeekScreen(
    selected: LocalDate,
    weekStart: WeekStart,
    events: Map<LocalDate, List<EventInstance>>,
    holidays: Map<LocalDate, List<Holiday>>,
    onSelect: (LocalDate) -> Unit,
    onOpenDay: (LocalDate) -> Unit,
    onEventClick: (EventInstance) -> Unit,
    onHolidayClick: (Holiday) -> Unit,
    onNewEventAt: (LocalDateTime) -> Unit,
    contentPadding: PaddingValues
) {
    val base = remember(weekStart) { startOfWeek(LocalDate.now(), weekStart) }
    fun weekOf(page: Int) = base.plusWeeks((page - WEEK_BASE).toLong())
    fun pageOf(d: LocalDate) = WEEK_BASE + ChronoUnit.WEEKS.between(base, startOfWeek(d, weekStart)).toInt()
    val pager = rememberPagerState(initialPage = pageOf(selected)) { WEEK_PAGES }
    val scope = rememberCoroutineScope()
    val latestSelected by rememberUpdatedState(selected)

    LaunchedEffect(pager, base) {
        snapshotFlow { pager.settledPage }.distinctUntilChanged().collect { page ->
            val ws = weekOf(page)
            val current = latestSelected
            if (current < ws || current > ws.plusDays(6)) {
                onSelect(ws.plusDays(ChronoUnit.DAYS.between(startOfWeek(current, weekStart), current)))
            }
        }
    }
    LaunchedEffect(selected, base) {
        val target = pageOf(selected)
        if (pager.settledPage != target && !pager.isScrollInProgress) pager.animateScrollToPage(target)
    }

    Column(Modifier.fillMaxSize().padding(top = contentPadding.calculateTopPadding())) {
        val shown = weekOf(pager.currentPage)
        val last = shown.plusDays(6)
        val loc = Locale.getDefault()
        val monthTitle = if (shown.month == last.month) {
            shown.month.getDisplayName(TextStyle.FULL, loc)
        } else {
            shown.month.getDisplayName(TextStyle.SHORT, loc) + " – " + last.month.getDisplayName(TextStyle.SHORT, loc)
        }
        val weekNo = shown.plusDays(3).get(WeekFields.ISO.weekOfWeekBasedYear())

        Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    monthTitle,
                    style = MaterialTheme.typography.displaySmallEmphasized,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1
                )
                Text(
                    "${last.year} · Week $weekNo",
                    style = MaterialTheme.typography.titleLargeEmphasized,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            RoundNavButton(Icons.Rounded.ChevronLeft, "Previous week") { scope.launch { pager.animateScrollToPage(pager.currentPage - 1) } }
            Spacer(Modifier.width(8.dp))
            RoundNavButton(Icons.Rounded.ChevronRight, "Next week") { scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } }
        }
        Spacer(Modifier.height(12.dp))

        HorizontalPager(state = pager, modifier = Modifier.weight(1f), beyondViewportPageCount = 1) { page ->
            val ws = weekOf(page)
            WeekPage(
                days = (0..6L).map { ws.plusDays(it) },
                selected = selected,
                events = events,
                holidays = holidays,
                onOpenDay = onOpenDay,
                onEventClick = onEventClick,
                onHolidayClick = onHolidayClick,
                onNewEventAt = onNewEventAt,
                bottomPadding = contentPadding.calculateBottomPadding()
            )
        }
    }
}

@Composable
private fun WeekPage(
    days: List<LocalDate>,
    selected: LocalDate,
    events: Map<LocalDate, List<EventInstance>>,
    holidays: Map<LocalDate, List<Holiday>>,
    onOpenDay: (LocalDate) -> Unit,
    onEventClick: (EventInstance) -> Unit,
    onHolidayClick: (Holiday) -> Unit,
    onNewEventAt: (LocalDateTime) -> Unit,
    bottomPadding: Dp
) {
    val today = LocalDate.now()
    fun isAllDay(e: EventInstance, day: LocalDate) = e.allDay || (e.start.toLocalDate() < day && e.end.toLocalDate() > day)
    val allDay = days.associateWith { d -> events[d].orEmpty().filter { isAllDay(it, d) } }
    val timed = days.associateWith { d -> events[d].orEmpty().filterNot { isAllDay(it, d) } }
    val hasAllDayRow = days.any { allDay[it].orEmpty().isNotEmpty() || holidays[it].orEmpty().isNotEmpty() }

    val scroll = rememberScrollState()
    val density = LocalDensity.current
    val h24 = is24h()
    LaunchedEffect(days.first()) {
        val hour = if (today in days) (LocalTime.now().hour - 1).coerceAtLeast(0) else 8
        scroll.scrollTo(with(density) { (W_HOUR_HEIGHT * hour).roundToPx() })
    }

    Column(Modifier.fillMaxSize()) {
        // Day headers: tap one to open that day.
        Row(Modifier.fillMaxWidth().padding(end = W_END)) {
            Spacer(Modifier.width(W_GUTTER))
            days.forEach { d ->
                DayHeader(
                    day = d,
                    isToday = d == today,
                    isSelected = d == selected,
                    holiday = holidays[d]?.any { it.kind == HolidayKind.PUBLIC } == true,
                    onClick = { onOpenDay(d) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (hasAllDayRow) {
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth().padding(end = W_END)) {
                Text(
                    "All\nday",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(W_GUTTER).padding(start = 8.dp)
                )
                AllDayLanes(
                    days = days,
                    allDay = allDay,
                    holidays = holidays,
                    onHolidayClick = onHolidayClick,
                    onEventClick = onEventClick,
                    onOpenDay = onOpenDay,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(6.dp))

        Box(Modifier.weight(1f).verticalScroll(scroll)) {
            BoxWithConstraints(
                Modifier
                    .fillMaxWidth()
                    .height(W_HOUR_HEIGHT * 24 + bottomPadding)
            ) {
                val colW = (maxWidth - W_GUTTER - W_END) / 7
                val gutterPx = with(density) { W_GUTTER.toPx() }
                val colPx = with(density) { colW.toPx() }
                val cs = MaterialTheme.colorScheme

                // Long-press an empty slot to create an event at that day and half-hour.
                Box(
                    Modifier
                        .fillMaxSize()
                        .pointerInput(days.first(), colPx) {
                            detectTapGestures(onLongPress = { off ->
                                val col = ((off.x - gutterPx) / colPx).toInt()
                                if (col !in 0..6) return@detectTapGestures
                                val minutes = (off.y / W_HOUR_HEIGHT.toPx() * 60).toInt().coerceIn(0, 23 * 60 + 30)
                                onNewEventAt(days[col].atTime(minutes / 60, (minutes % 60) / 30 * 30))
                            })
                        }
                )

                // Today's column gets a soft wash so it's findable at a glance.
                days.indexOf(today).takeIf { it >= 0 }?.let { i ->
                    Box(
                        Modifier
                            .offset(x = W_GUTTER + colW * i)
                            .width(colW)
                            .height(W_HOUR_HEIGHT * 24)
                            .clip(RoundedCornerShape(12.dp))
                            .background(cs.primary.copy(alpha = .06f))
                    )
                }

                // Hour lines + labels
                for (h in 0 until 24) {
                    Row(Modifier.offset(y = W_HOUR_HEIGHT * h).fillMaxWidth().height(W_HOUR_HEIGHT)) {
                        Text(
                            if (h == 0) "" else formatTime(LocalTime.of(h, 0), h24).replace(":00", ""),
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant,
                            maxLines = 1,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(W_GUTTER).offset(y = (-8).dp).padding(end = 6.dp)
                        )
                        Box(
                            Modifier
                                .weight(1f)
                                .padding(end = W_END)
                                .height(1.dp)
                                .background(cs.outlineVariant.copy(alpha = .45f))
                        )
                    }
                }
                // Day separators
                for (i in 1 until 7) {
                    Box(
                        Modifier
                            .offset(x = W_GUTTER + colW * i)
                            .width(1.dp)
                            .height(W_HOUR_HEIGHT * 24)
                            .background(cs.outlineVariant.copy(alpha = .25f))
                    )
                }

                // Events, sharing their day column where they overlap.
                days.forEachIndexed { col, day ->
                    layoutLanes(timed[day].orEmpty(), day).forEach { (e, lane, lanes) ->
                        val startMin = if (e.start.toLocalDate() < day) 0 else e.start.hour * 60 + e.start.minute
                        val endMin = if (e.end.toLocalDate() > day) 24 * 60 else e.end.hour * 60 + e.end.minute
                        val top = W_HOUR_HEIGHT * (startMin / 60f)
                        val height = (W_HOUR_HEIGHT * ((endMin - startMin).coerceAtLeast(20) / 60f)) - 2.dp
                        val w = colW / lanes
                        WeekEvent(
                            e = e,
                            showTitle = w >= 30.dp,
                            modifier = Modifier
                                .offset(x = W_GUTTER + colW * col + w * lane + 1.dp, y = top + 1.dp)
                                .width(w - 2.dp)
                                .height(height),
                            onClick = { onEventClick(e) }
                        )
                    }
                }

                // Now marker: a cookie on today's column, a faint line across the week.
                if (today in days) {
                    var now by remember { mutableStateOf(LocalTime.now()) }
                    LaunchedEffect(Unit) {
                        while (true) {
                            delay(30_000)
                            now = LocalTime.now()
                        }
                    }
                    val y = W_HOUR_HEIGHT * ((now.hour * 60 + now.minute) / 60f)
                    val i = days.indexOf(today)
                    Box(
                        Modifier
                            .offset(x = W_GUTTER, y = y - .5.dp)
                            .width(colW * 7)
                            .height(1.dp)
                            .background(cs.primary.copy(alpha = .35f))
                    )
                    Box(
                        Modifier
                            .offset(x = W_GUTTER + colW * i, y = y - 1.dp)
                            .width(colW)
                            .height(2.dp)
                            .background(cs.primary)
                    )
                    Box(
                        Modifier
                            .offset(x = W_GUTTER + colW * i - 6.dp, y = y - 6.dp)
                            .size(12.dp)
                            .clip(MaterialShapes.Cookie4Sided.toShape())
                            .background(cs.primary)
                    )
                }
            }
        }
    }
}

@Composable
private fun DayHeader(day: LocalDate, isToday: Boolean, isSelected: Boolean, holiday: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val cs = MaterialTheme.colorScheme
    val bg by animateColorAsState(
        when {
            isToday -> cs.primary
            isSelected -> cs.secondaryContainer
            holiday -> cs.tertiaryContainer
            else -> cs.surfaceContainerHigh
        },
        label = "weekHeaderBg"
    )
    val fg = when {
        isToday -> cs.onPrimary
        isSelected -> cs.onSecondaryContainer
        holiday -> cs.onTertiaryContainer
        else -> cs.onSurface
    }
    val headerHeight by animateDpAsState(
        if (isToday || isSelected) 62.dp else 56.dp,
        spring(dampingRatio = .55f, stiffness = 500f),
        label = "weekHeaderH"
    )
    Column(
        modifier
            .padding(horizontal = 2.dp)
            .height(headerHeight)
            .clip(RoundedCornerShape(percent = 50))
            .background(bg)
            .elasticClickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            day.dayOfWeek.getDisplayName(TextStyle.NARROW_STANDALONE, Locale.getDefault()),
            style = MaterialTheme.typography.labelMedium,
            color = fg.copy(alpha = .75f)
        )
        Text(day.dayOfMonth.toString(), style = MaterialTheme.typography.titleMediumEmphasized, color = fg)
    }
}

/** One all-day item placed across the columns it covers, [start]..[end] inclusive. */
private class Span(val title: String, val start: Int, val end: Int, val container: Color, val content: Color, val onClick: () -> Unit)

/**
 * All-day events and holidays as pills that stretch across every day they cover (a three-day
 * conference is one bar, not three chips), packed into at most [ALL_DAY_MAX] rows.
 */
@Composable
private fun AllDayLanes(
    days: List<LocalDate>,
    allDay: Map<LocalDate, List<EventInstance>>,
    holidays: Map<LocalDate, List<Holiday>>,
    onHolidayClick: (Holiday) -> Unit,
    onEventClick: (EventInstance) -> Unit,
    onOpenDay: (LocalDate) -> Unit,
    modifier: Modifier
) {
    val cs = MaterialTheme.colorScheme
    val spans = buildList {
        days.forEachIndexed { i, d ->
            holidays[d].orEmpty().forEach { h ->
                val public = h.kind == HolidayKind.PUBLIC
                add(
                    Span(
                        h.name,
                        i,
                        i,
                        if (public) cs.tertiaryContainer else cs.surfaceContainerHigh,
                        if (public) cs.onTertiaryContainer else cs.onSurface
                    ) { onHolidayClick(h) }
                )
            }
        }
        days.flatMapIndexed { i, d -> allDay[d].orEmpty().map { it to i } }
            .groupBy({ (e, _) -> e.eventId to e.beginMillis }, { (e, i) -> e to i })
            .values
            .forEach { cols ->
                val e = cols.first().first
                add(
                    Span(
                        e.title,
                        cols.minOf {
                            it.second
                        },
                        cols.maxOf { it.second },
                        Color(e.color).copy(alpha = .28f),
                        cs.onSurface
                    ) { onEventClick(e) }
                )
            }
    }.sortedWith(compareBy<Span> { it.start }.thenByDescending { it.end - it.start })

    // Greedy packing into rows; whatever doesn't fit is counted per day for a "+n".
    val rows = List(ALL_DAY_MAX) { mutableListOf<Span>() }
    val hidden = IntArray(7)
    spans.forEach { sp ->
        val row = rows.firstOrNull { r -> r.none { it.start <= sp.end && sp.start <= it.end } }
        if (row != null) row += sp else for (c in sp.start..sp.end) hidden[c]++
    }
    val usedRows = rows.count { it.isNotEmpty() }

    BoxWithConstraints(modifier) {
        val colW = maxWidth / 7
        val rowH = 24.dp
        val gap = 3.dp
        val total = rowH * usedRows + gap * (usedRows - 1).coerceAtLeast(0) +
            if (hidden.any { it > 0 }) rowH else 0.dp
        Box(Modifier.fillMaxWidth().height(total)) {
            rows.forEachIndexed { r, row ->
                row.forEach { sp ->
                    val pill = RoundedCornerShape(percent = 50)
                    Text(
                        sp.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = sp.content,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .offset(x = colW * sp.start + 1.5.dp, y = (rowH + gap) * r)
                            .width(colW * (sp.end - sp.start + 1) - 3.dp)
                            .height(rowH)
                            .clip(pill)
                            .background(sp.container)
                            .clickable(role = Role.Button, onClick = sp.onClick)
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
            hidden.forEachIndexed { c, n ->
                if (n > 0) {
                    Text(
                        "+$n",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .offset(x = colW * c, y = (rowH + gap) * usedRows)
                            .width(colW)
                            .height(rowH)
                            .clip(RoundedCornerShape(percent = 50))
                            .clickable(role = Role.Button) { onOpenDay(days[c]) }
                            .padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WeekEvent(e: EventInstance, showTitle: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val accent = Color(e.color)
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier
            .clip(shape)
            .background(accent.copy(alpha = .26f))
            .border(1.dp, accent.copy(alpha = .55f), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = e.title }
    ) {
        // A colour spine on the left keeps narrow blocks readable when the title is cut short.
        Box(Modifier.width(3.dp).fillMaxHeight().background(accent))
        // Overlaps can leave lanes too thin for even one word; then the colour alone marks the slot.
        if (showTitle) {
            Text(
                e.title,
                // Columns are ~50dp wide: hyphenate rather than break words at arbitrary letters.
                style = MaterialTheme.typography.labelSmall.copy(hyphens = Hyphens.Auto, lineBreak = LineBreak.Paragraph),
                color = MaterialTheme.colorScheme.onSurface,
                overflow = TextOverflow.Clip,
                modifier = Modifier.padding(start = 5.dp, end = 2.dp, top = 3.dp)
            )
        }
    }
}

/** The Day | Week switch used when the week view lives inside the Day tab. */
@Composable
fun DayWeekToggle(isWeek: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val segment = 62.dp
    val offset by animateDpAsState(
        if (isWeek) segment else 0.dp,
        spring(dampingRatio = .7f, stiffness = 600f),
        label = "dayWeekToggle"
    )
    Box(
        modifier
            .height(44.dp)
            .width(segment * 2 + 8.dp)
            .clip(CircleShape)
            .background(cs.surfaceContainerHigh)
            .padding(4.dp)
    ) {
        Box(
            Modifier
                .offset(x = offset)
                .width(segment)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(cs.primary)
        )
        Row(Modifier.fillMaxSize()) {
            listOf(false to "Day", true to "Week").forEach { (week, label) ->
                val on = week == isWeek
                val fg by animateColorAsState(if (on) cs.onPrimary else cs.onSurfaceVariant, label = "toggleFg")
                Box(
                    Modifier
                        .width(segment)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .elasticClickable { onChange(week) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, style = MaterialTheme.typography.labelLargeEmphasized, color = fg)
                }
            }
        }
    }
}
