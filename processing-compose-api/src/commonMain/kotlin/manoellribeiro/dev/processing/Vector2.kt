package manoellribeiro.dev.processing

import kotlin.jvm.JvmInline
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * An immutable 2D vector. Both coordinates are packed in one `Long`, so vector maths creates no
 * objects, even in a loop over thousands of particles.
 */
@JvmInline
value class Vector2 internal constructor(private val packed: Long) {
    val x: Float get() = Float.fromBits((packed ushr 32).toInt())
    val y: Float get() = Float.fromBits(packed.toInt())

    operator fun component1(): Float = x
    operator fun component2(): Float = y

    operator fun plus(other: Vector2): Vector2 = Vector2(x + other.x, y + other.y)
    operator fun minus(other: Vector2): Vector2 = Vector2(x - other.x, y - other.y)
    operator fun times(factor: Float): Vector2 = Vector2(x * factor, y * factor)
    operator fun div(divisor: Float): Vector2 = Vector2(x / divisor, y / divisor)
    operator fun unaryMinus(): Vector2 = Vector2(-x, -y)

    val length: Float get() = sqrt(x * x + y * y)

    /** The angle of this vector in radians, like Processing's `heading()`. */
    val heading: Float get() = atan2(y, x)

    /** This vector with length 1, or itself if its length is 0. */
    fun normalized(): Vector2 = length.let { if (it == 0f) this else this / it }

    /** This vector, shortened to [max] if it is longer. */
    fun limited(max: Float): Vector2 = if (length > max) normalized() * max else this

    infix fun dot(other: Vector2): Float = x * other.x + y * other.y

    fun distanceTo(other: Vector2): Float = (this - other).length

    /** This vector rotated by [angle] radians. */
    fun rotated(angle: Float): Vector2 {
        val c = cos(angle)
        val s = sin(angle)
        return Vector2(x * c - y * s, x * s + y * c)
    }

    override fun toString(): String = "Vector2($x, $y)"

    companion object {
        val Zero = Vector2(0f, 0f)

        /** A vector pointing at [angle] radians, with [length]. */
        fun fromAngle(angle: Float, length: Float = 1f): Vector2 = Vector2(cos(angle) * length, sin(angle) * length)
    }
}

fun Vector2(x: Float, y: Float): Vector2 =
    Vector2((x.toRawBits().toLong() shl 32) or (y.toRawBits().toLong() and 0xFFFFFFFFL))

operator fun Float.times(vector: Vector2): Vector2 = vector * this
