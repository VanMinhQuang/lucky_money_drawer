package quang.app.luckymoney.ui.screens.game

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import quang.app.luckymoney.R
import quang.app.luckymoney.ui.components.FallingPetals
import quang.app.luckymoney.ui.theme.BeVietnamPro
import quang.app.luckymoney.ui.theme.LxColors
import quang.app.luckymoney.utils.AudioManager
import quang.app.luckymoney.utils.TET_WISHES
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

private enum class ShakePhase { WAIT, FALLING, LANDED, REVEALED }

private val TubeWidth = 190.dp

/**
 * Lắc quẻ: cảm biến gia tốc -> "năng lượng" 0..1.5. Năng lượng càng lớn thì ống và các thẻ
 * rung càng mạnh, càng nhanh, tiếng lạch cạch càng dày. Lắc đủ lâu (thanh lộc đầy) rồi dừng tay
 * thì một quẻ bật khỏi ống, rơi xuống trước mặt; chạm vào để mở lá quẻ.
 * Máy không có cảm biến / giả lập: vuốt qua lại trên ống cũng tính là lắc.
 */
@Composable
fun StickShakeScreen(amounts: List<Long>, onHome: () -> Unit) {
    val context = LocalContext.current
    val audio = AudioManager.getInstance(context)
    val scope = rememberCoroutineScope()
    val total = amounts.size

    var drawn by remember { mutableIntStateOf(0) } // số quẻ đã mở xong
    var phase by remember { mutableStateOf(ShakePhase.WAIT) }
    var hint by remember { mutableStateOf("Cầm chắc điện thoại và lắc thật mạnh!") }
    val energy = remember { mutableFloatStateOf(0f) }
    val clock = remember { mutableFloatStateOf(0f) } // chạy nhanh hơn khi lắc mạnh -> thẻ rung nhanh hơn
    val charge = remember { mutableFloatStateOf(0f) }

    val uPx = with(LocalDensity.current) { (TubeWidth / 180f).toPx() }
    val fallX = remember { Animatable(0f) }
    val fallY = remember { Animatable(0f) }
    val fallRot = remember { Animatable(0f) }
    val reveal = remember { Animatable(0f) }
    var countUp by remember { mutableStateOf(false) }
    var confetti by remember { mutableIntStateOf(0) }
    val chosen = remember(drawn) { Random.nextInt(MAX_VISIBLE_STICKS) }
    val wish = remember(drawn) { TET_WISHES.random() }

    DisposableEffect(Unit) {
        val sm = context.getSystemService(SensorManager::class.java)
        val gravity = FloatArray(3)
        var primed = false
        val listener = object : SensorEventListener {
            override fun onSensorChanged(e: SensorEvent) {
                if (!primed) { e.values.copyInto(gravity, endIndex = 3); primed = true; return }
                var sum = 0f
                for (k in 0..2) {
                    gravity[k] = 0.85f * gravity[k] + 0.15f * e.values[k] // lọc thấp tách trọng lực
                    val linear = e.values[k] - gravity[k]
                    sum += linear * linear
                }
                // ponytail: ngưỡng 2.5 m/s² và thang 14 m/s² chỉnh tay trên 1 máy; máy khác lệch thì sửa ở đây.
                val impulse = ((sqrt(sum) - 2.5f) / 14f).coerceIn(0f, 1.5f)
                if (impulse > energy.floatValue) energy.floatValue = impulse
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let { sm.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME) }
        onDispose { sm?.unregisterListener(listener) }
    }

    // Vòng lặp theo khung hình: tắt dần năng lượng, nạp thanh lộc, phát tiếng lạch cạch theo cường độ.
    LaunchedEffect(Unit) {
        var last = withFrameNanos { it }
        var quiet = 0f
        var lastRattle = 0L
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - last) / 1e9f).coerceAtMost(0.05f)
            last = now
            val e = energy.floatValue
            clock.floatValue += dt * (1f + e * 5f)
            energy.floatValue = e * exp(-dt * 4f)
            if (phase != ShakePhase.WAIT || drawn >= total) continue
            if (e > 0.12f) {
                quiet = 0f
                charge.floatValue = (charge.floatValue + dt * e * 0.7f).coerceAtMost(1f)
                val gapNs = (240f - 170f * e.coerceAtMost(1f)) * 1_000_000f
                if (now - lastRattle > gapNs) {
                    audio.playSfx("stick_rattle", 0.6f + 0.4f * e.coerceAtMost(1f), 0.8f + Random.nextFloat() * 0.5f)
                    lastRattle = now
                }
                hint = if (charge.floatValue >= 1f) "Dừng tay để quẻ rơi ra..." else "Lắc nữa, lắc nữa!"
            } else {
                quiet += dt
                if (charge.floatValue >= 1f && quiet > 0.4f) {
                    phase = ShakePhase.FALLING
                } else if (charge.floatValue > 0f && quiet > 1.2f) {
                    charge.floatValue = (charge.floatValue - dt * 0.25f).coerceAtLeast(0f)
                    hint = "Lắc mạnh hơn chút nữa nhé!"
                }
            }
        }
    }

    LaunchedEffect(phase) {
        if (phase != ShakePhase.FALLING) return@LaunchedEffect
        charge.floatValue = 0f
        hint = "Có quẻ rồi!"
        audio.playSfx("whoosh")
        fallX.snapTo(0f); fallY.snapTo(0f); fallRot.snapTo(0f)
        // Bật khỏi miệng ống...
        fallY.animateTo(-150f * uPx, tween(320, easing = FastOutSlowInEasing))
        // ...xoay tròn rơi xuống trước ống.
        launch { fallX.animateTo(30f * uPx, tween(620)) }
        launch { fallRot.animateTo(442f, tween(660, easing = FastOutSlowInEasing)) }
        fallY.animateTo(205f * uPx, tween(600, easing = CubicBezierEasing(0.55f, 0f, 1f, 0.45f)))
        audio.playSfx("stick_drop")
        audio.vibrateReveal()
        fallY.animateTo(180f * uPx, tween(110, easing = FastOutSlowInEasing))
        fallY.animateTo(205f * uPx, tween(150, easing = CubicBezierEasing(0.55f, 0f, 1f, 0.45f)))
        phase = ShakePhase.LANDED
        hint = "Chạm vào quẻ để xem lộc"
    }

    fun open() {
        if (phase != ShakePhase.LANDED) return
        phase = ShakePhase.REVEALED
        scope.launch {
            audio.playSfx("chime")
            audio.vibrateReveal()
            countUp = true
            confetti++
            launch { delay(250); audio.playSfx("success") }
            reveal.snapTo(0f)
            reveal.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 220f))
        }
    }

    fun next() {
        scope.launch {
            audio.playSfx("whoosh")
            reveal.animateTo(0f, tween(220))
            countUp = false
            drawn++
            phase = ShakePhase.WAIT
            hint = "Lắc tiếp để xin quẻ mới!"
        }
    }

    val inTube = (total - drawn - if (phase == ShakePhase.WAIT) 0 else 1).coerceAtLeast(0)
    Box(Modifier.fillMaxSize().background(GameBackground)) {
        FallingPetals()
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            GameTopBar("Lắc quẻ", onHome)
            Text(
                "Còn $inTube/$total quẻ trong ống", color = LxColors.Gold, fontFamily = BeVietnamPro,
                fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp)
            )
            HintText(hint, Modifier.padding(top = 6.dp))

            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Box(
                    Modifier.pointerInput(Unit) {
                        val full = 22.dp.toPx()
                        detectDragGestures { change, drag ->
                            change.consume()
                            val e = (drag.getDistance() / full).coerceAtMost(1.2f)
                            if (e > energy.floatValue) energy.floatValue = e
                        }
                    }
                ) {
                    StickTube(
                        TubeWidth, inTube,
                        Modifier.graphicsLayer {
                            val e = energy.floatValue.coerceAtMost(1.2f)
                            val c = clock.floatValue
                            rotationZ = sin(c * 22f) * e * 9f
                            translationX = sin(c * 17f) * e * 12.dp.toPx()
                            translationY = -abs(sin(c * 26f)) * e * 10.dp.toPx()
                        }
                    ) { i, u ->
                        val e = energy.floatValue.coerceAtMost(1.2f)
                        val c = clock.floatValue
                        rotationZ += sin(c * (19f + i * 2.3f) + i) * e * 12f
                        translationY = -abs(sin(c * (24f + i * 3.1f) + i * 1.7f)) * e * 45f * u
                        // Một quẻ nhô dần lên theo thanh lộc: báo hiệu sắp rơi.
                        if (i == chosen % inTube.coerceAtLeast(1)) translationY -= charge.floatValue * 70f * u
                    }

                    if (phase == ShakePhase.FALLING || phase == ShakePhase.LANDED) FallenStick(
                        landed = phase == ShakePhase.LANDED,
                        onTap = ::open,
                        modifier = Modifier
                            .offset(x = TubeWidth / 180f * 83f, y = TubeWidth / 180f * 30f)
                            .graphicsLayer {
                                translationX = fallX.value
                                translationY = fallY.value
                                rotationZ = fallRot.value
                                val s = lerp(1f, 1.2f, (fallY.value / (205f * uPx)).coerceIn(0f, 1f))
                                scaleX = s; scaleY = s
                            }
                    )
                }
            }

            ChargeBar({ charge.floatValue })
            Text(
                "Không lắc được? Vuốt qua lại trên ống quẻ.",
                color = LxColors.Cream.copy(alpha = 0.55f), fontFamily = BeVietnamPro, fontSize = 12.sp,
                modifier = Modifier.padding(top = 10.dp, bottom = 26.dp)
            )
        }

        if (phase == ShakePhase.REVEALED || reveal.value > 0f) {
            RevealOverlay(
                progress = { reveal.value },
                title = "Quẻ số ${drawn + 1}/$total",
                amount = amounts.getOrElse(drawn) { 0L },
                wish = wish,
                countUp = countUp,
                confetti = confetti,
                hasNext = drawn + 1 < total,
                nextLabel = "Lắc quẻ tiếp (còn ${total - drawn - 1})",
                onNext = ::next,
                onHome = onHome
            )
        }
    }
}

