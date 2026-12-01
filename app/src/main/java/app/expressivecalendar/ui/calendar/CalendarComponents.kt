package app.expressivecalendar.ui.calendar

import android.text.format.DateFormat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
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
import app.expressivecalendar.data.holidays.countryName
import app.expressivecalendar.data.settings.WeekStart
import app.expressivecalendar.ui.calendar.EmptyDayCard
import app.expressivecalendar.ui.calendar.EventTile
import app.expressivecalendar.ui.calendar.HolidayTile
import app.expressivecalendar.ui.calendar.RoundNavButton
import app.expressivecalendar.ui.designsystem.elasticClickable
import app.expressivecalendar.ui.designsystem.isAppDark
import app.expressivecalendar.ui.designsystem.luminanceIsDark
import app.expressivecalendar.ui.designsystem.luminousElasticClickable
import app.expressivecalendar.ui.event.SheetHeaderButton
import app.expressivecalendar.ui.format.eventTimeLabel
import app.expressivecalendar.ui.format.formatLongDate
import app.expressivecalendar.ui.format.formatTime
import app.expressivecalendar.ui.format.is24h
import app.expressivecalendar.ui.format.relativeDayLabel
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.time.temporal.WeekFields
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/** An event as a tonal tile, the calendar's equivalent of the clock's alarm tile. */
private val TileShape = RoundedCornerShape(24.dp)

@Composable
fun EventTile(event: EventInstance, day: LocalDate, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val h24 = is24h()
    val now = LocalDateTime.now()
    val past = event.end < now && !event.allDay
    val container by animateColorAsState(
        if (MaterialTheme.colorScheme.surface.luminanceIsDark()) {
            MaterialTheme.colorScheme.surfaceContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        label = "eventTile"
    )
    val accent = Color(event.color)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(TileShape)
            .background(container.copy(alpha = .94f), TileShape)
            .border(1.25.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .35f), TileShape)
            .luminousElasticClickable(shape = TileShape, maxStretchPercent = .03f, maxTranslateDp = 1.2.dp, onClick = onClick)
            .padding(start = 14.dp, end = 18.dp, top = 14.dp, bottom = 14.dp)
            .then(if (past) Modifier.alpha(.6f) else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .width(6.dp)
                .height(44.dp)
                .clip(CircleShape)
                .background(accent)
        )
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                event.title,
                style = MaterialTheme.typography.titleMediumEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    eventTimeLabel(event, day, h24),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (event.recurring) {
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Rounded.Repeat, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            event.location?.let {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.LocationOn, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/** Holidays use the tertiary family so they read as "not yours" at a glance. */
@Composable
fun HolidayTile(holiday: Holiday, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val public = holiday.kind == HolidayKind.PUBLIC
    val bg = if (public) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
    val fg = if (public) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurface
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(TileShape)
            .background(bg, TileShape)
            .luminousElasticClickable(shape = TileShape, maxStretchPercent = .03f, maxTranslateDp = 1.2.dp, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(44.dp)
                .clip(MaterialShapes.Cookie9Sided.toShape())
                .background(if (public) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.tertiaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Outlined.Celebration,
                null,
                Modifier.size(22.dp),
                tint = if (public) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                holiday.name,
                style = MaterialTheme.typography.titleMediumEmphasized,
                color = fg,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                (if (public) "Public holiday" else "Observance") + " · " + holiday.countries.joinToString { countryName(it) },
                style = MaterialTheme.typography.bodyMedium,
                color = fg.copy(alpha = .75f)
            )
        }
    }
}

@Composable
fun EmptyDayCard(text: String, actionLabel: String, onAction: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TileShape)
            .border(1.25.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .6f), TileShape)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        SheetHeaderButton(text = actionLabel, primary = false, onClick = onAction)
    }
}

@Composable
fun RoundNavButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .elasticClickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, label, tint = MaterialTheme.colorScheme.onPrimaryContainer)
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
