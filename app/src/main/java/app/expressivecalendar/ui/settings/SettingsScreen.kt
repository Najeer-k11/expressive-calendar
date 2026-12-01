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

/**
 * Settings, laid out around a live preview: the mini month at the top re-renders with the chosen
 * colours, week start and week numbers, and most choices are made inline rather than in dialogs.
 */
@Composable
fun SettingsScreen(
    settings: CalendarSettings,
    calendars: List<DeviceCalendar>,
    countries: List<Country>,
    holidayStatus: String?,
    notificationsOn: Boolean,
    otherReminderApp: String?,
    onNotificationsChange: (Boolean) -> Unit,
    onChange: ((CalendarSettings) -> CalendarSettings) -> Unit,
    onRefreshHolidays: () -> Unit,
    onExport: suspend (Set<Long>, Uri) -> Result<Int>,
    onReadIcs: suspend (Uri) -> Result<List<IcsEvent>>,
    onImport: suspend (List<IcsEvent>, Long) -> Result<ImportResult>,
    onCreateLocalCalendar: () -> Unit,
    onBack: () -> Unit
) {
    var page by rememberSaveable { mutableStateOf(SettingsPage.HOME) }
    BackHandler(enabled = page != SettingsPage.HOME) { page = SettingsPage.HOME }
    AnimatedContent(
        targetState = page,
        transitionSpec = {
            if (targetState != SettingsPage.HOME) {
                slideInHorizontally(tween(420, easing = FastOutSlowInEasing)) { it } togetherWith
                    slideOutHorizontally(tween(420, easing = FastOutSlowInEasing)) { -it / 8 } + fadeOut(tween(300))
            } else {
                slideInHorizontally(tween(320, easing = FastOutSlowInEasing)) { -it / 8 } + fadeIn(tween(200)) togetherWith
                    slideOutHorizontally(tween(320, easing = FastOutSlowInEasing)) { it }
            }
        },
        label = "settingsPage"
    ) { current ->
        when (current) {
            SettingsPage.COUNTRIES -> HolidayCountriesScreen(
                countries = countries,
                selected = settings.holidayCountries,
                onChange = { codes -> onChange { it.copy(holidayCountries = codes) } },
                onBack = { page = SettingsPage.HOME }
            )

            SettingsPage.BACKUP -> BackupScreen(
                calendars = calendars,
                onExport = onExport,
                onRead = onReadIcs,
                onImport = onImport,
                onCreateLocalCalendar = onCreateLocalCalendar,
                onBack = { page = SettingsPage.HOME }
            )

            SettingsPage.WIDGETS -> WidgetsScreen(onBack = { page = SettingsPage.HOME })

            SettingsPage.HOME -> SettingsHome(
                settings, calendars, holidayStatus, notificationsOn, otherReminderApp,
                onNotificationsChange, onChange, onRefreshHolidays,
                onOpenCountries = { page = SettingsPage.COUNTRIES },
                onOpenBackup = { page = SettingsPage.BACKUP },
                onOpenWidgets = { page = SettingsPage.WIDGETS },
                onBack = onBack
            )
        }
    }
}

private enum class SettingsPage { HOME, COUNTRIES, BACKUP, WIDGETS }

