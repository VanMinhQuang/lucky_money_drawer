package quang.app.luckymoney.ui.screens.shuffle

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import quang.app.luckymoney.ui.components.RadialGradientBackground
import quang.app.luckymoney.ui.components.envelope.CardsGeo
import quang.app.luckymoney.ui.components.envelope.ScatterSpec
import quang.app.luckymoney.ui.components.envelope.TetCard
import quang.app.luckymoney.ui.components.envelope.buildCardVisualState
import quang.app.luckymoney.ui.components.envelope.generateScatterSpecs
import quang.app.luckymoney.ui.screens.setup.components.FallingPetals
import quang.app.luckymoney.ui.screens.setup.components.GlowPulse
import quang.app.luckymoney.ui.screens.setup.components.TwinklingGlints
import quang.app.luckymoney.ui.theme.*
import quang.app.luckymoney.utils.AudioManager
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun ShuffleScreen(
    onShuffleComplete: () -> Unit,
    viewModel: ShuffleViewModel = viewModel()
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val audioManager = remember { AudioManager.getInstance(context) }
    val scatterSpecs = remember(uiState.shuffleCycle) { generateScatterSpecs(CardsGeo.CARD_COUNT) }

    LaunchedEffect(Unit) {
        repeat(6) {
            audioManager.playSfx("page_swipe")
            delay(500.milliseconds)
        }
        if (uiState.phase == ShufflePhase.SETTLED) {
            onShuffleComplete()
        }    }




    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(0f to TetRedDeep, 0.55f to LxColors.BgMid, 1f to LxColors.BgBottom))

    ) {
        GlowPulse()
        FallingPetals()
        TwinklingGlints()

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(36.dp))
            ShuffleEyebrowText()
            ShuffleHintText(text = uiState.hintText, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Box(modifier = Modifier.size(CardsGeo.DeckWidth, CardsGeo.DeckHeight)) {
                    repeat(CardsGeo.CARD_COUNT) { index ->
                        val visual = buildCardVisualState(
                            phase = uiState.phase,
                            index = index,
                            total = CardsGeo.CARD_COUNT,
                            scatter = scatterSpecs.getOrElse(index) { ScatterSpec(0.dp, 0.dp, 0f) }
                        )
                        TetCard(
                            visual = visual, modifier = Modifier.align(Alignment.Center),

                        )
                    }
                }
            
            }
        }


    }
}


@Composable
internal fun ShuffleEyebrowText() {
    Text(
        text = "✦ Xào Thiệp Đầu Xuân ✦",
        color = LxColors.GoldLight,
        fontFamily = BeVietnamPro,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.5.sp,
        letterSpacing = 2.2.sp
    )
}

/** hint-text — nội dung do ViewModel cấp, hiện ngay lập tức (không fade/delay), chỉ đổi nội dung tức thời theo từng phase. */
@Composable
internal fun ShuffleHintText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontFamily = BeVietnamPro,
        fontWeight = FontWeight.Medium,
        fontSize = 14.5.sp,
        color = LxColors.Cream.copy(alpha = 0.88f),
        textAlign = TextAlign.Center,
        modifier = modifier.padding(horizontal = 30.dp)
    )
}
