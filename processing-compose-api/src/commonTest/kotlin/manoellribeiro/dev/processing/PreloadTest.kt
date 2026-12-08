package manoellribeiro.dev.processing

import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine
import kotlin.test.Test
import kotlin.test.assertEquals

class PreloadTest {
    private class RecordingPreload : Preload {
        val paths = mutableListOf<String>()
        override suspend fun loadImage(path: String): Image? {
            paths += path
            return null
        }
    }

    private class LoadingSketch : Sketch() {
        var loaded: Image? = null
        override suspend fun Preload.preload() {
            loaded = loadImage("cat.png")
        }
    }

    @Test
    fun loadImageInPreloadUsesThePreloadVersion() {
        val preload = RecordingPreload()
        val sketch = LoadingSketch()
        // Without a host, Sketch.loadImage would throw: reaching the recorder proves which one ran.
        suspend { with(sketch) { preload.preload() } }
            .startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
        assertEquals(listOf("cat.png"), preload.paths)
    }
}
