package manoellribeiro.dev.processing

import kotlin.test.Test
import kotlin.test.assertEquals

class ColorTest {
    @Test
    fun rgbPacksAndUnpacks() {
        val c = Color.rgb(51, 102, 153, 200)
        assertEquals(listOf(51, 102, 153, 200), listOf(c.red, c.green, c.blue, c.alpha))
        assertEquals(Color(0xC8336699), c)
    }

    @Test
    fun rgbClampsOutOfRangeValues() = assertEquals(Color.rgb(255, 0, 255), Color.rgb(300, -5, 255))

    @Test
    fun grayAndConstants() {
        assertEquals(Color.Black, Color.gray(0))
        assertEquals(Color.White, Color.gray(255))
        assertEquals(0, Color.Transparent.alpha)
    }

    @Test
    fun hsbPrimaryColors() {
        assertEquals(Color.rgb(255, 0, 0), Color.hsb(0f, 1f, 1f))
        assertEquals(Color.rgb(0, 255, 0), Color.hsb(120f, 1f, 1f))
        assertEquals(Color.rgb(0, 0, 255), Color.hsb(240f, 1f, 1f))
        assertEquals(Color.rgb(255, 0, 0), Color.hsb(360f, 1f, 1f))
        assertEquals(Color.rgb(255, 0, 0), Color.hsb(-360f, 1f, 1f))
        assertEquals(Color.gray(128), Color.hsb(42f, 0f, 0.5f))
    }

    @Test
    fun lerpMixesChannels() {
        assertEquals(Color.gray(128), Color.lerp(Color.Black, Color.White, 0.5f))
        assertEquals(Color.Black, Color.lerp(Color.Black, Color.White, -1f))
    }

    @Test
    fun withAlphaKeepsColor() = assertEquals(Color.rgb(1, 2, 3, 4), Color.rgb(1, 2, 3).withAlpha(4))
}
