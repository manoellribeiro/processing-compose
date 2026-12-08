package manoellribeiro.dev.processing

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SketchRandomTest {
    private class EmptySketch : Sketch()

    @Test
    fun sameSeedGivesSameSequencePerSketch() {
        val a = EmptySketch().apply { randomSeed(42) }
        val b = EmptySketch().apply { randomSeed(42) }
        assertEquals(List(5) { a.random(10f) }, List(5) { b.random(10f) })
    }

    @Test
    fun randomStaysInRange() {
        val sketch = EmptySketch()
        repeat(1000) { assertTrue(sketch.random(-4f, 4f) in -4f..<4f) }
        assertEquals(0f, sketch.random(0f))
        assertEquals(3f, sketch.random(3f, 1f))
    }

    @Test
    fun noiseIsSeededAndBetweenZeroAndOne() {
        val a = EmptySketch().apply { noiseSeed(7) }
        val b = EmptySketch().apply { noiseSeed(7) }
        repeat(100) {
            val x = it * 0.37f
            assertEquals(a.noise(x, 1f), b.noise(x, 1f))
            assertTrue(a.noise(x, 1f) in 0f..1f)
        }
    }

    @Test
    fun millisStartsNearZero() = assertTrue(EmptySketch().millis() in 0..1000)
}
