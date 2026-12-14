package quang.app.luckymoney.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import quang.app.luckymoney.ui.theme.TetGold
import quang.app.luckymoney.ui.theme.TetRed

/** Đèn lồng treo tĩnh ở hai góc màn chào: khung cảnh Tết, không cần chuyển động. */
@Composable
fun Lantern(modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.width(1.dp).height(40.dp).background(TetGold))
        Box(
            modifier = Modifier
                .size(44.dp, 64.dp)
                .border(2.dp, TetGold, RoundedCornerShape(22.dp))
                .background(TetRed, RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Box(Modifier.width(2.dp).height(6.dp).background(TetGold))
                Text(text = "福", color = TetGold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Box(Modifier.width(2.dp).height(6.dp).background(TetGold))
            }
        }
    }
}
