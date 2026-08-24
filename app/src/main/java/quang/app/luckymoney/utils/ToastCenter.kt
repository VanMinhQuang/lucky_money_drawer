package quang.app.luckymoney.utils

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

private val toastChannel = Channel<String>(Channel.BUFFERED)

internal val toastEvents = toastChannel.receiveAsFlow()

/** Gọi ở bất kỳ đâu (ViewModel, Composable...) để hiện toast toàn app. */
fun showToast(message: String) {
    toastChannel.trySend(message)
}
