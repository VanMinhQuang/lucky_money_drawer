package quang.app.luckymoney.ui.screens.setup.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import quang.app.luckymoney.R

/** 2 lớp phong bao trang trí phía sau (.env-back .b1/.b2) — thuần trang trí, không bắt sự kiện chạm. */
@Composable
fun EnvBackLayer(rotationDeg: Float, color: Color, alpha: Float, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .graphicsLayer { rotationZ = rotationDeg; this.alpha = alpha }
            .clip(RoundedCornerShape(16.dp))
            .background(color)
    )
}

/** Miệng phong bao hình oval cong, nằm ngay đường nối nắp/thân. */
@Composable
fun EnvelopeMouth(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(
                        Color.White.copy(alpha = 0.06f),
                        Color.Black.copy(alpha = 0.5f),
                        Color.Black.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset.Unspecified
                )
            )
    )
}

/**
 * Thân phong bao (design/svg/envelope_front.svg). Không có clickable: chạm "xuyên qua" xuống
 * tờ tiền bên dưới, nên người dùng luôn nhập/kéo được tiền dù thân phong bao vẽ đè lên.
 */
@Composable
fun EnvelopeFront(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.envelope_front),
        contentDescription = null,
        contentScale = ContentScale.FillBounds,
        modifier = modifier
    )
}

/**
 * Nắp phong bao, lật 3D quanh mép trên theo [rotationDeg] (0 = đóng, -165 = mở hết).
 * Quá 90 độ thì đang nhìn thấy mặt trong nắp: đổi sang lớp lót và giấu đồng xu, nếu không
 * Compose sẽ vẽ mặt ngoài bị lật ngược. [sealScale] cho phép "nhấn" đồng xu trước khi mở.
 */
@Composable
fun EnvelopeFlap(
    rotationDeg: () -> Float,
    modifier: Modifier = Modifier,
    sealScale: () -> Float = { 1f },
) {
    val density = LocalDensity.current
    val currentRotation by rememberUpdatedState(rotationDeg)
    val showInner by remember { derivedStateOf { currentRotation() < -90f } }
    Box(
        modifier = modifier
            .graphicsLayer {
                val deg = rotationDeg() // đọc ở pha draw -> không recompose mỗi frame
                val progress = (deg / -165f).coerceIn(0f, 1f)
                this.rotationX = deg
                transformOrigin = TransformOrigin(0.5f, 0f)
                cameraDistance = 12f * density.density
                translationY = (-2).dp.toPx() * progress
            }
    ) {
        Image(
            painter = painterResource(if (showInner) R.drawable.envelope_flap_inner else R.drawable.envelope_flap),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        if (!showInner) {
            CoinSeal(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = StuffGeo.FlapHeight * 0.54f - 29.dp)
                    .size(58.dp)
                    .graphicsLayer { val s = sealScale(); scaleX = s; scaleY = s }
            )
        }
    }
}

/** Đồng xu cổ lỗ vuông (design/svg/coin_seal.svg): niêm phong và huy hiệu trên tờ tiền. */
@Composable
fun CoinSeal(modifier: Modifier = Modifier) {
    Image(painter = painterResource(R.drawable.coin_seal), contentDescription = null, modifier = modifier)
}
