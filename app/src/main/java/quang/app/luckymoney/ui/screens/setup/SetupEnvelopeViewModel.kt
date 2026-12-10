package quang.app.luckymoney.ui.screens.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import quang.app.luckymoney.data.models.StuffedEnvelope
import quang.app.luckymoney.utils.MoneyUtils
import quang.app.luckymoney.utils.showToast
import quang.app.luckymoney.data.repository.AppRepository
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds


@HiltViewModel
class SetupEnvelopeViewModel @Inject constructor(
    private val repository: AppRepository
) : ViewModel(){
    private val _uiState = MutableStateFlow(SetupEnvelopeState())
    val uiState: StateFlow<SetupEnvelopeState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            delay(500.milliseconds)
            _uiState.update { it.copy(phase = EnvelopeCyclePhase.OPENING) }
        }
    }


    private var lastLimitToastNanos = 0L

    fun onAmountInput(amount: String){
        if(_uiState.value.phase != EnvelopeCyclePhase.READY){
            return
        }
        val digits = MoneyUtils.normalizeAmountDigits(amount)
        if (digits == null) {
            onAmountOverLimit()
            return
        }
        _uiState.update { it.copy(rawDigits = digits) }
    }

    /** Giữ nguyên số cũ, rung tờ tiền và báo giới hạn (toast có cooldown để giữ phím không bị spam). */
    private fun onAmountOverLimit() {
        _uiState.update { it.copy(amountLimitTrigger = it.amountLimitTrigger + 1) }
        val now = System.nanoTime()
        if (lastLimitToastNanos == 0L || now - lastLimitToastNanos >= LIMIT_TOAST_COOLDOWN_NANOS) {
            lastLimitToastNanos = now
            showToast("Mỗi phong bao tối đa ${MoneyUtils.groupThousands(MoneyUtils.MAX_ENVELOPE_AMOUNT.toString())} ₫")
        }
    }

    fun onCloseDone(){
        _uiState.update { it.copy(phase = EnvelopeCyclePhase.FLYING) }
    }
    fun onEnvelopeCaughtByBag() {
        _uiState.update {
            it.copy(bagCatchTrigger = it.bagCatchTrigger + 1, badgePopTrigger = it.badgePopTrigger + 1)
        }
    }

    fun onFlyAnimDone() {
        _uiState.update { it.copy(rawDigits = "", phase = EnvelopeCyclePhase.SLIDING_IN) }
    }
    fun onSlideInAnimDone() {
        _uiState.update {
            it.copy(hintText = "Nhập số tiền cho phong bao lì xì", phase = EnvelopeCyclePhase.OPENING)
        }
    }

    fun onOpenAnimDone() {
        _uiState.update { it.copy(phase = EnvelopeCyclePhase.READY) }
    }


    fun onConfirm() {
        val current = _uiState.value
        if (!current.canConfirm) {
            if (current.phase == EnvelopeCyclePhase.READY) showToast("Hãy nhập số tiền lớn hơn 0 ₫ nhé")
            return
        }
        val amount = current.amountValue

        _uiState.update {
            it.copy(
                envelopes = it.envelopes + StuffedEnvelope(amount),
                hintText = "Đang cất lộc vào phong bao...",
                phase = EnvelopeCyclePhase.CLOSING
            )
        }
    }


    fun onBagTap() {
        if (_uiState.value.finishing) return
        _uiState.update { it.copy(sheetVisible = true) }
    }

    fun onSheetClose() {
        _uiState.update { it.copy(sheetVisible = false) }
    }


    fun onFinishTap() {
        val current = _uiState.value
        // Số đang gõ dở mà hợp lệ thì tính luôn là 1 phong bao, khỏi bắt người dùng bấm "Xác nhận" trước.
        val envelopes = if (current.canConfirm) current.envelopes + StuffedEnvelope(current.amountValue) else current.envelopes
        if (envelopes.isEmpty()) {
            showToast("Hãy thêm ít nhất 1 phong bao trước nhé")
            _uiState.update { it.copy(finishShakeTrigger = it.finishShakeTrigger + 1) }
            return
        }
        _uiState.update { it.copy(envelopes = envelopes, rawDigits = "", sheetVisible = false, finishing = true) }
    }


    fun onBagFlipAnimDone() {
        _uiState.update { it.copy(settled = true) }
        repository.setEnvelopes(_uiState.value.envelopes)
    }

    fun onHandOutTap() {
        showToast("Chúc mừng năm mới! 🎉")
    }

    fun resetData() {
        lastLimitToastNanos = 0L
        _uiState.value = SetupEnvelopeState()
        viewModelScope.launch {
            delay(500.milliseconds)
            _uiState.update { it.copy(phase = EnvelopeCyclePhase.OPENING) }
        }
    }
}

private const val LIMIT_TOAST_COOLDOWN_NANOS = 2_500_000_000L // > thời gian hiển thị toast (2.2s)
