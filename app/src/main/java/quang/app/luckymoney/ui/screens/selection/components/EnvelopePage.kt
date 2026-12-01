package quang.app.luckymoney.ui.screens.selection.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import quang.app.luckymoney.ui.screens.selection.EnvelopeSelectionUiState
import quang.app.luckymoney.ui.screens.selection.EnvelopeSelectionViewModel
import quang.app.luckymoney.ui.theme.BeVietnamPro
import quang.app.luckymoney.ui.theme.LxColors
import quang.app.luckymoney.utils.AudioManager
import kotlin.math.absoluteValue
import kotlin.time.Duration.Companion.milliseconds

private const val PEEK_DP = -48
private const val MAX_PULL_DP = -150
private const val COMPLETE_THRESHOLD_DP = -100

private val settleEasing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)
private val flapEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)



@Composable
fun EnvelopePage(page: Int,
                 uiState: EnvelopeSelectionUiState,
                 viewModel: EnvelopeSelectionViewModel,
                 onRequestNext: (() -> Unit)?,
                 modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val audioManager = remember { AudioManager.getInstance(context) }
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val hiddenY = 0f
    val peekYPx = with(density) { PEEK_DP.dp.toPx() }
    val maxPullPx = with(density) { MAX_PULL_DP.dp.toPx() }
    val completeThresholdPx = with(density) { COMPLETE_THRESHOLD_DP.dp.toPx() }

    val flapRotation = remember(page) { Animatable(0f) }
    val dragAnim = remember(page) { Animatable(hiddenY) }

    LaunchedEffect(uiState.opened, uiState.revealed) {
        when {
            uiState.revealed -> {
                // trang đã hoàn tất từ trước (vuốt quay lại) -> nhảy thẳng
                // tới trạng thái cuối, không replay animation
                flapRotation.snapTo(-165f)
                dragAnim.snapTo(maxPullPx)
            }

            uiState.opened -> {
                audioManager.playSfx("pull")
                flapRotation.animateTo(-165f, tween(850, easing = flapEasing))
                viewModel.onFlapOpenFinished(page)
                dragAnim.animateTo(peekYPx, tween(450, easing = settleEasing))
            }
        }
    }

    fun handleDragReleased() {
        scope.launch {
            if (dragAnim.value <= completeThresholdPx) {
                audioManager.playSfx("success")
                dragAnim.animateTo(maxPullPx, tween(450, easing = settleEasing))
                delay(460.milliseconds)
                viewModel.onMoneyRevealed(page)
            } else {
                dragAnim.animateTo(peekYPx, tween(450, easing = settleEasing))
            }
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HintText(text = uiState.hintText)

        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            EnvelopeSelectionStage(
                opened = uiState.opened,
                flapTucked = uiState.flapTucked,
                revealed = uiState.revealed,
                flapRotationDeg = { flapRotation.value },
                dragOffsetPx = dragAnim.value,
                formattedAmount = uiState.formattedAmount,
                onOpenTap = {
                    viewModel.onEnvelopeTapped(page)
                },
                onDrag = { deltaPx ->
                    val resistance = 0.3f
                    val next = (dragAnim.value + (deltaPx * resistance)).coerceIn(maxPullPx, hiddenY)

                    // Chỉ play sound nếu di chuyển một khoảng đáng kể (ví dụ 10dp) để tạo cảm giác game-like
                    if ((next - dragAnim.value).absoluteValue > with(density) { 10.dp.toPx() }) {
                        audioManager.playSfx("pull")
                    }

                    scope.launch {
                        dragAnim.snapTo(next)

                        val progress = if (peekYPx != maxPullPx) {
                            ((dragAnim.value - peekYPx) / (maxPullPx - peekYPx)).coerceIn(0f, 1f)
                        } else 0f
                        if (progress > 0f) {
                            audioManager.vibratePull(progress * 2.0f)
                        }
                    }
                },
                onDragReleased = ::handleDragReleased
            )
        }

        ResultCaption(
            visible = uiState.revealed,
            formattedAmount = uiState.formattedAmount,
            onReplay = {
                onRequestNext?.invoke()
            },
            modifier = Modifier.padding(horizontal = 20.dp)
        )
    }
}


@Composable
fun HintText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontFamily = BeVietnamPro,
        fontWeight = FontWeight.Medium,
        fontSize = 14.5.sp,
        color = LxColors.Cream.copy(alpha = 0.88f),
        textAlign = TextAlign.Center,
        modifier = modifier.padding(horizontal = 24.dp)
    )
}
