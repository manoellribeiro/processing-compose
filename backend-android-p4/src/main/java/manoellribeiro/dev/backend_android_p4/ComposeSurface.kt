package manoellribeiro.dev.backend_android_p4

import processing.android.AppComponent
import processing.core.PGraphics
import processing.core.PSurfaceNone

/**
 * A [processing.core.PSurface] with no view and no thread of its own: the renderer keeps the frame in
 * its bitmap, and the host calls [processing.core.PApplet.handleDraw] on the shared Processing thread
 * and copies the frame to the screen.
 */
internal class ComposeSurface(
    graphics: PGraphics,
    component: AppComponent,
) : PSurfaceNone() {

    private var started = false

    init {
        sketch = graphics.parent
        this.graphics = graphics
        this.component = component
        activity = component.activity
    }

    /** True while the frame loop should call `handleDraw()`. */
    val isDrawing: Boolean
        get() = started && !paused && sketch?.finished == false

    /** Time between frames requested by the sketch's `frameRate()`. */
    val frameIntervalNanos: Long
        get() = frameRatePeriod

    override fun initView(sketchWidth: Int, sketchHeight: Int) = Unit

    override fun startThread() {
        started = true
    }

    override fun pauseThread() {
        paused = true
    }

    override fun resumeThread() {
        paused = false
    }

    override fun stopThread(): Boolean {
        val wasStarted = started
        started = false
        return wasStarted
    }

    override fun isStopped(): Boolean = !started
}
