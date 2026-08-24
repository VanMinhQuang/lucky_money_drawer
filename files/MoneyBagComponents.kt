package com.example.lixitet.stuff

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.example.lixitet.R

/**
 * Túi tiền lì xì — giờ dùng Vector Drawable (res/drawable/ic_money_bag.xml) thay vì
 * vẽ bằng Canvas/Path trong code. Xem chú thích chi tiết trong file XML đó.
 *
 * LƯU Ý: import "com.example.lixitet.R" giả định package gốc của app là
 * "com.example.lixitet" (R class do AAPT sinh ra tại package đó). Nếu app của bạn
 * dùng package khác, hãy sửa lại import này cho khớp.
 */
@Composable
internal fun MoneyBagArt(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.ic_money_bag),
        contentDescription = null,
        modifier = modifier
    )
}

/** Icon túi tiền góc trái dưới — lắc nhẹ liên tục, nảy khi "bắt" được phong bao, có badge số lượng. */
@Composable
internal fun MoneyBagButton(
    count: Int,
    catchTrigger: Int,
    badgeTrigger: Int,
    hidden: Boolean,
    onTap: () -> Unit,
    onPositioned: (androidx.compose.ui.layout.LayoutCoordinates) -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "bagIdle")
    val idleRotation by infinite.animateFloat(
        initialValue = -3f, targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "idleRotation"
    )
    val idleLift by infinite.animateFloat(
        initialValue = 0f, targetValue = -3f,
        animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "idleLift"
    )

    val catchProgress = remember { Animatable(0f) }
    LaunchedEffect(catchTrigger) {
        if (catchTrigger == 0) return@LaunchedEffect
        catchProgress.snapTo(0f)
        catchProgress.animateTo(1f, tween(500, easing = LinearEasing))
    }
    val catchScale = if (catchProgress.value in 0f..1f && catchProgress.value > 0f) {
        interpolateKeyframes(catchProgress.value, listOf(0f to 1f, 0.35f to 1.22f, 0.65f to 0.95f, 1f to 1f))
    } else 1f
    val catchRotation = if (catchProgress.value > 0f) {
        interpolateKeyframes(catchProgress.value, listOf(0f to 0f, 0.35f to -6f, 0.65f to 4f, 1f to 0f))
    } else 0f

    Box(
        modifier = modifier
            .size(64.dp)
            .onGloballyPositioned(onPositioned)
            .graphicsLayer {
                alpha = if (hidden) 0f else 1f
                rotationZ = idleRotation + catchRotation
                translationY = idleLift.dp.toPx()
                scaleX = catchScale; scaleY = catchScale
                transformOrigin = TransformOrigin(0.5f, 0.85f)
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = !hidden
            ) { onTap() }
    ) {
        MoneyBagArt(modifier = Modifier.size(64.dp))
        BagBadge(count = count, popTrigger = badgeTrigger, modifier = Modifier.align(Alignment.TopEnd))
    }
}

@Composable
private fun BagBadge(count: Int, popTrigger: Int, modifier: Modifier = Modifier) {
    val scale = remember { Animatable(if (count > 0) 1f else 0f) }
    LaunchedEffect(count > 0) {
        scale.animateTo(if (count > 0) 1f else 0f, tween(300, easing = FastOutSlowInEasing))
    }
    val pop = remember { Animatable(1f) }
    LaunchedEffect(popTrigger) {
        if (popTrigger == 0) return@LaunchedEffect
        pop.snapTo(1f)
        pop.animateTo(1.4f, tween(160)); pop.animateTo(1f, tween(240))
    }
    if (scale.value > 0.01f) {
        Box(
            modifier = modifier
                .offset(x = 4.dp, y = (-4).dp)
                .size(20.dp)
                .graphicsLayer {
                    val s = scale.value * pop.value
                    scaleX = s; scaleY = s
                }
                .background(StuffColors.GoldLight, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.material3.Text(
                text = count.toString(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = StuffColors.RedDeep
            )
        }
    }
}

/** Nội suy tuyến tính qua các mốc keyframe (giống hàm dùng ở màn rút lộc). */
internal fun interpolateKeyframes(p: Float, stops: List<Pair<Float, Float>>): Float {
    for (i in 0 until stops.size - 1) {
        val (t0, v0) = stops[i]
        val (t1, v1) = stops[i + 1]
        if (p in t0..t1) {
            val local = if (t1 == t0) 0f else (p - t0) / (t1 - t0)
            return lerp(v0, v1, local)
        }
    }
    return stops.last().second
}
