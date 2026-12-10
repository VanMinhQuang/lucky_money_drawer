package quang.app.luckymoney.ui.screens.setup.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.insert
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.zIndex
import quang.app.luckymoney.ui.components.rememberFittedFontSize
import quang.app.luckymoney.ui.theme.BalooFontFamily
import quang.app.luckymoney.ui.theme.LuckyMoneyTheme
import quang.app.luckymoney.ui.theme.LxColors
import quang.app.luckymoney.utils.MoneyUtils

/**
 * Tờ tiền có thể nhập số — [offsetDp] do Screen điều khiển (0 = ẩn, [StuffGeo.OpenOffset] = đã trồi ra hết).
 * Textfield nằm ĐÚNG vị trí hiển thị số tiền trên tiền, y hệt yêu cầu.
 *
 * [offsetDp] là lambda để giá trị animation chỉ được đọc ở pha draw (graphicsLayer) —
 * không làm recompose cả màn hình mỗi frame.
 */
@Composable
internal fun MoneyBillInput(
    offsetDp: () -> Float,
    digits: String,
    editable: Boolean,
    limitShakeTrigger: Int,
    focusRequester: FocusRequester,
    onValueChange: (String) -> Unit,
    onConfirmKey: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shakeX = remember { Animatable(0f) }
    LaunchedEffect(limitShakeTrigger) {
        if (limitShakeTrigger == 0) return@LaunchedEffect
        val spec = tween<Float>(45, easing = LinearEasing)
        shakeX.snapTo(0f)
        shakeX.animateTo(-6f, spec); shakeX.animateTo(6f, spec)
        shakeX.animateTo(-4f, spec); shakeX.animateTo(4f, spec)
        shakeX.animateTo(0f, spec)
    }

    Box(
        modifier = modifier
            .offset(x = StuffGeo.BillX, y = StuffGeo.BillTopY)
            .size(StuffGeo.BillWidth, StuffGeo.BillHeight)
            .zIndex(3f)
            .graphicsLayer {
                translationY = offsetDp().dp.toPx()
                translationX = shakeX.value.dp.toPx()
            }
    ) {
        BillInner(
            digits = digits,
            editable = editable,
            focusRequester = focusRequester,
            onValueChange = onValueChange,
            onConfirmKey = onConfirmKey
        )
    }
}

private val AmountFontSize = 23.sp
private val AmountMinFontSize = 10.sp
private val CurrencySuffixFontSize = 15.sp

@Composable
private fun BillInner(
    digits: String,
    editable: Boolean,
    focusRequester: FocusRequester,
    onValueChange: (String) -> Unit,
    onConfirmKey: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.verticalGradient(listOf(LxColors.BillTop, LxColors.BillBottom)))
            .border(2.dp, LxColors.Gold, RoundedCornerShape(14.dp))
    ) {
        BillDiagonalPattern(modifier = Modifier.fillMaxSize())

        // Bố cục dọc khớp với tờ tiền ở màn rút lộc (MoneyBill): đồng xu → 14dp → số tiền → 6dp → nhãn.
        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(listOf(LxColors.GoldLight, LxColors.Gold, LxColors.BagCoinBottom))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("囍", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7E1418))
            }

            Spacer(Modifier.height(14.dp))

            AmountField(
                digits = digits,
                editable = editable,
                focusRequester = focusRequester,
                onValueChange = onValueChange,
                onConfirmKey = onConfirmKey,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
            )

            Text(
                "LỘC ĐẦU XUÂN", fontSize = 11.sp, letterSpacing = 1.2.sp,
                color = LxColors.Cream.copy(alpha = 0.6f),
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        Text(
            "✦ ✦ ✦", fontSize = 11.sp, color = LxColors.GoldLight.copy(alpha = 0.5f),
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp)
        )
    }
}

/**
 * Ô nhập số + hậu tố "₫". Cỡ chữ tự co lại để LUÔN hiện trọn số (kể cả khi người dùng bật
 * cỡ chữ hệ thống lớn) — tránh trường hợp ô cuộn ngang và chỉ lộ phần đuôi của số.
 *
 * Bộ đệm của ô chỉ chứa chữ số thô; dấu chấm ngăn cách do [ThousandsDots] vẽ ra lúc hiển thị.
 * Phím bị từ chối (vượt mức) được huỷ ngay trong bộ đệm bằng [InputTransformation], nên số
 * hiển thị, số trong bàn phím/accessibility và [digits] của ViewModel luôn là một.
 */
