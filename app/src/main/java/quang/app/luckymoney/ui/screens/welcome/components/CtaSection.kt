package quang.app.luckymoney.ui.screens.welcome.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import quang.app.luckymoney.ui.components.AppButton
import quang.app.luckymoney.ui.theme.LxColors

// =====================================================================
//  .cta-wrap / .cta / .secondary / .footer-note
// =====================================================================
@Composable
internal fun CtaSection(onOpen: () -> Unit) {
    var isLoading by remember { mutableStateOf(false) }

    val wrapAlpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(1500)
        wrapAlpha.animateTo(1f, tween(700))
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = wrapAlpha.value }
    ) {
        AppButton(
            text = "Rút Lì Xì Ngay",
            isLoading = isLoading,
            onClick = {
                onOpen()
            },
            modifier = Modifier.padding(vertical = 10.dp)
        )

        Text(
            text = "VẠN SỰ NHƯ Ý · AN KHANG THỊNH VƯỢNG",
            fontSize = 11.sp,
            letterSpacing = 1.4.sp,
            color = LxColors.GoldLight.copy(alpha = 0.45f)
        )
    }
}

@Preview
@Composable
fun CtaPreview(){
    Box(){
        CtaSection(onOpen = {})

    }
}
