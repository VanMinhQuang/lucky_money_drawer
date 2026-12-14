package quang.app.luckymoney.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush

// Basic Palette
val TetRed = Color(0xFFB71C1C) // Imperial Red
val TetCrimson = Color(0xFFD32F2F) // Vibrant Crimson
val TetDarkRed = Color(0xFF9A0000)
val TetDeepRed = Color(0xFF6B0000)
val TetBlackRed = Color(0xFF1A0000)
val TetRedDeep = Color(0xFF6E0F14)
val TetGold = Color(0xFFFFD700) // Premium Gold
val TetGoldDark = Color(0xFFB8860B) // Darker Gold/Bronze
val TetOrange = Color(0xFFFFA500)
val TetDeepOrange = Color(0xFFFF8C00)
val TetMai = Color(0xFFFFEB3B) // Apricot Blossom Yellow

val MoneyGreen = Color(0xFF2D8B4E)
val TetPeach = Color(0xFFFFB7C5) // Cherry Blossom Pink


// Background Gradients

val WelcomeGradient = Brush.verticalGradient(
    0f to Color(0xFF6E0F14),
    0.55f to Color(0xFF4A0A0E),
    1f to Color(0xFF35070A)
)

// Lì Xì envelope + toast accent palette (welcome + setup screens)
object LxColors {
    val Gold = Color(0xFFE8B84B)
    val GoldLight = Color(0xFFFFE9A8)
    val Cream = Color(0xFFFFF6E8)
    val Mai = Color(0xFFFFCF3F)
    val ToastBg = Color(0xE1140404)

    val BgMid = Color(0xFF4A0A0E)
    val BgBottom = Color(0xFF35070A)

    val EnvBack1 = Color(0xFF5C0C10)
    val EnvBack2 = Color(0xFF8E181D)
    val FrontTop = Color(0xFFE4432B)
    val FrontBottom = Color(0xFFA81E24)
    val FlapGradTop = Color(0xFFC1272D)
    val FlapGradBottom = Color(0xFF8E181D)
    val BillTop = Color(0xFFC1272D)
    val BillBottom = Color(0xFF7E1418)

    val CtaText = Color(0xFF4A1004)
    val BagCoinBottom = Color(0xFFB9852A)
}
