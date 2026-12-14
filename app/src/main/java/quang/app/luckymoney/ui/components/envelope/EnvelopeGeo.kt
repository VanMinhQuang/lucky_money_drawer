package quang.app.luckymoney.ui.components.envelope

import androidx.compose.ui.unit.dp

internal object CardsGeo {
    const val CARD_COUNT = 7

    // Tỉ lệ 196:184 của envelope_closed.svg
    val CardWidth = 98.dp
    val CardHeight = 92.dp
    val DeckWidth = 280.dp
    val DeckHeight = 200.dp

    val FanRadius = 128.dp
    const val FanAngleStepDeg = 11f

    const val ScatterDurationMs = 550
    const val FanDurationMs = 600
    const val SettleHoldMs = 500L
}
