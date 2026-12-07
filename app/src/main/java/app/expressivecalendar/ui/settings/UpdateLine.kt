package app.expressivecalendar.ui.settings

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.expressivecalendar.BuildConfig
import app.expressivecalendar.data.update.UpdateState
import app.expressivecalendar.ui.designsystem.luminousElasticClickable

/**
 * Settings → About → Updates, through Google Play. Tap to check; when Play has a newer version,
 * tap to download it in the background (Play's own prompt), then tap again to restart into it.
 */
@Composable
internal fun UpdateLine(state: UpdateState, onCheck: () -> Unit, onStart: () -> Unit, onRestart: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val ready = state == UpdateState.Available || state == UpdateState.Downloaded
    // The badge springs up when an update appears, so the change is noticed.
    val pop by animateFloatAsState(if (ready) 1.12f else 1f, spring(dampingRatio = .4f, stiffness = 400f), label = "updatePop")

    Row(
        Modifier
            .fillMaxWidth()
            .luminousElasticClickable(
                enabled = state != UpdateState.Checking && state !is UpdateState.Downloading,
                shape = SettingsRowShape,
                maxStretchPercent = .015f,
                maxTranslateDp = 1.dp
            ) {
                when (state) {
                    UpdateState.Available -> onStart()
                    UpdateState.Downloaded -> onRestart()
                    else -> onCheck()
                }
            }
            .semantics(mergeDescendants = true) { role = Role.Button }
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(40.dp)
                .graphicsLayer {
                    scaleX = pop
                    scaleY = pop
                }
                .clip(MaterialShapes.SoftBurst.toShape())
                .background(if (ready) cs.primary else cs.surfaceContainerHigh),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                when (state) {
                    UpdateState.Available, is UpdateState.Downloading -> Icons.Rounded.Download
                    UpdateState.Downloaded -> Icons.Rounded.RestartAlt
                    UpdateState.UpToDate -> Icons.Rounded.Check
                    UpdateState.Failed -> Icons.Rounded.ErrorOutline
                    else -> Icons.Rounded.SystemUpdate
                },
                null,
                Modifier.size(20.dp),
                tint = if (ready) cs.onPrimary else cs.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                when (state) {
                    UpdateState.Available -> "Update available"
                    UpdateState.Downloaded -> "Update ready"
                    else -> "Updates"
                },
                style = if (ready) MaterialTheme.typography.titleMediumEmphasized else MaterialTheme.typography.titleMedium,
                color = if (ready) cs.primary else cs.onSurface
            )
            Text(
                when (state) {
                    UpdateState.Available -> "A new version is on Google Play · tap to update"
                    is UpdateState.Downloading -> state.progress?.let { "Downloading · ${(it * 100).toInt()}%" } ?: "Downloading…"
                    UpdateState.Downloaded -> "Tap to restart and install"
                    UpdateState.Checking -> "Checking Google Play…"
                    UpdateState.UpToDate -> "You're on the latest version (${BuildConfig.VERSION_NAME})"
                    UpdateState.Failed -> "Couldn't check Google Play · tap to try again"
                    UpdateState.Idle -> "Version ${BuildConfig.VERSION_NAME} · tap to check"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = if (state == UpdateState.Failed) cs.error else cs.onSurfaceVariant
            )
        }
        when (state) {
            UpdateState.Checking, is UpdateState.Downloading -> {
                Spacer(Modifier.width(12.dp))
                LoadingIndicator(Modifier.size(32.dp))
            }

            UpdateState.Available, UpdateState.Downloaded -> {
                Spacer(Modifier.width(12.dp))
                Box(
                    Modifier.height(36.dp).clip(CircleShape).background(cs.primaryContainer).padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (state == UpdateState.Downloaded) "Restart" else "Update",
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = cs.onPrimaryContainer
                    )
                }
            }

            else -> Unit
        }
    }
}
