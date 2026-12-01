package app.expressivecalendar.ui.settings

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import app.expressivecalendar.R
import app.expressivecalendar.widget.AgendaWidgetProvider
import app.expressivecalendar.widget.MonthWidgetProvider
import app.expressivecalendar.widget.UpNextWidgetProvider
import app.expressivecalendar.widget.WeekWidgetProvider

/** One home-screen widget the app offers. */
private class WidgetOffer(
    val provider: Class<out AppWidgetProvider>,
    val name: String,
    val size: String,
    val description: String,
    @DrawableRes val preview: Int
)

private val OFFERS = listOf(
    WidgetOffer(
        UpNextWidgetProvider::class.java,
        "Up next",
        "2 × 2",
        "Today's date and your next few events. Tap to open the next one.",
        R.drawable.preview_up
    ),
    WidgetOffer(
        WeekWidgetProvider::class.java,
        "Week",
        "4 × 2",
        "This week as day pills with event dots, and today's events underneath. Tap a day to open it.",
        R.drawable.preview_week
    ),
    WidgetOffer(
        AgendaWidgetProvider::class.java,
        "Agenda",
        "4 × 3",
        "A scrolling list of the next two weeks, grouped by day. Tap any event to open it.",
        R.drawable.preview_agenda
    ),
    WidgetOffer(
        MonthWidgetProvider::class.java,
        "Month",
        "4 × 2",
        "This month at a glance, with holidays and a dot on every day that has events.",
        R.drawable.preview_month
    )
)

private fun placedCount(ctx: Context, provider: Class<*>): Int =
    AppWidgetManager.getInstance(ctx).getAppWidgetIds(ComponentName(ctx, provider)).size

/**
 * Every home-screen widget the app has, with a live-looking preview and a one-tap "Add to home
 * screen" that asks the launcher to place it (no hunting through the launcher's widget list).
 */
@Composable
fun WidgetsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val manager = remember { AppWidgetManager.getInstance(context) }
    val canPin = remember { manager.isRequestPinAppWidgetSupported }

    // The launcher's "Add" confirmation pauses us; recount placed widgets whenever we come back.
    var refresh by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refresh++ }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
        Row(
            Modifier.fillMaxWidth().padding(start = 24.dp, end = 12.dp, top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Widgets",
                style = MaterialTheme.typography.displaySmallEmphasized,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onBack) {
                Icon(Icons.Rounded.Check, "Done", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                if (canPin) {
                    "Put your calendar on the home screen. They follow your wallpaper colours and dark mode."
                } else {
                    "Long-press an empty spot on your home screen, choose Widgets, then find Calendar."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp, start = 4.dp, end = 4.dp)
            )
            OFFERS.forEachIndexed { i, offer ->
                val placed = remember(refresh) { placedCount(context, offer.provider) }
                WidgetCard(
                    offer = offer,
                    index = i,
                    placed = placed,
                    canPin = canPin,
                    onAdd = { manager.requestPinAppWidget(ComponentName(context, offer.provider), null, null) }
                )
            }
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun WidgetCard(offer: WidgetOffer, index: Int, placed: Int, canPin: Boolean, onAdd: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    // Cards drift up into place one after another.
    val rise = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(60L * index)
        rise.animateTo(1f, spring(dampingRatio = .7f, stiffness = 260f))
    }
    Column(
        Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = rise.value
                translationY = (1 - rise.value) * 60f
            }
            .clip(RoundedCornerShape(32.dp))
            .background(cs.surfaceContainer)
            .padding(14.dp)
    ) {
        // The preview sits on a tinted stage, like a tiny home screen.
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(cs.primaryContainer.copy(alpha = .55f))
                .padding(18.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painterResource(offer.preview),
                contentDescription = "${offer.name} widget preview",
                contentScale = ContentScale.Fit,
                modifier = Modifier.heightIn(max = 240.dp)
            )
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(offer.name, style = MaterialTheme.typography.titleLargeEmphasized, color = cs.onSurface)
            Spacer(Modifier.width(10.dp))
            Tag(offer.size, cs.surfaceContainerHighest, cs.onSurfaceVariant)
            Spacer(Modifier.weight(1f))
            AnimatedVisibility(placed > 0, enter = scaleIn(spring(dampingRatio = .5f)) + fadeIn()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(22.dp).clip(MaterialShapes.Cookie4Sided.toShape()).background(cs.tertiary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Check, null, Modifier.size(14.dp), tint = cs.onTertiary)
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        // No count: launchers can leave stale IDs from abandoned adds, so only "yes/no" is reliable.
                        "On home screen",
                        style = MaterialTheme.typography.labelLarge,
                        color = cs.tertiary
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            offer.description,
            style = MaterialTheme.typography.bodyMedium,
            color = cs.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 6.dp)
        )
        Spacer(Modifier.height(14.dp))
        if (canPin) {
            PillButton(
                text = if (placed > 0) "Add another" else "Add to home screen",
                icon = Icons.Rounded.Add,
                primary = placed == 0,
                enabled = true,
                onClick = onAdd
            )
        } else {
            Row(Modifier.padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.TouchApp, null, Modifier.size(18.dp), tint = cs.primary)
                Spacer(Modifier.width(8.dp))
                Text(
                    "Long-press your home screen → Widgets → Calendar",
                    style = MaterialTheme.typography.labelLarge,
                    color = cs.primary
                )
            }
        }
    }
}

@Composable
private fun Tag(text: String, bg: androidx.compose.ui.graphics.Color, fg: androidx.compose.ui.graphics.Color) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = fg,
        modifier = Modifier.clip(CircleShape).background(bg).padding(horizontal = 10.dp, vertical = 4.dp)
    )
}
