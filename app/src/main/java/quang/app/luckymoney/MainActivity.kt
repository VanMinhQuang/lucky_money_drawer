package quang.app.luckymoney

import android.os.Bundle
import android.view.WindowInsetsController
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

import androidx.lifecycle.viewmodel.compose.viewModel

import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import quang.app.luckymoney.ui.components.GlobalToastHost
import quang.app.luckymoney.ui.navigation.NavRoute
import quang.app.luckymoney.ui.screens.SelectionScreen
import quang.app.luckymoney.ui.screens.SetupAmountScreen
import quang.app.luckymoney.ui.screens.shuffle.ShuffleScreen
import quang.app.luckymoney.ui.screens.setup.SetupEnvelopeScreen
import quang.app.luckymoney.ui.screens.welcome.WelcomeScreen
import quang.app.luckymoney.ui.theme.LuckyMoneyTheme
import quang.app.luckymoney.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hideSystemUi()
        setContent {
            LuckyMoneyTheme {
                val viewModel: MainViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsState()

                val backStack = rememberNavBackStack(NavRoute.Welcome)

                Box(modifier = Modifier.fillMaxSize()) {
                    NavDisplay(
                        backStack = backStack,
                        onBack = { backStack.removeLastOrNull() },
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
                                SelectionScreen(
                                    envelopeCount = uiState.envelopeCount,
                                    shuffledAmounts = uiState.shuffledAmounts,
                                    openedIndices = uiState.openedIndices,
                                    fullyRevealedIndices = uiState.fullyRevealedIndices,
                                    onOpen = { index -> viewModel.openEnvelope(index) },
                                    onReveal = { index -> viewModel.revealEnvelope(index) },
                                    onReset = {
                                        viewModel.resetSetup()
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
                            .padding(bottom = 18.dp)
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
}