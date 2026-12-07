package manoellribeiro.dev.processingcompose

import manoellribeiro.dev.backend_android_p4.ComposePApplet

class BouncingSketch : ComposePApplet() {
    private var x = 0f
    private var speed = 0f

    override fun setup() {
        speed = 4 * displayDensity
    }

    override fun draw() {
        background(30)
        x += speed
        if (x < 0 || x > width) speed = -speed
        fill(255f, 120f, 0f)
        ellipse(x, height / 2f, 80 * displayDensity, 80 * displayDensity)
        fill(255)
        textSize(16 * displayDensity)
        text("frame $frameCount  ${frameRate.toInt()} fps  ${width}x$height", 16 * displayDensity, 40 * displayDensity)
    }
}
