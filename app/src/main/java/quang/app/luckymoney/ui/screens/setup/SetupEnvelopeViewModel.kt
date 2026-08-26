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


    fun onAmountInput(amount: String){
        if(_uiState.value.phase != EnvelopeCyclePhase.READY){
            return
        }
        val value = amount.filter { it.isDigit() }.trimStart('0')
        _uiState.update {
            it.copy(
               rawDigits = value
            )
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


    fun onBagTap() {
        if (_uiState.value.finishing) return
        _uiState.update { it.copy(sheetVisible = true) }
    }

    fun onSheetClose() {
        _uiState.update { it.copy(sheetVisible = false) }
    }


    fun onFinishTap() {
        if (_uiState.value.envelopes.isEmpty()) {
            showToast("Hãy thêm ít nhất 1 phong bao trước nhé")
            _uiState.update { it.copy(finishShakeTrigger = it.finishShakeTrigger + 1) }
            return
        }
        _uiState.update { it.copy(sheetVisible = false, finishing = true) }
    }


    fun onBagFlipAnimDone() {
        _uiState.update { it.copy(settled = true) }
        repository.setEnvelopes(_uiState.value.envelopes)
    }

    fun onHandOutTap() {
        showToast("Chúc mừng năm mới! 🎉")
    }

    fun resetData() {
        _uiState.value = SetupEnvelopeState()
        viewModelScope.launch {
            delay(500.milliseconds)
            _uiState.update { it.copy(phase = EnvelopeCyclePhase.OPENING) }
        }
    }
}
