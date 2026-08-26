package quang.app.luckymoney.ui.screens.selection.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import quang.app.luckymoney.ui.theme.BalooFontFamily
import quang.app.luckymoney.ui.theme.LxColors

@Composable
fun ResultCaption(
    visible: Boolean,
    formattedAmount: String,
    onReplay: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val alpha = remember { Animatable(0f) }
    val offsetY = remember { Animatable(10f) }
    LaunchedEffect(visible) {
        if (visible) {
            launch { alpha.animateTo(1f, tween(500)) }
            offsetY.animateTo(0f, tween(500))
        } else {
            alpha.snapTo(0f)
            offsetY.snapTo(10f)
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .padding(horizontal = 28.dp, vertical = 24.dp)
            .graphicsLayer {
                this.alpha = alpha.value
                translationY = offsetY.value
            }
    ) {
        Text("Bạn vừa nhận được", fontSize = 13.5.sp, color = LxColors.Cream.copy(alpha = 0.75f))
        Text(
            text = formattedAmount,
            fontFamily = BalooFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 26.sp,
            style = TextStyle(
                brush = Brush.verticalGradient(
                    listOf(
                        LxColors.GoldLight,
                        LxColors.Gold,
                        Color(0xFFC9932C)
                    )
                )
            )
        )
        if (onReplay != null) {
            Text(
                "Mở phong bao khác",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = LxColors.Cream.copy(alpha = 0.7f),
                textDecoration = TextDecoration.Underline,
                modifier = Modifier
                    .padding(6.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        enabled = visible
                    ) { onReplay() }
            )
        } else {
            Text(
                "🎉 Bạn đã mở hết phong bao rồi!",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = LxColors.Cream.copy(alpha = 0.7f),
                modifier = Modifier.padding(6.dp)
            )
        }
    }
}