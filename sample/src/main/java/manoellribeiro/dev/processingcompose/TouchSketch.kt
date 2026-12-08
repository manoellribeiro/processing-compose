package manoellribeiro.dev.processingcompose

import manoellribeiro.dev.processing.Color
import manoellribeiro.dev.processing.Graphics
import manoellribeiro.dev.processing.Sketch
import manoellribeiro.dev.processing.nf

class TouchSketch : Sketch() {
    private var taps = 0

    override fun Graphics.setup() {
        noStroke()
    }

    override fun Graphics.draw() {
        background(Color.gray(30))
        val diameter = 70 * displayDensity
        fill(Color.rgb(23, 234, 40))
        for (touch in touches) circle(touch.x, touch.y, diameter)
        fill(Color.White)
        textSize(16 * displayDensity)
        text(
            "touches ${touches.size}  mouse ${mouseX.toInt()},${mouseY.toInt()}  pressed $mousePressed  " +
                "taps $taps  fps ${nf(frameRate, 0, 1)}",
            16 * displayDensity,
            40 * displayDensity,
        )
    }

    override fun Graphics.mouseReleased() {
        taps++
    }
}
