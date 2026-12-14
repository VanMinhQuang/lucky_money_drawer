package quang.app.luckymoney.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import quang.app.luckymoney.ui.theme.LxColors
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private class Petal(
    val x: Float, val phase: Float, val sizeDp: Float, val laps: Int,
    val swayDp: Float, val swayLaps: Int, val spinLaps: Int, val color: Color
)

/**
 * Hoa mai rơi: hoạ tiết nhận diện Tết, là chuyển động nền DUY NHẤT của app.
 * Một Canvas, một đồng hồ; vị trí tính ở pha draw nên không recompose mỗi frame.
 * Số vòng (laps) là số nguyên để vòng lặp 20s nối liền không giật.
 * Tắt animation trong cài đặt hệ thống thì Compose dừng infinite transition, hoa đứng yên.
 */
@Composable
internal fun FallingPetals(count: Int = 8) {
    val petals = remember {
        List(count) {
            Petal(
                x = Random.nextFloat(),
                phase = Random.nextFloat(),
                sizeDp = 8f + Random.nextFloat() * 10f,
                laps = 1 + Random.nextInt(2),
                swayDp = 10f + Random.nextFloat() * 16f,
                swayLaps = 4 + Random.nextInt(4),
                spinLaps = 1 + Random.nextInt(2),
                color = if (Random.nextBoolean()) LxColors.Mai else LxColors.GoldLight
            )
        }
    }
    val clock = rememberInfiniteTransition(label = "petals")
    val t = clock.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(20_000, easing = LinearEasing), RepeatMode.Restart),
        label = "t"
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
        val time = t.value
        petals.forEach { p ->
            val fall = (p.phase + time * p.laps) % 1f
            val alpha = when {
                fall < 0.08f -> fall / 0.08f
                fall > 0.92f -> (1f - fall) / 0.08f
                else -> 1f
            } * 0.85f
            val sway = sin((p.phase + time * p.swayLaps) * 2f * PI.toFloat()) * p.swayDp.dp.toPx()
            val px = p.sizeDp.dp.toPx()
            translate(p.x * size.width + sway, size.height * (-0.1f + 1.2f * fall)) {
                rotate((p.phase + time * p.spinLaps) * 360f, pivot = Offset(px / 2f, px / 2f)) {
                    drawBlossom(px, p.color, alpha)
                }
            }
        }
    }
}

private val BlossomCenter = Color(0xFFB9852A)

private fun DrawScope.drawBlossom(px: Float, color: Color, alpha: Float) {
    val s = px / 20f
    fun dot(x: Float, y: Float, r: Float, c: Color) = drawCircle(c, r * s, Offset(x * s, y * s), alpha)
    dot(10f, 4f, 4f, color); dot(16.3f, 7.5f, 4f, color); dot(14f, 14.5f, 4f, color)
    dot(6f, 14.5f, 4f, color); dot(3.7f, 7.5f, 4f, color)
    dot(10f, 10f, 2.4f, BlossomCenter)
}
