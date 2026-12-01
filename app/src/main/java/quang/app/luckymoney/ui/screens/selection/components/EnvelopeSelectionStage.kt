package quang.app.luckymoney.ui.screens.selection.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import quang.app.luckymoney.ui.components.MoneyBill
import quang.app.luckymoney.ui.screens.setup.components.EnvelopeFlap
import quang.app.luckymoney.ui.screens.setup.components.EnvelopeFront
import quang.app.luckymoney.ui.screens.setup.components.EnvelopeMouth
import quang.app.luckymoney.ui.screens.setup.components.StuffGeo
import quang.app.luckymoney.ui.theme.LuckyMoneyTheme
import quang.app.luckymoney.ui.theme.LxColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds


@Composable
fun EnvelopeSelectionStage(
    opened: Boolean,
    flapTucked: Boolean,
    revealed: Boolean,
    flapRotationDeg: () -> Float,
    dragOffsetPx: Float,
    formattedAmount: String,
    onOpenTap: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragReleased: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(width = 230.dp, height = 300.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = !opened
            ) { onOpenTap() },
        contentAlignment = Alignment.BottomCenter
    ) {
        EnvelopeBackDecor(modifier = Modifier
            .zIndex(1f)
            .offset(y = (-20).dp))
        EnvelopeBackDecorAlt(modifier = Modifier
            .zIndex(1f)
            .offset(y = (-20).dp))

        EnvelopeMouth(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .size(StuffGeo.MouthWidth, StuffGeo.MouthHeight)
                .zIndex(2f)
                .offset(y = (-180).dp)
        )

        MoneyBill(
            offsetPx = dragOffsetPx,
            opened = opened,
            revealed = revealed,
            formattedAmount = formattedAmount,
            onDrag = onDrag,
            onDragReleased = onDragReleased,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .size(StuffGeo.BillWidth, StuffGeo.BillHeight)
                .zIndex(3f)
        )

        EnvelopeFront(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .size(StuffGeo.EnvWidth, StuffGeo.EnvHeight)
                .zIndex(4f)
                .offset(y = (-20).dp)
        )

        // Vẽ đè lên trên khi đóng; sau khi lật xong (flapTucked) thì "chui"
        // xuống dưới cùng — khớp với hành vi z-index swap trong bản HTML gốc.
        EnvelopeFlap(
            rotationDeg = flapRotationDeg,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .size(StuffGeo.FlapWidth, StuffGeo.FlapHeight)
                .zIndex(if (flapTucked) 0f else 5f)
                .offset(y = (-54).dp)
        )

        SparkleOverlay(trigger = revealed, modifier = Modifier
            .align(Alignment.Center)
            .zIndex(6f))
        FlashOverlay(trigger = revealed, modifier = Modifier.zIndex(6f))
    }
}


@Composable
fun EnvelopeBackDecor(modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(196.dp, 184.dp)
            .graphicsLayer { rotationZ = -7f; alpha = 0.5f }
            .background(Color(0xFF5C0C10), RoundedCornerShape(16.dp))
    )
}

@Composable
fun EnvelopeBackDecorAlt(modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(196.dp, 184.dp)
            .graphicsLayer { rotationZ = 4f; alpha = 0.55f }
            .background(Color(0xFF8E181D), RoundedCornerShape(16.dp))
    )
}

@Composable
fun FlashOverlay(trigger: Boolean, modifier: Modifier = Modifier) {
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(trigger) {
        if (trigger) {
            alpha.animateTo(0.85f, tween(165, easing = LinearEasing))
            alpha.animateTo(0f, tween(385, easing = FastOutSlowInEasing))
        }
    }
    if (alpha.value <= 0f) return
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.radialGradient(
                listOf(Color.White.copy(alpha = alpha.value), Color.Transparent),
                center = Offset(size.width / 2f, size.height * 0.46f),
                radius = size.width * 0.9f
            )
        )
    }
}

private data class Sparkle(val id: Long, val dx: Float, val dy: Float, val delayMs: Long)

/** Pháo hoa vàng bắn tung toé — 16 hạt, chỉ sinh ra khi [trigger] bật true. */
@Composable
fun SparkleOverlay(trigger: Boolean, modifier: Modifier = Modifier) {
    var sparkles by remember { mutableStateOf(listOf<Sparkle>()) }
    LaunchedEffect(trigger) {
        if (!trigger) return@LaunchedEffect
        sparkles = (0 until 16).map { k ->
            val angle = Random.nextFloat() * 2f * PI.toFloat()
            val dist = 46f + Random.nextFloat() * 70f
            Sparkle(
                id = System.nanoTime() + k,
                dx = cos(angle) * dist,
                dy = sin(angle) * dist,
                delayMs = (Random.nextFloat() * 150).toLong()
            )
        }
        delay(1200.milliseconds)
        sparkles = emptyList()
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        sparkles.forEach { s ->
            key(s.id) { SparkleParticle(s) }
        }
    }
}

@Composable
private fun SparkleParticle(s: Sparkle) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(s.id) {
        delay(s.delayMs.milliseconds)
        progress.animateTo(1f, tween(950, easing = CubicBezierEasing(0.2f, 0.7f, 0.3f, 1f)))
    }
    val p = progress.value
    val (dx, dy, scale, alpha) = if (p <= 0.18f) {
        val local = if (p <= 0f) 0f else p / 0.18f
        listOf(s.dx * 0.3f * local, s.dy * 0.3f * local, local, 1f)
    } else {
        val local = (p - 0.18f) / 0.82f
        listOf(
            lerp(s.dx * 0.3f, s.dx, local),
            lerp(s.dy * 0.3f, s.dy - 24f, local),
            lerp(1f, 0.35f, local),
            lerp(1f, 0f, local)
        )
    }
    Box(
        modifier = Modifier
            .size(6.dp)
            .graphicsLayer {
                translationX = dx; translationY = dy
                scaleX = scale; scaleY = scale
                this.alpha = alpha
            }
            .background(
                Brush.radialGradient(listOf(Color.White, LxColors.GoldLight, Color.Transparent)),
                CircleShape
            )
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF7E1418)
@Composable
fun EnvelopeSelectionStagePreview() {
    LuckyMoneyTheme {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            EnvelopeSelectionStage(
                opened = false,
                flapTucked = false,
                revealed = false,
                flapRotationDeg = { 0f },
                dragOffsetPx = 0f,
                formattedAmount = "500,000đ",
                onOpenTap = {},
                onDrag = {},
                onDragReleased = {}
            )
        }
    }
}
