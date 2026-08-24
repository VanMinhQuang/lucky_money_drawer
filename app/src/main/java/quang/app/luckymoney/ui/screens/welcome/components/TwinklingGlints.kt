package quang.app.luckymoney.ui.screens.welcome.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.StartOffsetType
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import quang.app.luckymoney.ui.screens.welcome.GlintSpec
import quang.app.luckymoney.ui.theme.LxColors
import kotlin.random.Random

// =====================================================================
//  .glint  ( @keyframes twinkle, 3.4s ease-in-out infinite, 12x random )
// =====================================================================
@Composable
internal fun TwinklingGlints() {
    val glints = remember {
        List(12) {
            GlintSpec(
                xFraction = 0.05f + Random.nextFloat() * 0.9f,
                yFraction = 0.06f + Random.nextFloat() * 0.7f,
                delayMs = (Random.nextFloat() * 3400).toInt()
            )
        }
    }
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val widthDp = maxWidth
        val heightDp = maxHeight
        glints.forEach { glint -> GlintView(glint, widthDp, heightDp) }
    }
}

@Composable
private fun GlintView(glint: GlintSpec, widthDp: Dp, heightDp: Dp) {
    val infinite = rememberInfiniteTransition(label = "glint")
    val t by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(-glint.delayMs, StartOffsetType.FastForward)
        ),
        label = "glintT"
    )
    val alpha = lerp(0.15f, 0.9f, t)
    val scale = lerp(0.7f, 1.25f, t)
    Box(
        modifier = Modifier
            .size(6.dp)
            .offset(x = widthDp * glint.xFraction, y = heightDp * glint.yFraction)
            .graphicsLayer {
                this.alpha = alpha
                scaleX = scale
                scaleY = scale
            }
            .background(
                Brush.radialGradient(listOf(LxColors.GoldLight, LxColors.Gold, Color.Transparent)),
                shape = CircleShape
            )
    )
}
