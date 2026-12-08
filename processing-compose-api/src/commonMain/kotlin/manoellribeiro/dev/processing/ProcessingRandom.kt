package manoellribeiro.dev.processing

import kotlin.math.ln
import kotlin.math.sqrt

/**
 * The generator of java.util.Random, which Processing uses, so a seed gives the same numbers as
 * in Processing on every platform.
 */
internal class ProcessingRandom(seed: Long) {
    private var state = scramble(seed)
    private var nextGaussian = 0.0
    private var haveNextGaussian = false

    fun setSeed(seed: Long) {
        state = scramble(seed)
        haveNextGaussian = false
    }

    fun nextFloat(): Float = next(24) / (1 shl 24).toFloat()

    fun nextGaussian(): Double {
        if (haveNextGaussian) {
            haveNextGaussian = false
            return nextGaussian
        }
        var v1: Double
        var v2: Double
        var s: Double
        do {
            v1 = 2 * nextDouble() - 1
            v2 = 2 * nextDouble() - 1
            s = v1 * v1 + v2 * v2
        } while (s >= 1 || s == 0.0)
        val multiplier = sqrt(-2 * ln(s) / s)
        nextGaussian = v2 * multiplier
        haveNextGaussian = true
        return v1 * multiplier
    }

    private fun nextDouble(): Double = ((next(26).toLong() shl 27) + next(27)) * DOUBLE_UNIT

    private fun next(bits: Int): Int {
        state = (state * MULTIPLIER + ADDEND) and MASK
        return (state ushr (48 - bits)).toInt()
    }

    private companion object {
        const val MULTIPLIER = 0x5DEECE66DL
        const val ADDEND = 0xBL
        const val MASK = (1L shl 48) - 1
        val DOUBLE_UNIT = 1.0 / (1L shl 53)

        fun scramble(seed: Long) = (seed xor MULTIPLIER) and MASK
    }
}
