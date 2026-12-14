package quang.app.luckymoney.ui.screens.selection.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.util.lerp
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import quang.app.luckymoney.ui.screens.selection.EnvelopeSelectionUiState
import quang.app.luckymoney.ui.screens.selection.EnvelopeSelectionViewModel
import quang.app.luckymoney.ui.theme.BeVietnamPro
import quang.app.luckymoney.ui.theme.LxColors
import quang.app.luckymoney.utils.AudioManager
import kotlin.math.absoluteValue

private const val PEEK_DP = -48
private const val MAX_PULL_DP = -150
private const val COMPLETE_THRESHOLD_DP = -100

private val settleEasing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)
private val flapEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val countEasing = CubicBezierEasing(0.1f, 0.6f, 0.2f, 1f)
private const val DRAG_RESISTANCE = 0.3f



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
    val sealScale = remember(page) { Animatable(1f) }
    val dragAnim = remember(page) { Animatable(hiddenY) }
    // 0..1: tờ tiền nhấc ra trước phong bao (spring, có nảy) và số tiền đếm lên.
    val reveal = remember(page) { Animatable(0f) }
    val count = remember(page) { Animatable(0f) }
    // true khi người dùng vừa thả tay mở: chạy hiệu ứng. false khi vuốt quay lại trang cũ: nhảy thẳng tới cuối.
    var freshReveal by remember(page) { mutableStateOf(false) }
    var lastTickPx by remember(page) { mutableFloatStateOf(0f) }

    LaunchedEffect(uiState.opened, uiState.revealed) {
        when {
            uiState.revealed -> {
                flapRotation.snapTo(-165f)
                dragAnim.snapTo(maxPullPx)
                if (freshReveal) {
                    freshReveal = false
                    launch { count.animateTo(1f, tween(900, easing = countEasing)) }
                    reveal.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 220f))
                } else {
                    count.snapTo(1f)
                    reveal.snapTo(1f)
                }
            }

            uiState.opened -> {
                audioManager.playSfx("pull")
                // Nhấn đồng xu niêm phong (phồng lên rồi thả) trước khi nắp lật: cho người chạm thấy "đã bẻ niêm".
                sealScale.animateTo(1.18f, tween(140, easing = settleEasing))
                launch { sealScale.animateTo(1f, tween(220, easing = settleEasing)) }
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
                audioManager.vibrateReveal()
                freshReveal = true
                dragAnim.animateTo(maxPullPx, tween(200, easing = settleEasing))
                viewModel.onMoneyRevealed(page)
            } else {
                dragAnim.animateTo(peekYPx, tween(450, easing = settleEasing))
            }
        }
    }

    fun handleDrag(deltaPx: Float) {
        val next = (dragAnim.value + deltaPx * DRAG_RESISTANCE).coerceIn(maxPullPx, hiddenY)
        scope.launch { dragAnim.snapTo(next) }
        // progress tính tới mốc thả-là-mở, không phải tới đỉnh: rung mạnh nhất đúng lúc nên thả tay.
        val progress = ((next - peekYPx) / (completeThresholdPx - peekYPx)).coerceIn(0f, 1f)
        // Nhịp rung dày dần: cách 14dp lúc mới kéo, còn 3dp khi chạm mốc.
        val stepPx = with(density) { lerp(14f, 3f, progress).dp.toPx() }
        if (progress > 0f && (next - lastTickPx).absoluteValue >= stepPx) {
            lastTickPx = next
            audioManager.vibratePull(progress)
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
                dragOffsetPx = { dragAnim.value },
                sealScale = { sealScale.value },
                reveal = { reveal.value },
                count = { count.value },
                amount = uiState.envelope.amount,
                formattedAmount = uiState.formattedAmount,
                onOpenTap = {
                    viewModel.onEnvelopeTapped(page)
                },
                onDrag = ::handleDrag,
                onDragReleased = ::handleDragReleased
            )
        }

        ResultCaption(
            visible = uiState.revealed,
            onReplay = onRequestNext, // null ở phong bao cuối: hiện "đã mở hết", không có nút chết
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
