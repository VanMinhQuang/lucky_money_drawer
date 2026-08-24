package com.example.lixitet.stuff

import androidx.compose.ui.unit.dp

/** Toạ độ hình học — đúng bằng các giá trị px trong CSS gốc (coi 1px ≈ 1dp). */
internal object StuffGeo {
    val CardWidth = 230.dp
    val CardHeight = 360.dp

    val EnvWidth = 196.dp
    val EnvHeight = 184.dp
    val EnvTopY = 156.dp     // = bottom(20) + height(184) tính từ đáy -> quy đổi thành khoảng cách từ đỉnh của card

    val FlapWidth = 196.dp
    val FlapHeight = 150.dp

    val MouthWidth = 152.dp
    val MouthHeight = 46.dp
    val MouthTopY = 134.dp

    val BillWidth = 168.dp
    val BillHeight = 170.dp
    val BillTopY = 172.dp    // vị trí "đóng/ẩn" mặc định — bottom(20)+height(170) từ đáy 360 -> top=172 từ đỉnh

    val EnvX = (CardWidth - EnvWidth) / 2   // 17dp
    val MouthX = (CardWidth - MouthWidth) / 2 // 39dp
    val BillX = (CardWidth - BillWidth) / 2   // 31dp

    val OpenOffset = -150f   // dp-magnitude khi tiền đã kéo ra hoàn toàn (giống MAX_PULL trước)
    val ClosedOffset = 0f
}
