package quang.app.luckymoney.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.coroutines.launch
import quang.app.luckymoney.ui.theme.BalooFontFamily
import quang.app.luckymoney.ui.theme.LuckyMoneyTheme
import quang.app.luckymoney.ui.theme.LxColors
import quang.app.luckymoney.ui.theme.MoneyGreen
import quang.app.luckymoney.ui.theme.TetGold

@Composable
fun MoneyBill(
    offsetPx: Float,
    opened: Boolean,
    revealed: Boolean,
    formattedAmount: String,
    onDrag: (deltaPx: Float) -> Unit,
    onDragReleased: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scaleAnim = remember { Animatable(1f) }
    LaunchedEffect(revealed) {
        if (revealed) {
            scaleAnim.animateTo(
                1f,
                animationSpec = keyframes {
                    durationMillis = 550
                    1f at 0
                    1.07f at 165
                    0.97f at 330
                    1f at 550
                }
            )
        }
    }

    Box(
        modifier = modifier
            .offset(y = (-20).dp)
            .size(150.dp, 168.dp)
            .graphicsLayer { translationY = offsetPx }
            .pointerInput(opened, revealed) {
                if (!opened || revealed) return@pointerInput
                detectVerticalDragGestures(
                    onDragEnd = { onDragReleased() },
                    onDragCancel = { onDragReleased() },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        onDrag(dragAmount)
                    }
                )
            }
    ) {
        if (opened && !revealed) {
            GrabHint(modifier = Modifier.align(Alignment.TopCenter).offset(y = (-50).dp))
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { scaleX = scaleAnim.value; scaleY = scaleAnim.value }
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.verticalGradient(listOf(LxColors.BillTop, LxColors.BillBottom)))
                .border(2.dp, LxColors.Gold, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier.padding(top = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(
                            Brush.radialGradient(listOf(LxColors.GoldLight, LxColors.Gold, Color(0xFFB9852A))),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("囍", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFF7E1418))
                }
                Spacer(Modifier.height(14.dp))
                val amountText = if (revealed) formattedAmount else "•••••••"
                val amountStyle = remember(revealed) {
                    TextStyle(
                        fontFamily = BalooFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        color = LxColors.GoldLight,
                        textAlign = TextAlign.Center,
                        shadow = if (revealed) Shadow(LxColors.GoldLight.copy(alpha = 0.9f), blurRadius = 20f) else null
                    )
                }
                // Số lớn (tới 99.999.999 ₫) hoặc cỡ chữ hệ thống lớn: co chữ, luôn 1 dòng, không bị cắt.
                BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val fitted = rememberFittedFontSize(amountText, amountStyle, constraints.maxWidth)
                    Text(
                        text = amountText,
                        style = amountStyle.copy(fontSize = fitted),
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "LỘC ĐẦU XUÂN",
                    fontSize = 11.5.sp,
                    letterSpacing = 1.4.sp,
                    color = LxColors.Cream.copy(alpha = 0.65f)
                )
            }

            Text(
                "✦ ✦ ✦",
                fontSize = 12.sp,
                color = LxColors.GoldLight,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp)
                    .graphicsLayer { alpha = 0.55f }
            )

            GlowMask(revealed = revealed)
        }
    }
}

/** Mũi tên "KÉO LÊN" nảy nhẹ, chỉ hiện khi đã mở và chưa reveal. */
@Composable
fun GrabHint(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "hint")
    val bounce by infinite.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(650, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bounce"
    )
    Column(
        modifier = modifier.graphicsLayer { translationY = lerp(0f, -8f, bounce) },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("↑", fontSize = 18.sp, color = LxColors.GoldLight, fontWeight = FontWeight.Bold)
        Text(
            "KÉO LÊN", fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.8.sp, color = LxColors.GoldLight,

        )
    }
}

/**
 * Lớp glow trắng phủ lên mệnh giá: pulse + sweep chéo liên tục khi chưa
 * reveal; khi [revealed] chuyển true, "bừng sáng" rồi tan biến.
 */
@Composable
fun GlowMask(revealed: Boolean) {
    val infinite = rememberInfiniteTransition(label = "mask")
    val pulse by infinite.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    val sweep by infinite.animateFloat(
        -0.7f, 1.3f,
        infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "sweep"
    )
    val fadeAnim = remember { Animatable(1f) }
    val flashAnim = remember { Animatable(1f) }
    LaunchedEffect(revealed) {
        if (revealed) {
            flashAnim.animateTo(2.2f, tween(230))
            launch { fadeAnim.animateTo(0f, tween(420)) }
            flashAnim.animateTo(1f, tween(190))
        }
    }
    if (fadeAnim.value <= 0f) return

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .graphicsLayer { alpha = fadeAnim.value }
    ) {
        val brightness = lerp(1f, 1.12f, pulse) * flashAnim.value
        drawRect(
            brush = Brush.radialGradient(
                listOf(
                    Color.White.copy(alpha = (0.98f * brightness).coerceIn(0f, 1f)),
                    Color.White.copy(alpha = (0.86f * brightness).coerceIn(0f, 1f)),
                    Color.White.copy(alpha = (0.95f * brightness).coerceIn(0f, 1f))
                ),
                center = Offset(size.width / 2f, size.height * 0.2f),
                radius = size.width
            )
        )
        val sweepWidth = size.width * 0.45f
        val x = sweep * size.width
        drawRect(
            brush = Brush.linearGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.9f), Color.Transparent)),
            topLeft = Offset(x - sweepWidth / 2f, -size.height * 0.3f),
            size = Size(sweepWidth, size.height * 1.6f)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF7E1418)
@Composable
fun MoneyBillHiddenPreview() {
    LuckyMoneyTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(50.dp),
            contentAlignment = Alignment.Center
        ) {
            MoneyBill(
                offsetPx = 0f,
                opened = true,
                revealed = false,
                formattedAmount = "500,000đ",
                onDrag = {},
                onDragReleased = {}
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF7E1418)
@Composable
fun MoneyBillRevealedPreview() {
    LuckyMoneyTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(50.dp),
            contentAlignment = Alignment.Center
        ) {
            MoneyBill(
                offsetPx = 0f,
                opened = true,
                revealed = true,
                formattedAmount = "500,000đ",
                onDrag = {},
                onDragReleased = {}
            )
        }
    }
}
