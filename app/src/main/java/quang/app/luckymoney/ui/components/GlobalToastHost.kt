package quang.app.luckymoney.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import quang.app.luckymoney.utils.toastEvents

/** Đặt một lần ở root của app (MainActivity) để lắng nghe showToast() và hiển thị bubble. */
@Composable
fun GlobalToastHost(modifier: Modifier = Modifier) {
    var message by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        var dismissJob: Job? = null
        toastEvents.collect { msg ->
            message = msg
            visible = true
            dismissJob?.cancel()
            dismissJob = launch {
                delay(2200)
                visible = false
            }
        }
    }

    ToastBubble(
        message = message,
        visible = visible,
        modifier = modifier
    )
}
