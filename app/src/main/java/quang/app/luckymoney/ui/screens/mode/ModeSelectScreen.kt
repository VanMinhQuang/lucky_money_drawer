package quang.app.luckymoney.ui.screens.mode

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import quang.app.luckymoney.R
import quang.app.luckymoney.ui.components.FallingPetals
import quang.app.luckymoney.ui.navigation.GameKind
import quang.app.luckymoney.ui.screens.game.GameTopBar
import quang.app.luckymoney.ui.screens.game.StickTube
import quang.app.luckymoney.ui.theme.BalooFontFamily
import quang.app.luckymoney.ui.theme.BeVietnamPro
import quang.app.luckymoney.ui.theme.LxColors
import quang.app.luckymoney.ui.theme.WelcomeGradient
import quang.app.luckymoney.utils.AudioManager
import kotlin.math.sin

/** Chọn cách lì xì: rút phong bao (luồng cũ), lắc quẻ, cào phiếu. */
@Composable
fun ModeSelectScreen(onBack: () -> Unit, onEnvelope: () -> Unit, onGame: (GameKind) -> Unit) {
    val audio = AudioManager.getInstance(LocalContext.current)
    fun pick(action: () -> Unit) { audio.playSfx("whoosh"); action() }

    Box(Modifier.fillMaxSize().background(WelcomeGradient)) {
        FallingPetals()
        Column(Modifier.fillMaxSize()) {
            GameTopBar("Chọn cách lì xì", onBack)
            Text(
                "Mỗi cách một niềm vui, cả nhà cùng chơi!",
                color = LxColors.Cream.copy(alpha = 0.85f), fontFamily = BeVietnamPro, fontSize = 14.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 6.dp, bottom = 18.dp)
            )
            Spacer(Modifier.weight(1f))
            Column(Modifier.padding(horizontal = 20.dp)) {
                ModeCard(0, "Rút lì xì", "Kéo tờ tiền ra khỏi phong bao đỏ", { pick(onEnvelope) }) { t ->
                    Image(
                        painterResource(R.drawable.envelope_closed), null,
                        Modifier.size(78.dp, 73.dp).graphicsLayer { rotationZ = -6f + 4f * sin(t * 6.283f) }
                    )
                }
                ModeCard(1, "Lắc quẻ", "Lắc điện thoại, quẻ nào rơi ra là lộc của bạn", { pick { onGame(GameKind.STICK) } }) { t ->
                    StickTube(
                        width = 50.dp, sticks = 6,
                        modifier = Modifier.graphicsLayer { rotationZ = 7f * sin(t * 12.566f) }
                    ) { i, u -> translationY = -u * 18f * kotlin.math.abs(sin(t * 12.566f + i)) }
                }
                ModeCard(2, "Cào lì xì", "Cào lớp bạc như vé số để lộ số tiền", { pick { onGame(GameKind.SCRATCH) } }) { t ->
                    Image(
                        painterResource(R.drawable.scratch_ticket), null,
                        Modifier.size(96.dp, 61.dp).graphicsLayer { rotationZ = -8f + 3f * sin(t * 6.283f); scaleX = 1f + 0.04f * sin(t * 12.566f); scaleY = scaleX }
                    )
                }
            }
            Spacer(Modifier.weight(1.4f))
        }
    }
}

/** Thẻ chọn chế độ: bay lên lần lượt khi vào màn, minh hoạ nhún nhẹ liên tục, lún khi chạm. */
@Composable
private fun ModeCard(
    index: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    art: @Composable (t: Float) -> Unit,
) {
    val enter = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(120L + index * 110L)
        enter.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessLow))
    }
    val t by rememberInfiniteTransition(label = "art").animateFloat(
        0f, 1f, infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "t"
    )
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 0.96f else 1f, tween(120), label = "press")
    val shape = RoundedCornerShape(24.dp)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(bottom = 16.dp)
            .fillMaxWidth()
            .height(118.dp)
            .graphicsLayer {
                alpha = enter.value.coerceIn(0f, 1f)
                translationY = (1f - enter.value) * 120.dp.toPx()
                scaleX = press; scaleY = press
            }
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(LxColors.FlapGradTop.copy(alpha = 0.9f), LxColors.EnvBack1.copy(alpha = 0.9f))))
            .border(1.5.dp, Brush.linearGradient(listOf(LxColors.GoldLight, LxColors.Gold.copy(alpha = 0.3f))), shape)
            .clickable(interaction, null, role = Role.Button, onClickLabel = title, onClick = onClick)
            .padding(horizontal = 18.dp)
    ) {
        Box(Modifier.size(96.dp), contentAlignment = Alignment.Center) { art(t) }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = LxColors.GoldLight, fontFamily = BalooFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
            Text(subtitle, color = LxColors.Cream.copy(alpha = 0.85f), fontFamily = BeVietnamPro, fontSize = 13.sp, lineHeight = 18.sp)
        }
        Text("›", color = LxColors.Gold, fontSize = 30.sp, fontWeight = FontWeight.Bold)
    }
}
