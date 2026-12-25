package quang.app.luckymoney.ui.screens.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import quang.app.luckymoney.R
import quang.app.luckymoney.ui.components.rememberFittedFontSize
import quang.app.luckymoney.ui.theme.BalooFontFamily
import quang.app.luckymoney.ui.theme.BeVietnamPro
import quang.app.luckymoney.ui.theme.LxColors
import quang.app.luckymoney.ui.theme.TetRedDeep
import quang.app.luckymoney.utils.MoneyUtils
import quang.app.luckymoney.utils.showToast
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.random.Random

internal val InkRed = Color(0xFFA81E24)
private val PaperTop = Color(0xFFFFF6E8)
private val PaperBottom = Color(0xFFFFE3B5)
internal const val MAX_VISIBLE_STICKS = 14

internal val GameBackground = Brush.verticalGradient(0f to TetRedDeep, 0.55f to LxColors.BgMid, 1f to LxColors.BgBottom)

/** Lớp bạc cào: kim loại xước chéo + vệt sáng [shine] 0..1 lướt ngang (âm = không vẽ). */
internal fun DrawScope.drawFoil(shine: Float = -1f) {
    drawRect(
        Brush.linearGradient(
            listOf(Color(0xFFB8BCC6), Color(0xFFEDEFF3), Color(0xFF9EA3AE), Color(0xFFD9DCE2)),
            start = Offset.Zero, end = Offset(size.width, size.height)
        )
    )
    val step = 12.dp.toPx()
    var x = -size.height
    while (x < size.width) {
        drawLine(Color.White.copy(alpha = 0.2f), Offset(x, size.height), Offset(x + size.height, 0f), 2.5.dp.toPx())
        x += step
    }
    if (shine >= 0f) {
        val cx = (shine * 1.6f - 0.3f) * size.width
        val half = 50.dp.toPx()
        drawRect(
            Brush.linearGradient(
                listOf(Color.Transparent, Color.White.copy(alpha = 0.6f), Color.Transparent),
                start = Offset(cx - half, 0f), end = Offset(cx + half, size.height)
            )
        )
    }
}

internal fun formatVnd(amount: Long) = MoneyUtils.groupThousands(amount.toString()) + " ₫"

/**
 * Ống quẻ (design/svg/tube_*.svg) kèm các thẻ quẻ cắm bên trong.
 * Thứ tự vẽ: lòng ống -> thẻ -> thân ống, nên phần dưới thẻ tự bị thân ống che.
 * Hệ toạ độ theo viewport SVG 180 đơn vị ngang; khung cao 340 đơn vị (120 phía trên cho thẻ ló ra).
 * [stickLayer] cộng thêm chuyển động riêng cho từng thẻ (gốc xoay ở đáy thẻ, đã đặt sẵn góc xoè).
 */
@Composable
internal fun StickTube(
    width: Dp,
    sticks: Int,
    modifier: Modifier = Modifier,
    stickLayer: GraphicsLayerScope.(index: Int, unitPx: Float) -> Unit = { _, _ -> },
) {
    val u = width / 180f
    val n = sticks.coerceIn(0, MAX_VISIBLE_STICKS)
    val tubeBack = painterResource(R.drawable.tube_back)
    val stick = painterResource(R.drawable.stick)
    Box(modifier.size(width, u * 340f)) {
        Image(tubeBack, null, Modifier.offset(y = u * 120f).size(u * 180f, u * 220f), contentScale = ContentScale.FillBounds)
        val spacing = if (n > 0) minOf(12f, 100f / n) else 0f
        repeat(n) { i ->
            val k = i - (n - 1) / 2f
            Image(
                stick, null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .offset(x = u * (90f + k * spacing - 7f), y = u * 30f)
                    .size(u * 14f, u * 200f)
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0.5f, 1f)
                        rotationZ = k * (24f / n)
                        stickLayer(i, u.toPx())
                    }
            )
        }
        Image(
            painterResource(R.drawable.tube_front), "Ống quẻ",
            Modifier.offset(y = u * 120f).size(u * 180f, u * 220f), contentScale = ContentScale.FillBounds
        )
    }
}

