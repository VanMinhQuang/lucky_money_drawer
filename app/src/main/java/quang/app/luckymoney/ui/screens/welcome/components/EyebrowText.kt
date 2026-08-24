package quang.app.luckymoney.ui.screens.welcome.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import quang.app.luckymoney.ui.theme.BeVietnamPro
import quang.app.luckymoney.ui.theme.LxColors

// =====================================================================
//  .eyebrow  ( @keyframes fadeDown, .7s delay .25s )
// =====================================================================
@Composable
internal fun EyebrowText() {
    val alpha = remember { Animatable(0f) }
    val offsetY = remember { Animatable(-10f) }
    LaunchedEffect(Unit) {
        delay(250)
        val spec = tween<Float>(700, easing = FastOutSlowInEasing)
        launch { alpha.animateTo(1f, spec) }
        offsetY.animateTo(0f, spec)
    }
    Text(
        text = "✦ Chúc Mừng Năm Mới ✦",
        color = LxColors.GoldLight,
        fontFamily = BeVietnamPro,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.5.sp,
        letterSpacing = 2.2.sp,
        modifier = Modifier.graphicsLayer {
            this.alpha = alpha.value
            translationY = offsetY.value
        }
    )
}
