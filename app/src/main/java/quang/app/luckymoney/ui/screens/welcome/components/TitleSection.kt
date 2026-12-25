package quang.app.luckymoney.ui.screens.welcome.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import quang.app.luckymoney.ui.theme.BalooFontFamily
import quang.app.luckymoney.ui.theme.BeVietnamPro
import quang.app.luckymoney.ui.theme.LxColors

/** Tiêu đề tĩnh, màu vàng đặc: chuyển động của màn này dành cho phong bao. */
@Composable
internal fun TitleBlock(modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            text = "Lì xì Tết",
            fontFamily = BalooFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 52.sp,
            lineHeight = 56.sp,
            color = LxColors.GoldLight
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Rút phong bao, lắc quẻ hay cào phiếu: chọn cách lì xì cả nhà thích.",
            fontFamily = BeVietnamPro,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            color = LxColors.Cream.copy(alpha = 0.85f)
        )
    }
}
