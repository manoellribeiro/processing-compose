package manoellribeiro.dev.backend_android_p4

import processing.core.PApplet
import processing.core.PConstants
import processing.core.PGraphics

/**
 * Temporary base class for sketches hosted in Compose, until the public `Sketch` API replaces it.
 * Its main renderer is a [ComposeGraphics2D]; offscreen `createGraphics()` buffers are unchanged.
 */
open class ComposePApplet : PApplet() {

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
}
