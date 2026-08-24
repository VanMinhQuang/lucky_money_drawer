package quang.app.luckymoney.ui.screens.setup.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.StartOffsetType
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import quang.app.luckymoney.ui.theme.LxColors
import kotlin.random.Random

@Composable
internal fun GlowPulse() {
    val infinite = rememberInfiniteTransition(label = "glow")
    val alpha by infinite.animateFloat(
        initialValue = 0.7f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glowAlpha"
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height * 0.46f)
        val radius = size.width * 0.9f
        drawCircle(
            brush = Brush.radialGradient(
                listOf(LxColors.Gold.copy(alpha = 0.16f * alpha), Color.Transparent),
                center = center, radius = radius
            ),
            radius = radius, center = center
        )
    }
}

private data class PetalSpec(
    val leftFraction: Float, val sizeDp: Dp, val swaySwing: Dp,
    val fallDurationMs: Int, val swayDurationMs: Int, val startOffsetMs: Int, val color: Color
)

@Composable
internal fun FallingPetals() {
    val petals = remember {
        List(12) {
            PetalSpec(
                leftFraction = Random.nextFloat(),
                sizeDp = (8 + Random.nextFloat() * 10).dp,
                swaySwing = 26.dp,
                fallDurationMs = (7000 + Random.nextFloat() * 7000).toInt(),
                swayDurationMs = (2500 + Random.nextFloat() * 2000).toInt(),
                startOffsetMs = (Random.nextFloat() * 10000).toInt(),
                color = if (Random.nextFloat() > 0.5f) LxColors.Mai else LxColors.GoldLight
            )
        }
    }
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val widthDp = maxWidth
        val heightDp = maxHeight
        petals.forEach { petal -> PetalView(petal, widthDp, heightDp) }
    }
}

@Composable
private fun PetalView(petal: PetalSpec, widthDp: Dp, heightDp: Dp) {
    val infinite = rememberInfiniteTransition(label = "petal")
    val fallProgress by infinite.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(petal.fallDurationMs, easing = LinearEasing),
            RepeatMode.Restart,
            initialStartOffset = StartOffset(-petal.startOffsetMs, StartOffsetType.FastForward)
        ),
        label = "fall"
    )
    val swayProgress by infinite.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(petal.swayDurationMs, easing = FastOutSlowInEasing),
            RepeatMode.Reverse,
            initialStartOffset = StartOffset(-petal.startOffsetMs, StartOffsetType.FastForward)
        ),
        label = "sway"
    )
    val baseX = widthDp * petal.leftFraction
    val swayX = petal.swaySwing * swayProgress
    val y = heightDp * (-0.1f + 1.25f * fallProgress)
    val rotationDeg = fallProgress * 340f
    val alpha = when {
        fallProgress < 0.08f -> (fallProgress / 0.08f) * 0.9f
        fallProgress > 0.92f -> ((1f - fallProgress) / 0.08f) * 0.8f
        else -> 0.85f
    }
    Canvas(
        modifier = Modifier
            .size(petal.sizeDp)
            .offset(x = baseX + swayX, y = y)
            .graphicsLayer { rotationZ = rotationDeg; this.alpha = alpha }
    ) { drawPetalShape(color = petal.color) }
}

private fun DrawScope.drawPetalShape(color: Color) {
    val s = size.width / 20f
    fun dot(x: Float, y: Float, r: Float, col: Color) =
        drawCircle(color = col, radius = r * s, center = Offset(x * s, y * s))
    dot(10f, 4f, 4f, color); dot(16.3f, 7.5f, 4f, color); dot(14f, 14.5f, 4f, color)
    dot(6f, 14.5f, 4f, color); dot(3.7f, 7.5f, 4f, color)
    dot(10f, 10f, 2.4f, Color(0xFFB9852A))
}

private data class GlintSpec(val xFraction: Float, val yFraction: Float, val delayMs: Int)

@Composable
internal fun TwinklingGlints() {
    val glints = remember {
        List(10) {
            GlintSpec(
                xFraction = 0.05f + Random.nextFloat() * 0.9f,
                yFraction = 0.06f + Random.nextFloat() * 0.7f,
                delayMs = (Random.nextFloat() * 3400).toInt()
            )
        }
    }
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val widthDp = maxWidth
        val heightDp = maxHeight
        glints.forEach { glint -> GlintView(glint, widthDp, heightDp) }
    }
}

@Composable
private fun GlintView(glint: GlintSpec, widthDp: Dp, heightDp: Dp) {
    val infinite = rememberInfiniteTransition(label = "glint")
    val t by infinite.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(3400, easing = FastOutSlowInEasing), RepeatMode.Reverse,
            initialStartOffset = StartOffset(-glint.delayMs, StartOffsetType.FastForward)
        ),
        label = "glintT"
    )
    val alpha = lerp(0.15f, 0.9f, t)
    val scale = lerp(0.7f, 1.25f, t)
    Box(
        modifier = Modifier
            .size(6.dp)
            .offset(x = widthDp * glint.xFraction, y = heightDp * glint.yFraction)
            .graphicsLayer { this.alpha = alpha; scaleX = scale; scaleY = scale }
            .background(
                Brush.radialGradient(listOf(LxColors.GoldLight, LxColors.Gold, Color.Transparent)),
                shape = CircleShape
            )
    )
}