/** Quẻ rơi ra: nằm trước ống, phát sáng nhịp nhàng mời chạm. */
@Composable
private fun FallenStick(landed: Boolean, onTap: () -> Unit, modifier: Modifier) {
    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        0.6f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "p"
    )
    val u = TubeWidth / 180f
    Box(
        modifier
            .size(u * 14f, u * 200f)
            .clickable(remember { MutableInteractionSource() }, null, enabled = landed, role = Role.Button, onClickLabel = "Mở quẻ", onClick = onTap),
        contentAlignment = Alignment.Center
    ) {
        if (landed) SunburstGlow(Modifier.size(u * 120f).graphicsLayer { alpha = pulse; scaleY = 2.2f })
        Image(painterResource(R.drawable.stick), "Quẻ vừa rơi", Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
    }
}

/** Thanh lộc: đầy thì sáng nhấp nháy, báo có thể dừng lắc. */
@Composable
private fun ChargeBar(charge: () -> Float) {
    val glow by rememberInfiniteTransition(label = "glow").animateFloat(
        0.55f, 1f, infiniteRepeatable(tween(420), RepeatMode.Reverse), label = "g"
    )
    Box(
        Modifier
            .width(220.dp)
            .height(12.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color.Black.copy(alpha = 0.35f))
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(charge().coerceIn(0.001f, 1f))
                .graphicsLayer { alpha = if (charge() >= 1f) glow else 1f }
                .background(Brush.horizontalGradient(listOf(LxColors.Gold, LxColors.GoldLight)))
        )
    }
}

