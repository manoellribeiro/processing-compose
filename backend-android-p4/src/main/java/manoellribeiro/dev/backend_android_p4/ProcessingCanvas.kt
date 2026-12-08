package manoellribeiro.dev.backend_android_p4

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Point
import android.os.Build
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
import manoellribeiro.dev.processing.Sketch

/**
 * Shows a [Sketch] as a composable. [sketch] creates a new sketch each time one is needed: when
 * the surface appears, and again when its size changes.
 */
@Composable
fun SketchCanvas(sketch: () -> Sketch, modifier: Modifier = Modifier) {
    val currentSketch by rememberUpdatedState(sketch)
    HostedCanvas(modifier) { size -> SketchApplet(currentSketch(), size) }
}

/** Temporary: shows an old-style [ComposePApplet], until the sample moves to `Sketch`. */
@Composable
fun ProcessingCanvas(sketch: () -> ComposePApplet, modifier: Modifier = Modifier) {
    val currentSketch by rememberUpdatedState(sketch)
    HostedCanvas(modifier) { currentSketch() }
}

/** [create] makes the applet for a canvas of the given size, on the Processing thread. */
@Composable
private fun HostedCanvas(modifier: Modifier, create: (IntSize) -> ComposePApplet) {
    val activity = LocalContext.current.findActivity()
    val density = LocalDensity.current.density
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
            val display = activity.displaySize()
            surface.onChanged { newWidth, newHeight -> size.value = IntSize(newWidth, newHeight) }
            surface.onDestroyed { target.release() }

            withContext(ProcessingThread.dispatcher) {
                size.collectLatest { current ->
                    if (current.width > 0 && current.height > 0) {
                        SketchRunner(create(current), activity, current, display, density, target)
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

/** The whole screen in pixels, like Processing's displayWidth and displayHeight. */
private fun Activity.displaySize(): IntSize =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        windowManager.maximumWindowMetrics.bounds.let { IntSize(it.width(), it.height()) }
    } else {
        val size = Point()
        @Suppress("DEPRECATION")
        windowManager.defaultDisplay.getRealSize(size)
        IntSize(size.x, size.y)
    }
