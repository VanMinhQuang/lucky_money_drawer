package quang.app.luckymoney.ui.screens.selection



import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import quang.app.luckymoney.ui.components.FallingPetals
import quang.app.luckymoney.ui.components.GlowPulse
import quang.app.luckymoney.ui.components.TwinklingGlints
import quang.app.luckymoney.ui.screens.selection.components.EnvelopePage
import quang.app.luckymoney.ui.screens.welcome.components.EyebrowText
import quang.app.luckymoney.ui.theme.LxColors
import quang.app.luckymoney.ui.theme.TetRedDeep
import quang.app.luckymoney.ui.viewmodel.MainViewModel
import quang.app.luckymoney.utils.AudioManager
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun EnvelopeSelectionScreen(
    viewModel: EnvelopeSelectionViewModel = hiltViewModel(),
    mainViewModel: MainViewModel = hiltViewModel(),
    onReset: () -> Unit
) {
    val context = LocalContext.current
    val audioManager = remember { AudioManager.getInstance(context) }
    val pageStates by viewModel.pageStates.collectAsStateWithLifecycle()
    val mainUiState by mainViewModel.uiState.collectAsStateWithLifecycle()


    val envelopeCount = mainUiState.envelopeCount
    val pagerState = rememberPagerState(initialPage = 0) { envelopeCount.coerceAtLeast(1) }
    val scope = rememberCoroutineScope()

    var lastPage by remember { mutableIntStateOf(0) }

    LaunchedEffect(pagerState.currentPage, envelopeCount) {
        if (envelopeCount <= 0) return@LaunchedEffect

        if (pagerState.currentPage != lastPage) {
            audioManager.playSfx("pop")
            lastPage = pagerState.currentPage
        }

        viewModel.ensurePage(pagerState.currentPage)
        val nextPage = pagerState.currentPage + 1
        if (nextPage < envelopeCount) viewModel.ensurePage(nextPage)
    }

    val allRevealed = remember(pageStates, envelopeCount) {
        if (envelopeCount <= 0) false
        else (0 until envelopeCount).all { pageStates[it]?.revealed == true }
    }

    val currentEnvelope = pageStates[pagerState.currentPage] ?: EnvelopeSelectionUiState()

    val swipeEnabled = !(currentEnvelope.opened && !currentEnvelope.revealed)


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
            EyebrowText()
            Spacer(Modifier.height(8.dp))

            if (envelopeCount > 0) {
                HorizontalPager(
                    state = pagerState,
                    userScrollEnabled = swipeEnabled,
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) { page ->
                    val uiState = pageStates[page] ?: EnvelopeSelectionUiState()
                    val isLastEnvelope = page == envelopeCount - 1
                    EnvelopePage(
                        page = page,
                        uiState = uiState,
                        viewModel = viewModel,

                        onRequestNext = if (isLastEnvelope) null else {
                            { scope.launch { pagerState.animateScrollToPage(page + 1) } }
                        }
                    )
                }
            }

            AnimatedVisibility(
                visible = allRevealed,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut()
            ) {
                TextButton(
                    onClick = {
                        viewModel.resetSelection()
                        onReset()
                    },
                    modifier = Modifier
                        .padding(bottom = 32.dp)
                        .background(LxColors.Gold, RoundedCornerShape(99.dp))
                        .padding(horizontal = 24.dp)
                ) {
                    Text(
                        "Bắt đầu lại",
                        color = Color(0xFF7E1418),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}
