package manoellribeiro.dev.processingcompose

import manoellribeiro.dev.backend_android_p4.ComposePApplet
import processing.core.PConstants

/** A dot orbiting on a coloured background; a bigger circle follows the finger. */
class FingerSketch(private val hue: Float) : ComposePApplet() {
    private var angle = 0f

    override fun setup() {
        colorMode(PConstants.HSB, 360f, 100f, 100f)
        noStroke()
    }

    override fun draw() {
        background(hue, 60f, 35f)
        val unit = min(width, height).toFloat()
        angle += 0.05f
        fill(hue, 30f, 100f)
        ellipse(width / 2f + cos(angle) * width * 0.3f, height / 2f + sin(angle) * height * 0.25f, unit * 0.15f, unit * 0.15f)
        if (mousePressed) {
            fill(0f, 0f, 100f)
            ellipse(mouseX.toFloat(), mouseY.toFloat(), unit * 0.5f, unit * 0.5f)
        }
    }
}
