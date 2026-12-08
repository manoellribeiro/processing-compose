package manoellribeiro.dev.processing

/**
 * What a sketch draws with. Coordinates are in pixels of the canvas, with (0, 0) at the top left;
 * angles are in radians. A fresh frame keeps no transforms but keeps fill, stroke, mode and text
 * settings, like Processing.
 *
 * Implemented by each backend; sketches only call it.
 */
interface Graphics {
    /** Canvas width in pixels. */
    val width: Int
    /** Canvas height in pixels. */
    val height: Int
    /** Pixels per density-independent pixel (dp), to size things like the rest of the UI. */
    val density: Float
    /** Frames drawn so far, starting at 1 in the first `draw()`. */
    val frameCount: Int
    /** The measured frames per second. */
    val frameRate: Float

    // Colour state
    fun background(color: Color)
    fun fill(color: Color)
    fun noFill()
    fun stroke(color: Color)
    fun noStroke()
    fun strokeWeight(weight: Float)

    // Shapes
    /** How [rect] reads its numbers; [ShapeMode.Corner] by default. */
    fun rectMode(mode: ShapeMode)
    /** How [ellipse], [circle] and [arc] read their numbers; [ShapeMode.Center] by default. */
    fun ellipseMode(mode: ShapeMode)
    fun point(x: Float, y: Float)
    fun line(x1: Float, y1: Float, x2: Float, y2: Float)
    /** A rectangle placed by [rectMode], with optional rounded corners. */
    fun rect(x: Float, y: Float, width: Float, height: Float, cornerRadius: Float = 0f)
    fun ellipse(x: Float, y: Float, width: Float, height: Float)
    /** A circle from its [diameter], like Processing. */
    fun circle(x: Float, y: Float, diameter: Float)
    fun triangle(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float)
    /** Part of the ellipse at ([x], [y]), from angle [start] to [stop], clockwise. */
    fun arc(x: Float, y: Float, width: Float, height: Float, start: Float, stop: Float)

    // Transforms
    /** Saves the transform and style; prefer the `push { }` block, which always restores them. */
    fun push()
    fun pop()
    fun translate(x: Float, y: Float)
    fun rotate(angle: Float)
    fun scale(factor: Float)
    fun scale(x: Float, y: Float)

    // Text
    fun textSize(size: Float)
    fun textAlign(horizontal: HorizontalAlign, vertical: VerticalAlign = VerticalAlign.Baseline)
    fun text(text: String, x: Float, y: Float)
}

/** How the four numbers given to `rect` and `ellipse` are read, like Processing's modes. */
enum class ShapeMode {
    /** x, y is the top-left corner; then width, height. */
    Corner,
    /** x, y is one corner; the other two numbers are the opposite corner. */
    Corners,
    /** x, y is the centre; then width, height. */
    Center,
    /** x, y is the centre; then half the width, half the height. */
    Radius,
}

enum class HorizontalAlign { Left, Center, Right }

enum class VerticalAlign { Top, Center, Bottom, Baseline }

/** Runs [block] with its own transform and style, and restores them afterwards, even if it throws. */
inline fun Graphics.push(block: Graphics.() -> Unit) {
    push()
    try {
        block()
    } finally {
        pop()
    }
}
