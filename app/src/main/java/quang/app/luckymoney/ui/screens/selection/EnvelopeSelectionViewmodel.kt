package quang.app.luckymoney.ui.screens.selection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.time.delay
import quang.app.luckymoney.data.models.StuffedEnvelope
import quang.app.luckymoney.data.repository.AppRepository
import java.text.NumberFormat
import java.util.Locale
import javax.inject.Inject

private const val HINT_IDLE = "Chạm vào phong bao để mở lì xì"
private const val HINT_OPENED = "Kéo bao lì xì lên để rút lộc"
private const val HINT_REVEALED = "Chúc bạn năm mới an khang, phát lộc!"
private val VN_LOCALE = Locale.forLanguageTag("vi-VN")



@HiltViewModel
class EnvelopeSelectionViewModel @Inject constructor(
    private val repository: AppRepository
) : ViewModel() {
    private val _pageStates = MutableStateFlow<Map<Int, EnvelopeSelectionUiState>>(emptyMap())
    val pageStates: StateFlow<Map<Int, EnvelopeSelectionUiState>> = _pageStates.asStateFlow()

    init {
        viewModelScope.launch {
            repository.uiState.collect { appState ->
                val currentMap = _pageStates.value
                val newMap = appState.envelopes.indices.associateWith { index ->
                    val envelope = appState.envelopes[index]
                    val isOpened = appState.openedIndices.contains(index)
                    val isRevealed = appState.fullyRevealedIndices.contains(index)

                    val existing = currentMap[index]

                    EnvelopeSelectionUiState(
                        opened = isOpened,
                        revealed = isRevealed,
                        flapTucked = existing?.flapTucked ?: false,
                        envelope = envelope,
                        formattedAmount = NumberFormat.getInstance(VN_LOCALE).format(envelope.amount) + "\u00A0₫",
                        hintText = when {
                            isRevealed -> HINT_REVEALED
                            isOpened -> HINT_OPENED
                            else -> HINT_IDLE
                        }
                    )
                }
                _pageStates.value = newMap
            }
        }
    }

    fun ensurePage(page: Int) {
        if (_pageStates.value.containsKey(page)) return
        _pageStates.update { it + (page to envelopeStateFor(page)) }
    }

    fun onFlapOpenFinished(page: Int) {
        updatePage(page) { it.copy(flapTucked = true) }
    }


    fun onEnvelopeTapped(page: Int) {
        updatePage(page) { state ->
            if (state.opened) state else state.copy(opened = true, hintText = HINT_OPENED)
        }
    }

    fun onMoneyRevealed(page: Int) {
        updatePage(page) { state ->
            if (state.revealed) state else state.copy(revealed = true, hintText = HINT_REVEALED)
        }
        repository.revealEnvelope(page)
    }

    fun resetSelection() {
        _pageStates.value = emptyMap()
        repository.resetSetup()
    }


    private fun updatePage(page: Int, transform: (EnvelopeSelectionUiState) -> EnvelopeSelectionUiState) {
        _pageStates.update { map ->
            val current = map[page] ?: envelopeStateFor(page)
            map + (page to transform(current))
        }
    }

    private fun envelopeStateFor(page: Int): EnvelopeSelectionUiState {
        val envelope = repository.uiState.value.envelopes.getOrNull(page) ?: StuffedEnvelope(0L)
        return EnvelopeSelectionUiState(
            envelope = envelope,
            formattedAmount = NumberFormat.getInstance(VN_LOCALE).format(envelope.amount) + "\u00A0₫",
            hintText = HINT_IDLE
        )
    }
}
