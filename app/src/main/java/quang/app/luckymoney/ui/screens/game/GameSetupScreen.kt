package quang.app.luckymoney.ui.screens.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import quang.app.luckymoney.R
import quang.app.luckymoney.ui.navigation.GameKind
import quang.app.luckymoney.ui.theme.BalooFontFamily
import quang.app.luckymoney.ui.theme.BeVietnamPro
import quang.app.luckymoney.ui.theme.LxColors
import quang.app.luckymoney.utils.AudioManager
import quang.app.luckymoney.utils.showToast
import kotlin.math.PI
import kotlin.math.sin

/**
 * Điền tiền cho từng quẻ / từng phiếu cào.
 * Quẻ: lá quẻ cuộn lại thành thẻ tre rồi rơi vào ống. Phiếu: lớp bạc phủ kín số tiền rồi phiếu bay vào xấp.
 */
@Composable
fun GameSetupScreen(kind: GameKind, onBack: () -> Unit, onDone: (List<Long>) -> Unit) {
    val isStick = kind == GameKind.STICK
    val audio = AudioManager.getInstance(LocalContext.current)
    val scope = rememberCoroutineScope()
    val focus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    var amounts by rememberSaveable { mutableStateOf(emptyList<Long>()) }
    var digits by rememberSaveable { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    val cover = remember { Animatable(0f) } // cuộn lá quẻ / phủ bạc
    val fly = remember { Animatable(0f) }   // bay vào ống / xấp
    val enter = remember { Animatable(1f) } // món mới trượt vào
    val bump = remember { Animatable(0f) }  // ống / xấp nảy khi đón
    var itemRect by remember { mutableStateOf<Rect?>(null) }
    var targetRect by remember { mutableStateOf<Rect?>(null) }

    LaunchedEffect(Unit) {
        delay(350)
        runCatching { focus.requestFocus() }
    }

    fun confirm() {
        if (busy) return
        val amount = digits.toLongOrNull() ?: 0L
        if (amount <= 0L) {
            showToast("Hãy nhập số tiền lớn hơn 0 ₫ nhé")
            return
        }
        busy = true
        scope.launch {
            audio.playSfx("pull")
            cover.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
            audio.playSfx("whoosh")
            fly.animateTo(1f, tween(620, easing = CubicBezierEasing(0.45f, -0.15f, 0.6f, 1f)))
            amounts = amounts + amount
            digits = ""
            audio.playSfx(if (isStick) "stick_drop" else "scratch", rate = if (isStick) 1f else 0.7f)
            audio.vibratePull(0.7f)
            launch {
                bump.snapTo(1f)
                bump.animateTo(0f, spring(dampingRatio = 0.28f, stiffness = 380f))
            }
            fly.snapTo(0f); cover.snapTo(0f); enter.snapTo(0f)
            enter.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow))
            busy = false
        }
    }

    fun finish() {
        if (busy) return
        val typed = digits.toLongOrNull() ?: 0L
        val all = if (typed > 0) amounts + typed else amounts
        if (all.isEmpty()) showToast(if (isStick) "Hãy bỏ ít nhất 1 quẻ vào ống nhé" else "Hãy chuẩn bị ít nhất 1 phiếu nhé")
        else {
            focusManager.clearFocus() // đóng bàn phím trước khi sang màn trộn
            onDone(all)
        }
    }

    val noun = if (isStick) "quẻ" else "phiếu"
    Box(Modifier.fillMaxSize().background(GameBackground)) {
        Column(Modifier.fillMaxSize().imePadding()) {
            GameTopBar(if (isStick) "Chuẩn bị quẻ" else "Chuẩn bị phiếu cào", onBack)
            HintText(
                if (isStick) "Ghi số tiền lên lá quẻ rồi bỏ vào ống" else "Ghi số tiền lên phiếu rồi phủ lớp bạc",
                Modifier.padding(top = 8.dp)
            )

            // ---- món đang chuẩn bị ----
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                fun flyDelta(): Offset {
                    val from = itemRect ?: return Offset.Zero
                    val to = targetRect ?: return Offset.Zero
                    // Quẻ nhắm miệng ống (y = 142/340 khung ống), phiếu nhắm giữa xấp.
                    val ty = if (isStick) to.top + to.height * 0.3f else to.center.y
                    return Offset(to.center.x - from.center.x, ty - from.center.y)
                }

                Box(
                    Modifier
                        .fillMaxWidth(0.84f)
                        .widthIn(max = 340.dp)
                        .onGloballyPositioned { itemRect = it.boundsInRoot() }
                        .graphicsLayer {
                            val e = enter.value
                            translationX = (1f - e) * size.width * 1.1f
                            rotationZ = (1f - e) * 14f
                            if (isStick) {
                                // Lá quẻ cuộn dọc thành một nét rồi nhường chỗ cho thẻ tre.
                                val c = cover.value
                                scaleY = lerp(1f, 0.06f, c)
                                scaleX = lerp(1f, 0.55f, c)
                                alpha = if (fly.value > 0f) 0f else 1f
                            } else {
                                val f = fly.value
                                val d = flyDelta()
                                translationX += d.x * f
                                translationY = d.y * f - sin(f * PI.toFloat()) * 90.dp.toPx()
                                val s = lerp(1f, 0.3f, f)
                                scaleX = s; scaleY = s
                                rotationZ += -20f * f
                                alpha = if (f > 0.85f) (1f - f) / 0.15f else 1f
                            }
                        }
                ) {
                    val field = @Composable {
                        AmountField(
                            digits = digits,
                            onDigits = { if (!busy) digits = it },
                            onDone = ::confirm,
                            focusRequester = focus,
                            fontSize = 34.sp,
                            enabled = true,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                    if (isStick) {
                        FortuneSlip("Quẻ số ${amounts.size + 1}") { field() }
                    } else {
                        TicketFrame {
                            field()
                            // Lớp bạc phủ từ trái sang phải đúng ô cào.
                            Canvas(Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp))) {
                                val w = size.width * cover.value
                                if (w > 0f) clipRect(right = w) { drawFoil(cover.value) }
                            }
                        }
                    }
                }

                if (isStick) {
                    // Thẻ tre hiện ra từ lá quẻ đã cuộn, dựng đứng rồi lao vào miệng ống.
                    Image(
                        painterResource(R.drawable.stick), null, contentScale = ContentScale.FillBounds,
                        modifier = Modifier
                            .size(16.dp, 220.dp)
                            .graphicsLayer {
                                val c = cover.value
                                val f = fly.value
                                alpha = when {
                                    c < 0.5f -> 0f
                                    f > 0.8f -> (1f - f) / 0.2f
                                    else -> ((c - 0.5f) / 0.3f).coerceAtMost(1f)
                                }
                                val d = flyDelta()
                                translationX = d.x * f
                                translationY = d.y * f - sin(f * PI.toFloat()) * 70.dp.toPx()
                                rotationZ = lerp(90f, 0f, (f / 0.45f).coerceAtMost(1f))
                                val s = lerp(lerp(0.4f, 1.2f, c), 0.4f, f)
                                scaleX = s; scaleY = s
                            }
                    )
                }
            }

            // ---- ống quẻ / xấp phiếu + tổng ----
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Box(
                    Modifier
                        .onGloballyPositioned { targetRect = it.boundsInRoot() }
                        .graphicsLayer {
                            val b = bump.value
                            scaleX = 1f + 0.12f * b; scaleY = 1f - 0.08f * b
                            transformOrigin = TransformOrigin(0.5f, 1f)
                        }
                ) {
                    if (isStick) {
                        StickTube(80.dp, amounts.size) { i, u ->
                            // Quẻ mới nhất bật lên khi vừa rơi vào ống.
                            if (i == (amounts.size - 1).coerceAtMost(MAX_VISIBLE_STICKS - 1)) translationY = -u * 40f * bump.value
                        }
                    } else {
                        TicketDeck(amounts.size)
                    }
                }
                Spacer(Modifier.width(18.dp))
                Column(Modifier.padding(bottom = 12.dp)) {
                    Text("${amounts.size} $noun", color = LxColors.GoldLight, fontFamily = BalooFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp)
                    Text(
                        "Tổng ${formatVnd(amounts.sum())}", color = LxColors.Cream.copy(alpha = 0.85f),
                        fontFamily = BeVietnamPro, fontWeight = FontWeight.Medium, fontSize = 14.sp
                    )
                }
            }

            Row(
                Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 20.dp, top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = ::confirm,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LxColors.Gold, contentColor = LxColors.CtaText),
                    modifier = Modifier.weight(1f).height(52.dp)
                ) { Text(if (isStick) "Bỏ vào ống" else "Phủ bạc", fontWeight = FontWeight.Bold, fontSize = 15.sp) }
                Button(
                    onClick = ::finish,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LxColors.FlapGradTop, contentColor = LxColors.GoldLight),
                    modifier = Modifier.weight(1f).height(52.dp)
                ) { Text(if (isStick) "Trộn quẻ" else "Xáo phiếu", fontWeight = FontWeight.Bold, fontSize = 15.sp) }
            }
        }
    }
}

/** Xấp phiếu cào: tối đa 5 tờ chồng lệch nhau; chưa có tờ nào thì hiện bóng mờ. */
@Composable
internal fun TicketDeck(count: Int, modifier: Modifier = Modifier) {
    val ticket = painterResource(R.drawable.scratch_ticket)
    Box(modifier.size(112.dp, 96.dp).clipToBounds(), contentAlignment = Alignment.BottomCenter) {
        if (count == 0) Image(ticket, null, Modifier.size(100.dp, 63.dp).graphicsLayer { alpha = 0.25f })
        repeat(count.coerceAtMost(5)) { i ->
            Image(
                ticket, null,
                Modifier
                    .size(100.dp, 63.dp)
                    .offset(y = (-5 * i).dp)
                    .graphicsLayer { rotationZ = if (i % 2 == 0) -i * 2.5f else i * 2.5f }
            )
        }
    }
}
