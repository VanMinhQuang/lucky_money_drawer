package quang.app.luckymoney.ui.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import quang.app.luckymoney.data.models.AppState
import quang.app.luckymoney.data.models.StuffedEnvelope
import quang.app.luckymoney.data.repository.AppRepository

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: AppRepository
) : ViewModel() {

    val uiState: StateFlow<AppState> = repository.uiState

    fun setEnvelopes(envelopes: List<StuffedEnvelope>) {
        repository.setEnvelopes(envelopes)
    }

    fun setAmountForCurrentEnvelope(amount: Long) {
        repository.setAmountForCurrentEnvelope(amount)
    }

    fun shuffleEnvelopes() {
        repository.shuffleEnvelopes()
    }

    fun openEnvelope(index: Int) {
        repository.openEnvelope(index)
    }

    fun revealEnvelope(index: Int) {
        repository.revealEnvelope(index)
    }

    fun resetSetup() {
        repository.resetSetup()
    }
}
