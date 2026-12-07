package manoellribeiro.dev.processingcompose

import manoellribeiro.dev.backend_android_p4.ComposePApplet

/**
 * Benchmark sketch: [PARTICLES] filled circles bouncing around the screen. Kept identical in both
 * comparison apps, apart from the package and the base class.
 */
class PerfSketch : ComposePApplet() {
    private val perf = PerfLog("compose n=$PARTICLES")
    private val px = FloatArray(PARTICLES)
    private val py = FloatArray(PARTICLES)
    private val vx = FloatArray(PARTICLES)
    private val vy = FloatArray(PARTICLES)

    override fun settings() {
        fullScreen()
    }

    override fun setup() {
        randomSeed(42)
        noStroke()
        for (i in 0 until PARTICLES) {
            px[i] = random(width.toFloat())
            py[i] = random(height.toFloat())
            vx[i] = random(-4f, 4f) * displayDensity
            vy[i] = random(-4f, 4f) * displayDensity
        }
        println("PerfSketch ${width}x$height, density $displayDensity, $PARTICLES particles")
        registerMethod("pre", perf)
        registerMethod("post", perf)
    }

    override fun draw() {
        background(30)
        val diameter = 12 * displayDensity
        for (i in 0 until PARTICLES) {
            px[i] += vx[i]
            py[i] += vy[i]
            if (px[i] < 0 || px[i] > width) vx[i] = -vx[i]
            if (py[i] < 0 || py[i] > height) vy[i] = -vy[i]
            fill(255f, 120f + i % 100, 0f)
            ellipse(px[i], py[i], diameter, diameter)
        }
    }

    companion object {
        const val PARTICLES = 500
    }
}
