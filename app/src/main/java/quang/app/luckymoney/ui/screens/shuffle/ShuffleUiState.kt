package quang.app.luckymoney.ui.screens.shuffle

import quang.app.luckymoney.ui.components.envelope.CardsGeo


enum class ShufflePhase { RESTING, SCATTERING, FANNING, HOLDING, REVEALING, SETTLED  }
 data class ShuffleUiState(
    val phase: ShufflePhase = ShufflePhase.RESTING,
    val hintText: String = "Đang chuẩn bị lì xì...",
    val shuffleCycle: Int = 0
)
