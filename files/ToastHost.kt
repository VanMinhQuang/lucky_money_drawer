package com.example.lixitet.stuff

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun StuffToast(message: String, visible: Boolean, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(250)) + slideInVertically(tween(250)) { it / 3 },
        exit = fadeOut(tween(250)) + slideOutVertically(tween(250)) { it / 3 },
        modifier = modifier
    ) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .background(StuffColors.ToastBg, RoundedCornerShape(999.dp))
                .border(1.dp, StuffColors.Gold.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            Text(message, fontSize = 13.sp, color = StuffColors.Cream)
        }
    }
}
