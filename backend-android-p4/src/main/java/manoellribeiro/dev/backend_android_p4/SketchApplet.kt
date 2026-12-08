package manoellribeiro.dev.backend_android_p4

import androidx.compose.ui.unit.IntSize
import manoellribeiro.dev.processing.BackendApi
import manoellribeiro.dev.processing.Sketch

/** Runs a [Sketch] in the core: each Processing hook calls the matching [Sketch] method. */
@OptIn(BackendApi::class)
internal class SketchApplet(private val sketch: Sketch, private val canvas: IntSize) : ComposePApplet() {
    private val graphics = AppletGraphics(this)

    init {
        sketch.host = AppletHost(this)
    }

    override fun settings() {
        val requested = sketch.runSettings()
        if (requested.width > 0 && requested.height > 0) {
            size(requested.width, requested.height)
        } else {
            size(canvas.width, canvas.height)
        }
        if (requested.smooth == 0) noSmooth() else smooth(requested.smooth)
    }

    override suspend fun preload() = with(sketch) { AppletPreload(this@SketchApplet).preload() }

    override fun setup() = with(sketch) { graphics.setup() }
    override fun draw() = with(sketch) { graphics.draw() }

    override fun mousePressed() = with(sketch) { graphics.mousePressed() }
    override fun mouseReleased() = with(sketch) { graphics.mouseReleased() }
    override fun mouseClicked() = with(sketch) { graphics.mouseClicked() }
    override fun mouseDragged() = with(sketch) { graphics.mouseDragged() }
    override fun mouseMoved() = with(sketch) { graphics.mouseMoved() }
    override fun mouseEntered() = with(sketch) { graphics.mouseEntered() }
    override fun mouseExited() = with(sketch) { graphics.mouseExited() }
    override fun touchStarted() = with(sketch) { graphics.touchStarted() }
    override fun touchMoved() = with(sketch) { graphics.touchMoved() }
    override fun touchEnded() = with(sketch) { graphics.touchEnded() }
    override fun touchCancelled() = with(sketch) { graphics.touchCancelled() }

    override fun pause() = sketch.pause()
    override fun resume() = sketch.resume()

    // The points where the core calls registerMethod() listeners, so observers run exactly when
    // Processing's would, without the reflection registerMethod() needs.
    override fun handleMethods(methodName: String) {
        super.handleMethods(methodName)
        when (methodName) {
            "pre" -> sketch.observers.forEach { it.pre() }
            "post" -> sketch.observers.forEach { it.post() }
            "pause" -> sketch.observers.forEach { it.pause() }
            "resume" -> sketch.observers.forEach { it.resume() }
            "dispose" -> {
                sketch.observers.forEach { it.dispose() }
                sketch.dispose()
            }
        }
    }
}