@Composable
private fun AmountField(
    digits: String,
    editable: Boolean,
    focusRequester: FocusRequester,
    onValueChange: (String) -> Unit,
    onConfirmKey: () -> Unit,
    modifier: Modifier = Modifier
) {
    val baseStyle = remember {
        TextStyle(
            fontFamily = BalooFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = AmountFontSize,
            color = LxColors.GoldLight,
            textAlign = TextAlign.Right
        )
    }
    val suffixStyle = remember {
        TextStyle(
            fontWeight = FontWeight.Bold,
            fontSize = CurrencySuffixFontSize,
            color = LxColors.GoldLight.copy(alpha = 0.85f)
        )
    }

    val state = rememberTextFieldState(digits)
    // ViewModel → ô: ví dụ reset về rỗng sau khi phong bao bay vào túi.
    LaunchedEffect(digits) {
        if (state.text.toString() != digits) state.setTextAndPlaceCursorAtEnd(digits)
    }
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val filter = remember {
        InputTransformation {
            val proposed = asCharSequence().toString()
            latestOnValueChange(proposed) // ViewModel lưu số hợp lệ, hoặc rung + toast nếu vượt mức
            val normalized = MoneyUtils.normalizeAmountDigits(proposed)
            when {
                normalized == null -> revertAllChanges()
                normalized != proposed -> replace(0, length, normalized)
            }
        }
    }

    BoxWithConstraints(modifier = modifier) {
        val density = LocalDensity.current
        val measurer = rememberTextMeasurer(cacheSize = 2)
        val suffixPx = remember(density) { measurer.measure(" ₫", suffixStyle, maxLines = 1).size.width }
        val cursorReservePx = with(density) { 4.dp.roundToPx() }
        val fontSize = rememberFittedFontSize(
            text = MoneyUtils.groupThousands(digits),
            style = baseStyle,
            maxWidthPx = constraints.maxWidth - suffixPx - cursorReservePx,
            minFontSize = AmountMinFontSize
        )

        BasicTextField(
            state = state,
            enabled = editable,
            inputTransformation = filter,
            outputTransformation = ThousandsDots,
            lineLimits = TextFieldLineLimits.SingleLine,
            // Chiều cao dòng cố định theo cỡ gốc để nhãn bên dưới không "nhảy" khi chữ co lại.
            textStyle = baseStyle.copy(fontSize = fontSize, lineHeight = AmountFontSize * 1.2f),
            cursorBrush = SolidColor(LxColors.GoldLight),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            onKeyboardAction = { onConfirmKey() },
            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
            decorator = { innerTextField ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.weight(1f)) {
                        innerTextField()
                    }
                    Text(" ₫", style = suffixStyle, maxLines = 1)
                }
            }
        )
    }
}

/** "1234567" → "1.234.567" chỉ ở lớp hiển thị; chèn từ phải sang để vị trí phía trước không đổi. */
private val ThousandsDots = OutputTransformation {
    var i = length - 3
    while (i > 0) {
        insert(i, ".")
        i -= 3
    }
}

@Composable
private fun BillDiagonalPattern(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stripe = 12.dp.toPx()
        val diag = size.width + size.height
        var offset = -size.height
        while (offset < diag) {
            drawLine(
                color = LxColors.GoldLight.copy(alpha = 0.05f),
                start = Offset(offset, size.height),
                end = Offset(offset + size.height, 0f),
                strokeWidth = stripe * 0.4f
            )
            offset += stripe
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF9A0000)
@Composable
private fun MoneyBillInputPreview() {
    LuckyMoneyTheme {
        Box(modifier = Modifier.size(StuffGeo.CardWidth, StuffGeo.CardHeight)) {
            MoneyBillInput(
                offsetDp = { StuffGeo.OpenOffset },
                digits = "99999999",
                editable = true,
                limitShakeTrigger = 0,
                focusRequester = remember { FocusRequester() },
                onValueChange = {},
                onConfirmKey = {}
            )
        }
    }
}
