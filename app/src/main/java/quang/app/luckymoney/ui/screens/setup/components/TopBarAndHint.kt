package quang.app.luckymoney.ui.screens.setup.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import quang.app.luckymoney.ui.theme.BeVietnamPro
import quang.app.luckymoney.ui.theme.LxColors

/** .topbar — dòng đếm số phong bao + nút "Hoàn tất". [hidden] điều khiển việc ẩn/hiện khi vào finish flow. */
@Composable
internal fun StuffTopBar(
    count: Int,
    shakeTrigger: Int,
    hidden: Boolean,
    onFinishClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shakeX = remember { Animatable(0f) }
    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger == 0) return@LaunchedEffect
        val spec = tween<Float>(100, easing = LinearEasing)
        shakeX.snapTo(0f)
        shakeX.animateTo(-5f, spec); shakeX.animateTo(5f, spec)
        shakeX.animateTo(-5f, spec); shakeX.animateTo(5f, spec)
        shakeX.animateTo(0f, spec)
    }

    Row(
        modifier = modifier
            .graphicsLayer { alpha = if (hidden) 0f else 1f; translationY = if (hidden) -10f else 0f },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = LxColors.Cream.copy(alpha = 0.7f),
                modifier = Modifier
                    .size(24.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onBackClick() }
            )

        }
        Text(
            text = "Hoàn tất",
            fontFamily = BeVietnamPro,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = LxColors.GoldLight,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier
                .graphicsLayer { translationX = shakeX.value }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onFinishClick() }
                .padding(6.dp)
        )
    }
}

/** .hint-text — nội dung thay đổi tức thời theo từng bước của chu trình, chỉ opacity được animate. */
@Composable
internal fun StuffHintText(text: String, hidden: Boolean, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontFamily = BeVietnamPro,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        color = LxColors.Cream.copy(alpha = 0.85f),
        textAlign = TextAlign.Center,
        modifier = modifier
            .padding(horizontal = 30.dp)
            .graphicsLayer { alpha = if (hidden) 0f else 1f }
    )
}
