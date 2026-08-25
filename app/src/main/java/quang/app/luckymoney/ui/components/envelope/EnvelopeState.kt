package quang.app.luckymoney.ui.components.envelope

/**
 * Lớp "phiên dịch" giữa state máy nghiệp vụ (ShufflePhase) và dữ liệu UI thuần
 * tuý mà TetCard cần để vẽ chính nó. TetCard.kt KHÔNG import ShufflePhase —
 * nó chỉ nhận [CardVisualState].
 *
 * Màn này không còn khái niệm "chọn/lật/mờ" nữa (đã bỏ vì màn chỉ dùng để
 * xào rồi điều hướng đi, việc chọn lì xì diễn ra ở màn khác) — nên
 * [CardVisualState] giờ chỉ còn vị trí đích + thời lượng animation.
 */


import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import quang.app.luckymoney.ui.screens.shuffle.ShufflePhase
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

internal data class CardTarget(val x: Dp, val y: Dp, val rotationDeg: Float, val scale: Float)

internal data class ScatterSpec(val x: Dp, val y: Dp, val rotationDeg: Float)

internal fun generateScatterSpecs(count: Int): List<ScatterSpec> = List(count) {
    ScatterSpec(
        x = ((Random.nextFloat() - 0.5f) * 280f).dp,
        y = ((Random.nextFloat() - 0.5f) * 140f).dp,
        rotationDeg = (Random.nextFloat() - 0.5f) * 140f
    )
}

internal data class CardVisualState(val target: CardTarget, val moveDurationMs: Int)

private fun restingTarget(index: Int, total: Int): CardTarget {
    val offset = index - (total - 1) / 2f
    return CardTarget(x = (offset * 3).dp, y = (offset * 2).dp, rotationDeg = offset * 2.2f, scale = 1f)
}

private fun fanTarget(index: Int, total: Int, radius: Dp): CardTarget {
    val center = (total - 1) / 2f
    val angleDeg = (index - center) * CardsGeo.FanAngleStepDeg
    val angleRad = Math.toRadians(angleDeg.toDouble())
    val radiusPx = radius.value
    val x = (sin(angleRad) * radiusPx).toFloat()
    val y = (radiusPx - cos(angleRad) * radiusPx).toFloat()
    return CardTarget(x = x.dp, y = y.dp, rotationDeg = angleDeg, scale = 1f)
}

internal fun buildCardVisualState(
    phase: ShufflePhase,
    index: Int,
    total: Int,
    scatter: ScatterSpec
): CardVisualState {
    val target = when (phase) {
        ShufflePhase.RESTING -> restingTarget(index, total)
        ShufflePhase.SCATTERING -> CardTarget(scatter.x, scatter.y, scatter.rotationDeg, 0.82f)
        ShufflePhase.FANNING, ShufflePhase.SETTLED -> fanTarget(index, total, CardsGeo.FanRadius)
        else -> CardTarget(x = 0.dp, y = 0.dp, rotationDeg = 0f, scale = 1f)
    }
    val moveDurationMs = if (phase == ShufflePhase.SCATTERING) CardsGeo.ScatterDurationMs else CardsGeo.FanDurationMs
    return CardVisualState(target, moveDurationMs)
}
