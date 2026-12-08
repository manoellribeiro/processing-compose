package manoellribeiro.dev.processing

import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sqrt

// Processing's helpers that kotlin.math lacks or names differently. For sin, cos, atan2, sqrt,
// abs, min, max, floor, ceil, round and the rest, use kotlin.math: same names, same meaning.

/**
 * π as a Float, like Processing. If a file also star-imports kotlin.math (whose PI is a Double),
 * import this one by name: `import manoellribeiro.dev.processing.PI`.
 */
const val PI = 3.1415927f
const val HALF_PI = PI / 2f
const val QUARTER_PI = PI / 4f
const val TWO_PI = PI * 2f
const val TAU = TWO_PI
const val DEG_TO_RAD = PI / 180f
const val RAD_TO_DEG = 180f / PI

fun sq(n: Float): Float = n * n
fun mag(a: Float, b: Float): Float = sqrt(a * a + b * b)
fun mag(a: Float, b: Float, c: Float): Float = sqrt(a * a + b * b + c * c)
fun dist(x1: Float, y1: Float, x2: Float, y2: Float): Float = mag(x2 - x1, y2 - y1)
fun dist(x1: Float, y1: Float, z1: Float, x2: Float, y2: Float, z2: Float): Float = mag(x2 - x1, y2 - y1, z2 - z1)

/** The value [amount] of the way from [start] to [stop]. */
fun lerp(start: Float, stop: Float, amount: Float): Float = start + (stop - start) * amount

/** Where [value] sits between [start] and [stop], as 0 to 1. */
fun norm(value: Float, start: Float, stop: Float): Float = (value - start) / (stop - start)

/** Re-maps [value] from the range [start1]..[stop1] to [start2]..[stop2]. */
fun map(value: Float, start1: Float, stop1: Float, start2: Float, stop2: Float): Float =
    start2 + (stop2 - start2) * ((value - start1) / (stop1 - start1))

fun constrain(value: Float, low: Float, high: Float): Float = if (value < low) low else if (value > high) high else value
fun constrain(value: Int, low: Int, high: Int): Int = if (value < low) low else if (value > high) high else value

fun degrees(radians: Float): Float = radians * RAD_TO_DEG
fun radians(degrees: Float): Float = degrees * DEG_TO_RAD

fun pow(base: Float, exponent: Float): Float = base.pow(exponent)

/** The natural logarithm, like Processing's `log()`. */
fun log(n: Float): Float = ln(n)
