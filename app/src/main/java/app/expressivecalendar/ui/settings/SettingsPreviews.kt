package app.expressivecalendar.ui.settings

import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CalendarViewDay
import androidx.compose.material.icons.outlined.CalendarViewWeek
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.expressivecalendar.BuildConfig
import app.expressivecalendar.data.backup.IcsEvent
import app.expressivecalendar.data.backup.ImportResult
import app.expressivecalendar.data.calendar.DeviceCalendar
import app.expressivecalendar.data.holidays.Country
import app.expressivecalendar.data.holidays.countryName
import app.expressivecalendar.data.holidays.flagEmoji
import app.expressivecalendar.data.settings.CalendarSettings
import app.expressivecalendar.data.settings.CalendarView
import app.expressivecalendar.data.settings.DarkMode
import app.expressivecalendar.data.settings.REMINDER_CHOICES
import app.expressivecalendar.data.settings.WeekStart
import app.expressivecalendar.data.settings.reminderLabel
import app.expressivecalendar.ui.designsystem.elasticClickable
import app.expressivecalendar.ui.designsystem.luminousElasticClickable
import app.expressivecalendar.ui.designsystem.theme.Palette
import java.time.LocalDate
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale
import kotlinx.coroutines.launch

/** A miniature of the month view in the current colours, reacting to week start and week numbers. */
@Composable
internal fun MonthPreview(weekStart: WeekStart, weekNumbers: Boolean) {
    val today = remember { LocalDate.now() }
    val order = weekStart.order()
    val first = today.withDayOfMonth(1)
    val lead = order.indexOf(first.dayOfWeek)
    val start = first.minusDays(lead.toLong())
    val rows = (lead + today.lengthOfMonth() + 6) / 7
    val cookie = MaterialShapes.Cookie9Sided.toShape()
    val cs = MaterialTheme.colorScheme

    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(cs.primaryContainer)
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                today.month.getDisplayName(TextStyle.FULL, Locale.getDefault()),
                style = MaterialTheme.typography.headlineSmallEmphasized,
                color = cs.onPrimaryContainer
            )
            Spacer(Modifier.width(8.dp))
            Text("${today.year}", style = MaterialTheme.typography.titleMedium, color = cs.onPrimaryContainer.copy(alpha = .6f))
            Spacer(Modifier.weight(1f))
            Text("Preview", style = MaterialTheme.typography.labelMedium, color = cs.onPrimaryContainer.copy(alpha = .6f))
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth()) {
            if (weekNumbers) Spacer(Modifier.width(26.dp))
            order.forEach { d ->
                Text(
                    d.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                    style = MaterialTheme.typography.labelMedium,
                    color = cs.onPrimaryContainer.copy(alpha = .65f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        repeat(rows) { r ->
            val weekFirst = start.plusDays(r * 7L)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (weekNumbers) {
                    Text(
                        "${weekFirst.plusDays(3).get(WeekFields.ISO.weekOfWeekBasedYear())}",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.primary,
                        modifier = Modifier.width(26.dp)
                    )
                }
                repeat(7) { c ->
                    val day = weekFirst.plusDays(c.toLong())
                    val inMonth = day.month == today.month
                    val isToday = day == today
                    Box(Modifier.weight(1f).aspectRatio(1.25f), contentAlignment = Alignment.Center) {
                        if (isToday) Box(Modifier.size(30.dp).clip(cookie).background(cs.primary))
                        Text(
                            "${day.dayOfMonth}",
                            style = MaterialTheme.typography.labelLarge,
                            color = when {
                                isToday -> cs.onPrimary
                                inMonth -> cs.onPrimaryContainer
                                else -> cs.onPrimaryContainer.copy(alpha = .3f)
                            }
                        )
                    }
                }
            }
        }
    }
}

internal val SwatchShapes = listOf(
    MaterialShapes.Cookie9Sided, MaterialShapes.Sunny, MaterialShapes.Clover4Leaf, MaterialShapes.Pentagon,
    MaterialShapes.Cookie7Sided, MaterialShapes.SoftBurst, MaterialShapes.Gem, MaterialShapes.Flower,
    MaterialShapes.Cookie12Sided, MaterialShapes.Puffy
)

/** Colour themes as a strip of expressive shapes; the chosen one grows and spins into place. */
@Composable
internal fun PaletteShapes(dark: Boolean, dynamic: Boolean, selected: Palette, onDynamic: () -> Unit, onSelect: (Palette) -> Unit) {
    val context = LocalContext.current
    val wallpaper = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (dark) {
            androidx.compose.material3.dynamicDarkColorScheme(context)
        } else {
            androidx.compose.material3.dynamicLightColorScheme(context)
        }
    } else {
        null
    }
    val shapes = SwatchShapes.map { it.toShape() }

    val name = if (dynamic && wallpaper != null) "Wallpaper" else selected.displayName
    Row(verticalAlignment = Alignment.CenterVertically) {
        Label("Colour")
        Spacer(Modifier.weight(1f))
        Text(
            name,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
    }
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        var i = 0
        if (wallpaper != null) {
            ShapeSwatch("Wallpaper", wallpaper.primary, wallpaper.tertiaryContainer, shapes[i++ % shapes.size], dynamic, onDynamic)
        }
        Palette.entries.forEach { p ->
            val s = if (dark) p.dark else p.light
            ShapeSwatch(p.displayName, s.primary, s.primaryContainer, shapes[i++ % shapes.size], !dynamic && p == selected) { onSelect(p) }
        }
    }
}

@Composable
internal fun ShapeSwatch(name: String, color: Color, ring: Color, shape: Shape, selected: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(if (selected) 1f else 0.78f, spring(Spring.DampingRatioMediumBouncy), label = "swatchScale")
    val turn by animateFloatAsState(
        if (selected) 60f else 0f,
        spring(Spring.DampingRatioLowBouncy, Spring.StiffnessLow),
        label = "swatchTurn"
    )
    Box(
        Modifier
            .size(58.dp)
            .semantics {
                contentDescription = "$name colour theme"
                this.selected = selected
                role = Role.RadioButton
            }
            .elasticClickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (selected) Box(Modifier.size(58.dp).graphicsLayer { rotationZ = turn }.clip(shape).background(ring))
        Box(
            Modifier
                .size(46.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    rotationZ = turn
                }
                .clip(shape)
                .background(color)
        )
        if (selected) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(22.dp))
    }
}
