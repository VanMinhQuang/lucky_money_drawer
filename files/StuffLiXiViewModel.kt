/**
 * ViewModel cho màn "Chuẩn bị lì xì" (ngược với màn rút lộc).
 *
 * Chỉ giữ MỘT nguồn sự thật duy nhất: [uiState] (StateFlow<StuffLiXiUiState>).
 * Mọi hàm public đều là "sự kiện" (onXxx) và chỉ làm một việc: phát ra state
 * mới bằng `_uiState.update { it.copy(...) }`. Không có state nào nằm rải
 * rác ở property riêng lẻ nữa — xem StuffLiXiUiState.kt để biết toàn bộ
 * cấu trúc dữ liệu.
 *
 * Thiết kế theo state machine [EnvelopeCyclePhase] — mỗi lần confirm sẽ đi
 * qua đúng 5 bước rồi lặp lại: CLOSING -> FLYING -> SLIDING_IN -> OPENING -> READY.
 * ViewModel chỉ biết "đang ở bước nào", KHÔNG biết animation cụ thể trông ra sao —
 * phần đó do Composable (StuffLiXiScreen) đảm nhiệm vì nó cần đo vị trí pixel
 * thật trên màn hình (vị trí túi tiền, kích thước card...) để tính toán bay/trượt,
 * thứ mà ViewModel không có quyền truy cập.
 *
 * GRADLE: implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.0")
 */

package com.example.lixitet.stuff

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StuffLiXiViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(StuffLiXiUiState())
    val uiState: StateFlow<StuffLiXiUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            delay(500)
            _uiState.update { it.copy(phase = EnvelopeCyclePhase.OPENING) }
        }
    }

    // ---------------- amount input ----------------
    fun onAmountInput(newText: String) {
        if (_uiState.value.phase != EnvelopeCyclePhase.READY) return
        val digits = newText.filter { it.isDigit() }.trimStart('0')
        _uiState.update { it.copy(rawDigits = digits) }
    }

    // ---------------- confirm ----------------
    fun onConfirm() {
        val current = _uiState.value
        if (current.phase != EnvelopeCyclePhase.READY) return
        val amount = current.amountValue
        if (amount <= 0) return

        _uiState.update {
            it.copy(
                envelopes = it.envelopes + StuffedEnvelope(amount),
                hintText = "Đang cất lộc vào phong bao...",
                phase = EnvelopeCyclePhase.CLOSING
            )
        }
    }

    /** Gọi bởi Screen khi animation đóng nắp/thu tiền đã xong. */
    fun onCloseAnimDone() {
        _uiState.update { it.copy(phase = EnvelopeCyclePhase.FLYING) }
    }

    /** Gọi bởi Screen giữa lúc bay, đúng thời điểm phong bao "chạm" vào túi. */
    fun onEnvelopeCaughtByBag() {
        _uiState.update {
            it.copy(bagCatchTrigger = it.bagCatchTrigger + 1, badgePopTrigger = it.badgePopTrigger + 1)
        }
    }

    /** Gọi bởi Screen khi animation bay-vào-túi đã xong -> dọn input, chuyển sang trượt phong bao mới vào. */
    fun onFlyAnimDone() {
        _uiState.update { it.copy(rawDigits = "", phase = EnvelopeCyclePhase.SLIDING_IN) }
    }

    /** Gọi bởi Screen khi phong bao mới đã trượt vào xong -> tự mở lại. */
    fun onSlideInAnimDone() {
        _uiState.update {
            it.copy(hintText = "Nhập số tiền cho phong bao lì xì", phase = EnvelopeCyclePhase.OPENING)
        }
    }

    /** Gọi bởi Screen khi animation mở nắp + tiền trồi ra đã xong -> sẵn sàng cho người dùng nhập. */
    fun onOpenAnimDone() {
        _uiState.update { it.copy(phase = EnvelopeCyclePhase.READY) }
    }

    // ---------------- bag list sheet ----------------
    fun onBagTap() {
        if (_uiState.value.finishing) return
        _uiState.update { it.copy(sheetVisible = true) }
    }

    fun onSheetClose() {
        _uiState.update { it.copy(sheetVisible = false) }
    }

    // ---------------- finish flow ----------------
    fun onFinishTap() {
        if (_uiState.value.envelopes.isEmpty()) {
            showToast("Hãy thêm ít nhất 1 phong bao trước nhé")
            _uiState.update { it.copy(finishShakeTrigger = it.finishShakeTrigger + 1) }
            return
        }
        _uiState.update { it.copy(sheetVisible = false, finishing = true) }
    }

    /** Gọi bởi Screen khi túi tiền đã bay/phóng to xong vào giữa màn hình. */
    fun onBagFlipAnimDone() {
        _uiState.update { it.copy(settled = true) }
    }

    fun onHandOutTap() {
        showToast("Chúc mừng năm mới! 🎉")
    }

    private fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message, toastVisible = true) }
        viewModelScope.launch {
            delay(1800)
            _uiState.update { it.copy(toastVisible = false) }
        }
    }
}
