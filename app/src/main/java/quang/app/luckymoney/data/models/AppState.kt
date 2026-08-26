package quang.app.luckymoney.data.models


data class AppState(
    val envelopeCount: Int = 0,
    val envelopeAmounts: List<Long> = emptyList(),
    val currentSetupIndex: Int = 0,
    val shuffledAmounts: List<Long> = emptyList(),
    val openedIndices: Set<Int> = emptySet(),
    val fullyRevealedIndices: Set<Int> = emptySet(),
    val envelopes: List<StuffedEnvelope> = emptyList()
) {
    val isSetupComplete: Boolean get() = envelopeCount > 0 && currentSetupIndex >= envelopeCount
    val allOpened: Boolean get() = envelopeCount > 0 && openedIndices.size == envelopeCount
}
