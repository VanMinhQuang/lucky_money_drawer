package quang.app.luckymoney.ui.screens.setup

import quang.app.luckymoney.utils.MoneyUtils
import quang.app.luckymoney.data.models.StuffedEnvelope

 enum class EnvelopeCyclePhase { CLOSED, OPENING, READY, CLOSING, FLYING, SLIDING_IN }

 data class SetupEnvelopeState(
    val phase: EnvelopeCyclePhase = EnvelopeCyclePhase.CLOSED,
    val hintText: String = "Nhập số tiền cho phong bao lì xì",

    val rawDigits: String = "",

    val envelopes: List<StuffedEnvelope> = emptyList(),

    val bagCatchTrigger: Int = 0,
    val badgePopTrigger: Int = 0,

    val sheetVisible: Boolean = false,

    val finishing: Boolean = false,
    val settled: Boolean = false,
    val finishShakeTrigger: Int = 0
) {
    val formattedAmountText: String
        get() = if (rawDigits.isEmpty()) "" else MoneyUtils.groupThousands(rawDigits)

    val amountValue: Long
        get() = rawDigits.toLongOrNull() ?: 0L

    val totalCount: Int
        get() = envelopes.size

    val totalAmount: Long
        get() = envelopes.sumOf { it.amount }

    val groupedEnvelopes: List<Pair<Long, Int>>
        get() = envelopes.groupingBy { it.amount }.eachCount()
            .entries.sortedByDescending { it.key }
            .map { it.key to it.value }
}