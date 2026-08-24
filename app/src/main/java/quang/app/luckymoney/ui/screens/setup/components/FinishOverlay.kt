package quang.app.luckymoney.ui.screens.setup.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import quang.app.luckymoney.ui.theme.LxColors
import quang.app.luckymoney.utils.MoneyUtils

/**
 * Overlay hiện ra sau khi phong bao + input UI đã ẩn hết. [bagTranslate]/[bagScale] do Screen
 * điều khiển bằng kỹ thuật FLIP (đo vị trí túi nhỏ, đặt túi to y hệt vị trí đó rồi animate về giữa).
 */
@Composable
internal fun FinishOverlay(
    visible: Boolean,
    settled: Boolean,
    bagTranslate: Offset,
    bagScale: Float,
    totalCount: Int,
    totalAmount: Long,
    onBagPositioned: (LayoutCoordinates) -> Unit,
    onHandOutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!visible) return

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = 1f },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .onGloballyPositioned(onBagPositioned)
                    .graphicsLayer {
                        translationX = bagTranslate.x
                        translationY = bagTranslate.y
                        scaleX = bagScale
                        scaleY = bagScale
                    }
            ) {
                MoneyBagArt(modifier = Modifier.size(150.dp))
            }

            Spacer(Modifier.height(18.dp))

            if (settled) {
                Text(
                    text = buildString {
                        append("Bạn đã chuẩn bị ")
                        append(totalCount)
                        append(" phong bao — tổng ")
                        append(MoneyUtils.groupThousands(totalAmount.toString()))
                        append(" ₫")
                    },
                    fontSize = 14.5.sp,
                    color = LxColors.Cream.copy(alpha = 0.85f),
                    modifier = Modifier.padding(bottom = 18.dp, start = 24.dp, end = 24.dp)
                )

                Box(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(listOf(LxColors.GoldLight, LxColors.Gold)),
                            RoundedCornerShape(999.dp)
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onHandOutClick() }
                        .padding(horizontal = 38.dp, vertical = 15.dp)
                ) {
                    Text(
                        "Phát tiền tết thôi!",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = LxColors.CtaText
                    )
                }
            }
        }
    }
}