/** Phiếu cào (design/svg/scratch_ticket.svg). [content] nằm đúng ô cào x30..270, y64..168. */
@Composable
internal fun TicketFrame(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit = {}) {
    BoxWithConstraints(modifier.aspectRatio(300f / 190f)) {
        val titleSize = (maxWidth.value * 0.06f).sp
        Image(painterResource(R.drawable.scratch_ticket), "Phiếu cào lộc", Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
        Box(
            Modifier.offset(y = maxHeight * (14f / 190f)).fillMaxWidth().height(maxHeight * (38f / 190f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "PHIẾU CÀO LỘC", color = LxColors.GoldLight, fontFamily = BalooFontFamily, fontWeight = FontWeight.ExtraBold,
                fontSize = titleSize, letterSpacing = 1.sp, maxLines = 1
            )
        }
        Box(
            Modifier.offset(x = maxWidth * 0.1f, y = maxHeight * (64f / 190f)).size(maxWidth * 0.8f, maxHeight * (104f / 190f)),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}

/** Lá quẻ giấy: nơi ghi tiền lúc chuẩn bị và hiện tiền lúc xin quẻ. */
@Composable
internal fun FortuneSlip(title: String, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    BoxWithConstraints(
        modifier
            .aspectRatio(1.7f)
            .shadow(14.dp, shape)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(PaperTop, PaperBottom)))
            .border(3.dp, LxColors.BillTop, shape)
            .padding(6.dp)
            .border(1.dp, LxColors.Gold, RoundedCornerShape(10.dp))
            .padding(4.dp)
    ) {
        val headerHeight = maxHeight * 0.26f
        val titleSize = (maxWidth.value * 0.065f).sp
        Column(Modifier.fillMaxSize()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(headerHeight)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Brush.verticalGradient(listOf(LxColors.FrontTop, LxColors.FrontBottom))),
                contentAlignment = Alignment.Center
            ) {
                Text(title, color = LxColors.GoldLight, fontFamily = BalooFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = titleSize)
            }
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center, content = content)
        }
    }
}

/** Số tiền viết tay lên lá quẻ/phiếu: chữ đỏ mực, tự co để luôn 1 dòng. */
@Composable
internal fun AmountText(text: String, maxFontSize: TextUnit, modifier: Modifier = Modifier, color: Color = InkRed) {
    BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val style = TextStyle(fontFamily = BalooFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = maxFontSize, color = color, textAlign = TextAlign.Center)
        val size = rememberFittedFontSize(text, style, constraints.maxWidth)
        Text(text, style = style.copy(fontSize = size), maxLines = 1, softWrap = false)
    }
}

/** Đếm từ 0 lên [amount] khi [start] bật. */
@Composable
internal fun CountUpAmount(amount: Long, start: Boolean, maxFontSize: TextUnit, modifier: Modifier = Modifier) {
    val p = remember { Animatable(0f) }
    LaunchedEffect(start) { if (start) p.animateTo(1f, tween(1100, easing = FastOutSlowInEasing)) }
    // Đo cỡ chữ theo số cuối để chữ không nhảy cỡ khi đang đếm.
    BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val style = TextStyle(fontFamily = BalooFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = maxFontSize, color = InkRed, textAlign = TextAlign.Center)
        val size = rememberFittedFontSize(formatVnd(amount), style, constraints.maxWidth)
        Text(formatVnd((amount * p.value).roundToLong()), style = style.copy(fontSize = size), maxLines = 1, softWrap = false)
    }
}

private val VndSuffix = androidx.compose.ui.text.input.VisualTransformation { text ->
    TransformedText(AnnotatedString(text.text + if (text.isEmpty()) "" else " ₫"), object : OffsetMapping {
        override fun originalToTransformed(offset: Int) = offset
        override fun transformedToOriginal(offset: Int) = minOf(offset, text.length)
    })
}

/** Ô nhập tiền: chỉ nhận số, tự chèn dấu chấm hàng nghìn, chặn quá [MoneyUtils.MAX_ENVELOPE_AMOUNT]. */
@Composable
internal fun AmountField(
    digits: String,
    onDigits: (String) -> Unit,
    onDone: () -> Unit,
    focusRequester: FocusRequester,
    fontSize: TextUnit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val text = if (digits.isEmpty()) "" else MoneyUtils.groupThousands(digits)
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        if (text.isEmpty()) {
            Text("Nhập số tiền", color = InkRed.copy(alpha = 0.35f), fontFamily = BeVietnamPro, fontWeight = FontWeight.SemiBold, fontSize = fontSize * 0.55f)
        }
        BasicTextField(
            value = TextFieldValue(text, TextRange(text.length)),
            onValueChange = { v ->
                val d = MoneyUtils.normalizeAmountDigits(v.text)
                if (d == null) showToast("Mỗi phần tối đa ${formatVnd(MoneyUtils.MAX_ENVELOPE_AMOUNT)}") else onDigits(d)
            },
            enabled = enabled,
            singleLine = true,
            visualTransformation = VndSuffix,
            textStyle = TextStyle(fontFamily = BalooFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = fontSize, color = InkRed, textAlign = TextAlign.Center),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            cursorBrush = SolidColor(InkRed),
            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester)
        )
    }
}

