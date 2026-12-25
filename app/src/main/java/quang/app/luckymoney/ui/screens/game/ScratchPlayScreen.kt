package quang.app.luckymoney.ui.screens.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import quang.app.luckymoney.ui.components.FallingPetals
import quang.app.luckymoney.ui.theme.BalooFontFamily
import quang.app.luckymoney.ui.theme.BeVietnamPro
import quang.app.luckymoney.ui.theme.LxColors
import quang.app.luckymoney.utils.AudioManager
import kotlin.math.hypot
import kotlin.math.max
import kotlin.random.Random

private const val GRID_COLS = 24
private const val GRID_ROWS = 12
private const val REVEAL_AT = 0.55f // cào quá nửa ô là coi như xong, phần bạc còn lại tự tan

private val CardModifier = Modifier.fillMaxWidth(0.86f).widthIn(max = 360.dp)

/** Cào lần lượt từng phiếu đã xáo. Xấp phiếu chờ nằm phía sau, phiếu xong thì bay sang trái. */
@Composable
fun ScratchPlayScreen(amounts: List<Long>, onHome: () -> Unit) {
    val audio = AudioManager.getInstance(LocalContext.current)
    val scope = rememberCoroutineScope()
    val total = amounts.size
    var index by remember { mutableIntStateOf(0) }
    var revealed by remember { mutableStateOf(false) }
    var confetti by remember { mutableIntStateOf(0) }
    val enter = remember { Animatable(0f) }
    val exit = remember { Animatable(0f) }

    LaunchedEffect(index) {
        exit.snapTo(0f)
        enter.snapTo(0f)
        audio.playSfx("whoosh")
        enter.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 260f))
    }

    fun next() {
        scope.launch {
            audio.playSfx("whoosh")
            exit.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
            revealed = false
            index++
        }
    }

    Box(Modifier.fillMaxSize().background(GameBackground)) {
        FallingPetals()
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            GameTopBar("Cào lì xì", onHome)
            Text(
                "Phiếu ${index + 1}/$total", color = LxColors.Gold, fontFamily = BeVietnamPro,
                fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp)
            )
            HintText(
                if (revealed) "Chúc mừng năm mới, lộc về đầy nhà!" else "Dùng ngón tay cào lớp bạc để lộ số tiền",
                Modifier.padding(top = 6.dp)
            )

            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                // Xấp phiếu chờ phía sau.
                val waiting = (total - index - 1).coerceIn(0, 3)
                for (k in waiting downTo 1) {
                    TicketFrame(
                        CardModifier
                            .offset(y = (10 * k).dp)
                            .graphicsLayer {
                                rotationZ = if (k % 2 == 0) 3f * k else -3f * k
                                val s = 1f - 0.04f * k
                                scaleX = s; scaleY = s
                                alpha = 0.9f
                            }
                    )
                }
                if (revealed) SunburstGlow(Modifier.size(440.dp))
                key(index) {
                    ScratchCard(
                        amount = amounts.getOrElse(index) { 0L },
                        onRevealed = {
                            revealed = true
                            confetti++
                            audio.playSfx("chime")
                            audio.vibrateReveal()
                            scope.launch { delay(220); audio.playSfx("success") }
                        },
                        modifier = CardModifier.graphicsLayer {
                            val e = enter.value
                            val x = exit.value
                            translationY = (1f - e) * size.height * 3f
                            translationX = -x * size.width * 1.4f
                            rotationZ = (1f - e) * -14f - x * 28f
                        }
                    )
                }
                ConfettiBurst(confetti, Modifier.fillMaxSize())
            }

            Box(Modifier.fillMaxWidth().height(96.dp), contentAlignment = Alignment.Center) {
                if (revealed) {
                    val hasNext = index + 1 < total
                    Button(
                        onClick = if (hasNext) ::next else onHome,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LxColors.Gold, contentColor = LxColors.CtaText),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Text(
                            if (hasNext) "Phiếu tiếp theo (còn ${total - index - 1})" else "Hết phiếu · Về trang đầu",
                            fontWeight = FontWeight.Bold, fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}

private class Flake(val x: Float, val y: Float, val vx: Float, val vy: Float, val spin: Float, val bornMs: Long, val light: Boolean)

/**
 * Phiếu cào: số tiền nằm dưới lớp bạc vẽ offscreen; nét cào vẽ bằng BlendMode.Clear để đục lỗ.
 * Độ phủ đo trên lưới [GRID_COLS]x[GRID_ROWS] ô, đủ [REVEAL_AT] thì lớp bạc tan, số tiền nảy lên.
 */
@Composable
private fun ScratchCard(amount: Long, onRevealed: () -> Unit, modifier: Modifier) {
    val audio = AudioManager.getInstance(LocalContext.current)
    val scope = rememberCoroutineScope()
    val path = remember { Path() }
    var version by remember { mutableIntStateOf(0) } // đổi mỗi nét cào để Canvas vẽ lại
    val cleared = remember { BooleanArray(GRID_COLS * GRID_ROWS) }
    var done by remember { mutableStateOf(false) }
    val foil = remember { Animatable(1f) }
    val pop = remember { Animatable(0f) }
    val flakes = remember { mutableStateListOf<Flake>() }
    var nowMs by remember { mutableLongStateOf(0L) }
    val measurer = rememberTextMeasurer()
    val shine by rememberInfiniteTransition(label = "shine").animateFloat(
        0f, 1f, infiniteRepeatable(tween(2400, easing = LinearEasing)), label = "s"
    )

    LaunchedEffect(Unit) {
        while (true) {
            withFrameNanos { nowMs = it / 1_000_000 }
            if (flakes.any { nowMs - it.bornMs > 700 }) flakes.removeAll { nowMs - it.bornMs > 700 }
        }
    }

    TicketFrame(modifier) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                val s = 1f + 0.18f * pop.value
                scaleX = s; scaleY = s
            }
        ) {
            AmountText(formatVnd(amount), 40.sp, Modifier.padding(horizontal = 10.dp))
            Text("Lộc đầu xuân", color = InkRed.copy(alpha = 0.7f), fontFamily = BeVietnamPro, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        }

        Canvas(
            Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(8.dp))
                .graphicsLayer {
                    compositingStrategy = CompositingStrategy.Offscreen // bắt buộc để BlendMode.Clear đục xuyên lớp bạc
                    alpha = foil.value
                    val s = lerp(1.06f, 1f, foil.value)
                    scaleX = s; scaleY = s
                }
                .pointerInput(Unit) {
                    val brush = 34.dp.toPx()
                    val cellW = size.width / GRID_COLS.toFloat()
                    val cellH = size.height / GRID_ROWS.toFloat()
                    var last = Offset.Unspecified
                    var lastSound = 0L
                    var lastBuzz = 0L

                    fun mark(p: Offset) {
                        val r = brush / 2f
                        val c0 = ((p.x - r) / cellW).toInt().coerceIn(0, GRID_COLS - 1)
                        val c1 = ((p.x + r) / cellW).toInt().coerceIn(0, GRID_COLS - 1)
                        val r0 = ((p.y - r) / cellH).toInt().coerceIn(0, GRID_ROWS - 1)
                        val r1 = ((p.y + r) / cellH).toInt().coerceIn(0, GRID_ROWS - 1)
                        for (row in r0..r1) for (col in c0..c1) {
                            if (hypot((col + 0.5f) * cellW - p.x, (row + 0.5f) * cellH - p.y) <= r) cleared[row * GRID_COLS + col] = true
                        }
                    }

                    fun scratch(p: Offset, start: Boolean) {
                        if (done) return
                        if (start || last == Offset.Unspecified) {
                            path.moveTo(p.x, p.y); path.lineTo(p.x + 0.1f, p.y)
                            mark(p)
                        } else {
                            path.lineTo(p.x, p.y)
                            // Rê nhanh thì điểm thưa: nội suy để lưới không bỏ sót ô.
                            val steps = max(1, ((p - last).getDistance() / (brush / 3f)).toInt())
                            for (s in 1..steps) mark(last + (p - last) * (s / steps.toFloat()))
                        }
                        last = p
                        version++

                        val now = System.nanoTime() / 1_000_000
                        if (now - lastSound > 70) {
                            audio.playSfx("scratch", 0.75f, 0.8f + Random.nextFloat() * 0.5f); lastSound = now
                            repeat(2) {
                                flakes += Flake(
                                    p.x, p.y, (Random.nextFloat() - 0.5f) * 260f, -Random.nextFloat() * 160f,
                                    (Random.nextFloat() - 0.5f) * 900f, now, Random.nextBoolean()
                                )
                            }
                        }
                        if (now - lastBuzz > 120) { audio.vibratePull(0.1f); lastBuzz = now }

                        if (cleared.count { it } >= cleared.size * REVEAL_AT) {
                            done = true
                            onRevealed()
                            scope.launch { foil.animateTo(0f, tween(480, easing = FastOutSlowInEasing)) }
                            scope.launch {
                                pop.animateTo(1f, tween(160))
                                pop.animateTo(0f, spring(dampingRatio = 0.3f, stiffness = 300f))
                            }
                        }
                    }

                    awaitEachGesture {
                        val down = awaitFirstDown()
                        down.consume()
                        scratch(down.position, start = true)
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) break
                            change.consume()
                            scratch(change.position, start = false)
                        }
                        last = Offset.Unspecified
                    }
                }
        ) {
            version // đọc để vẽ lại khi có nét mới
            drawFoil(if (version == 0) shine else -1f)
            val label = measurer.measure(
                "CÀO ĐỂ NHẬN LỘC",
                TextStyle(fontFamily = BalooFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color(0xFF6E737D), letterSpacing = 2.sp)
            )
            drawText(label, topLeft = Offset((size.width - label.size.width) / 2f, (size.height - label.size.height) / 2f))
            drawPath(
                path, Color.Black,
                style = Stroke(width = 34.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                blendMode = BlendMode.Clear
            )
        }

        // Vụn bạc văng ra theo ngón tay.
        Canvas(Modifier.fillMaxSize()) {
            flakes.forEach { f ->
                val t = (nowMs - f.bornMs) / 1000f
                if (t < 0f) return@forEach
                // Vận tốc theo dp/s, trọng lực 700 dp/s².
                val x = f.x + f.vx * t * density
                val y = f.y + (f.vy * t + 700f * t * t) * density
                val a = (1f - t / 0.7f).coerceIn(0f, 1f)
                rotate(f.spin * t, Offset(x, y)) {
                    drawRect(
                        (if (f.light) Color(0xFFEDEFF3) else Color(0xFF9EA3AE)).copy(alpha = a),
                        Offset(x - 2.dp.toPx(), y - 3.dp.toPx()), Size(4.dp.toPx(), 6.dp.toPx())
                    )
                }
            }
        }
    }
}
