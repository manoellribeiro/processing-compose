package manoellribeiro.dev.backend_android_p4

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.compose.LifecycleResumeEffect

/**
 * Temporary: shows a Processing sketch as a composable, until the public `Sketch` API replaces it.
 * [sketch] creates a new sketch each time one is needed: at first layout, and again when the
 * size or density changes.
 */
@Composable
fun ProcessingCanvas(sketch: () -> ComposePApplet, modifier: Modifier = Modifier) {
    val activity = LocalContext.current.findActivity()
    val density = LocalDensity.current.density
    var size by remember { mutableStateOf(IntSize.Zero) }
    var frameVersion by remember { mutableIntStateOf(0) }

    val host = if (size.width > 0 && size.height > 0) {
        remember(size, density, activity) { SketchHost(sketch(), activity, size, density) }
    } else {
        null
    }

    if (host != null) {
        DisposableEffect(host) {
            onDispose { host.dispose() }
        }
        LifecycleResumeEffect(host) {
            host.resume()
            onPauseOrDispose { host.pause() }
        }
        LaunchedEffect(host) {
            host.start()
            while (true) {
                withFrameNanos { frameTimeNanos ->
                    if (host.drawFrame(frameTimeNanos)) frameVersion++
                }
            }
        }
    }

    Spacer(
        modifier
            .onSizeChanged { size = it }
            .drawBehind {
                frameVersion // read here so each new sketch frame redraws only this node
                val frame = host?.frame ?: return@drawBehind
                val left = (size.width - frame.width) / 2f
                val top = (size.height - frame.height) / 2f
                drawIntoCanvas { it.nativeCanvas.drawBitmap(frame, left, top, null) }
            },
    )
}

private tailrec fun Context.findActivity(): Activity = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> error("ProcessingCanvas must be used inside an Activity")
}
