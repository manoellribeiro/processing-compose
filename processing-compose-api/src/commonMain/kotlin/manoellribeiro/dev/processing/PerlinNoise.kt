package manoellribeiro.dev.processing

import kotlin.math.cos
import kotlin.random.Random

/** Processing's Perlin noise (`PApplet.noise`), ported line by line so a seed gives the same values. */
internal class PerlinNoise {
    private val generator = ProcessingRandom(Random.nextLong())
    private var table: FloatArray? = null
    private var octaves = 4
    private var falloff = 0.5f

    fun seed(seed: Long) {
        generator.setSeed(seed)
        table = null
    }

    fun detail(lod: Int, falloff: Float = this.falloff) {
        if (lod > 0) octaves = lod
        if (falloff > 0) this.falloff = falloff
    }

    fun noise(x: Float, y: Float, z: Float): Float {
        val perlin = table ?: FloatArray(SIZE + 1) { generator.nextFloat() }.also { table = it }

        var xi = (if (x < 0) -x else x).toInt()
        var yi = (if (y < 0) -y else y).toInt()
        var zi = (if (z < 0) -z else z).toInt()
        var xf = (if (x < 0) -x else x) - xi
        var yf = (if (y < 0) -y else y) - yi
        var zf = (if (z < 0) -z else z) - zi

        var result = 0f
        var amplitude = 0.5f
        repeat(octaves) {
            var of = xi + (yi shl Y_WRAP_BITS) + (zi shl Z_WRAP_BITS)
            val rxf = smooth(xf)
            val ryf = smooth(yf)

            var n1 = perlin[of and SIZE]
            n1 += rxf * (perlin[(of + 1) and SIZE] - n1)
            var n2 = perlin[(of + Y_WRAP) and SIZE]
            n2 += rxf * (perlin[(of + Y_WRAP + 1) and SIZE] - n2)
            n1 += ryf * (n2 - n1)

            of += Z_WRAP
            n2 = perlin[of and SIZE]
            n2 += rxf * (perlin[(of + 1) and SIZE] - n2)
            var n3 = perlin[(of + Y_WRAP) and SIZE]
            n3 += rxf * (perlin[(of + Y_WRAP + 1) and SIZE] - n3)
            n2 += ryf * (n3 - n2)

            n1 += smooth(zf) * (n2 - n1)

            result += n1 * amplitude
            amplitude *= falloff
            xi = xi shl 1; xf *= 2
            yi = yi shl 1; yf *= 2
            zi = zi shl 1; zf *= 2

            if (xf >= 1f) { xi++; xf-- }
            if (yf >= 1f) { yi++; yf-- }
            if (zf >= 1f) { zi++; zf-- }
        }
        return result
    }

    private fun smooth(i: Float) = 0.5f * (1f - COS_TABLE[(i * HALF_TURN).toInt() % FULL_TURN])

    private companion object {
        const val Y_WRAP_BITS = 4
        const val Y_WRAP = 1 shl Y_WRAP_BITS
        const val Z_WRAP_BITS = 8
        const val Z_WRAP = 1 shl Z_WRAP_BITS
        const val SIZE = 4095

        // PGraphics.cosLUT: half-degree steps.
        const val FULL_TURN = 720
        const val HALF_TURN = 360
        val COS_TABLE = FloatArray(FULL_TURN) { cos((it * DEG_TO_RAD * 0.5f).toDouble()).toFloat() }
    }
}
