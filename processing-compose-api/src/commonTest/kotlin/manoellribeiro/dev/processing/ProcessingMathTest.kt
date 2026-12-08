package manoellribeiro.dev.processing

import kotlin.test.Test
import kotlin.test.assertEquals

class ProcessingMathTest {
    @Test
    fun rangeHelpers() {
        assertEquals(50f, map(0.5f, 0f, 1f, 0f, 100f))
        assertEquals(150f, map(2f, 1f, 3f, 100f, 200f))
        assertEquals(0.25f, norm(25f, 0f, 100f))
        assertEquals(7.5f, lerp(5f, 10f, 0.5f))
        assertEquals(10f, constrain(12f, 0f, 10f))
        assertEquals(0, constrain(-3, 0, 10))
    }

    @Test
    fun geometryHelpers() {
        assertEquals(5f, dist(0f, 0f, 3f, 4f))
        assertEquals(3f, mag(1f, 2f, 2f))
        assertEquals(9f, sq(3f))
        assertEquals(180f, degrees(PI), 1e-4f)
        assertEquals(HALF_PI, radians(90f), 1e-6f)
        assertEquals(8f, pow(2f, 3f))
        assertEquals(1f, log(kotlin.math.E.toFloat()), 1e-6f)
    }
}
