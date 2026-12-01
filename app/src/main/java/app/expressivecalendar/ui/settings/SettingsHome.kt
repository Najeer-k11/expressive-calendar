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
internal fun SettingsHome(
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
