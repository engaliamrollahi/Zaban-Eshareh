package com.example.data

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.example.BuildConfig
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallException
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallErrorCode
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val TAG = "PlayInAppUpdateManager"

sealed interface PlayUpdateUiState {
    data object Idle : PlayUpdateUiState
    data object Checking : PlayUpdateUiState
    data class UpToDate(val currentVersionName: String, val currentVersionCode: Int) : PlayUpdateUiState
    data class Available(
        val availableVersionCode: Int,
        val updatePriority: Int,
        val clientStalenessDays: Int?,
        val flexibleAllowed: Boolean,
        val immediateAllowed: Boolean,
    ) : PlayUpdateUiState
    data class Downloading(
        val bytesDownloaded: Long,
        val totalBytesToDownload: Long,
    ) : PlayUpdateUiState {
        val progressFraction: Float
            get() = if (totalBytesToDownload > 0L) {
                (bytesDownloaded.toFloat() / totalBytesToDownload.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
    }
    data object Downloaded : PlayUpdateUiState
    data object Installed : PlayUpdateUiState
    data class Unavailable(val reasonFa: String) : PlayUpdateUiState
    data class Error(val messageFa: String) : PlayUpdateUiState
}

/**
 * Manages lightweight differential Google Play In-App Updates (`AppUpdateType.FLEXIBLE` by default,
 * with `AppUpdateType.IMMEDIATE` for high-priority critical updates).
 *
 * Uses Google Play App Bundle split & delta patching under the hood so end users only download
 * the small changed portions of the APK without leaving the app.
 */
class PlayInAppUpdateManager(context: Context) {

    private val appUpdateManager: AppUpdateManager? = runCatching {
        AppUpdateManagerFactory.create(context.applicationContext)
    }.onFailure {
        Log.w(TAG, "Failed to initialize AppUpdateManager", it)
    }.getOrNull()

    private val _state = MutableStateFlow<PlayUpdateUiState>(PlayUpdateUiState.Idle)
    val state: StateFlow<PlayUpdateUiState> = _state.asStateFlow()

    @Volatile
    private var cachedUpdateInfo: AppUpdateInfo? = null
    private var listenerRegistered = false

    private val installStateListener = InstallStateUpdatedListener { installState ->
        when (installState.installStatus()) {
            InstallStatus.DOWNLOADING -> {
                _state.value = PlayUpdateUiState.Downloading(
                    bytesDownloaded = installState.bytesDownloaded(),
                    totalBytesToDownload = installState.totalBytesToDownload(),
                )
            }
            InstallStatus.DOWNLOADED -> {
                _state.value = PlayUpdateUiState.Downloaded
            }
            InstallStatus.INSTALLED -> {
                cachedUpdateInfo = null
                _state.value = PlayUpdateUiState.Installed
            }
            InstallStatus.CANCELED -> {
                _state.value = PlayUpdateUiState.Idle
            }
            InstallStatus.FAILED -> {
                val code = installState.installErrorCode()
                _state.value = PlayUpdateUiState.Error(
                    messageFa = "دانلود یا نصب آپدیت متوقف شد (کد $code)."
                )
            }
            InstallStatus.INSTALLING -> {
                _state.value = PlayUpdateUiState.Downloading(
                    bytesDownloaded = 1L,
                    totalBytesToDownload = 1L,
                )
            }
            else -> Unit
        }
    }

    init {
        registerListenerIfNeeded()
    }

    private fun registerListenerIfNeeded() {
        val manager = appUpdateManager ?: return
        if (!listenerRegistered) {
            runCatching {
                manager.registerListener(installStateListener)
                listenerRegistered = true
            }.onFailure {
                Log.w(TAG, "Could not register InstallStateUpdatedListener", it)
            }
        }
    }

    /**
     * Checks Google Play for an available update. When [silent] is true (e.g. automatic startup check),
     * unavailability or non-Play install errors leave UI quiet unless an update is actually found.
     */
    fun checkForUpdate(silent: Boolean = false) {
        val manager = appUpdateManager
        if (manager == null) {
            if (!silent) {
                _state.value = PlayUpdateUiState.Unavailable(
                    "سرویس آپدیت گوگل پلی روی این دستگاه در دسترس نیست."
                )
            }
            return
        }

        if (!silent) {
            _state.value = PlayUpdateUiState.Checking
        }

        manager.appUpdateInfo
            .addOnSuccessListener { info ->
                cachedUpdateInfo = info
                when {
                    info.installStatus() == InstallStatus.DOWNLOADED -> {
                        _state.value = PlayUpdateUiState.Downloaded
                    }
                    info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE -> {
                        val flexible = info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
                        val immediate = info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
                        if (flexible || immediate) {
                            _state.value = PlayUpdateUiState.Available(
                                availableVersionCode = info.availableVersionCode(),
                                updatePriority = info.updatePriority(),
                                clientStalenessDays = info.clientVersionStalenessDays(),
                                flexibleAllowed = flexible,
                                immediateAllowed = immediate,
                            )
                        } else if (!silent) {
                            _state.value = PlayUpdateUiState.Unavailable(
                                "نسخه جدید شناسایی شد، اما فعلاً امکان آپدیت درون‌برنامه‌ای فعال نیست."
                            )
                        }
                    }
                    info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> {
                        // Track active in-progress update without losing state
                        _state.value = PlayUpdateUiState.Downloading(
                            bytesDownloaded = 0L,
                            totalBytesToDownload = 0L,
                        )
                    }
                    else -> {
                        if (!silent) {
                            _state.value = PlayUpdateUiState.UpToDate(
                                currentVersionName = BuildConfig.VERSION_NAME,
                                currentVersionCode = BuildConfig.VERSION_CODE,
                            )
                        }
                    }
                }
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Play appUpdateInfo check failed", e)
                if (silent) return@addOnFailureListener

                val installEx = e as? InstallException
                _state.value = when (installEx?.errorCode) {
                    InstallErrorCode.ERROR_APP_NOT_OWNED,
                    InstallErrorCode.ERROR_API_NOT_AVAILABLE,
                    InstallErrorCode.ERROR_PLAY_STORE_NOT_FOUND,
                    -> PlayUpdateUiState.Unavailable(
                        "آپدیت کم‌حجم فقط برای نسخه‌های نصب‌شده از Google Play فعال می‌شود. پس از انتشار در گوگل پلی، تغییرات کوچک به‌صورت خودکار و کم‌حجم دریافت خواهند شد."
                    )
                    InstallErrorCode.ERROR_INSTALL_NOT_ALLOWED -> PlayUpdateUiState.Unavailable(
                        "در وضعیت فعلی دستگاه (مثلاً شارژ بسیار کم یا نبود حافظه) امکان نصب آپدیت نیست."
                    )
                    else -> PlayUpdateUiState.Error(
                        e.localizedMessage?.takeIf { it.isNotBlank() }?.let {
                            "خطا در بررسی آپدیت گوگل پلی: $it"
                        } ?: "امکان ارتباط با سرویس آپدیت گوگل پلی در حال حاضر وجود ندارد."
                    )
                }
            }
    }

    /**
     * Re-checks state on Activity resume so finished flexible downloads prompt installation immediately
     * and interrupted immediate updates resume seamlessly.
     */
    fun checkOnResume(launcher: ActivityResultLauncher<IntentSenderRequest>) {
        val manager = appUpdateManager ?: return
        manager.appUpdateInfo.addOnSuccessListener { info ->
            cachedUpdateInfo = info
            if (info.installStatus() == InstallStatus.DOWNLOADED) {
                _state.value = PlayUpdateUiState.Downloaded
            } else if (info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS &&
                info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
            ) {
                startUpdateFlow(info, AppUpdateType.IMMEDIATE, launcher)
            }
        }
    }

    /**
     * Starts the lightweight Google Play in-app update flow.
     * Prefers [AppUpdateType.FLEXIBLE] (background delta download) unless update priority is critical (>= 4).
     */
    fun startUpdate(launcher: ActivityResultLauncher<IntentSenderRequest>) {
        val info = cachedUpdateInfo
        if (info == null) {
            checkForUpdate(silent = false)
            return
        }

        val preferImmediate = info.updatePriority() >= 4 && info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
        val updateType = when {
            preferImmediate -> AppUpdateType.IMMEDIATE
            info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) -> AppUpdateType.FLEXIBLE
            info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) -> AppUpdateType.IMMEDIATE
            else -> {
                _state.value = PlayUpdateUiState.Unavailable("روش آپدیت درون‌برنامه‌ای برای این نسخه در دسترس نیست.")
                return
            }
        }
        startUpdateFlow(info, updateType, launcher)
    }

