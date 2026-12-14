package quang.app.luckymoney.ui.screens.selection.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import quang.app.luckymoney.ui.theme.LxColors

/**
 * Dòng hành động dưới phong bao sau khi rút. Số tiền đã nằm trên tờ tiền nên không lặp lại ở đây.
 * Hiện sau ~0.6s, khi tờ tiền đã nảy xong, để không tranh tâm điểm.
 */
@Composable
fun ResultCaption(
    visible: Boolean,
    onReplay: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(visible) {
        if (visible) {
            delay(600)
            alpha.animateTo(1f, tween(300))
        } else {
            alpha.snapTo(0f)
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .padding(vertical = 24.dp)
            .heightIn(min = 48.dp)
            .graphicsLayer { this.alpha = alpha.value }
    ) {
        if (onReplay != null) {
            // TextButton: vùng chạm 48dp + ripple.
            TextButton(onClick = onReplay, enabled = visible) {
                Text("Mở phong bao khác", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = LxColors.GoldLight)
            }
        } else {
            Text(
                "Bạn đã mở hết phong bao rồi.",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = LxColors.Cream.copy(alpha = 0.85f)
            )
        }
    }
}
