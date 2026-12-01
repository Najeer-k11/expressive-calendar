package app.expressivecalendar

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import app.expressivecalendar.notify.ReminderNotifications
import app.expressivecalendar.ui.CalendarViewModel
import app.expressivecalendar.ui.shell.CalendarApp
import app.expressivecalendar.widget.WidgetKit

class MainActivity : ComponentActivity() {
    private val vm: CalendarViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Edge-to-edge is enabled inside CalendarTheme, where the effective dark/light state is known.
        setContent { CalendarApp(vm) }
        if (savedInstanceState == null) handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    /** A tapped reminder notification or widget event opens that event; a widget day opens Day view. */
    private fun handleIntent(intent: Intent?) {
        val day = intent?.getLongExtra(WidgetKit.EXTRA_OPEN_DAY, Long.MIN_VALUE) ?: Long.MIN_VALUE
        if (day != Long.MIN_VALUE) {
            vm.openDay(java.time.LocalDate.ofEpochDay(day))
            intent!!.removeExtra(WidgetKit.EXTRA_OPEN_DAY)
            return
        }
        val id = intent?.getLongExtra(ReminderNotifications.EXTRA_EVENT_ID, -1L) ?: -1L
        if (id < 0) return
        vm.openEvent(
            id,
            intent!!.getLongExtra(ReminderNotifications.EXTRA_BEGIN, 0L),
            intent.getBooleanExtra(ReminderNotifications.EXTRA_ALL_DAY, false),
        )
        intent.removeExtra(ReminderNotifications.EXTRA_EVENT_ID)
    }

    override fun onResume() {
        super.onResume()
        // The user may have granted or revoked calendar access in system settings.
        vm.onPermissionResult()
    }
}
