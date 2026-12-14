package quang.app.luckymoney.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.tooling.preview.Preview
import quang.app.luckymoney.ui.theme.BalooFontFamily
import quang.app.luckymoney.utils.MoneyUtils
import kotlin.math.roundToLong
import quang.app.luckymoney.ui.theme.LuckyMoneyTheme
import quang.app.luckymoney.ui.theme.LxColors
import quang.app.luckymoney.ui.screens.setup.components.CoinSeal
import quang.app.luckymoney.ui.theme.MoneyGreen
import quang.app.luckymoney.ui.theme.TetGold

@Composable
fun MoneyBill(
    offsetPx: () -> Float,
    opened: Boolean,
    revealed: Boolean,
    formattedAmount: String,
    reveal: () -> Float = { if (revealed) 1f else 0f },
    count: () -> Float = { if (revealed) 1f else 0f },
    amount: Long = 0L,
    onDrag: (deltaPx: Float) -> Unit,
    onDragReleased: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .offset(y = (-20).dp)
            .size(150.dp, 168.dp)
            .graphicsLayer {
                // Tiền bật ra: hạ xuống trước miệng phong bao và phóng to (spring nảy từ bên gọi).
                val p = reveal()
                translationY = offsetPx() + 64.dp.toPx() * p
                val s = 1f + 0.3f * p
                scaleX = s; scaleY = s
            }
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
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.verticalGradient(listOf(LxColors.BillTop, LxColors.BillBottom)))
                .border(2.dp, LxColors.Gold, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier.padding(top = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CoinSeal(modifier = Modifier.size(34.dp))
                Spacer(Modifier.height(14.dp))
                val amountStyle = remember {
                    TextStyle(
                        fontFamily = BalooFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        color = LxColors.GoldLight,
                        textAlign = TextAlign.Center
                    )
                }
                // Số lớn (tới 99.999.999 ₫) hoặc cỡ chữ hệ thống lớn: co chữ, luôn 1 dòng, không bị cắt.
                // Cỡ chữ tính theo số cuối cùng để chữ không nhảy cỡ khi đang đếm.
                BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val fitted = rememberFittedFontSize(formattedAmount, amountStyle, constraints.maxWidth)
                    AmountText(revealed, amount, count, amountStyle.copy(fontSize = fitted))
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Lộc đầu xuân",
                    fontSize = 12.sp,
                    color = LxColors.Cream.copy(alpha = 0.8f)
                )
            }

        }
    }
}

/** Số tiền đếm từ 0 lên: tách riêng để chỉ Text này recompose mỗi khung hình khi đếm. */
@Composable
private fun AmountText(revealed: Boolean, amount: Long, count: () -> Float, style: TextStyle) {
    val text = if (revealed) {
        MoneyUtils.groupThousands((amount * count().coerceIn(0f, 1f)).roundToLong().toString()) + "\u00A0₫"
    } else "•••••••"
    Text(text = text, style = style, maxLines = 1, softWrap = false)
}

/** Mũi tên "Kéo lên" nảy nhẹ: gợi ý thao tác, chỉ chạy khi đã mở và chưa reveal (tự dừng khi xong). */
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
            "Kéo lên", fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
            color = LxColors.GoldLight,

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
                offsetPx = { 0f },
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
                offsetPx = { 0f },
                opened = true,
                revealed = true,
                formattedAmount = "500,000đ",
                onDrag = {},
                onDragReleased = {}
            )
        }
    }
}
