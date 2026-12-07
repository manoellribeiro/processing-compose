package manoellribeiro.dev.backend_android_p4

import android.app.Activity
import android.graphics.Bitmap
import androidx.compose.ui.unit.IntSize

/**
 * One running sketch, sized to its composable. The composable drives it through these few calls,
 * so it never touches `PApplet` directly.
 */
internal class SketchHost(
    private val sketch: ComposePApplet,
    activity: Activity,
    size: IntSize,
    density: Float,
) {
    private val graphics: ComposeGraphics2D
    private val surface: ComposeSurface
    private var lastDrawNanos: Long? = null

    init {
        val component = ComposeAppComponent(activity, size.width, size.height, density)
        component.setSketch(sketch)
        sketch.initSurface(component, null)
        graphics = sketch.g as ComposeGraphics2D
        surface = sketch.surface as ComposeSurface
    }

    /** The last finished frame, or null before the first one. */
    val frame: Bitmap?
        get() = graphics.frame

    fun start() = sketch.start()

    /** Draws a frame if one is due at [frameTimeNanos]; returns true when [frame] changed. */
    fun drawFrame(frameTimeNanos: Long): Boolean {
        if (!surface.isDrawing) return false
        val last = lastDrawNanos
        if (last != null && frameTimeNanos - last < surface.frameIntervalNanos - FRAME_TOLERANCE_NANOS) {
            return false
        }
        lastDrawNanos = frameTimeNanos
        val framesBefore = sketch.frameCount
        sketch.handleDraw()
        return sketch.frameCount != framesBefore
    }

    fun resume() = sketch.onResume()

    fun pause() = sketch.onPause()

    fun dispose() = sketch.onDestroy()

    private companion object {
        // Vsync timestamps jitter; without slack, frameRate(30) on 60 Hz would sometimes skip two vsyncs.
        const val FRAME_TOLERANCE_NANOS = 2_000_000L
    }
}
