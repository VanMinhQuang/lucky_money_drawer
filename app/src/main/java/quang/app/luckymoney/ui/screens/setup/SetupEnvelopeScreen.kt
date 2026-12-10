package quang.app.luckymoney.ui.screens.setup

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import quang.app.luckymoney.data.models.StuffedEnvelope
import quang.app.luckymoney.ui.screens.setup.components.EnvBackLayer
import quang.app.luckymoney.ui.screens.setup.components.EnvelopeFlap
import quang.app.luckymoney.ui.screens.setup.components.EnvelopeFront
import quang.app.luckymoney.ui.screens.setup.components.EnvelopeListSheet
import quang.app.luckymoney.ui.screens.setup.components.EnvelopeMouth
import quang.app.luckymoney.ui.components.FallingPetals
import quang.app.luckymoney.ui.screens.setup.components.FinishOverlay
import quang.app.luckymoney.ui.components.GlowPulse
import quang.app.luckymoney.ui.screens.setup.components.MoneyBagButton
import quang.app.luckymoney.ui.screens.setup.components.MoneyBillInput
import quang.app.luckymoney.ui.screens.setup.components.StuffGeo
import quang.app.luckymoney.ui.screens.setup.components.StuffHintText
import quang.app.luckymoney.ui.screens.setup.components.StuffTopBar
import quang.app.luckymoney.ui.components.TwinklingGlints
import quang.app.luckymoney.ui.theme.LxColors
import quang.app.luckymoney.ui.theme.TetRedDeep

