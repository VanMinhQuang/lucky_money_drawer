package quang.app.luckymoney.ui.screens.welcome.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import quang.app.luckymoney.ui.theme.BeVietnamPro
import quang.app.luckymoney.ui.theme.LxColors

/** Nút chính: vàng đặc, chữ đỏ sẫm (tương phản ~6:1). Tên nút nói đúng việc kế tiếp: chuẩn bị phong bao. */
@Composable
internal fun CtaSection(onOpen: () -> Unit) {
    Button(
        onClick = onOpen,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = LxColors.Gold, contentColor = Color(0xFF7E1418)),
        modifier = Modifier.fillMaxWidth().height(56.dp)
    ) {
        Text("Chuẩn bị phong bao", fontFamily = BeVietnamPro, fontWeight = FontWeight.Bold, fontSize = 17.sp)
    }
}
