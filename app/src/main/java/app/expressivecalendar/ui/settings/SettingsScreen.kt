package app.expressivecalendar.ui.settings

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.selected
import app.expressivecalendar.data.backup.IcsEvent
import app.expressivecalendar.data.backup.ImportResult
import app.expressivecalendar.data.calendar.DeviceCalendar
import app.expressivecalendar.data.holidays.Country
import app.expressivecalendar.data.settings.CalendarSettings
import app.expressivecalendar.data.update.UpdateState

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
    update: UpdateState,
    onCheckForUpdates: () -> Unit,
    onStartUpdate: () -> Unit,
    onRestartToUpdate: () -> Unit,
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

            SettingsPage.CALENDARS -> CalendarsScreen(
                calendars = calendars,
                hidden = settings.hiddenCalendarIds,
                onChange = { ids -> onChange { it.copy(hiddenCalendarIds = ids) } },
                onBack = { page = SettingsPage.HOME }
            )

            SettingsPage.WIDGETS -> WidgetsScreen(onBack = { page = SettingsPage.HOME })

            SettingsPage.HOME -> SettingsHome(
                settings, calendars, holidayStatus, update, notificationsOn, otherReminderApp,
                onNotificationsChange, onChange, onRefreshHolidays,
                onOpenCountries = { page = SettingsPage.COUNTRIES },
                onOpenBackup = { page = SettingsPage.BACKUP },
                onOpenWidgets = { page = SettingsPage.WIDGETS },
                onOpenCalendars = { page = SettingsPage.CALENDARS },
                onCheckForUpdates = onCheckForUpdates,
                onStartUpdate = onStartUpdate,
                onRestartToUpdate = onRestartToUpdate,
                onBack = onBack
            )
        }
    }
}

private enum class SettingsPage { HOME, COUNTRIES, CALENDARS, BACKUP, WIDGETS }
