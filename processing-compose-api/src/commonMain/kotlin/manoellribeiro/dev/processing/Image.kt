package manoellribeiro.dev.processing

/**
 * An image a sketch can draw and edit pixel by pixel, like Processing's `PImage`. Made by
 * [Sketch.loadImage], [Sketch.requestImage], [Sketch.createImage] or a `preload()` `loadImage`;
 * implemented by the backend. The canvas itself is one too ([Graphics]).
 *
 * Pixels are ARGB `Int`s, row by row, as in Processing; wrap one in [Color] to read its channels.
 */
interface Image {
    /** In pixels; 0 while a requestImage() is still loading, -1 if it failed. */
    val width: Int
    val height: Int

    /** Every pixel, row by row (`pixels[y * width + x]`). Call [loadPixels] first. */
    val pixels: IntArray

    /** Makes [pixels] hold the current pixels. */
    fun loadPixels()

    /** Applies changes made to [pixels]. */
    fun updatePixels()

    /** Applies changes made to [pixels] in one rectangle. */
    fun updatePixels(x: Int, y: Int, width: Int, height: Int)

    /** The colour of one pixel; transparent outside the image. */
    operator fun get(x: Int, y: Int): Color

    /** A new image copied from one rectangle. */
    fun get(x: Int, y: Int, width: Int, height: Int): Image

    /** A new image with the same pixels, like Processing's `get()`. */
    fun get(): Image

    /** A new image with the same pixels. */
    fun copy(): Image

    operator fun set(x: Int, y: Int, color: Color)

    /** Copies [image] onto this one with its top-left corner at ([x], [y]). */
    fun set(x: Int, y: Int, image: Image)

    /** Copies a rectangle of this image to another rectangle of it, scaling if the sizes differ. */
    fun copy(sx: Int, sy: Int, sw: Int, sh: Int, dx: Int, dy: Int, dw: Int, dh: Int)

    /** Copies a rectangle of [source] to a rectangle of this image, scaling if the sizes differ. */
    fun copy(source: Image, sx: Int, sy: Int, sw: Int, sh: Int, dx: Int, dy: Int, dw: Int, dh: Int)

    /** Like [copy], mixing the pixels with [mode]. */
    fun blend(sx: Int, sy: Int, sw: Int, sh: Int, dx: Int, dy: Int, dw: Int, dh: Int, mode: BlendMode)

    fun blend(source: Image, sx: Int, sy: Int, sw: Int, sh: Int, dx: Int, dy: Int, dw: Int, dh: Int, mode: BlendMode)

    /** Uses the blue channel of [mask] (same size) as this image's alpha. */
    fun mask(mask: Image)

    /** Uses [alpha] (0–255, one per pixel) as this image's alpha. */
    fun mask(alpha: IntArray)

    fun filter(kind: Filter)

    /** [Filter.Threshold] (0–1), [Filter.Posterize] (2–255 levels) and [Filter.Blur] (radius) take a parameter. */
    fun filter(kind: Filter, param: Float)

    /** Scales this image; 0 for one side keeps the proportions. */
    fun resize(width: Int, height: Int)

    /**
     * Saves this image as a file (format from the extension: png, jpg, tif, tga) in the app's
     * private files folder, or at an absolute path. Returns false if it couldn't.
     */
    fun save(path: String): Boolean
}

/** The kind of pixels a [Sketch.createImage] image holds, like Processing's RGB, ARGB and ALPHA. */
enum class ImageFormat { Rgb, Argb, Alpha }

/** How the numbers given to `image()` are read, like Processing's `imageMode()`. */
enum class ImageMode {
    /** x, y is the top-left corner; then width, height. */
    Corner,
    /** x, y is one corner; the other two numbers are the opposite corner. */
    Corners,
    /** x, y is the centre; then width, height. */
    Center,
}

/** Processing's `filter()` kinds. */
enum class Filter { Threshold, Gray, Opaque, Invert, Posterize, Blur, Erode, Dilate }

/** Processing's `blend()` modes. */
enum class BlendMode {
    Replace, Blend, Add, Subtract, Lightest, Darkest, Difference, Exclusion,
    Multiply, Screen, Overlay, HardLight, SoftLight, Dodge, Burn,
}

/** What `preload()` can use: loading that waits for the image without stopping other sketches. */
interface Preload {
    /** Like [Sketch.loadImage], but suspends while the image loads instead of blocking. */
    suspend fun loadImage(path: String): Image?
}