@Composable
private fun SettingsHome(
    settings: CalendarSettings,
    calendars: List<DeviceCalendar>,
    holidayStatus: String?,
    notificationsOn: Boolean,
    otherReminderApp: String?,
    onNotificationsChange: (Boolean) -> Unit,
    onChange: ((CalendarSettings) -> CalendarSettings) -> Unit,
    onRefreshHolidays: () -> Unit,
    onOpenCountries: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenWidgets: () -> Unit,
    onBack: () -> Unit
) {
    val dark = when (settings.theme.darkMode) {
        DarkMode.SYSTEM -> isSystemInDarkTheme()
        DarkMode.LIGHT -> false
        DarkMode.DARK -> true
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
        Row(
            Modifier.fillMaxWidth().padding(start = 24.dp, end = 12.dp, top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Settings",
                style = MaterialTheme.typography.displaySmallEmphasized,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onBack) {
                Icon(Icons.Rounded.Close, "Close settings", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            MonthPreview(settings.weekStart, settings.showWeekNumbers)
            Spacer(Modifier.height(16.dp))
            PaletteShapes(
                dark = dark,
                dynamic = settings.theme.dynamicColor,
                selected = settings.theme.palette,
                onDynamic = { onChange { it.copy(theme = it.theme.copy(dynamicColor = true)) } },
                onSelect = { p -> onChange { it.copy(theme = it.theme.copy(palette = p, dynamicColor = false)) } }
            )

            Spacer(Modifier.height(20.dp))
            Label("Mode")
            ConnectedChoice(
                options = DarkMode.entries,
                value = settings.theme.darkMode,
                label = { if (it == DarkMode.SYSTEM) "Auto" else it.label },
                icon = {
                    when (it) {
                        DarkMode.SYSTEM -> Icons.Rounded.BrightnessAuto
                        DarkMode.LIGHT -> Icons.Rounded.LightMode
                        DarkMode.DARK -> Icons.Rounded.DarkMode
                    }
                }
            ) { mode -> onChange { it.copy(theme = it.theme.copy(darkMode = mode)) } }
            ToggleLine("Pure black", "True black surfaces in dark mode", settings.theme.amoledBlack) { v ->
                onChange { it.copy(theme = it.theme.copy(amoledBlack = v)) }
            }

            Section("Calendar")
            Label("Week starts on")
            ConnectedChoice(
                options = WeekStart.entries,
                value = settings.weekStart,
                label = { if (it == WeekStart.SYSTEM) "Auto" else it.label.take(3) }
            ) { v -> onChange { it.copy(weekStart = v) } }
            Spacer(Modifier.height(18.dp))
            Label("Opens on")
            ConnectedChoice(
                options = CalendarView.entries,
                value = settings.defaultView,
                label = { it.label },
                icon = {
                    when (it) {
                        CalendarView.MONTH -> Icons.Outlined.CalendarMonth
                        CalendarView.AGENDA -> Icons.Outlined.ViewAgenda
                        CalendarView.WEEK -> Icons.Outlined.CalendarViewWeek
                        CalendarView.DAY -> Icons.Outlined.CalendarViewDay
                    }
                }
            ) { v -> onChange { it.copy(defaultView = v) } }
            ToggleLine("Week numbers", "ISO weeks beside the month", settings.showWeekNumbers) { v ->
                onChange { it.copy(showWeekNumbers = v) }
            }

            Spacer(Modifier.height(8.dp))
            LabelWithValue("Default reminder", reminderLabel(settings.defaultReminderMinutes))
            ReminderStrip(settings.defaultReminderMinutes) { v -> onChange { it.copy(defaultReminderMinutes = v) } }
            ToggleLine(
                "Reminder notifications",
                when {
                    notificationsOn -> "Alert me when a reminder is due"

                    settings.eventNotifications ?: (otherReminderApp == null) ->
                        "Notifications are blocked · tap to allow"

                    otherReminderApp != null -> "Off · another app ($otherReminderApp) shows them"

                    else -> "Reminders are saved but won't alert"
                },
                notificationsOn,
                onNotificationsChange
            )

            Spacer(Modifier.height(8.dp))
            val shown = calendars.count { it.id !in settings.hiddenCalendarIds }
            LabelWithValue("Calendars", "$shown of ${calendars.size} shown")
            CalendarChips(calendars, settings.hiddenCalendarIds) { id, show ->
                onChange { s -> s.copy(hiddenCalendarIds = if (show) s.hiddenCalendarIds - id else s.hiddenCalendarIds + id) }
            }

            Section("Holidays")
            ToggleLine(
                "Public holidays",
                settings.effectiveCountries.joinToString("  ") { flagEmoji(it) } + "  " +
                    settings.effectiveCountries.joinToString { countryName(it) } +
                    if (settings.holidayCountries.isEmpty()) " · automatic" else "",
                settings.showHolidays
            ) { v -> onChange { it.copy(showHolidays = v) } }
            AnimatedVisibility(
                settings.showHolidays,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    ValueLine(
                        if (settings.effectiveCountries.size > 1) "Countries" else "Country",
                        settings.effectiveCountries.singleOrNull()?.let { countryName(it) }
                            ?: "${settings.effectiveCountries.size} countries",
                        onClick = onOpenCountries
                    )
                    HolidayRefreshLine(
                        status = holidayStatus,
                        automatic = settings.holidayCountries.isEmpty(),
                        onRefresh = onRefreshHolidays,
                        onChooseCountries = onOpenCountries,
                        onUseDeviceRegion = { onChange { it.copy(holidayCountries = emptySet()) } }
                    )
                }
            }

            Section("Home screen")
            ValueLine("Widgets", "4 available", onClick = onOpenWidgets)

            Section("Backup")
            ValueLine("Import & export", ".ics file", onClick = onOpenBackup)

            Section("About")
            AboutBlock()
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
            Spacer(Modifier.height(24.dp))
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Building blocks
// ---------------------------------------------------------------------------------------------

@Composable
internal fun Section(title: String) {
    Row(Modifier.fillMaxWidth().padding(top = 28.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleLargeEmphasized, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(14.dp))
        Box(Modifier.weight(1f).height(2.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = .18f)))
    }
}

@Composable
private fun Label(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun LabelWithValue(label: String, value: String) {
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
private fun <T> ConnectedChoice(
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

private fun shortReminder(minutes: Int): String = when {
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
private fun ReminderStrip(value: Int, onSelect: (Int) -> Unit) {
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
private fun CalendarChips(calendars: List<DeviceCalendar>, hidden: Set<Long>, onToggle: (Long, Boolean) -> Unit) {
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
private fun HolidayRefreshLine(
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
private fun ToggleLine(title: String, subtitle: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .luminousElasticClickable(shape = RowShape, maxStretchPercent = .015f, maxTranslateDp = 1.dp) { onChange(!checked) }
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
private fun ValueLine(title: String, value: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .luminousElasticClickable(shape = RowShape, maxStretchPercent = .015f, maxTranslateDp = 1.dp, onClick = onClick)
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

private val RowShape = RoundedCornerShape(20.dp)

/** Version line that unfolds into the credits in place, instead of a dialog. */
@Composable
private fun AboutBlock() {
    var open by rememberSaveable { mutableStateOf(false) }
    val turn by animateFloatAsState(if (open) 90f else 0f, spring(dampingRatio = .6f), label = "aboutArrow")
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .luminousElasticClickable(shape = RowShape, maxStretchPercent = .015f, maxTranslateDp = 1.dp) { open = !open }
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

/** A miniature of the month view in the current colours, reacting to week start and week numbers. */
@Composable
private fun MonthPreview(weekStart: WeekStart, weekNumbers: Boolean) {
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

private val SwatchShapes = listOf(
    MaterialShapes.Cookie9Sided, MaterialShapes.Sunny, MaterialShapes.Clover4Leaf, MaterialShapes.Pentagon,
    MaterialShapes.Cookie7Sided, MaterialShapes.SoftBurst, MaterialShapes.Gem, MaterialShapes.Flower,
    MaterialShapes.Cookie12Sided, MaterialShapes.Puffy
)

/** Colour themes as a strip of expressive shapes; the chosen one grows and spins into place. */
@Composable
private fun PaletteShapes(dark: Boolean, dynamic: Boolean, selected: Palette, onDynamic: () -> Unit, onSelect: (Palette) -> Unit) {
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
private fun ShapeSwatch(name: String, color: Color, ring: Color, shape: Shape, selected: Boolean, onClick: () -> Unit) {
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
