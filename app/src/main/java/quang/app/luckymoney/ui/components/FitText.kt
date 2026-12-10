package quang.app.luckymoney.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * Trả về cỡ chữ lớn nhất (≤ `style.fontSize`) để [text] nằm gọn trên 1 dòng trong [maxWidthPx].
 * Đo lại chỉ khi text/chiều rộng/density đổi, nên rẻ khi gọi trong lúc người dùng gõ.
 * Dùng cho các con số tiền: thà co chữ còn hơn để số bị cắt hoặc xuống dòng.
 */
@Composable
internal fun rememberFittedFontSize(
    text: String,
    style: TextStyle,
    maxWidthPx: Int,
    minFontSize: TextUnit = 10.sp
): TextUnit {
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer(cacheSize = 4)
    return remember(text, style, maxWidthPx, density) {
        val base = style.fontSize
        if (text.isEmpty() || maxWidthPx <= 0) return@remember base
        val textPx = measurer.measure(text, style, maxLines = 1, softWrap = false).size.width
        if (textPx <= maxWidthPx) base
        // ponytail: co tỉ lệ tuyến tính lệch vài px do hinting → chừa 5%, nếu không ô nhập cuộn ngang và mất chữ số đầu.
        else (base.value * maxWidthPx / textPx * 0.95f).coerceAtLeast(minFontSize.value).sp
    }
}
