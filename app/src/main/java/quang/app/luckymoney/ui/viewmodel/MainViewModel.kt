package quang.app.luckymoney.ui.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import quang.app.luckymoney.ui.screens.setup.StuffedEnvelope

data class AppState(
    val envelopeCount: Int = 0,
    val envelopeAmounts: List<Long> = emptyList(),
    val currentSetupIndex: Int = 0,
    val shuffledAmounts: List<Long> = emptyList(),
    val openedIndices: Set<Int> = emptySet(),
    val fullyRevealedIndices: Set<Int> = emptySet(),

    val envelopes: List<StuffedEnvelope> = emptyList()
)

@HiltViewModel
class MainViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(AppState())
    val uiState: StateFlow<AppState> = _uiState.asStateFlow()



    fun setEnvelopes(envelopes: List<StuffedEnvelope>) {
        _uiState.update { state ->
            state.copy(
                envelopes = envelopes,
                envelopeCount = envelopes.size
            )
        }
    }

    fun setAmountForCurrentEnvelope(amount: Long) {
        _uiState.update { state ->
            val newAmounts = state.envelopeAmounts.toMutableList()
            if (state.currentSetupIndex < newAmounts.size) {
                newAmounts[state.currentSetupIndex] = amount
            }
            state.copy(
                envelopeAmounts = newAmounts,
                currentSetupIndex = (state.currentSetupIndex + 1).coerceAtMost(state.envelopeCount)
            )
        }
    }

    fun shuffleEnvelopes() {
        _uiState.update { state ->
            state.copy(
                shuffledAmounts = state.envelopeAmounts.shuffled(),
                openedIndices = emptySet(),
                fullyRevealedIndices = emptySet(),
                envelopes = state.envelopes.shuffled()

            )
        }
    }

    fun openEnvelope(index: Int) {
        _uiState.update { it.copy(openedIndices = it.openedIndices + index) }
    }

    fun revealEnvelope(index: Int) {
        _uiState.update { it.copy(fullyRevealedIndices = it.fullyRevealedIndices + index) }
    }

    fun resetSetup() {
        _uiState.update { AppState() }
    }
}
