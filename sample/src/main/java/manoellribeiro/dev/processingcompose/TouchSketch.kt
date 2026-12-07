package manoellribeiro.dev.processingcompose

import manoellribeiro.dev.backend_android_p4.ComposePApplet

class TouchSketch : ComposePApplet() {
    override fun setup() {
        noStroke()
    }

    override fun draw() {
        background(30)
        val diameter = 70 * displayDensity
        fill(23f, 234f, 40f)
        for (touch in touches) {
            ellipse(touch.x, touch.y, diameter, diameter)
        }
        fill(255)
        textSize(16 * displayDensity)
        text("touches ${touches.size}  mouse ${mouseX},${mouseY}  pressed $mousePressed", 16 * displayDensity, 40 * displayDensity)
    }
}
