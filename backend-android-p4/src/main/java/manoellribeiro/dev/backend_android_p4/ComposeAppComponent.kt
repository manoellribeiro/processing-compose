package manoellribeiro.dev.backend_android_p4

import android.app.Activity
import processing.android.AppComponent
import processing.core.PApplet

/**
 * The sketch's host as the core sees it. Its "display" is the whole screen, like Processing's
 * `displayWidth`/`displayHeight`; the sketch fills its canvas through `size()` in `SketchApplet.settings`.
 */
internal class ComposeAppComponent(
    private val activity: Activity,
    private val displayWidth: Int,
    private val displayHeight: Int,
    private val density: Float,
) : AppComponent {

    private var sketch: PApplet? = null

    override fun initDimensions() = Unit

    override fun getDisplayWidth(): Int = displayWidth

    override fun getDisplayHeight(): Int = displayHeight

    override fun getDisplayDensity(): Float = density

    override fun getActivity(): Activity = activity

    override fun setSketch(sketch: PApplet?) {
        this.sketch = sketch
    }

    override fun getSketch(): PApplet? = sketch

    // The Compose frame loop decides when to draw; the core only calls these from its own thread loop.
    override fun requestDraw() = Unit

    override fun canDraw(): Boolean = true

    override fun dispose() {
        sketch = null
    }
}
