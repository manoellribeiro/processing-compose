package manoellribeiro.dev.backend_android_p4

import processing.core.PApplet
import processing.core.PConstants
import processing.core.PGraphics

/**
 * The core's view of a sketch hosted in Compose: a `delay()` that only postpones this sketch, and
 * `preload()`. Its main renderer is a [ComposeGraphics2D]; offscreen `createGraphics()` buffers
 * are unchanged.
 */
internal open class ComposePApplet : PApplet() {
    private var pendingDelayMillis = 0L

    override fun makeGraphics(w: Int, h: Int, renderer: String, primary: Boolean): PGraphics {
        if (!primary) return super.makeGraphics(w, h, renderer, primary)
        require(renderer == PConstants.JAVA2D) {
            "Only the default 2D renderer is supported in Compose for now, not $renderer"
        }
        return ComposeGraphics2D().apply {
            setParent(this@ComposePApplet)
            setPrimary(true)
            setSize(w, h)
        }
    }

    /**
     * Processing sleeps the drawing thread here, but that thread is shared by every sketch: only
     * this sketch's next frame waits instead.
     */
    override fun delay(napTime: Int) {
        if (napTime > 0) pendingDelayMillis += napTime
    }

    internal fun takeDelayMillis(): Long = pendingDelayMillis.also { pendingDelayMillis = 0 }

    /** Runs before setup(), on the Processing thread; may suspend while it loads. */
    internal open suspend fun preload() = Unit
}