/**
 * Màn "Chuẩn bị lì xì" — ngược với màn rút lộc: phong bao không được thao tác trực tiếp,
 * mọi tương tác chỉ nhắm vào tờ tiền/textfield bên trong.
 *
 * [SetupEnvelopeViewModel] chỉ biết "đang ở bước nào" ([EnvelopeCyclePhase]) — phần việc cần
 * đo vị trí pixel thật (bay vào túi, phóng to từ góc ra giữa) bắt buộc phải nằm ở lớp UI này.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupEnvelopeScreen(
    viewModel: SetupEnvelopeViewModel = hiltViewModel(),
    onBack: () -> Unit = {},
    onStartClick: (List<StuffedEnvelope>) -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    val density = LocalDensity.current
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    BackHandler {
        viewModel.resetData()
        onBack()
    }

    // ---------------- animation drivers (thuộc lớp UI vì cần đo pixel thật) ----------------
    val flapRotation = remember { Animatable(0f) }
    val billOffset = remember { Animatable(0f) }               // dp-magnitude: 0 = ẩn, -150 = trồi hết ra
    var flapZTucked by remember { mutableStateOf(false) }

    val cardSlideX = remember { Animatable(0f) }                // dp-magnitude: 0 = giữa, dương = lệch phải ngoài màn
    val flyProgress = remember { Animatable(0f) }

    var envelopeCardRect by remember { mutableStateOf<Rect?>(null) }
    var moneyBagRect by remember { mutableStateOf<Rect?>(null) }
    var bigBagRect by remember { mutableStateOf<Rect?>(null) }

    val bagFlipDx = remember { Animatable(0f) }
    val bagFlipDy = remember { Animatable(0f) }
    val bagFlipScale = remember { Animatable(1f) }
    var bagOverlayAlpha by remember { mutableStateOf(0f) } // Thêm alpha để tránh giật hình ban đầu
    var smallBagHidden by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    LaunchedEffect(uiState.phase) {
        when (uiState.phase) {
            EnvelopeCyclePhase.CLOSED -> Unit // chờ ViewModel tự chuyển sang OPENING sau 500ms

            EnvelopeCyclePhase.OPENING -> {
                launch {
                    flapRotation.animateTo(-165f, tween(600, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)))
                }
                delay(450)
                flapZTucked = true
                launch {
                    billOffset.animateTo(StuffGeo.OpenOffset, tween(500, easing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)))
                }
                delay(350)
                viewModel.onOpenAnimDone()
            }

            EnvelopeCyclePhase.READY -> {
                // Textfield chỉ nhận focus khi đã enabled (= READY). Gọi requestFocus ở OPENING
                // sẽ bị bỏ qua và người dùng phải tự chạm vào tờ tiền mới nhập được.
                withFrameNanos { }
                runCatching { focusRequester.requestFocus() }
            }

            EnvelopeCyclePhase.CLOSING -> {
                flapZTucked = false
                launch { billOffset.animateTo(StuffGeo.ClosedOffset, tween(500, easing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f))) }
                launch { flapRotation.animateTo(0f, tween(600, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))) }
                delay(620)
                viewModel.onCloseDone()
            }

            EnvelopeCyclePhase.FLYING -> {
                flyProgress.snapTo(0f)
                launch {
                    flyProgress.animateTo(1f, tween(700, easing = CubicBezierEasing(0.5f, -0.1f, 0.6f, 1f)))
                }
                delay(620)
                viewModel.onEnvelopeCaughtByBag()
                delay(80) // tổng cộng 700ms cho tới khi bay xong
                // "slide-reset": nhảy tức thời ra ngoài phải, không animation
                flyProgress.snapTo(0f)
                cardSlideX.snapTo(130f) // translateX(130%) tương đối theo bề rộng card, xem StuffGeo.CardWidth
                viewModel.onFlyAnimDone()
            }

            EnvelopeCyclePhase.SLIDING_IN -> {
                cardSlideX.animateTo(0f, tween(500, easing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)))
                delay(520)
                viewModel.onSlideInAnimDone()
            }
        }
    }

    LaunchedEffect(uiState.finishing) {
        if (!uiState.finishing) return@LaunchedEffect
        focusManager.clearFocus() // đóng bàn phím, màn tổng kết không cần nhập
        
        // Bắt đầu phase chuẩn bị túi bay
        delay(420) // Đợi các thành phần khác fade out
        
        val small = moneyBagRect
        if (small != null) {
            smallBagHidden = true
            // Bật overlay túi to nhưng để alpha = 0 để đo kích thước mà không bị hiện giật ở giữa
            bagOverlayAlpha = 0.01f 
            
            delay(32) // Đợi 2 frames để onGloballyPositioned của túi to chạy
            
            val big = bigBagRect
            if (big != null) {
                val scaleRatio = small.width / big.width
                val dx = small.center.x - big.center.x
                val dy = small.center.y - big.center.y
                
                // Snap tới vị trí túi nhỏ ngay lập tức
                bagFlipDx.snapTo(dx)
                bagFlipDy.snapTo(dy)
                bagFlipScale.snapTo(scaleRatio)
                
                // Giờ mới hiện túi lên
                bagOverlayAlpha = 1f
                
                // Animate về giữa và phóng to
                launch { 
                    bagFlipDx.animateTo(0f, tween(800, easing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f))) 
                }
                launch { 
                    bagFlipDy.animateTo(0f, tween(800, easing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f))) 
                }
                bagFlipScale.animateTo(1f, tween(800, easing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)))
            }
        }
        delay(800)
        viewModel.onBagFlipAnimDone()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(0f to TetRedDeep, 0.55f to LxColors.BgMid, 1f to LxColors.BgBottom))
    ) {
        GlowPulse()
        FallingPetals()
        TwinklingGlints()

        // imePadding: edge-to-edge làm adjustResize vô tác dụng, thiếu nó bàn phím che nút "Xác nhận".
        Column(modifier = Modifier.fillMaxSize().imePadding()) {
            StuffTopBar(
                count = uiState.totalCount,
                shakeTrigger = uiState.finishShakeTrigger,
                hidden = uiState.finishing,
                onFinishClick = {
                    viewModel.onFinishTap()
                },
                onBackClick = {
                    viewModel.resetData()
                    onBack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 26.dp, start = 22.dp, end = 22.dp)
            )
            StuffHintText(
                text = uiState.hintText,
                hidden = uiState.finishing,
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .graphicsLayer {
                        alpha = if (uiState.finishing) 0f else 1f
                        val s = if (uiState.finishing) 0.94f else 1f
                        scaleX = s; scaleY = s
                    },
                contentAlignment = Alignment.Center
            ) {
                // ---- envelope card ----
                Box(
                    modifier = Modifier
                        .size(StuffGeo.CardWidth, StuffGeo.CardHeight)
                        .onGloballyPositioned { envelopeCardRect = it.boundsInRoot() }
                        .graphicsLayer {
                            val fly = flyKeyframe(flyProgress.value, envelopeCardRect, moneyBagRect, density.density)
                            translationX = with(density) { cardSlideX.value.dp.toPx() } + fly.dx
                            translationY = fly.dy
                            scaleX = fly.scale; scaleY = fly.scale
                            rotationZ = fly.rotationDeg
                            alpha = fly.alpha
                        }
                ) {
                    EnvBackLayer(
                        rotationDeg = -7f,
                        color = LxColors.EnvBack1,
                        alpha = 0.5f,
                        modifier = Modifier
                            .offset(x = StuffGeo.EnvX, y = StuffGeo.EnvTopY)
                            .size(StuffGeo.EnvWidth, StuffGeo.EnvHeight)
                            .zIndex(1f)
                    )
                    EnvBackLayer(
                        rotationDeg = 4f,
                        color = LxColors.EnvBack2,
                        alpha = 0.55f,
                        modifier = Modifier
                            .offset(x = StuffGeo.EnvX, y = StuffGeo.EnvTopY)
                            .size(StuffGeo.EnvWidth, StuffGeo.EnvHeight)
                            .zIndex(1f)
                    )
                    EnvelopeMouth(
                        modifier = Modifier
                            .offset(x = StuffGeo.MouthX, y = StuffGeo.MouthTopY)
                            .size(StuffGeo.MouthWidth, StuffGeo.MouthHeight)
                            .zIndex(2f)
                    )

                    MoneyBillInput(
                        offsetDp = { billOffset.value },
                        digits = uiState.rawDigits,
                        editable = uiState.phase == EnvelopeCyclePhase.READY,
                        limitShakeTrigger = uiState.amountLimitTrigger,
                        focusRequester = focusRequester,
                        onValueChange = viewModel::onAmountInput,
                        onConfirmKey = viewModel::onConfirm
                    )

                    EnvelopeFront(
                        modifier = Modifier
                            .offset(x = StuffGeo.EnvX, y = StuffGeo.EnvTopY)
                            .size(StuffGeo.EnvWidth, StuffGeo.EnvHeight)
                            .zIndex(4f)
                    )
                    EnvelopeFlap(
                        rotationDeg = { flapRotation.value },
                        modifier = Modifier
                            .offset(x = StuffGeo.EnvX, y = StuffGeo.EnvTopY)
                            .size(StuffGeo.FlapWidth, StuffGeo.FlapHeight)
                            .zIndex(if (flapZTucked) 1f else 5f)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
                    .graphicsLayer { alpha = if (uiState.finishing) 0f else 1f },
                contentAlignment = Alignment.Center
            ) {
                val confirmEnabled = uiState.canConfirm
                Button(
                    onClick = {
                        viewModel.onConfirm()
                    },
                    // Luôn bấm được để onConfirm báo lý do khi chưa nhập; chỉ làm mờ cho biết chưa hợp lệ.
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (confirmEnabled) LxColors.Gold else LxColors.Gold.copy(alpha = 0.35f)
                    )
                ) {
                    Text(
                        "Xác nhận",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = LxColors.CtaText.copy(alpha = if (confirmEnabled) 1f else 0.6f)
                    )
                }
            }
        }

        MoneyBagButton(
            count = uiState.totalCount,
            catchTrigger = uiState.bagCatchTrigger,
            badgeTrigger = uiState.badgePopTrigger,
            hidden = smallBagHidden,
            onTap = {
                viewModel.onBagTap()
            },
            onPositioned = { moneyBagRect = it.boundsInRoot() },
            modifier = Modifier
                .align(Alignment.BottomStart)
                .imePadding() // cùng hàng với nút "Xác nhận", không để bàn phím che
                .padding(start = 18.dp, bottom = 22.dp)
                .zIndex(8f)
        )


        FinishOverlay(
            visible = uiState.finishing,
            settled = uiState.settled,
            bagTranslate = { Offset(bagFlipDx.value, bagFlipDy.value) },
            bagScale = { bagFlipScale.value },
            totalCount = uiState.totalCount,
            totalAmount = uiState.totalAmount,
            onBagPositioned = { bigBagRect = it.boundsInRoot() },
            onHandOutClick = {
                onStartClick(viewModel.uiState.value.envelopes)
            },
            onBagClick = {
                viewModel.onBagTap()
            },
            modifier = Modifier
                .zIndex(15f)
                .graphicsLayer { alpha = bagOverlayAlpha }
        )


        if (uiState.sheetVisible) {
            ModalBottomSheet(
                onDismissRequest = {
                    viewModel.onSheetClose()
                },
                sheetState = sheetState,
                containerColor = Color.Transparent,
                dragHandle = null
            ) {
                EnvelopeListSheet(
                    groups = uiState.groupedEnvelopes,
                    totalCount = uiState.totalCount,
                    totalAmount = uiState.totalAmount,
                    onDismiss = viewModel::onSheetClose
                )
            }
        }

    }
}

private data class FlyFrame(val dx: Float, val dy: Float, val scale: Float, val rotationDeg: Float, val alpha: Float)

/** Nội suy đúng 3 mốc keyframe của @keyframes flyToBag (0% / 45% / 100%), dùng vị trí pixel đo thật. */
private fun flyKeyframe(p: Float, envRect: Rect?, bagRect: Rect?, densityScale: Float): FlyFrame {
    if (envRect == null || bagRect == null || p <= 0f) {
        return FlyFrame(0f, 0f, 1f, 0f, 1f)
    }
    val dxFull = bagRect.center.x - envRect.center.x
    val dyFull = bagRect.center.y - envRect.center.y
    val liftPx = 26f * densityScale

    return when {
        p <= 0.45f -> {
            val local = p / 0.45f
            FlyFrame(
                dx = dxFull * 0.5f * local,
                dy = (dyFull * 0.35f - liftPx) * local,
                scale = lerp(1f, 0.62f, local),
                rotationDeg = lerp(0f, -10f, local),
                alpha = 1f
            )
        }
        else -> {
            val local = (p - 0.45f) / 0.55f
            FlyFrame(
                dx = lerp(dxFull * 0.5f, dxFull, local),
                dy = lerp(dyFull * 0.35f - liftPx, dyFull, local),
                scale = lerp(0.62f, 0.1f, local),
                rotationDeg = lerp(-10f, -18f, local),
                alpha = lerp(1f, 0f, local)
            )
        }
    }
}
