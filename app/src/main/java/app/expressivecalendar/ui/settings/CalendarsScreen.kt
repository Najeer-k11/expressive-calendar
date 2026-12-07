package app.expressivecalendar.ui.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.expressivecalendar.data.calendar.DeviceCalendar
import app.expressivecalendar.ui.designsystem.luminousElasticClickable

/** Above this many calendars the list gets a search field. */
private const val SearchThreshold = 8

/**
 * Settings → Calendars. Which device calendars appear in the app, grouped by account, with a
 * show/hide-all switch per account. Replaces the inline chip wall, which flooded Settings for
 * people with dozens of synced calendars. Like the rest of Settings, changes apply immediately.
 */
@Composable
fun CalendarsScreen(calendars: List<DeviceCalendar>, hidden: Set<Long>, onChange: (Set<Long>) -> Unit, onBack: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    // Local copy so rapid taps never race the async settings write.
    var hiddenIds by remember { mutableStateOf(hidden) }
    fun update(ids: Set<Long>) {
        hiddenIds = ids
        onChange(ids)
    }

    val groups = remember(calendars, query) {
        calendars
            .filter { query.isBlank() || it.name.contains(query, ignoreCase = true) || it.account.contains(query, ignoreCase = true) }
            .groupBy { it.account.ifBlank { "On this phone" } }
    }
    val shown = calendars.count { it.id !in hiddenIds }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).imePadding()) {
        Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
        SettingsHeader("Calendars", onBack)
        Text(
            "$shown of ${calendars.size} shown",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        if (calendars.size > SearchThreshold) {
            Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 4.dp)) {
                SearchPill(query, { query = it }, "Search calendars")
            }
        }

        LazyColumn(
            Modifier.fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(
                start = 12.dp,
                end = 12.dp,
                bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (calendars.isEmpty()) {
                item(key = "empty") {
                    Text(
                        "No calendars on this phone yet. Add an account in system settings, or create one when you add your first event.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 28.dp, horizontal = 12.dp)
                    )
                }
            } else if (groups.isEmpty()) {
                item(key = "none") {
                    Text(
                        "No calendar matches “$query”",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 28.dp, horizontal = 16.dp)
                    )
                }
            }
            groups.forEach { (account, list) ->
                item(key = "account:$account") {
                    val ids = list.map { it.id }.toSet()
                    val allShown = ids.none { it in hiddenIds }
                    AccountHeader(
                        account = account,
                        shown = ids.count { it !in hiddenIds },
                        total = ids.size,
                        allShown = allShown
                    ) { update(if (allShown) hiddenIds + ids else hiddenIds - ids) }
                }
                items(list, key = { it.id }) { c ->
                    val isShown = c.id !in hiddenIds
                    SelectRow(
                        leading = { CalendarSwatch(Color(c.color), isShown) },
                        title = c.name,
                        subtitle = null,
                        selected = isShown
                    ) { update(if (isShown) hiddenIds + c.id else hiddenIds - c.id) }
                }
            }
        }
    }
}

/** Account name with its count, and a pill that shows or hides every calendar in it. */
@Composable
private fun AccountHeader(account: String, shown: Int, total: Int, allShown: Boolean, onToggleAll: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 22.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                account,
                style = MaterialTheme.typography.titleMediumEmphasized,
                color = cs.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text("$shown of $total shown", style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
        }
        Spacer(Modifier.width(12.dp))
        if (total > 1) {
            Box(
                Modifier
                    .height(40.dp)
                    .clip(CircleShape)
                    .background(cs.surfaceContainerHigh)
                    .luminousElasticClickable(shape = CircleShape, maxStretchPercent = .04f, onClick = onToggleAll)
                    .padding(horizontal = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (allShown) "Hide all" else "Show all",
                    style = MaterialTheme.typography.labelLargeEmphasized,
                    color = cs.onSurface
                )
            }
        }
    }
}

/** The calendar's own colour on a cookie; faded to a plain dot when hidden. */
@Composable
private fun CalendarSwatch(color: Color, shown: Boolean) {
    val tint by animateColorAsState(if (shown) color else color.copy(alpha = .35f), tween(220), label = "swatch")
    Box(
        Modifier
            .size(if (shown) 26.dp else 20.dp)
            .clip(if (shown) MaterialShapes.Cookie4Sided.toShape() else CircleShape)
            .background(tint)
    )
}
