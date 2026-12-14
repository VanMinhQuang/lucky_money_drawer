package quang.app.luckymoney.ui.screens.welcome

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import quang.app.luckymoney.ui.components.FallingPetals
import quang.app.luckymoney.ui.components.Lantern
import quang.app.luckymoney.ui.screens.welcome.components.CtaSection
import quang.app.luckymoney.ui.screens.welcome.components.EnvelopeStage
import quang.app.luckymoney.ui.screens.welcome.components.TitleBlock
import quang.app.luckymoney.ui.theme.WelcomeGradient

/** Bố cục lệch: tiêu đề căn trái, một lồng đèn treo bên phải, phong bao là tâm điểm. */
@Composable
fun WelcomeScreen(onStartClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(WelcomeGradient)) {
        FallingPetals()
        Lantern(Modifier.align(Alignment.TopEnd).padding(end = 28.dp))

        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
            Spacer(Modifier.height(56.dp))
            TitleBlock(Modifier.padding(end = 72.dp))
            Spacer(Modifier.weight(1f))
            EnvelopeStage(onTap = onStartClick, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.weight(1f))
            CtaSection(onOpen = onStartClick)
            Spacer(Modifier.height(24.dp))
        }
    }
}
