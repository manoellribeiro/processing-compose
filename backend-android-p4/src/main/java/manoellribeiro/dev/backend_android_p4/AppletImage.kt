package manoellribeiro.dev.backend_android_p4

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import manoellribeiro.dev.processing.BlendMode
import manoellribeiro.dev.processing.Color
import manoellribeiro.dev.processing.Filter
import manoellribeiro.dev.processing.Image
import manoellribeiro.dev.processing.ImageFormat
import manoellribeiro.dev.processing.ImageMode
import manoellribeiro.dev.processing.Preload
import processing.core.PApplet
import processing.core.PConstants
import processing.core.PImage

/** An [Image] whose pixels live in a core [PImage]: every call forwards to it. */
internal abstract class PImageBacked : Image {
    abstract val pImage: PImage

    override val width: Int get() = pImage.width
    override val height: Int get() = pImage.height
    override val pixels: IntArray get() = checkNotNull(pImage.pixels) { "Call loadPixels() before using pixels" }

    override fun loadPixels() = pImage.loadPixels()
    override fun updatePixels() = pImage.updatePixels()
    override fun updatePixels(x: Int, y: Int, width: Int, height: Int) = pImage.updatePixels(x, y, width, height)

    override fun get(x: Int, y: Int): Color = Color(pImage.get(x, y))
    override fun get(x: Int, y: Int, width: Int, height: Int): Image = AppletImage(pImage.get(x, y, width, height))
    override fun get(): Image = AppletImage(pImage.get())
    override fun copy(): Image = AppletImage(pImage.copy())
    override fun set(x: Int, y: Int, color: Color) = pImage.set(x, y, color.argb)
    override fun set(x: Int, y: Int, image: Image) = pImage.set(x, y, image.pImage)

    override fun copy(sx: Int, sy: Int, sw: Int, sh: Int, dx: Int, dy: Int, dw: Int, dh: Int) =
        pImage.copy(sx, sy, sw, sh, dx, dy, dw, dh)

    override fun copy(source: Image, sx: Int, sy: Int, sw: Int, sh: Int, dx: Int, dy: Int, dw: Int, dh: Int) =
        pImage.copy(source.pImage, sx, sy, sw, sh, dx, dy, dw, dh)

    override fun blend(sx: Int, sy: Int, sw: Int, sh: Int, dx: Int, dy: Int, dw: Int, dh: Int, mode: BlendMode) =
        pImage.blend(sx, sy, sw, sh, dx, dy, dw, dh, mode.constant)

    override fun blend(
        source: Image, sx: Int, sy: Int, sw: Int, sh: Int, dx: Int, dy: Int, dw: Int, dh: Int, mode: BlendMode,
    ) = pImage.blend(source.pImage, sx, sy, sw, sh, dx, dy, dw, dh, mode.constant)

    override fun mask(mask: Image) = pImage.mask(mask.pImage)
    override fun mask(alpha: IntArray) = pImage.mask(alpha)
    override fun filter(kind: Filter) = pImage.filter(kind.constant)
    override fun filter(kind: Filter, param: Float) = pImage.filter(kind.constant, param)
    override fun resize(width: Int, height: Int) = pImage.resize(width, height)
    override fun save(path: String): Boolean = pImage.save(path)
}

/** An image loaded or created by a sketch. */
internal class AppletImage(override val pImage: PImage) : PImageBacked()

/** The core image behind an [Image] from this backend. */
internal val Image.pImage: PImage
    get() = (this as? PImageBacked)?.pImage ?: error("This image was not made by the Processing for Android backend")

/** `preload()`'s loading: decodes on a background thread, so the Processing thread keeps drawing other sketches. */
internal class AppletPreload(private val applet: PApplet) : Preload {
    override suspend fun loadImage(path: String): Image? =
        withContext(Dispatchers.IO) { applet.loadImage(path) }?.let(::AppletImage)
}

internal val ImageFormat.constant: Int
    get() = when (this) {
        ImageFormat.Rgb -> PConstants.RGB
        ImageFormat.Argb -> PConstants.ARGB
        ImageFormat.Alpha -> PConstants.ALPHA
    }

internal val ImageMode.constant: Int
    get() = when (this) {
        ImageMode.Corner -> PConstants.CORNER
        ImageMode.Corners -> PConstants.CORNERS
        ImageMode.Center -> PConstants.CENTER
    }

private val Filter.constant: Int
    get() = when (this) {
        Filter.Threshold -> PConstants.THRESHOLD
        Filter.Gray -> PConstants.GRAY
        Filter.Opaque -> PConstants.OPAQUE
        Filter.Invert -> PConstants.INVERT
        Filter.Posterize -> PConstants.POSTERIZE
        Filter.Blur -> PConstants.BLUR
        Filter.Erode -> PConstants.ERODE
        Filter.Dilate -> PConstants.DILATE
    }

private val BlendMode.constant: Int
    get() = when (this) {
        BlendMode.Replace -> PConstants.REPLACE
        BlendMode.Blend -> PConstants.BLEND
        BlendMode.Add -> PConstants.ADD
        BlendMode.Subtract -> PConstants.SUBTRACT
        BlendMode.Lightest -> PConstants.LIGHTEST
        BlendMode.Darkest -> PConstants.DARKEST
        BlendMode.Difference -> PConstants.DIFFERENCE
        BlendMode.Exclusion -> PConstants.EXCLUSION
        BlendMode.Multiply -> PConstants.MULTIPLY
        BlendMode.Screen -> PConstants.SCREEN
        BlendMode.Overlay -> PConstants.OVERLAY
        BlendMode.HardLight -> PConstants.HARD_LIGHT
        BlendMode.SoftLight -> PConstants.SOFT_LIGHT
        BlendMode.Dodge -> PConstants.DODGE
        BlendMode.Burn -> PConstants.BURN
    }
