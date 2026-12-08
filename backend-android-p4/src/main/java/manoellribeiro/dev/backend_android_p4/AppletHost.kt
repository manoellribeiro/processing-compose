package manoellribeiro.dev.backend_android_p4

import manoellribeiro.dev.processing.BackendApi
import manoellribeiro.dev.processing.Image
import manoellribeiro.dev.processing.ImageFormat
import manoellribeiro.dev.processing.SketchHost
import manoellribeiro.dev.processing.Touch
import processing.core.PApplet

/**
 * What a running `Sketch` reads from and asks of its [PApplet]. Processing for Android keeps
 * the mouse position in whole pixels; touches keep their sub-pixel position.
 */
@OptIn(BackendApi::class)
internal class AppletHost(private val applet: PApplet) : SketchHost {
    override val displayWidth: Int get() = applet.displayWidth
    override val displayHeight: Int get() = applet.displayHeight
    override val displayDensity: Float get() = applet.displayDensity
    override val mouseX: Float get() = applet.mouseX.toFloat()
    override val mouseY: Float get() = applet.mouseY.toFloat()
    override val pmouseX: Float get() = applet.pmouseX.toFloat()
    override val pmouseY: Float get() = applet.pmouseY.toFloat()
    override val mousePressed: Boolean get() = applet.mousePressed

    override val touches: List<Touch>
        get() = applet.touches.map { Touch(it.id, it.x, it.y, it.area, it.pressure) }

    override val isLooping: Boolean get() = applet.isLooping
    override fun frameRate(fps: Float) = applet.frameRate(fps)
    override fun loop() = applet.loop()
    override fun noLoop() = applet.noLoop()
    override fun redraw() = applet.redraw()
    override fun delay(milliseconds: Int) = applet.delay(milliseconds)
    override fun loadImage(path: String): Image? = applet.loadImage(path)?.let(::AppletImage)
    override fun requestImage(path: String): Image = AppletImage(applet.requestImage(path))

    override fun createImage(width: Int, height: Int, format: ImageFormat): Image =
        AppletImage(applet.createImage(width, height, format.constant))
}
