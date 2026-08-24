package com.example.lixitet.stuff

import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** .sheet-overlay + .sheet — danh sách phong bao gộp theo mệnh giá (key = số tiền). */
@Composable
internal fun EnvelopeListSheet(
    visible: Boolean,
    groups: List<Pair<Long, Int>>,
    totalCount: Int,
    totalAmount: Long,
    onDismiss: () -> Unit
) {
    if (!visible) return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(
                interactionSource = androidx.compose.runtime.remember { MutableInteractionSource() },
                indication = null
            ) { onDismiss() }
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF7A1418), StuffColors.BgMid)))
                .border(
                    width = 1.5.dp,
                    color = StuffColors.Gold.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
                )
                .padding(horizontal = 22.dp, vertical = 14.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 14.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(StuffColors.Cream.copy(alpha = 0.3f))
            )
            Text(
                "Danh sách phong bao",
                fontSize = 16.sp, fontWeight = FontWeight.Bold, color = StuffColors.GoldLight,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 12.dp)
            )

            if (groups.isEmpty()) {
                Text(
                    "Chưa có phong bao nào được chuẩn bị.",
                    fontSize = 13.5.sp, color = StuffColors.Cream.copy(alpha = 0.6f),
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 24.dp)
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(groups) { (amount, count) -> SheetRow(amount, count) }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp)
                    .height(1.dp)
                    .background(StuffColors.Gold.copy(alpha = 0.25f))
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Tổng cộng: $totalCount phong bao", fontSize = 13.5.sp, color = StuffColors.Cream.copy(alpha = 0.85f))
                Text(
                    "${formatVndDisplay(totalAmount)} ₫",
                    fontSize = 15.sp, fontWeight = FontWeight.Bold, color = StuffColors.GoldLight
                )
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StuffColors.Cream.copy(alpha = 0.08f))
            ) {
                Text("Đóng", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = StuffColors.Cream)
            }
        }
    }
}

@Composable
private fun SheetRow(amount: Long, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(StuffColors.Cream.copy(alpha = 0.05f))
            .border(1.dp, StuffColors.Gold.copy(alpha = 0.18f), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(listOf(StuffColors.GoldLight, StuffColors.Gold, StuffColors.BagCoinBottom))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("囍", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7E1418))
            }
            Spacer(Modifier.width(10.dp))
            Text(
                "${formatVndDisplay(amount)} ₫",
                fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = StuffColors.Cream
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(StuffColors.Gold.copy(alpha = 0.15f))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text("x$count", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = StuffColors.GoldLight)
        }
    }
}

internal fun formatVndDisplay(amount: Long): String =
    amount.toString().reversed().chunked(3).joinToString(".").reversed()
