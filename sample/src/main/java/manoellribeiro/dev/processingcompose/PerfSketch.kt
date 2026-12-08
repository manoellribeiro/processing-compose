package manoellribeiro.dev.processingcompose

import manoellribeiro.dev.processing.Color
import manoellribeiro.dev.processing.Graphics
import manoellribeiro.dev.processing.Sketch
import manoellribeiro.dev.processing.SketchObserver

/**
 * Benchmark sketch: [PARTICLES] filled circles bouncing around the screen. Draws the same frames
 * as the comparison app's copy, written with the public API.
 */
class PerfSketch : Sketch() {
    private val perf = PerfLog("compose n=$PARTICLES")
    private val px = FloatArray(PARTICLES)
    private val py = FloatArray(PARTICLES)
    private val vx = FloatArray(PARTICLES)
    private val vy = FloatArray(PARTICLES)

    override fun Graphics.setup() {
        randomSeed(42)
        noStroke()
        for (i in 0 until PARTICLES) {
            px[i] = random(width.toFloat())
            py[i] = random(height.toFloat())
            vx[i] = random(-4f, 4f) * displayDensity
            vy[i] = random(-4f, 4f) * displayDensity
        }
        println("PerfSketch ${width}x$height, density $displayDensity, $PARTICLES particles")
        addObserver(object : SketchObserver {
            override fun pre() = perf.pre()
            override fun post() = perf.post()
        })
    }

    override fun Graphics.draw() {
        background(Color.gray(30))
        val diameter = 12 * displayDensity
        for (i in 0 until PARTICLES) {
            px[i] += vx[i]
            py[i] += vy[i]
            if (px[i] < 0 || px[i] > width) vx[i] = -vx[i]
            if (py[i] < 0 || py[i] > height) vy[i] = -vy[i]
            fill(Color.rgb(255, 120 + i % 100, 0))
            ellipse(px[i], py[i], diameter, diameter)
        }
    }

    companion object {
        const val PARTICLES = 500
    }
}
