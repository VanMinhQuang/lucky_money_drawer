package quang.app.luckymoney.ui.screens.setup.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
    bagTranslate: () -> Offset, // lambda: chỉ đọc ở pha draw, không recompose mỗi frame
    bagScale: () -> Float,
    totalCount: Int,
    totalAmount: Long,
    onBagPositioned: (LayoutCoordinates) -> Unit,
    onHandOutClick: () -> Unit,
    onBagClick: () -> Unit, // Thêm sự kiện click vào túi
    modifier: Modifier = Modifier
) {
    if (!visible) return

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .onGloballyPositioned(onBagPositioned)
                    .graphicsLayer {
                        val t = bagTranslate()
                        val s = bagScale()
                        translationX = t.x
                        translationY = t.y
                        scaleX = s
                        scaleY = s
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onBagClick() }
            ) {
                MoneyBagArt(modifier = Modifier.size(160.dp))
            }

            Spacer(Modifier.height(24.dp))

            AnimatedVisibility(
                visible = settled,
                enter = fadeIn(tween(600)) + slideInVertically(tween(600)) { 20 }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = buildString {
                            append("Bạn đã chuẩn bị ")
                            append(totalCount)
                            append(" phong bao — tổng ")
                            append(MoneyUtils.groupThousands(totalAmount.toString()))
                            append(" ₫")
                        },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = LxColors.Cream.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 20.dp, start = 32.dp, end = 32.dp)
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
                            .padding(horizontal = 42.dp, vertical = 16.dp)
                    ) {
                        Text(
                            "Phát tiền tết thôi!",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = LxColors.CtaText
                        )
                    }
                }
            }
        }
    }
}
