package quang.app.luckymoney.ui.navigation

import kotlinx.serialization.Serializable
import androidx.navigation3.runtime.NavKey

/** Hai trò mới dùng chung luồng: điền tiền -> trộn -> chơi. */
@Serializable
enum class GameKind { STICK, SCRATCH }

sealed interface NavRoute : NavKey {
    @Serializable
    data object Welcome : NavRoute

    @Serializable
    data object ModeSelect : NavRoute

    @Serializable
    data object SetupCount : NavRoute

    @Serializable
    data object Shuffle : NavRoute

    @Serializable
    data object Selection : NavRoute

    @Serializable
    data class GameSetup(val kind: GameKind) : NavRoute

    @Serializable
    data class GameMix(val kind: GameKind) : NavRoute

    @Serializable
    data object StickShake : NavRoute

    @Serializable
    data object ScratchPlay : NavRoute
}
