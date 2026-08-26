package quang.app.luckymoney.ui.screens.welcome

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import quang.app.luckymoney.ui.components.FallingBlossoms
import quang.app.luckymoney.ui.components.RadialGradientBackground
import quang.app.luckymoney.ui.screens.welcome.components.CtaSection
import quang.app.luckymoney.ui.screens.welcome.components.EnvelopeStage
import quang.app.luckymoney.ui.screens.welcome.components.EyebrowText
import quang.app.luckymoney.ui.screens.welcome.components.TitleBlock
import quang.app.luckymoney.ui.screens.welcome.components.TwinklingGlints
import quang.app.luckymoney.ui.theme.WelcomeGradient
import quang.app.luckymoney.utils.AudioManager
import quang.app.luckymoney.utils.showToast

@Composable
fun WelcomeScreen(
    onStartClick: () -> Unit
) {
    val context = LocalContext.current
    val audioManager = remember { AudioManager.getInstance(context) }

    DisposableEffect(Unit) {
        audioManager.startBgm()
        onDispose { } // Keep BGM playing across screens
    }

    RadialGradientBackground(
        brush = WelcomeGradient
    ) {
        // ---------- ambient background layers ----------
        FallingBlossoms()
        TwinklingGlints()

        // ---------- foreground content ----------
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(40.dp))
            EyebrowText()
            Spacer(Modifier.height(10.dp))
            TitleBlock()
            Spacer(Modifier.weight(1f))
            EnvelopeStage(onTap = { showToast("🧧 Một phong lì xì đầy lộc!") })
            Spacer(Modifier.weight(1f))
            CtaSection(
                onOpen = {
                    audioManager.playSfx("pop")
                    onStartClick()
                },
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}


@Preview
@Composable
fun WelcomePreview(){

    WelcomeScreen(
        onStartClick = {}
    )
}
