package quang.app.luckymoney.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton
import quang.app.luckymoney.data.models.AppState
import quang.app.luckymoney.data.models.StuffedEnvelope

@Singleton
class AppRepository @Inject constructor() {
    private val _uiState = MutableStateFlow(AppState())
    val uiState: StateFlow<AppState> = _uiState.asStateFlow()

    fun setEnvelopes(envelopes: List<StuffedEnvelope>) {
        _uiState.update { state ->
            state.copy(
                envelopes = envelopes,
                envelopeCount = envelopes.size,
                shuffledAmounts = emptyList(),
                openedIndices = emptySet(),
                fullyRevealedIndices = emptySet()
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
                shuffledAmounts = state.envelopes.map { it.amount }.shuffled(),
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
