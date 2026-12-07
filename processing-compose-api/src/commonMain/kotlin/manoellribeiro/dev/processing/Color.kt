package manoellribeiro.dev.processing

import kotlin.jvm.JvmInline
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * A colour as 8-bit alpha, red, green and blue, packed in one `Int` (`0xAARRGGBB`).
 * Create one with [rgb], [gray], [hsb], or `Color(0xFF336699)`.
 */
@JvmInline
value class Color(val argb: Int) {
    val alpha: Int get() = (argb ushr 24) and 0xFF
    val red: Int get() = (argb shr 16) and 0xFF
    val green: Int get() = (argb shr 8) and 0xFF
    val blue: Int get() = argb and 0xFF

    /** This colour with [alpha] (0–255) instead of its own. */
    fun withAlpha(alpha: Int): Color = rgb(red, green, blue, alpha)

    override fun toString(): String = "Color(red=$red, green=$green, blue=$blue, alpha=$alpha)"

    companion object {
        val Black = Color(0xFF000000)
        val White = Color(0xFFFFFFFF)
        val Transparent = Color(0x00000000)

        /** Red, green, blue and alpha from 0 to 255; values outside are clamped. */
        fun rgb(red: Int, green: Int, blue: Int, alpha: Int = 255): Color = Color(
            (alpha.coerceIn(0, 255) shl 24) or (red.coerceIn(0, 255) shl 16) or
                (green.coerceIn(0, 255) shl 8) or blue.coerceIn(0, 255),
        )

        /** A gray from 0 (black) to 255 (white). */
        fun gray(value: Int, alpha: Int = 255): Color = rgb(value, value, value, alpha)

        /** Hue in degrees (wraps around 360); saturation, brightness and alpha from 0 to 1. */
        fun hsb(hue: Float, saturation: Float, brightness: Float, alpha: Float = 1f): Color {
            val h = ((hue % 360f) + 360f) % 360f / 60f
            val v = brightness.coerceIn(0f, 1f)
            val c = v * saturation.coerceIn(0f, 1f)
            val x = c * (1f - abs(h % 2f - 1f))
            val m = v - c
            val (r, g, b) = when (h.toInt()) {
                0 -> Triple(c, x, 0f)
                1 -> Triple(x, c, 0f)
                2 -> Triple(0f, c, x)
                3 -> Triple(0f, x, c)
                4 -> Triple(x, 0f, c)
                else -> Triple(c, 0f, x)
            }
            return rgb(
                ((r + m) * 255).roundToInt(), ((g + m) * 255).roundToInt(), ((b + m) * 255).roundToInt(),
                (alpha.coerceIn(0f, 1f) * 255).roundToInt(),
            )
        }

        /** The colour [amount] of the way from [start] to [stop] (0 to 1), like Processing's `lerpColor`. */
        fun lerp(start: Color, stop: Color, amount: Float): Color {
            val t = amount.coerceIn(0f, 1f)
            fun mix(a: Int, b: Int) = (a + (b - a) * t).roundToInt()
            return rgb(mix(start.red, stop.red), mix(start.green, stop.green), mix(start.blue, stop.blue), mix(start.alpha, stop.alpha))
        }
    }
}

/** A colour from a `0xAARRGGBB` literal, like `Color(0xFF336699)`. */
fun Color(argb: Long): Color = Color(argb.toInt())
