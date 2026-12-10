package quang.app.luckymoney

import android.os.Bundle
import android.view.WindowInsetsController
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import dagger.hilt.android.AndroidEntryPoint

import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import quang.app.luckymoney.ui.components.GlobalToastHost
import quang.app.luckymoney.ui.navigation.NavRoute
import quang.app.luckymoney.ui.screens.SelectionScreen
import quang.app.luckymoney.ui.screens.SetupAmountScreen
import quang.app.luckymoney.ui.screens.selection.EnvelopeSelectionScreen
import quang.app.luckymoney.ui.screens.shuffle.ShuffleScreen
import quang.app.luckymoney.ui.screens.setup.SetupEnvelopeScreen
import quang.app.luckymoney.ui.screens.welcome.WelcomeScreen
import quang.app.luckymoney.ui.theme.LuckyMoneyTheme
import quang.app.luckymoney.ui.viewmodel.MainViewModel
import quang.app.luckymoney.utils.AudioManager

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private lateinit var audioManager: AudioManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        audioManager = AudioManager.getInstance(this)
        enableEdgeToEdge()
        hideSystemUi()
        setContent {
            LuckyMoneyTheme {
                val viewModel: MainViewModel = hiltViewModel()
                val uiState by viewModel.uiState.collectAsState()

                val backStack = rememberNavBackStack(NavRoute.Welcome)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                    if (event.changes.any { it.changedToDown() }) {
                                        audioManager.playSfx("pop")
                                    }
                                }
                            }
                        }
                ) {
                    NavDisplay(
                        backStack = backStack,
                        onBack = { backStack.removeLastOrNull() },
                        // Mỗi entry có ViewModelStore riêng: vào lại SetupCount là ViewModel mới, không dính phong bao của lượt trước.
                        entryDecorators = listOf(
                            rememberSaveableStateHolderNavEntryDecorator(),
                            rememberViewModelStoreNavEntryDecorator()
                        ),
                        transitionSpec = {
                            (slideInHorizontally(
                                initialOffsetX = { it },
                                animationSpec = tween(400, easing = FastOutSlowInEasing)
                            ) + fadeIn(tween(400))).togetherWith(
                                slideOutHorizontally(
                                    targetOffsetX = { -it / 3 },
                                    animationSpec = tween(400, easing = FastOutSlowInEasing)
                                ) + fadeOut(tween(400))
                            )
                        },
                        popTransitionSpec = {
                            (slideInHorizontally(
                                initialOffsetX = { -it / 3 },
                                animationSpec = tween(400, easing = FastOutSlowInEasing)
                            ) + fadeIn(tween(400))).togetherWith(
                                slideOutHorizontally(
                                    targetOffsetX = { it },
                                    animationSpec = tween(400, easing = FastOutSlowInEasing)
                                ) + fadeOut(tween(400))
                            )
                        },
                        entryProvider = entryProvider {
                            entry<NavRoute.Welcome> {
                                WelcomeScreen(
                                    onStartClick = {
                                        viewModel.resetSetup()
                                        backStack.add(NavRoute.SetupCount)
                                    }
                                )
                            }

                            entry<NavRoute.SetupCount> {
                                SetupEnvelopeScreen(
                                    onBack = { backStack.removeLastOrNull() },
                                    onStartClick = { envelopes ->
                                        viewModel.setEnvelopes(envelopes = envelopes)

                                        backStack.add(NavRoute.Shuffle)
                                    }
                                )
                            }


                            entry<NavRoute.SetupAmount> {
                                SetupAmountScreen(
                                    currentIndex = uiState.currentSetupIndex,
                                    total = uiState.envelopeCount,
                                    onAmountConfirm = { amount ->
                                        viewModel.setAmountForCurrentEnvelope(amount)
                                    },
                                    onComplete = {
                                        backStack.add(NavRoute.Shuffle)
                                    },
                                    onBack = { backStack.removeLastOrNull() }
                                )
                            }

                            entry<NavRoute.Shuffle> {
                                ShuffleScreen(
                                    onShuffleComplete = {
                                        viewModel.shuffleEnvelopes()
                                        // Thay Shuffle bằng Selection trong stack — không cho back về Shuffle
                                        backStack.removeLastOrNull()
                                        backStack.add(NavRoute.Selection)
                                    }
                                )
                            }

                            entry<NavRoute.Selection> {
                                EnvelopeSelectionScreen(
                                    onReset = {
                                        backStack.clear()
                                        backStack.add(NavRoute.Welcome)
                                    }
                                )
                            }
                        }
                    )

                    GlobalToastHost(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .imePadding() // không để bàn phím che toast báo lỗi
                            // Nằm trên hàng nút đáy (nút "Xác nhận" cao ~68dp tính từ đáy) để không che nút.
                            .padding(bottom = 96.dp)
                    )
                }
            }
        }
    }

    private fun hideSystemUi(){
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
    }

    override fun onStart() {
        super.onStart()
        audioManager.startBgm()
    }

    override fun onStop() {
        super.onStop()
        audioManager.stopBgm()
    }
}
