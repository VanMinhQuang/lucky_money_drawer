package quang.app.luckymoney.ui.components.envelope
import android.annotation.SuppressLint
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import quang.app.luckymoney.R

@SuppressLint("UseOfNonLambdaOffsetOverload")
@Composable
internal fun TetCard(
    visual: CardVisualState,
    modifier: Modifier = Modifier
) {
    val moveSpec = tween<Dp>(visual.moveDurationMs, easing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f))
    val rotationSpec = tween<Float>(visual.moveDurationMs, easing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f))

    val animX by animateDpAsState(visual.target.x, moveSpec, label = "cardX")
    val animY by animateDpAsState(visual.target.y, moveSpec, label = "cardY")
    val animRotation by animateFloatAsState(visual.target.rotationDeg, rotationSpec, label = "cardRotation")
    val animScale by animateFloatAsState(visual.target.scale, tween(500), label = "cardScale")

    Box(
        modifier = modifier
            .size(CardsGeo.CardWidth, CardsGeo.CardHeight)
            .offset(x = animX, y = animY)
            .graphicsLayer {
                rotationZ = animRotation
                scaleX = animScale; scaleY = animScale
            }
    ) {
        Image(
            painter = painterResource(id = R.drawable.envelope_closed),
            contentDescription = null,
            modifier = Modifier.fillMaxSize()
        )
    }
}
