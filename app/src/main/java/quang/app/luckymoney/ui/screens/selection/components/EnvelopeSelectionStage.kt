package quang.app.luckymoney.ui.screens.selection.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import quang.app.luckymoney.ui.components.MoneyBill
import quang.app.luckymoney.ui.screens.setup.components.EnvelopeFlap
import quang.app.luckymoney.ui.screens.setup.components.EnvelopeFront
import quang.app.luckymoney.ui.screens.setup.components.EnvelopeMouth
import quang.app.luckymoney.ui.screens.setup.components.StuffGeo
import quang.app.luckymoney.ui.theme.LuckyMoneyTheme


@Composable
fun EnvelopeSelectionStage(
    opened: Boolean,
    flapTucked: Boolean,
    revealed: Boolean,
    flapRotationDeg: () -> Float,
    dragOffsetPx: () -> Float,
    sealScale: () -> Float,
    reveal: () -> Float,
    count: () -> Float,
    amount: Long,
    formattedAmount: String,
    onOpenTap: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragReleased: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(width = 230.dp, height = 300.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = !opened
            ) { onOpenTap() },
        contentAlignment = Alignment.BottomCenter
    ) {
        // Khi tiền bật ra: phong bao lún xuống và mờ bớt để tờ tiền thành tâm điểm.
        val sink = Modifier.graphicsLayer {
            val p = reveal()
            alpha = 1f - 0.45f * p
            translationY = 36.dp.toPx() * p
        }
        EnvelopeBackDecor(modifier = sink
            .zIndex(1f)
            .offset(y = (-20).dp))
        EnvelopeBackDecorAlt(modifier = sink
            .zIndex(1f)
            .offset(y = (-20).dp))

        // Bóng miệng bao chỉ hiện khi nắp đã lật lên, không lòi ra trên nắp lúc còn đóng.
        EnvelopeMouth(
            modifier = sink
                .graphicsLayer { alpha = (-flapRotationDeg() / 60f).coerceIn(0f, 1f) }
                .align(Alignment.BottomCenter)
                .size(StuffGeo.MouthWidth, StuffGeo.MouthHeight)
                .zIndex(2f)
                .offset(y = (-180).dp)
        )

        MoneyBill(
            offsetPx = dragOffsetPx,
            opened = flapTucked, // chỉ kéo được (và hiện "Kéo lên") khi nắp đã lật xong
            revealed = revealed,
            reveal = reveal,
            count = count,
            amount = amount,
            formattedAmount = formattedAmount,
            onDrag = onDrag,
            onDragReleased = onDragReleased,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .size(StuffGeo.BillWidth, StuffGeo.BillHeight)
                .zIndex(if (revealed) 7f else 3f)
        )

        EnvelopeFront(
            modifier = sink
                .align(Alignment.BottomCenter)
                .size(StuffGeo.EnvWidth, StuffGeo.EnvHeight)
                .zIndex(4f)
                .offset(y = (-20).dp)
        )

        // Vẽ đè lên trên khi đóng; sau khi lật xong (flapTucked) thì "chui"
        // xuống dưới cùng — khớp với hành vi z-index swap trong bản HTML gốc.
        EnvelopeFlap(
            rotationDeg = flapRotationDeg,
            sealScale = sealScale,
            modifier = sink
                .align(Alignment.BottomCenter)
                .size(StuffGeo.FlapWidth, StuffGeo.FlapHeight)
                .zIndex(if (flapTucked) 0f else 5f)
                .offset(y = (-54).dp)
        )
    }
}


@Composable
fun EnvelopeBackDecor(modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(196.dp, 184.dp)
            .graphicsLayer { rotationZ = -7f; alpha = 0.5f }
            .background(Color(0xFF5C0C10), RoundedCornerShape(16.dp))
    )
}

@Composable
fun EnvelopeBackDecorAlt(modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(196.dp, 184.dp)
            .graphicsLayer { rotationZ = 4f; alpha = 0.55f }
            .background(Color(0xFF8E181D), RoundedCornerShape(16.dp))
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF7E1418)
@Composable
fun EnvelopeSelectionStagePreview() {
    LuckyMoneyTheme {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            EnvelopeSelectionStage(
                opened = false,
                flapTucked = false,
                revealed = false,
                flapRotationDeg = { 0f },
                dragOffsetPx = { 0f },
                sealScale = { 1f },
                reveal = { 0f },
                count = { 0f },
                amount = 500_000L,
                formattedAmount = "500,000đ",
                onOpenTap = {},
                onDrag = {},
                onDragReleased = {}
            )
        }
    }
}
