package quang.app.luckymoney.ui.screens.shuffle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import quang.app.luckymoney.ui.components.envelope.CardsGeo
import quang.app.luckymoney.utils.TET_WISHES
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds


@HiltViewModel
class ShuffleViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(ShuffleUiState())
    val uiState: StateFlow<ShuffleUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch { runShuffleOnce() }
    }

    private suspend fun runShuffleOnce() {
        delay(600.milliseconds)

        // ---- giai đoạn 1: tung/xào rải rác ----
        _uiState.update {
            it.copy(phase = ShufflePhase.SCATTERING, shuffleCycle = it.shuffleCycle + 1, hintText = "Đang xáo phong bao...")
        }
        delay(CardsGeo.ScatterDurationMs.toLong().milliseconds)

        // ---- giai đoạn 2: xếp lại thành hình quạt ----
        _uiState.update { it.copy(phase = ShufflePhase.FANNING, hintText = "Sắp xong rồi...") }
        delay(CardsGeo.FanDurationMs.toLong().milliseconds)

        // ---- giữ hình quạt một chút cho đẹp mắt trước khi điều hướng ----
        _uiState.update { it.copy(hintText = "Mời cả nhà chọn lì xì!") }
        delay(CardsGeo.SettleHoldMs.milliseconds)

        _uiState.update { it.copy(phase = ShufflePhase.SETTLED) }
    }
}
