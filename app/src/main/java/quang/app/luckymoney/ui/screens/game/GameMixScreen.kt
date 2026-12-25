package quang.app.luckymoney.ui.screens.game

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import quang.app.luckymoney.R
import quang.app.luckymoney.ui.components.FallingPetals
import quang.app.luckymoney.ui.navigation.GameKind
import quang.app.luckymoney.utils.AudioManager
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private const val MIX_MS = 3600

/** Hệ số "đang bay" của món thứ [i]: 0 = nằm yên, 1 = đang xoay vòng. Bay ra lệch nhịp, về cũng lệch nhịp. */
private fun mixWeight(t: Float, i: Int, n: Int): Float {
    val stagger = i.toFloat() / n.coerceAtLeast(1)
    val out = ((t - stagger * 0.12f) / 0.22f).coerceIn(0f, 1f)
    val back = ((t - 0.72f - stagger * 0.1f) / 0.16f).coerceIn(0f, 1f)
    fun ease(x: Float) = 1f - (1f - x) * (1f - x) * (1f - x)
    return ease(out) * (1f - back * back)
}

/** Góc trên vòng xoáy: tăng tốc rồi hãm, quay ~2 vòng. */
private fun mixAngle(t: Float, i: Int, n: Int): Float {
    val spin = FastOutSlowInEasing.transform(t) * 4f * PI.toFloat()
    return i * 2f * PI.toFloat() / n.coerceAtLeast(1) + spin
}

/**
 * Trộn quẻ: các thẻ tung khỏi ống, xoáy vòng trên miệng ống rồi cắm lại.
 * Xáo phiếu: các phiếu toả thành vòng quay, lật nhẹ rồi gom thành xấp.
 */
@Composable
fun GameMixScreen(kind: GameKind, count: Int, onDone: () -> Unit) {
    val audio = AudioManager.getInstance(LocalContext.current)
    val isStick = kind == GameKind.STICK
    val n = count.coerceIn(3, if (isStick) MAX_VISIBLE_STICKS else 8)
    val t = remember { Animatable(0f) }
    var hint by remember { mutableStateOf(if (isStick) "Đang trộn quẻ..." else "Đang xáo phiếu cào...") }

    BackHandler { } // đang trộn thì không cho quay lại giữa chừng

    LaunchedEffect(Unit) {
        delay(350)
        audio.playSfx("whoosh")
        launch {
            // Tiếng lạch cạch / sột soạt dày lên ở giữa vòng xoáy.
            val start = System.currentTimeMillis()
            while (System.currentTimeMillis() - start < MIX_MS - 500) {
                val p = (System.currentTimeMillis() - start) / MIX_MS.toFloat()
                val intensity = sin(p * PI).toFloat()
                if (isStick) audio.playSfx("stick_rattle", 0.7f + 0.3f * intensity, 0.85f + Random.nextFloat() * 0.4f)
                else audio.playSfx("scratch", 0.5f + 0.3f * intensity, 0.6f + Random.nextFloat() * 0.5f)
                delay((260 - 170 * intensity).toLong())
            }
        }
        t.animateTo(1f, tween(MIX_MS, easing = LinearEasing))
        audio.playSfx(if (isStick) "stick_drop" else "whoosh")
        audio.vibratePull(0.8f)
        hint = if (isStick) "Quẻ đã trộn xong!" else "Phiếu đã xáo xong!"
        delay(700)
        onDone()
    }

    Box(Modifier.fillMaxSize().background(GameBackground)) {
        FallingPetals()
        Column(Modifier.fillMaxSize()) {
            GameTopBar(if (isStick) "Trộn quẻ" else "Xáo phiếu", null)
            HintText(hint, Modifier.padding(top = 8.dp))
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                if (isStick) StickMix(n) { t.value } else TicketMix(n) { t.value }
            }
        }
    }
}

@Composable
private fun StickMix(n: Int, t: () -> Float) {
    val width = 170.dp
    StickTube(
        width, n,
        Modifier.graphicsLayer {
            // Ống rung theo nhịp xoáy.
            val v = t()
            rotationZ = sin(v * 60f) * 4f * sin(v * PI.toFloat())
        }
    ) { i, u ->
        val v = t()
        val w = mixWeight(v, i, n)
        val a = mixAngle(v, i, n)
        val r = 110f * u
        // Gốc thẻ (đáy thẻ, u*230 từ đỉnh khung) xoáy quanh điểm u*60 — trên miệng ống, không bị thân ống che.
        translationX = cos(a) * r * w
        translationY = (sin(a) * r * 0.55f - 170f * u) * w
        rotationZ = lerp(rotationZ, a * 180f / PI.toFloat() + 90f, w)
        val s = lerp(1f, 0.8f, w)
        scaleX = s; scaleY = s
    }
}

@Composable
private fun TicketMix(n: Int, t: () -> Float) {
    val ticket = painterResource(R.drawable.scratch_ticket)
    Box(Modifier.size(320.dp), contentAlignment = Alignment.Center) {
        repeat(n) { i ->
            Image(
                ticket, null,
                Modifier
                    .size(150.dp, 95.dp)
                    .zIndex(sin(mixAngle(t(), i, n)) * mixWeight(t(), i, n) + i * 0.001f)
                    .graphicsLayer {
                        val v = t()
                        val w = mixWeight(v, i, n)
                        val a = mixAngle(v, i, n)
                        val r = 120.dp.toPx()
                        translationX = cos(a) * r * w
                        // Vòng elip nghiêng: phía trước to hơn, phía sau nhỏ và mờ hơn, như xoay trong không gian.
                        translationY = sin(a) * r * 0.45f * w - i * 2.dp.toPx() * (1f - w)
                        val depth = (sin(a) + 1f) / 2f
                        val s = lerp(1f, lerp(0.7f, 1.05f, depth), w)
                        scaleX = s; scaleY = s
                        rotationZ = lerp((i % 3 - 1) * 3f, cos(a) * 25f, w)
                        rotationY = w * sin(a * 2f) * 35f
                        alpha = lerp(1f, lerp(0.75f, 1f, depth), w)
                        cameraDistance = 12f * density
                    }
            )
        }
    }
}
