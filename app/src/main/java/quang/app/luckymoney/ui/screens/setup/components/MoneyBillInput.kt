package quang.app.luckymoney.ui.screens.setup.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.zIndex
import quang.app.luckymoney.ui.theme.BalooFontFamily
import quang.app.luckymoney.ui.theme.LuckyMoneyTheme
import quang.app.luckymoney.ui.theme.LxColors

/**
 * Tờ tiền có thể nhập số — [offsetDp] do Screen điều khiển (0 = ẩn, [StuffGeo.OpenOffset] = đã trồi ra hết).
 * Textfield nằm ĐÚNG vị trí hiển thị số tiền trên tiền, y hệt yêu cầu.
 */
@Composable
internal fun MoneyBillInput(
    offsetDp: Float,
    displayText: String,
    editable: Boolean,
    focusRequester: FocusRequester,
    onValueChange: (String) -> Unit,
    onConfirmKey: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .offset(x = StuffGeo.BillX, y = StuffGeo.BillTopY)
            .size(StuffGeo.BillWidth, StuffGeo.BillHeight)
            .zIndex(3f)
            .graphicsLayer { translationY = offsetDp.dp.toPx() }
    ) {
        BillInner(
            displayText = displayText,
            editable = editable,
            focusRequester = focusRequester,
            onValueChange = onValueChange,
            onConfirmKey = onConfirmKey
        )
    }
}

@Composable
private fun BillInner(
    displayText: String,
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

        Column(
            modifier = Modifier.fillMaxSize().padding(top = 20.dp),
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

            Row(verticalAlignment = Alignment.Bottom) {
                val fieldValue = TextFieldValue(text = displayText, selection = TextRange(displayText.length))
                Box(modifier = Modifier.width(120.dp), contentAlignment = Alignment.Center) {

                    BasicTextField(
                        value = fieldValue,
                        onValueChange = { onValueChange(it.text) },
                        enabled = editable,
                        singleLine = true,
                        textStyle = TextStyle(
                            fontFamily = BalooFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 23.sp,
                            color = LxColors.GoldLight,
                            textAlign = TextAlign.Right
                        ),
                        cursorBrush = SolidColor(LxColors.GoldLight),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { onConfirmKey() }),
                        modifier = Modifier.fillMaxSize().focusRequester(focusRequester),
                        decorationBox = { innerTextField ->
                            Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(top = 10.dp)) {
                                Box(modifier = Modifier.weight(1f)) {
                                    innerTextField()
                                }
                                Text(
                                    " ₫", fontSize = 15.sp, fontWeight = FontWeight.Bold,
                                    color = LxColors.GoldLight.copy(alpha = 0.85f)
                                )
                            }
                        }
                    )
                }
                Spacer(Modifier.width(4.dp))

            }

            Text(
                "LỘC ĐẦU XUÂN", fontSize = 11.sp, letterSpacing = 1.2.sp,
                color = LxColors.Cream.copy(alpha = 0.6f),
                modifier = Modifier.padding(top = 5.dp)
            )
        }

        Text(
            "✦ ✦ ✦", fontSize = 11.sp, color = LxColors.GoldLight.copy(alpha = 0.5f),
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp)
        )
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
                offsetDp = StuffGeo.OpenOffset,
                displayText = "500,000",
                editable = true,
                focusRequester = remember { FocusRequester() },
                onValueChange = {},
                onConfirmKey = {}
            )
        }
    }
}