    private fun startUpdateFlow(
        info: AppUpdateInfo,
        updateType: Int,
        launcher: ActivityResultLauncher<IntentSenderRequest>,
    ) {
        val manager = appUpdateManager ?: return
        val options = AppUpdateOptions.newBuilder(updateType).build()
        runCatching {
            val started = manager.startUpdateFlowForResult(info, launcher, options)
            if (!started) {
                _state.value = PlayUpdateUiState.Error("امکان شروع فرآیند آپدیت گوگل پلی وجود ندارد.")
            }
        }.onFailure { e ->
            Log.e(TAG, "startUpdateFlowForResult failed", e)
            _state.value = PlayUpdateUiState.Error("خطا در باز کردن صفحه آپدیت گوگل پلی.")
        }
    }

    fun onUpdateResult(resultCode: Int) {
        when (resultCode) {
            Activity.RESULT_OK -> Unit // Progress updates arrive via InstallStateUpdatedListener
            Activity.RESULT_CANCELED -> {
                // Keep state calm when user dismisses optional flexible update dialog
                if (_state.value !is PlayUpdateUiState.Downloaded) {
                    _state.value = PlayUpdateUiState.Idle
                }
            }
            else -> {
                _state.value = PlayUpdateUiState.Error("فرآیند آپدیت با موفقیت تکمیل نشد.")
            }
        }
    }

    /**
     * Installs a previously downloaded lightweight flexible update and restarts the app cleanly.
     */
    fun completeUpdate() {
        val manager = appUpdateManager ?: return
        manager.completeUpdate()
            .addOnFailureListener { e ->
                Log.e(TAG, "completeUpdate failed", e)
                _state.value = PlayUpdateUiState.Error("نصب نسخه دانلودشده با خطا مواجه شد.")
            }
    }

    fun dismissBanner() {
        if (_state.value is PlayUpdateUiState.Error ||
            _state.value is PlayUpdateUiState.UpToDate ||
            _state.value is PlayUpdateUiState.Unavailable
        ) {
            _state.value = PlayUpdateUiState.Idle
        }
    }

    fun release() {
        if (listenerRegistered) {
            runCatching { appUpdateManager?.unregisterListener(installStateListener) }
            listenerRegistered = false
        }
    }
}

fun formatBytesFa(bytes: Long): String {
    return when {
        bytes <= 0L -> "۰ کیلوبایت"
        bytes < 1024L * 1024L -> "${(bytes / 1024L).coerceAtLeast(1L)} کیلوبایت"
        else -> {
            val mb = bytes / (1024.0 * 1024.0)
            String.format(java.util.Locale.US, "%.1f مگابایت", mb)
        }
    }
}