/** Lá quẻ mở ra giữa màn: nền tối, hào quang, pháo giấy, số tiền đếm lên. */
@Composable
internal fun RevealOverlay(
    progress: () -> Float,
    title: String,
    amount: Long,
    wish: String,
    countUp: Boolean,
    confetti: Int,
    hasNext: Boolean,
    nextLabel: String,
    onNext: () -> Unit,
    onHome: () -> Unit,
    content: (@Composable () -> Unit)? = null,
) {
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = progress().coerceIn(0f, 1f) }
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable(remember { MutableInteractionSource() }, null) { }, // chặn chạm xuyên xuống dưới
        contentAlignment = Alignment.Center
    ) {
        SunburstGlow(Modifier.size(420.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 28.dp)) {
            Box(
                Modifier.graphicsLayer {
                    val p = progress()
                    scaleX = lerp(0.15f, 1f, p)
                    scaleY = lerp(0.04f, 1f, p)
                    rotationZ = (1f - p) * -18f
                }
            ) {
                content?.invoke() ?: FortuneSlip(title, Modifier.fillMaxWidth()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CountUpAmount(amount, countUp, 44.sp, Modifier.padding(horizontal = 12.dp))
                        Text(
                            wish, color = InkRed.copy(alpha = 0.8f), fontFamily = BeVietnamPro, fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp, lineHeight = 17.sp, textAlign = TextAlign.Center
                        )
                    }
                }
            }
            Box(Modifier.padding(top = 28.dp).graphicsLayer { alpha = ((progress() - 0.6f) / 0.4f).coerceIn(0f, 1f) }) {
                Button(
                    onClick = if (hasNext) onNext else onHome,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LxColors.Gold, contentColor = LxColors.CtaText),
                    modifier = Modifier.height(52.dp)
                ) { Text(if (hasNext) nextLabel else "Hết lộc rồi · Về trang đầu", fontWeight = FontWeight.Bold, fontSize = 15.sp) }
            }
        }
        ConfettiBurst(confetti, Modifier.fillMaxSize())
    }
}
