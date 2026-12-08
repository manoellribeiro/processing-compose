package manoellribeiro.dev.backend_android_p4

import android.app.Activity
import android.view.MotionEvent
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield

/**
 * One running sketch, sized to its surface. Every call into the sketch happens on
 * [ProcessingThread], inside [run].
 */
internal class SketchRunner(
    private val sketch: ComposePApplet,
    activity: Activity,
    size: IntSize,
    display: IntSize,
    density: Float,
    private val target: FrameTarget,
) {
    private val graphics: ComposeGraphics2D
    private val sketchSurface: ComposeSurface
    private val frameLeft: Float
    private val frameTop: Float

    init {
        // Temporary: old ComposePApplet sketches treat their canvas as the display, until item 7.
        val reported = if (sketch is SketchApplet) display else size
        val component = ComposeAppComponent(activity, reported.width, reported.height, density)
        component.setSketch(sketch)
        sketch.initSurface(component, null)
        graphics = sketch.g as ComposeGraphics2D
        sketchSurface = sketch.surface as ComposeSurface
        frameLeft = (size.width - sketch.width) / 2f
        frameTop = (size.height - sketch.height) / 2f
    }

    /**
     * Runs the sketch until cancelled: follows [resumed] with `onResume`/`onPause`, hands [touches]
     * to the sketch between frames, draws at the sketch's frame rate while resumed (waiting longer after a `delay()`), and destroys the
     * sketch at the end.
     */
    suspend fun run(resumed: StateFlow<Boolean>, touches: ReceiveChannel<MotionEvent>) {
        try {
            coroutineScope {
                launch(start = CoroutineStart.UNDISPATCHED) {
                    resumed.collect { if (it) sketch.onResume() else sketch.onPause() }
                }
                launch {
                    for (event in touches) {
                        event.offsetLocation(-frameLeft, -frameTop)
                        sketch.surfaceTouchEvent(event)
                        event.recycle()
                    }
                }
                sketch.start()
                while (true) {
                    resumed.first { it }
                    val frameStart = System.nanoTime()
                    drawFrame()
                    val waitNanos = sketchSurface.frameIntervalNanos - (System.nanoTime() - frameStart) +
                        sketch.takeDelayMillis() * 1_000_000
                    if (waitNanos > 0) delay(waitNanos / 1_000_000) else yield()
                }
            }
        } finally {
            withContext(NonCancellable) { sketch.onDestroy() }
        }
    }

    private fun drawFrame() {
        if (!sketchSurface.isDrawing) return
        val framesBefore = sketch.frameCount
        sketch.handleDraw()
        if (sketch.frameCount == framesBefore) return
        graphics.frame?.let { target.post(it, sketch.sketchWindowColor()) }
    }
}
