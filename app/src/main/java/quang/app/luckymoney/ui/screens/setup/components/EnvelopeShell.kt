package quang.app.luckymoney.ui.screens.setup.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import quang.app.luckymoney.ui.theme.LxColors

/** 2 lớp phong bao trang trí phía sau (.env-back .b1/.b2) — thuần trang trí, không bắt sự kiện chạm. */
@Composable
internal fun EnvBackLayer(rotationDeg: Float, color: Color, alpha: Float) {
    Box(
        modifier = Modifier
            .offset(x = StuffGeo.EnvX, y = StuffGeo.EnvTopY)
            .size(StuffGeo.EnvWidth, StuffGeo.EnvHeight)
            .zIndex(1f)
            .graphicsLayer { rotationZ = rotationDeg; this.alpha = alpha }
            .clip(RoundedCornerShape(16.dp))
            .background(color)
    )
}

/** Miệng phong bao hình oval cong, nằm ngay đường nối nắp/thân. */
@Composable
internal fun EnvelopeMouth() {
    Box(
        modifier = Modifier
            .offset(x = StuffGeo.MouthX, y = StuffGeo.MouthTopY)
            .size(StuffGeo.MouthWidth, StuffGeo.MouthHeight)
            .zIndex(2f)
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
 * Thân phong bao — LƯU Ý QUAN TRỌNG: không có Modifier.clickable nào ở đây (khác bản gốc CSS
 * dùng pointer-events:none) — Compose mặc định các Box không bắt sự kiện trừ khi ta chủ động
 * thêm clickable/pointerInput, nên chỉ cần KHÔNG thêm gì là mọi thao tác chạm sẽ tự động
 * "xuyên qua" xuống MoneyBillInput bên dưới. Đây chính là điểm mấu chốt để sửa lỗi
 * "chạm trúng phong bì làm che mất tiền" từ bản HTML.
 */
@Composable
internal fun EnvelopeFront() {
    Box(
        modifier = Modifier
            .offset(x = StuffGeo.EnvX, y = StuffGeo.EnvTopY)
            .size(StuffGeo.EnvWidth, StuffGeo.EnvHeight)
            .zIndex(4f)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.verticalGradient(listOf(LxColors.FrontTop, LxColors.FrontBottom)))
            .border(3.dp, LxColors.Gold, RoundedCornerShape(18.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .align(Alignment.TopCenter)
                .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.25f), Color.Transparent)))
        )
        Box(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxSize()
                .border(1.5.dp, LxColors.GoldLight.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
        )
    }
}

/**
 * Nắp phong bao — [zIndexValue] do Screen truyền vào: cao khi đóng (nằm trên cùng để animation
 * đóng/mở hiển thị đúng), thấp khi đã mở xong (gập ra sau, không còn che tiền/thân nữa) —
 * tương đương chính xác kỹ thuật "flap.style.zIndex = 1" trong bản JS gốc.
 */
@Composable
internal fun EnvelopeFlap(rotationDeg: Float, zIndexValue: Float) {
    val density = LocalDensity.current
    val progress = (rotationDeg / -165f).coerceIn(0f, 1f)
    Box(
        modifier = Modifier
            .offset(x = StuffGeo.EnvX, y = StuffGeo.EnvTopY)
            .size(StuffGeo.FlapWidth, StuffGeo.FlapHeight)
            .zIndex(zIndexValue)
            .graphicsLayer {
                this.rotationX = rotationDeg
                transformOrigin = TransformOrigin(0.5f, 0f)
                cameraDistance = 12f * density.density
                translationY = with(density) { (-2).dp.toPx() } * progress
            }
    ) {
        FlapShapeCanvas(modifier = Modifier.fillMaxSize())
        SealBadge(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = StuffGeo.FlapHeight * 0.54f - 29.dp)
        )
    }
}

/** Vẽ đúng path SVG: "M16,3 L180,3 Q193,3 193,16 Q191,82 98,144 Q5,82 3,16 Q3,3 16,3 Z". */
@Composable
private fun FlapShapeCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sxF = size.width / 196f
        val syF = size.height / 150f
        fun sx(v: Float) = v * sxF
        fun sy(v: Float) = v * syF
        val path = Path().apply {
            moveTo(sx(16f), sy(3f))
            lineTo(sx(180f), sy(3f))
            quadraticBezierTo(sx(193f), sy(3f), sx(193f), sy(16f))
            quadraticBezierTo(sx(191f), sy(82f), sx(98f), sy(144f))
            quadraticBezierTo(sx(5f), sy(82f), sx(3f), sy(16f))
            quadraticBezierTo(sx(3f), sy(3f), sx(16f), sy(3f))
            close()
        }
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                listOf(LxColors.FlapGradTop, LxColors.FlapGradBottom), startY = 0f, endY = sy(144f)
            )
        )
        drawPath(path = path, color = LxColors.Gold, style = Stroke(width = sx(3f)))
    }
}

@Composable
private fun SealBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(58.dp)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(listOf(LxColors.GoldLight, LxColors.Gold, LxColors.BagCoinBottom))
            )
            .border(2.5.dp, Color(0xFF8E181D), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text("囍", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7E1418))
    }
}
