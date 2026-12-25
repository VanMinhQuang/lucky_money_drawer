package quang.app.luckymoney.utils

import android.app.Activity
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.ActivityResult
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import quang.app.luckymoney.R

/**
 * Google Play In-App Update.
 *
 * - Priority >= [IMMEDIATE_PRIORITY] (set khi upload qua Play Developer API) → cập nhật bắt buộc (IMMEDIATE).
 * - Còn lại → FLEXIBLE: tải ngầm, xong thì [updateDownloaded] = true để UI hỏi khởi động lại.
 *
 * Phải khởi tạo trong `onCreate` (trước STARTED) vì dùng registerForActivityResult.
 * Chỉ hoạt động khi app được cài từ Google Play.
 */
class InAppUpdateManager(private val activity: ComponentActivity) : DefaultLifecycleObserver {

    private val appUpdateManager = AppUpdateManagerFactory.create(activity)

    /** Flexible update đã tải xong, chờ người dùng xác nhận cài đặt. */
    var updateDownloaded by mutableStateOf(false)
        private set

    private var immediateUpdateStarted = false

    private val installListener = InstallStateUpdatedListener { state ->
        when (state.installStatus()) {
            InstallStatus.DOWNLOADED -> updateDownloaded = true
            InstallStatus.FAILED -> showToast(activity.getString(R.string.update_failed))
            else -> Unit
        }
    }

    private val updateLauncher = activity.registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        when (result.resultCode) {
            Activity.RESULT_OK -> Unit
            Activity.RESULT_CANCELED -> Log.d(TAG, "User cancelled update")
            ActivityResult.RESULT_IN_APP_UPDATE_FAILED ->
                showToast(activity.getString(R.string.update_failed))
        }
    }

    init {
        activity.lifecycle.addObserver(this)
    }

    fun checkForUpdate() {
        appUpdateManager.appUpdateInfo
            .addOnSuccessListener { info ->
                if (info.updateAvailability() != UpdateAvailability.UPDATE_AVAILABLE) return@addOnSuccessListener
                val type = pickUpdateType(info) ?: return@addOnSuccessListener
                startUpdate(info, type)
            }
            .addOnFailureListener { Log.w(TAG, "checkForUpdate failed", it) }
    }

    fun completeUpdate() {
        updateDownloaded = false
        appUpdateManager.completeUpdate()
    }

    fun dismissDownloadedPrompt() {
        updateDownloaded = false
    }

    override fun onResume(owner: LifecycleOwner) {
        appUpdateManager.appUpdateInfo.addOnSuccessListener { info ->
            // Flexible: tải xong khi app đang ở background.
            if (info.installStatus() == InstallStatus.DOWNLOADED) {
                updateDownloaded = true
            }
            // Immediate: người dùng thoát giữa chừng → tiếp tục màn hình cập nhật.
            if (immediateUpdateStarted &&
                info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
            ) {
                startUpdate(info, AppUpdateType.IMMEDIATE)
            }
        }
    }

    override fun onDestroy(owner: LifecycleOwner) {
        appUpdateManager.unregisterListener(installListener)
    }

    private fun pickUpdateType(info: AppUpdateInfo): Int? = when {
        info.updatePriority() >= IMMEDIATE_PRIORITY &&
            info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) -> AppUpdateType.IMMEDIATE
        info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) -> AppUpdateType.FLEXIBLE
        else -> null
    }

    private fun startUpdate(info: AppUpdateInfo, type: Int) {
        if (type == AppUpdateType.FLEXIBLE) {
            appUpdateManager.registerListener(installListener)
        } else {
            immediateUpdateStarted = true
        }
        appUpdateManager.startUpdateFlowForResult(
            info,
            updateLauncher,
            AppUpdateOptions.newBuilder(type).build()
        )
    }

    private companion object {
        const val TAG = "InAppUpdate"
        const val IMMEDIATE_PRIORITY = 4
    }
}
