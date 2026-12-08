package manoellribeiro.dev.processingcompose

import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import manoellribeiro.dev.processing.Color
import manoellribeiro.dev.processing.Graphics
import manoellribeiro.dev.processing.Sketch

/** A dot orbiting on a coloured background; a bigger circle follows the finger. */
class FingerSketch(hue: Float) : Sketch() {
    private val backgroundColor = Color.hsb(hue, 0.6f, 0.35f)
    private val dotColor = Color.hsb(hue, 0.3f, 1f)
    private var angle = 0f

    override fun Graphics.setup() {
        noStroke()
    }

    override fun Graphics.draw() {
        background(backgroundColor)
        val unit = min(width, height).toFloat()
        angle += 0.05f
        fill(dotColor)
        circle(width / 2f + cos(angle) * width * 0.3f, height / 2f + sin(angle) * height * 0.25f, unit * 0.15f)
        if (mousePressed) {
            fill(Color.White)
            circle(mouseX, mouseY, unit * 0.5f)
        }
    }
}
