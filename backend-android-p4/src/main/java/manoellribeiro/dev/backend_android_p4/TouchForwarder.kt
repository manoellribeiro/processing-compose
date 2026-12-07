package manoellribeiro.dev.backend_android_p4

import android.view.MotionEvent
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import kotlinx.coroutines.channels.Channel

/**
 * Copies the touches that reach a sketch's composable into [events], in the composable's own
 * coordinates, without consuming them: buttons and scrolling containers around the sketch still work.
 */
internal class TouchForwarder {
    val events = Channel<MotionEvent>(Channel.UNLIMITED)
    private var origin = Offset.Zero

    val modifier: Modifier = Modifier
        .onGloballyPositioned { origin = it.positionInRoot() }
        .pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val motionEvent = awaitPointerEvent(PointerEventPass.Initial).motionEvent ?: continue
                    if (motionEvent.actionMasked !in TOUCH_ACTIONS) continue
                    val local = MotionEvent.obtain(motionEvent)
                    local.offsetLocation(-origin.x, -origin.y)
                    events.trySend(local)
                }
            }
        }

    private companion object {
        val TOUCH_ACTIONS = setOf(
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN, MotionEvent.ACTION_MOVE,
            MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL,
        )
    }
}
