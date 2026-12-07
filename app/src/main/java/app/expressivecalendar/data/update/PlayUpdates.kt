package app.expressivecalendar.data.update

import android.content.Context
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.google.android.play.core.ktx.requestAppUpdateInfo
import com.google.android.play.core.ktx.requestCompleteUpdate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface UpdateState {
    /** Not checked yet. */
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object UpToDate : UpdateState

    /** A newer version is on Google Play. */
    data object Available : UpdateState

    /** Play is downloading it in the background; [progress] is 0..1, or null before the size is known. */
    data class Downloading(val progress: Float?) : UpdateState

    /** Downloaded; a restart installs it. */
    data object Downloaded : UpdateState

    /** Play couldn't be asked: no Play Store, or this copy wasn't installed from Play (debug, sideload). */
    data object Failed : UpdateState
}

/**
 * Google Play in-app updates, flexible flow: the user keeps using the app while Play downloads,
 * then a restart installs. Everything goes through the Play Store app; nothing is fetched by us.
 */
class PlayUpdates(context: Context) {
    private val manager = AppUpdateManagerFactory.create(context.applicationContext)

    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state: StateFlow<UpdateState> = _state.asStateFlow()

    private val listener = InstallStateUpdatedListener { s ->
        when (s.installStatus()) {
            InstallStatus.PENDING, InstallStatus.DOWNLOADING -> {
                val total = s.totalBytesToDownload()
                _state.value = UpdateState.Downloading(if (total > 0) s.bytesDownloaded().toFloat() / total else null)
            }

            InstallStatus.DOWNLOADED -> _state.value = UpdateState.Downloaded

            InstallStatus.INSTALLED -> _state.value = UpdateState.UpToDate

            // Cancelled or failed: the update is still there to take later.
            InstallStatus.CANCELED, InstallStatus.FAILED -> _state.value = UpdateState.Available

            else -> Unit
        }
    }

    init {
        manager.registerListener(listener)
    }

    /**
     * Asks Play whether a newer version exists. An automatic check stays quiet when Play can't be
     * reached (normal on phones without Play); a manual one reports it.
     */
    suspend fun check(manual: Boolean) {
        val current = _state.value
        if (current == UpdateState.Checking || current is UpdateState.Downloading || current == UpdateState.Downloaded) return
        _state.value = UpdateState.Checking
        _state.value = runCatching { manager.requestAppUpdateInfo() }.fold(
            onSuccess = { i ->
                when {
                    // Finished downloading while the app was closed.
                    i.installStatus() == InstallStatus.DOWNLOADED -> UpdateState.Downloaded

                    i.installStatus() == InstallStatus.DOWNLOADING -> UpdateState.Downloading(null)

                    i.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                        i.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) -> UpdateState.Available

                    else -> UpdateState.UpToDate
                }
            },
            onFailure = { if (manual) UpdateState.Failed else current }
        )
    }

    /**
     * Shows Play's update prompt; on accept, the download starts and [state] follows it. Info is
     * fetched fresh each time because Play only lets one [AppUpdateInfo] start one flow.
     */
    suspend fun start(launcher: ActivityResultLauncher<IntentSenderRequest>) {
        runCatching {
            val i = manager.requestAppUpdateInfo()
            manager.startUpdateFlowForResult(i, launcher, AppUpdateOptions.defaultOptions(AppUpdateType.FLEXIBLE))
        }.onFailure { _state.value = UpdateState.Failed }
    }

    /** Installs the downloaded update; Play restarts the app. */
    suspend fun restart() {
        runCatching { manager.requestCompleteUpdate() }
    }

    fun close() = manager.unregisterListener(listener)
}
