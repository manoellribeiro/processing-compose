package manoellribeiro.dev.processing

import kotlin.math.PI
import kotlin.test.Test
import kotlin.test.assertEquals

class Vector2Test {
    private fun assertClose(expected: Vector2, actual: Vector2) {
        assertEquals(expected.x, actual.x, 1e-5f)
        assertEquals(expected.y, actual.y, 1e-5f)
    }

    @Test
    fun storesCoordinatesIncludingNegativeAndFractional() {
        val v = Vector2(-1.5f, 2.25f)
        assertEquals(-1.5f, v.x)
        assertEquals(2.25f, v.y)
        val (x, y) = v
        assertEquals(-1.5f to 2.25f, x to y)
    }

    @Test
    fun arithmetic() {
        assertEquals(Vector2(4f, 6f), Vector2(1f, 2f) + Vector2(3f, 4f))
        assertEquals(Vector2(-2f, -2f), Vector2(1f, 2f) - Vector2(3f, 4f))
        assertEquals(Vector2(2f, 4f), Vector2(1f, 2f) * 2f)
        assertEquals(Vector2(2f, 4f), 2f * Vector2(1f, 2f))
        assertEquals(Vector2(0.5f, 1f), Vector2(1f, 2f) / 2f)
        assertEquals(Vector2(-1f, -2f), -Vector2(1f, 2f))
    }

    @Test
    fun lengthNormalizeLimit() {
        assertEquals(5f, Vector2(3f, 4f).length)
        assertClose(Vector2(0.6f, 0.8f), Vector2(3f, 4f).normalized())
        assertEquals(Vector2.Zero, Vector2.Zero.normalized())
        assertClose(Vector2(3f, 4f) / 5f * 2f, Vector2(3f, 4f).limited(2f))
        assertEquals(Vector2(1f, 1f), Vector2(1f, 1f).limited(10f))
    }

    @Test
    fun angles() {
        assertClose(Vector2(0f, 1f), Vector2(1f, 0f).rotated((PI / 2).toFloat()))
        assertClose(Vector2(0f, 2f), Vector2.fromAngle((PI / 2).toFloat(), 2f))
        assertEquals((PI / 2).toFloat(), Vector2(0f, 3f).heading, 1e-6f)
    }

    @Test
    fun dotAndDistance() {
        assertEquals(11f, Vector2(1f, 2f) dot Vector2(3f, 4f))
        assertEquals(5f, Vector2(0f, 0f).distanceTo(Vector2(3f, 4f)))
    }

    @Test
    fun zeroAndNegativeZeroAreDifferentBitPatterns() =
        assertEquals(false, Vector2(0f, 0f) == Vector2(-0f, 0f))
}
