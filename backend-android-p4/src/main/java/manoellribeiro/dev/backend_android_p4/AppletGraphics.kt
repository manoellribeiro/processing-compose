package manoellribeiro.dev.backend_android_p4

import manoellribeiro.dev.processing.Color
import manoellribeiro.dev.processing.Graphics
import manoellribeiro.dev.processing.HorizontalAlign
import manoellribeiro.dev.processing.Image
import manoellribeiro.dev.processing.ImageMode
import manoellribeiro.dev.processing.ShapeMode
import manoellribeiro.dev.processing.VerticalAlign
import processing.core.PApplet
import processing.core.PConstants
import processing.core.PImage

/**
 * [Graphics] drawn by a [PApplet]: every call forwards to the matching Processing call. Its
 * pixel functions ([PImageBacked]) work on the canvas renderer, the core's `g`.
 *
 * Colours go through the `int` calls except fully transparent ones: Processing reads an `int`
 * with no alpha bits and a value up to 255 as a gray level, so those use the four-channel calls.
 */
internal class AppletGraphics(private val applet: PApplet) : PImageBacked(), Graphics {
    override val pImage: PImage get() = applet.g

    override val width: Int get() = applet.width
    override val height: Int get() = applet.height
    override val frameCount: Int get() = applet.frameCount
    override val frameRate: Float get() = applet.frameRate

    override fun background(color: Color) =
        if (color.alpha != 0) applet.background(color.argb) else applet.background(color.r, color.g, color.b, 0f)

    override fun fill(color: Color) =
        if (color.alpha != 0) applet.fill(color.argb) else applet.fill(color.r, color.g, color.b, 0f)

    override fun noFill() = applet.noFill()

    override fun stroke(color: Color) =
        if (color.alpha != 0) applet.stroke(color.argb) else applet.stroke(color.r, color.g, color.b, 0f)

    override fun noStroke() = applet.noStroke()
    override fun strokeWeight(weight: Float) = applet.strokeWeight(weight)

    override fun rectMode(mode: ShapeMode) = applet.rectMode(mode.constant)
    override fun ellipseMode(mode: ShapeMode) = applet.ellipseMode(mode.constant)
    override fun point(x: Float, y: Float) = applet.point(x, y)
    override fun line(x1: Float, y1: Float, x2: Float, y2: Float) = applet.line(x1, y1, x2, y2)

    override fun rect(x: Float, y: Float, width: Float, height: Float, cornerRadius: Float) =
        if (cornerRadius > 0f) applet.rect(x, y, width, height, cornerRadius) else applet.rect(x, y, width, height)

    override fun ellipse(x: Float, y: Float, width: Float, height: Float) = applet.ellipse(x, y, width, height)
    override fun circle(x: Float, y: Float, diameter: Float) = applet.circle(x, y, diameter)

    override fun triangle(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) =
        applet.triangle(x1, y1, x2, y2, x3, y3)

    override fun arc(x: Float, y: Float, width: Float, height: Float, start: Float, stop: Float) =
        applet.arc(x, y, width, height, start, stop)

    override fun push() = applet.push()
    override fun pop() = applet.pop()
    override fun translate(x: Float, y: Float) = applet.translate(x, y)
    override fun rotate(angle: Float) = applet.rotate(angle)
    override fun scale(factor: Float) = applet.scale(factor)
    override fun scale(x: Float, y: Float) = applet.scale(x, y)

    override fun textSize(size: Float) = applet.textSize(size)

    override fun textAlign(horizontal: HorizontalAlign, vertical: VerticalAlign) =
        applet.textAlign(horizontal.constant, vertical.constant)

    override fun text(text: String, x: Float, y: Float) = applet.text(text, x, y)

    override fun imageMode(mode: ImageMode) = applet.imageMode(mode.constant)
    override fun image(image: Image, x: Float, y: Float) = applet.image(image.pImage, x, y)

    override fun image(image: Image, x: Float, y: Float, width: Float, height: Float) =
        applet.image(image.pImage, x, y, width, height)

    override fun tint(color: Color) =
        if (color.alpha != 0) applet.tint(color.argb) else applet.tint(color.r, color.g, color.b, 0f)

    override fun noTint() = applet.noTint()
    override fun saveFrame() = applet.saveFrame()
    override fun saveFrame(path: String) = applet.saveFrame(path)
}

private val Color.r: Float get() = red.toFloat()
private val Color.g: Float get() = green.toFloat()
private val Color.b: Float get() = blue.toFloat()

private val ShapeMode.constant: Int
    get() = when (this) {
        ShapeMode.Corner -> PConstants.CORNER
        ShapeMode.Corners -> PConstants.CORNERS
        ShapeMode.Center -> PConstants.CENTER
        ShapeMode.Radius -> PConstants.RADIUS
    }

private val HorizontalAlign.constant: Int
    get() = when (this) {
        HorizontalAlign.Left -> PConstants.LEFT
        HorizontalAlign.Center -> PConstants.CENTER
        HorizontalAlign.Right -> PConstants.RIGHT
    }

private val VerticalAlign.constant: Int
    get() = when (this) {
        VerticalAlign.Top -> PConstants.TOP
        VerticalAlign.Center -> PConstants.CENTER
        VerticalAlign.Bottom -> PConstants.BOTTOM
        VerticalAlign.Baseline -> PConstants.BASELINE
    }
