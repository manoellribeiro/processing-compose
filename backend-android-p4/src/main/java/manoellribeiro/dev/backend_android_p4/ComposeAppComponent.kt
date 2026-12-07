package manoellribeiro.dev.backend_android_p4

import android.app.Activity
import processing.android.AppComponent
import processing.core.PApplet

/**
 * The sketch's host as the core sees it. Its "display" is the composable the sketch is drawn in,
 * so a sketch without `size()` fills its composable, not the screen.
 */
internal class ComposeAppComponent(
    private val activity: Activity,
    private val widthPx: Int,
    private val heightPx: Int,
    private val density: Float,
) : AppComponent {

    private var sketch: PApplet? = null

    override fun initDimensions() = Unit

    override fun getDisplayWidth(): Int = widthPx

    override fun getDisplayHeight(): Int = heightPx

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
