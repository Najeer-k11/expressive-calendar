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

@Composable
internal fun Label(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
internal fun LabelWithValue(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Label(label)
        Spacer(Modifier.weight(1f))
        Text(
            value,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
    }
}

/**
 * A connected button group: one choice out of a few. The checked button morphs from the group's
 * squarer inner corners to a full pill, which is the M3 Expressive selection moment.
 */
@Composable
internal fun <T> ConnectedChoice(
    options: List<T>,
    value: T,
    label: (T) -> String,
    icon: ((T) -> ImageVector)? = null,
    onSelect: (T) -> Unit
) {
    // With four or more options there's only room for the icon on the chosen one.
    val iconOnlyWhenChecked = options.size > 3
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
    ) {
        options.forEachIndexed { i, option ->
            val checked = option == value
            ToggleButton(
                checked = checked,
                onCheckedChange = { onSelect(option) },
                modifier = Modifier
                    .weight(if (checked && iconOnlyWhenChecked && icon != null) 1.35f else 1f)
                    .height(52.dp)
                    .semantics { role = Role.RadioButton },
                shapes = when (i) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
                contentPadding = PaddingValues(horizontal = 6.dp)
            ) {
                if (icon != null && (checked || !iconOnlyWhenChecked)) {
                    Icon(icon(option), null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                }
                Text(label(option), style = MaterialTheme.typography.labelLargeEmphasized, maxLines = 1)
            }
        }
    }
}

internal fun shortReminder(minutes: Int): String = when {
    minutes < 0 -> "None"
    minutes == 0 -> "At start"
    minutes < 60 -> "$minutes min"
    minutes < 1440 -> "${minutes / 60} hr"
    minutes == 1440 -> "1 day"
    minutes == 10080 -> "1 week"
    else -> "${minutes / 1440} days"
}

/** Reminder presets as a scrolling strip of toggle buttons; opens scrolled to the current one. */
@Composable
internal fun ReminderStrip(value: Int, onSelect: (Int) -> Unit) {
    val start = (REMINDER_CHOICES.indexOf(value) - 1).coerceAtLeast(0)
    LazyRow(
        state = rememberLazyListState(initialFirstVisibleItemIndex = start),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(REMINDER_CHOICES) { m ->
            val checked = m == value
            ToggleButton(
                checked = checked,
                onCheckedChange = { onSelect(m) },
                modifier = Modifier.height(44.dp),
                // Pills throughout; the press squashes them slightly for the expressive bounce.
                shapes = ToggleButtonShapes(CircleShape, RoundedCornerShape(14.dp), CircleShape),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                if (checked) {
                    Icon(
                        if (m < 0) Icons.Rounded.NotificationsOff else Icons.Rounded.NotificationsActive,
                        null,
                        Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Text(shortReminder(m), style = MaterialTheme.typography.labelLargeEmphasized)
            }
        }
    }
}

/** Every calendar on the phone as a chip in its own colour; tap to show or hide it. */
@Composable
internal fun CalendarChips(calendars: List<DeviceCalendar>, hidden: Set<Long>, onToggle: (Long, Boolean) -> Unit) {
    if (calendars.isEmpty()) {
        Text(
            "No calendars on this phone yet. Add an account in system settings, or create one when you add your first event.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }
    // Account headings only help when an account holds several calendars.
    val byAccount = calendars.groupBy { it.account.ifBlank { "Phone" } }
        .let { groups -> if (groups.size > 1 && groups.values.any { it.size > 1 }) groups else mapOf("" to calendars) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        byAccount.forEach { (account, list) ->
            if (account.isNotEmpty()) {
                Text(account, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                list.forEach { c ->
                    val shown = c.id !in hidden
                    val accent = Color(c.color)
                    FilterChip(
                        selected = shown,
                        onClick = { onToggle(c.id, !shown) },
                        label = { Text(c.name, style = MaterialTheme.typography.labelLargeEmphasized) },
                        leadingIcon = {
                            Box(
                                Modifier.size(20.dp).clip(if (shown) MaterialShapes.Cookie4Sided.toShape() else CircleShape)
                                    .background(if (shown) accent else accent.copy(alpha = .35f)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (shown) Icon(Icons.Rounded.Check, null, Modifier.size(14.dp), tint = Color.White)
                            }
                        },
                        shape = CircleShape,
                        modifier = Modifier.height(40.dp)
                    )
                }
            }
        }
    }
}

/** Refresh is the main action; the arrow half opens the related country options. */
@Composable
internal fun HolidayRefreshLine(
    status: String?,
    automatic: Boolean,
    onRefresh: () -> Unit,
    onChooseCountries: () -> Unit,
    onUseDeviceRegion: () -> Unit
) {
    var menu by remember { mutableStateOf(false) }
    val spin = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Holiday data", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(
                status ?: "Downloaded once a month, kept for offline use",
                style = MaterialTheme.typography.bodyMedium,
                color = if (status != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(12.dp))
        Box {
            SplitButtonLayout(
                leadingButton = {
                    SplitButtonDefaults.TonalLeadingButton(onClick = {
                        onRefresh()
                        scope.launch {
                            spin.snapTo(0f)
                            spin.animateTo(360f, spring(dampingRatio = .6f, stiffness = 120f))
                        }
                    }) {
                        Icon(
                            Icons.Rounded.Refresh,
                            null,
                            Modifier.size(SplitButtonDefaults.LeadingIconSize).graphicsLayer { rotationZ = spin.value }
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Refresh", style = MaterialTheme.typography.labelLargeEmphasized)
                    }
                },
                trailingButton = {
                    val turn by animateFloatAsState(if (menu) 180f else 0f, spring(dampingRatio = .6f), label = "menuArrow")
                    SplitButtonDefaults.TonalTrailingButton(checked = menu, onCheckedChange = { menu = it }) {
                        Icon(
                            Icons.Rounded.KeyboardArrowDown,
                            "Holiday options",
                            Modifier.size(SplitButtonDefaults.TrailingIconSize).graphicsLayer { rotationZ = turn }
                        )
                    }
                }
            )
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, shape = RoundedCornerShape(20.dp)) {
                DropdownMenuItem(
                    text = { Text("Choose countries") },
                    leadingIcon = { Icon(Icons.Outlined.Public, null) },
                    onClick = {
                        menu = false
                        onChooseCountries()
                    }
                )
                DropdownMenuItem(
                    text = { Text(if (automatic) "Using device region" else "Use device region") },
                    leadingIcon = { Icon(Icons.Outlined.MyLocation, null) },
                    enabled = !automatic,
                    onClick = {
                        menu = false
                        onUseDeviceRegion()
                    }
                )
            }
        }
    }
}

@Composable
internal fun ToggleLine(title: String, subtitle: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .luminousElasticClickable(shape = SettingsRowShape, maxStretchPercent = .015f, maxTranslateDp = 1.dp) { onChange(!checked) }
            .semantics(mergeDescendants = true) { role = Role.Switch }
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = null,
            thumbContent = {
                Icon(
                    if (checked) Icons.Rounded.Check else Icons.Rounded.Close,
                    null,
                    Modifier.size(SwitchDefaults.IconSize)
                )
            }
        )
    }
}

@Composable
internal fun ValueLine(title: String, value: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .luminousElasticClickable(shape = SettingsRowShape, maxStretchPercent = .015f, maxTranslateDp = 1.dp, onClick = onClick)
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Text(value, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.primary)
    }
}

/** Version line that unfolds into the credits in place, instead of a dialog. */
@Composable
internal fun AboutBlock() {
    var open by rememberSaveable { mutableStateOf(false) }
    val turn by animateFloatAsState(if (open) 90f else 0f, spring(dampingRatio = .6f), label = "aboutArrow")
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .luminousElasticClickable(shape = SettingsRowShape, maxStretchPercent = .015f, maxTranslateDp = 1.dp) { open = !open }
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(40.dp).clip(MaterialShapes.Cookie9Sided.toShape()).background(cs.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.CalendarMonth, null, Modifier.size(20.dp), tint = cs.onPrimaryContainer)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text("Expressive Calendar", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
            Text("Version ${BuildConfig.VERSION_NAME} · credits", style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = cs.primary, modifier = Modifier.graphicsLayer { rotationZ = turn })
    }
    AnimatedVisibility(open, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
        Text(
            "A Material 3 Expressive calendar. Events are read from and saved to the calendars " +
                "on your phone, so they sync with your accounts.\n\n" +
                "Holidays: Nager.Date (date.nager.at), with Google public holiday calendars as a fallback.\n\n" +
                "Visual design system adapted from Expressive Clock by Samuel Beckman, itself based on " +
                "Material Clock by Rayane Bouafia (MIT). Google Sans Flex is licensed under the SIL OFL 1.1.",
            style = MaterialTheme.typography.bodyMedium,
            color = cs.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(cs.surfaceContainer)
                .padding(18.dp)
        )
    }
}
