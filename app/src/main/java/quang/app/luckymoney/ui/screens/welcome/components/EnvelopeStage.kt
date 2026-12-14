package quang.app.luckymoney.ui.screens.welcome.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.delay
import quang.app.luckymoney.R
import quang.app.luckymoney.ui.screens.setup.components.EnvBackLayer
import quang.app.luckymoney.ui.theme.LxColors

/**
 * Phong bao ở màn chào (design/svg/envelope_closed.svg). Vào màn: phóng từ 0.6 và xoay về thẳng.
 * Chạm: lún nhẹ rồi sang màn chuẩn bị, đúng như dòng hướng dẫn "chạm phong bao".
 */
@Composable
internal fun EnvelopeStage(onTap: () -> Unit, modifier: Modifier = Modifier) {
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(150)
        entrance.animateTo(1f, tween(1000, easing = CubicBezierEasing(0.34f, 1.4f, 0.4f, 1f)))
    }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(if (pressed) 0.95f else 1f, tween(120), label = "press")

    Box(
        modifier = modifier
            .size(230.dp)
            .graphicsLayer {
                val p = entrance.value
                alpha = p.coerceIn(0f, 1f)
                val s = lerp(0.6f, 1f, p) * pressScale
                scaleX = s; scaleY = s
                rotationZ = lerp(-8f, 0f, p)
            }
            .clickable(
                interactionSource = interaction,
                indication = null, // phản hồi chạm là độ lún pressScale, không dùng ripple hình vuông
                role = Role.Button,
                onClickLabel = "Chuẩn bị phong bao",
                onClick = onTap
            ),
        contentAlignment = Alignment.Center
    ) {
        EnvBackLayer(-7f, LxColors.EnvBack1, 0.5f, Modifier.size(196.dp, 184.dp))
        EnvBackLayer(4f, LxColors.EnvBack2, 0.55f, Modifier.size(196.dp, 184.dp))
        Image(
            painter = painterResource(R.drawable.envelope_closed),
            contentDescription = "Phong bao lì xì",
            modifier = Modifier.size(196.dp, 184.dp)
        )
    }
}
