package manoellribeiro.dev.backend_android_p4

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.AndroidEmbeddedExternalSurface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.withContext

/**
 * Temporary: shows a Processing sketch as a composable, until the public `Sketch` API replaces it.
 * [sketch] creates a new sketch each time one is needed: when the surface appears, and again when
 * its size changes.
 */
@Composable
fun ProcessingCanvas(sketch: () -> ComposePApplet, modifier: Modifier = Modifier) {
    val activity = LocalContext.current.findActivity()
    val density = LocalDensity.current.density
    val currentSketch by rememberUpdatedState(sketch)
    val resumed = remember { MutableStateFlow(false) }
    val touchForwarder = remember { TouchForwarder() }

    LifecycleResumeEffect(Unit) {
        resumed.value = true
        onPauseOrDispose { resumed.value = false }
    }

    AndroidEmbeddedExternalSurface(modifier.then(touchForwarder.modifier)) {
        onSurface { surface, width, height ->
            val target = FrameTarget(surface)
            val size = MutableStateFlow(IntSize(width, height))
            surface.onChanged { newWidth, newHeight -> size.value = IntSize(newWidth, newHeight) }
            surface.onDestroyed { target.release() }

            withContext(ProcessingThread.dispatcher) {
                size.collectLatest { current ->
                    if (current.width > 0 && current.height > 0) {
                        SketchHost(currentSketch(), activity, current, density, target)
                            .run(resumed, touchForwarder.events)
                    }
                }
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> error("ProcessingCanvas must be used inside an Activity")
}