@Composable
internal fun GameTopBar(title: String, onBack: (() -> Unit)?, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(top = 26.dp, start = 22.dp, end = 22.dp), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack, "Quay lại", tint = LxColors.Cream.copy(alpha = 0.75f),
                modifier = Modifier.size(24.dp).clickable(remember { MutableInteractionSource() }, null, onClick = onBack)
            )
        } else Spacer(Modifier.width(24.dp))
        Text(
            title, color = LxColors.GoldLight, fontFamily = BalooFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp,
            textAlign = TextAlign.Center, modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(24.dp))
    }
}

@Composable
internal fun HintText(text: String, modifier: Modifier = Modifier) {
    Text(
        text, color = LxColors.Cream.copy(alpha = 0.88f), fontFamily = BeVietnamPro, fontWeight = FontWeight.Medium,
        fontSize = 14.5.sp, textAlign = TextAlign.Center, modifier = modifier.fillMaxWidth().padding(horizontal = 30.dp)
    )
}

/** Hào quang xoay chậm sau vật vừa lộ lộc. */
@Composable
internal fun SunburstGlow(modifier: Modifier = Modifier) {
    val spin by rememberInfiniteTransition(label = "sun").animateFloat(
        0f, 360f, infiniteRepeatable(tween(14_000, easing = LinearEasing)), label = "spin"
    )
    Canvas(modifier) {
        val r = size.minDimension / 2f
        drawCircle(Brush.radialGradient(listOf(LxColors.GoldLight.copy(alpha = 0.55f), Color.Transparent), center, r), r)
        rotate(spin) {
            val rays = 14
            repeat(rays) { i ->
                val a0 = (i * 2f * PI / rays).toFloat()
                val a1 = a0 + (PI / rays * 0.6f).toFloat()
                val path = Path().apply {
                    moveTo(center.x, center.y)
                    lineTo(center.x + r * cos(a0), center.y + r * sin(a0))
                    lineTo(center.x + r * cos(a1), center.y + r * sin(a1))
                    close()
                }
                drawPath(path, Brush.radialGradient(listOf(LxColors.Gold.copy(alpha = 0.35f), Color.Transparent), center, r))
            }
        }
    }
}

private class Piece(val angle: Float, val speed: Float, val spin: Float, val flutter: Float, val color: Color, val w: Float, val h: Float)

private val ConfettiColors = listOf(LxColors.Gold, LxColors.GoldLight, LxColors.Mai, LxColors.FrontTop, LxColors.Cream)

/** Pháo giấy bung từ tâm mỗi khi [trigger] tăng (0 = chưa bắn). */
@Composable
internal fun ConfettiBurst(trigger: Int, modifier: Modifier = Modifier) {
    if (trigger == 0) return
    val pieces = remember(trigger) {
        List(80) {
            Piece(
                angle = (-PI / 2 + (Random.nextFloat() - 0.5f) * PI * 1.6).toFloat(),
                speed = 500f + Random.nextFloat() * 900f,
                spin = (Random.nextFloat() - 0.5f) * 1440f,
                flutter = 4f + Random.nextFloat() * 8f,
                color = ConfettiColors.random(),
                w = 6f + Random.nextFloat() * 5f,
                h = 9f + Random.nextFloat() * 8f
            )
        }
    }
    val t = remember(trigger) { Animatable(0f) }
    LaunchedEffect(trigger) { t.animateTo(1f, tween(2400, easing = LinearEasing)) }
    Canvas(modifier) {
        val sec = t.value * 2.4f
        val d = density
        pieces.forEach { p ->
            // dp/s, trọng lực 1100 dp/s², cản không khí nhẹ.
            val drag = 1f / (1f + sec * 0.9f)
            val x = center.x + cos(p.angle) * p.speed * sec * drag * d
            val y = center.y + (sin(p.angle) * p.speed * sec * drag + 550f * sec * sec) * d
            val alpha = if (t.value > 0.7f) (1f - t.value) / 0.3f else 1f
            rotate(p.spin * sec, Offset(x, y)) {
                scale(cos(sec * p.flutter), 1f, Offset(x, y)) {
                    drawRect(p.color.copy(alpha = alpha), Offset(x - p.w * d / 2, y - p.h * d / 2), Size(p.w * d, p.h * d))
                }
            }
        }
    }
}
