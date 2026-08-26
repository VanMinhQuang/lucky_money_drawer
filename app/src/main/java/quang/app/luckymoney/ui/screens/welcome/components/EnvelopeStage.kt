package quang.app.luckymoney.ui.screens.welcome.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import quang.app.luckymoney.R
import quang.app.luckymoney.ui.screens.welcome.BurstFrame
import quang.app.luckymoney.ui.screens.welcome.CoinParticleSpec
import quang.app.luckymoney.ui.theme.LxColors
import quang.app.luckymoney.utils.AudioManager
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// =====================================================================
//  .envelope-stage / .envelope-float  ( entrance envIntro, float, wiggle,
//  shine sweep, coin burst on tap )
// =====================================================================
@Composable
internal fun EnvelopeStage(onTap: () -> Unit) {
    val context = LocalContext.current
    val audioManager = remember { AudioManager.getInstance(context) }

    // envIntro: scale .6->1, rotate -8deg->0, 1s delay .95s, overshoot ease
    val entranceProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(950)
        entranceProgress.animateTo(1f, tween(1000, easing = CubicBezierEasing(0.34f, 1.4f, 0.4f, 1f)))
    }

    // float: translateY 0->-14px->0, rotate -1.2deg->1.2deg, 4.2s ease-in-out infinite
    val infinite = rememberInfiniteTransition(label = "envFloat")
    val floatT by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatT"
    )
    val floatTranslateYDp = (-14f * floatT).dp
    val floatRotate = lerp(-1.2f, 1.2f, floatT)

    // wiggle: .5s keyframes, retriggered on every tap
    var wiggleTrigger by remember { mutableStateOf(0) }
    val wiggle = remember { Animatable(0f) }
    LaunchedEffect(wiggleTrigger) {
        if (wiggleTrigger == 0) return@LaunchedEffect
        wiggle.snapTo(0f)
        wiggle.animateTo(1f, tween(500, easing = LinearEasing))
    }
    val wiggleRotation = interpolateKeyframes(
        wiggle.value,
        listOf(0f to 0f, 0.2f to -6f, 0.4f to 5f, 0.6f to -3f, 0.8f to 2f, 1f to 0f)
    )
    val wiggleScale = interpolateKeyframes(
        wiggle.value,
        listOf(0f to 1f, 0.2f to 1.03f, 0.4f to 1.03f, 0.6f to 1f, 0.8f to 1f, 1f to 1f)
    )

    val particles = remember { mutableStateListOf<CoinParticleSpec>() }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier.size(230.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    audioManager.playSfx("pop")
                    wiggleTrigger++
                    spawnCoinBurst(particles, scope)
                    onTap()
                }
                .graphicsLayer {
                    alpha = entranceProgress.value
                    val entranceScale = lerp(0.6f, 1f, entranceProgress.value)
                    val entranceRotate = lerp(-8f, 0f, entranceProgress.value)
                    scaleX = entranceScale * wiggleScale
                    scaleY = entranceScale * wiggleScale
                    rotationZ = entranceRotate + floatRotate + wiggleRotation
                    translationY = floatTranslateYDp.toPx()
                },
            contentAlignment = Alignment.Center
        ) {
            EnvelopeImage(modifier = Modifier.fillMaxSize(0.94f))
            ShineSweep(modifier = Modifier.fillMaxSize(0.78f))
        }
        CoinBurstOverlay(particles)
    }
}

private fun interpolateKeyframes(p: Float, stops: List<Pair<Float, Float>>): Float {
    for (i in 0 until stops.size - 1) {
        val (t0, v0) = stops[i]
        val (t1, v1) = stops[i + 1]
        if (p in t0..t1) {
            val local = if (t1 == t0) 0f else (p - t0) / (t1 - t0)
            return lerp(v0, v1, local)
        }
    }
    return stops.last().second
}

/** Artwork phong bao lì xì, dùng vector drawable tĩnh ic_li_xi_envelope. */
@Composable
private fun EnvelopeImage(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.ic_li_xi_envelope),
        contentDescription = null,
        modifier = modifier.aspectRatio(240f / 280f)
    )
}

/** .shine::after — sweep 3.6s ease-in-out infinite, skewX(-18deg) xấp xỉ bằng rotationZ */
@Composable
private fun ShineSweep(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "shine")
    val progress by infinite.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3600
                -0.6f at 0
                1.3f at 1260
                1.3f at 3600
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "shineProgress"
    )
    Canvas(
        modifier = modifier.clip(RoundedCornerShape(20.dp))
    ) {
        val shineWidth = size.width * 0.4f
        val x = progress * size.width
        rotate(degrees = -18f, pivot = Offset(x, size.height / 2f)) {
            drawRect(
                brush = Brush.linearGradient(
                    listOf(Color.Transparent, LxColors.GoldLight.copy(alpha = 0.55f), Color.Transparent)
                ),
                topLeft = Offset(x - shineWidth / 2f, -size.height * 0.3f),
                size = Size(shineWidth, size.height * 1.6f)
            )
        }
    }
}

// ---- coin burst particles ( @keyframes burst .9s, spawned x10 on tap ) ----
private fun spawnCoinBurst(list: MutableList<CoinParticleSpec>, scope: CoroutineScope) {
    repeat(10) { k ->
        val angle = (2 * PI * k / 10).toFloat() + Random.nextFloat() * 0.3f
        val dist = 60f + Random.nextFloat() * 50f
        val delayMs = (Random.nextFloat() * 80).toLong()
        val id = System.nanoTime() + k
        val particle = CoinParticleSpec(id, angle, dist, delayMs)
        list.add(particle)
        scope.launch {
            delay(1100)
            list.removeAll { it.id == id }
        }
    }
}

@Composable
private fun CoinBurstOverlay(particles: List<CoinParticleSpec>) {
    Box(modifier = Modifier.fillMaxSize()) {
        particles.forEach { particle ->
            key(particle.id) { CoinParticleView(particle) }
        }
    }
}

@Composable
private fun BoxScope.CoinParticleView(particle: CoinParticleSpec) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(particle.id) {
        delay(particle.delayMs)
        progress.animateTo(1f, tween(900, easing = CubicBezierEasing(0.2f, 0.7f, 0.3f, 1f)))
    }
    val frame = burstKeyframe(progress.value, particle.angle, particle.dist)
    Box(
        modifier = Modifier
            .align(Alignment.Center)
            .size(12.dp)
            .graphicsLayer {
                translationX = frame.dx
                translationY = frame.dy
                scaleX = frame.scale
                scaleY = frame.scale
                this.alpha = frame.alpha
            }
            .background(
                Brush.radialGradient(listOf(LxColors.GoldLight, LxColors.Gold, Color(0xFFB9852A))),
                shape = CircleShape
            )
    )
}

private fun burstKeyframe(p: Float, angle: Float, dist: Float): BurstFrame {
    val dxFull = cos(angle) * dist
    val dyFull = sin(angle) * dist
    return if (p <= 0.15f) {
        val local = if (p <= 0f) 0f else p / 0.15f
        BurstFrame(dxFull * 0.35f * local, dyFull * 0.35f * local, local, 1f)
    } else {
        val local = (p - 0.15f) / 0.85f
        BurstFrame(
            dx = lerp(dxFull * 0.35f, dxFull, local),
            dy = lerp(dyFull * 0.35f, dyFull + 40f, local),
            scale = lerp(1f, 0.5f, local),
            alpha = lerp(1f, 0f, local)
        )
    }
}
