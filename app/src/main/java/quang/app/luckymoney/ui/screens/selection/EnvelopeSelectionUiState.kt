package quang.app.luckymoney.ui.screens.selection

import quang.app.luckymoney.data.models.StuffedEnvelope


data class EnvelopeSelectionUiState(
    val opened: Boolean = false,
    val flapTucked: Boolean = false,
    val revealed: Boolean = false,
    val envelope: StuffedEnvelope = StuffedEnvelope(0L),
    val formattedAmount: String = "",
    val hintText: String = "Chạm vào phong bao để mở lì xì"
)