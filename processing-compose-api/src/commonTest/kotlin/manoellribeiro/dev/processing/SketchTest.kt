package manoellribeiro.dev.processing

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@OptIn(BackendApi::class)
class SketchTest {
    private class FakeHost : SketchHost {
        override val displayWidth = 1080
        override val displayHeight = 1920
        override val displayDensity = 2.5f
        override val mouseX = 10f
        override val mouseY = 20f
        override val pmouseX = 0f
        override val pmouseY = 0f
        override val mousePressed = true
        override val touches = listOf(Touch(id = 7, x = 10f, y = 20f, area = 1f, pressure = 0.5f))
        override var isLooping = true
        var fps = 0f
        var delayed = 0
        override fun frameRate(fps: Float) { this.fps = fps }
        override fun loop() { isLooping = true }
        override fun noLoop() { isLooping = false }
        override fun redraw() = Unit
        override fun delay(milliseconds: Int) { delayed += milliseconds }
        override fun loadImage(path: String): Image? = null
        override fun requestImage(path: String): Image = error("not used")
        override fun createImage(width: Int, height: Int, format: ImageFormat): Image = error("not used")
    }

    private class EmptySketch : Sketch()

    private class SizedSketch : Sketch() {
        override fun settings() {
            size(displayWidth / 2, 300)
            noSmooth()
        }
    }

    @Test
    fun readsInputAndControlsLoopThroughItsHost() {
        val host = FakeHost()
        val sketch = EmptySketch().apply { this.host = host }
        assertEquals(Vector2(10f, 20f), Vector2(sketch.mouseX, sketch.mouseY))
        assertEquals(7, sketch.touches.single().id)
        assertEquals(2.5f, sketch.displayDensity)
        sketch.noLoop()
        sketch.frameRate(30f)
        sketch.delay(500)
        assertEquals(false, sketch.isLooping)
        assertEquals(30f, host.fps)
        assertEquals(500, host.delayed)
    }

    @Test
    fun failsClearlyBeforeItHasAHost() {
        assertFailsWith<IllegalStateException> { EmptySketch().mouseX }
    }

    @Test
    fun settingsAreCollectedAndOnlyAllowedInsideSettings() {
        val sketch = SizedSketch().apply { host = FakeHost() }
        assertEquals(SketchSettings(width = 540, height = 300, smooth = 0), sketch.runSettings())
        assertFailsWith<IllegalStateException> { sketch.size(10, 10) }
        assertEquals(SketchSettings(width = 0, height = 0, smooth = 1), EmptySketch().runSettings())
    }

    @Test
    fun observersCanBeAddedAndRemoved() {
        val sketch = EmptySketch()
        val observer = object : SketchObserver {}
        sketch.addObserver(observer)
        assertEquals(listOf<SketchObserver>(observer), sketch.observers)
        sketch.removeObserver(observer)
        assertEquals(emptyList(), sketch.observers)
    }
}
