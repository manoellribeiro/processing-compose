package manoellribeiro.dev.processing

import kotlin.test.Test
import kotlin.test.assertEquals

/** Expected values come from java.util.Random and from PApplet.noise run on a JVM. */
class ProcessingRandomTest {
    @Test
    fun sameFloatsAsJavaRandom() {
        val random = ProcessingRandom(42)
        assertEquals(listOf(0.7275637f, 0.054665208f, 0.6832234f), List(3) { random.nextFloat() })
    }

    @Test
    fun sameGaussiansAsJavaRandom() {
        val random = ProcessingRandom(42)
        assertEquals(listOf(1.1419053f, 0.91940796f), List(2) { random.nextGaussian().toFloat() })
    }

    @Test
    fun sameNoiseAsProcessing() {
        val noise = PerlinNoise().apply { seed(7) }
        assertEquals(0.63543844f, noise.noise(0.3f, 0f, 0f))
        assertEquals(0.45391464f, noise.noise(1.7f, 2.2f, 0f))
        assertEquals(0.47328088f, noise.noise(-3.1f, 0.5f, 10.25f))
    }
}
