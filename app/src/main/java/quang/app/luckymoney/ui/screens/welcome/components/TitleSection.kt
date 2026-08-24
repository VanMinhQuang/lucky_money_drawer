package quang.app.luckymoney.ui.screens.welcome.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import quang.app.luckymoney.ui.theme.BalooFontFamily
import quang.app.luckymoney.ui.theme.BeVietnamPro
import quang.app.luckymoney.ui.theme.LxColors

// =====================================================================
//  .title / .divider / .tagline
// =====================================================================
@Composable
internal fun TitleBlock() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TitleSpan("LÌ", delayMs = 500)
            TitleSpan("XÌ", delayMs = 620)
            TitleSpan("TẾT", delayMs = 740)
        }
        DividerWithDiamond()
        Tagline()
    }
}

/** span rise-in: @keyframes riseIn, .7s cubic-bezier(.2,.9,.25,1) forwards, staggered delay */
@Composable
private fun TitleSpan(text: String, delayMs: Int) {
    val alpha = remember { Animatable(0f) }
    val translateY = remember { Animatable(22f) }
    val scale = remember { Animatable(0.92f) }
    LaunchedEffect(Unit) {
        delay(delayMs.toLong())
        val spec = tween<Float>(700, easing = CubicBezierEasing(0.2f, 0.9f, 0.25f, 1f))
        launch { alpha.animateTo(1f, spec) }
        launch { translateY.animateTo(0f, spec) }
        scale.animateTo(1f, spec)
    }
    Text(
        text = text,
        fontFamily = BalooFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 46.sp,
        style = TextStyle(
            brush = Brush.verticalGradient(
                listOf(LxColors.GoldLight, LxColors.Gold, Color(0xFFC9932C))
            )
        ),
        modifier = Modifier.graphicsLayer {
            this.alpha = alpha.value
            translationY = translateY.value
            scaleX = scale.value
            scaleY = scale.value
        }
    )
}

/** .divider — fadeIn .7s delay .95s, "◆" ở giữa */
@Composable
private fun DividerWithDiamond() {
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(950)
        alpha.animateTo(1f, tween(700))
    }
    Box(
        modifier = Modifier
            .padding(vertical = 12.dp)
            .width(120.dp)
            .height(1.dp)
            .graphicsLayer { this.alpha = alpha.value }
            .background(
                Brush.horizontalGradient(listOf(Color.Transparent, LxColors.Gold, Color.Transparent))
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "◆",
            fontSize = 8.sp,
            color = LxColors.GoldLight,
            modifier = Modifier
                .background(Color(0xFF6E0F14))
                .padding(horizontal = 6.dp)
        )
    }
}

/** .tagline — fadeIn .7s delay 1.05s */
@Composable
private fun Tagline() {
    val alpha = remember { Animatable(0f) }
    val translateY = remember { Animatable(8f) }
    LaunchedEffect(Unit) {
        delay(1050)
        val spec = tween<Float>(700)
        launch { alpha.animateTo(1f, spec) }
        translateY.animateTo(0f, spec)
    }
    Text(
        text = "Chạm phong bao để rút lộc may mắn đầu năm",
        fontFamily = BeVietnamPro,
        fontWeight = FontWeight.Medium,
        fontSize = 14.5.sp,
        color = LxColors.Cream.copy(alpha = 0.82f),
        textAlign = TextAlign.Center,
        modifier = Modifier.graphicsLayer {
            this.alpha = alpha.value
            translationY = translateY.value
        }
    )
}
