package manoellribeiro.dev.processing

import kotlin.random.Random
import kotlin.time.TimeSource

/**
 * A Processing sketch. [setup] and [draw] run with the canvas's [Graphics] as their receiver, so
 * drawing calls need no prefix; so do the input callbacks, which may draw too.
 *
 * Each time a canvas starts it (first shown, resized, or after a configuration change) it gets a
 * new instance, and its fields live as long as that instance. Everything here runs on the
 * Processing thread, never at the same time as anything else in the sketch.
 */
@OptIn(BackendApi::class)
abstract class Sketch {
    /** Set by the backend before [settings]. */
    @BackendApi
    var host: SketchHost? = null

    /** Observers added with [addObserver], for the backend to notify. */
    @BackendApi
    var observers: List<SketchObserver> = emptyList()
        private set

    private var insideSettings = false
    private var requestedWidth = 0
    private var requestedHeight = 0
    private var smoothLevel = 1

    private val startTime = TimeSource.Monotonic.markNow()
    private val randomGenerator = ProcessingRandom(Random.nextLong())
    private val perlinNoise = PerlinNoise()

    private val requireHost: SketchHost
        get() = checkNotNull(host) { "This works from settings(), setup(), draw() and the callbacks, not from the constructor" }

    // Settings
    /** Runs once before [setup]; the only place for [size], [smooth] and [noSmooth]. */
    open fun settings() {}

    /**
     * Draws at [width] × [height] pixels, centred in the canvas. Without it the sketch fills the
     * canvas.
     */
    fun size(width: Int, height: Int) {
        check(insideSettings) { "size() can only be used inside settings()" }
        requestedWidth = width
        requestedHeight = height
    }

    fun smooth(level: Int = 1) {
        if (insideSettings) smoothLevel = level else println("smooth() can only be used inside settings()")
    }

    fun noSmooth() {
        if (insideSettings) smoothLevel = 0 else println("noSmooth() can only be used inside settings()")
    }

    /** Runs [settings] and returns what it asked for. */
    @BackendApi
    fun runSettings(): SketchSettings {
        insideSettings = true
        try {
            settings()
        } finally {
            insideSettings = false
        }
        return SketchSettings(requestedWidth, requestedHeight, smoothLevel)
    }

    /**
     * Runs once before [setup], like p5.js's `preload()`: its [Preload.loadImage] waits for each
     * image without stopping other sketches on screen. Store what it loads in fields for setup().
     */
    open suspend fun Preload.preload() {}

    /**
     * Runs once, before the first [draw]. It may take its time (e.g. [loadImage]): other sketches
     * on screen keep drawing meanwhile.
     */
    open fun Graphics.setup() {}

    /** Runs every frame while looping, or once after each [redraw]. */
    open fun Graphics.draw() {}

    // Display: the whole screen, in pixels, even when the canvas is smaller.
    val displayWidth: Int get() = requireHost.displayWidth
    val displayHeight: Int get() = requireHost.displayHeight
    /** Pixels per density-independent pixel (dp), to size things like the rest of the UI. */
    val displayDensity: Float get() = requireHost.displayDensity

    // Pointer state. The "mouse" is the first finger on a touch screen, like Processing for Android.
    val mouseX: Float get() = requireHost.mouseX
    val mouseY: Float get() = requireHost.mouseY
    /** [mouseX] in the previous frame. */
    val pmouseX: Float get() = requireHost.pmouseX
    /** [mouseY] in the previous frame. */
    val pmouseY: Float get() = requireHost.pmouseY
    val mousePressed: Boolean get() = requireHost.mousePressed
    /** Every finger on the canvas now, in the order they touched it. */
    val touches: List<Touch> get() = requireHost.touches

    // Input callbacks for what happened since the last frame. They run right after draw(), in the
    // same frame, so what they draw shows on top; with noLoop() they run as the input arrives.
    open fun Graphics.mousePressed() {}
    open fun Graphics.mouseReleased() {}
    open fun Graphics.mouseClicked() {}
    open fun Graphics.mouseDragged() {}
    /** Only for pointers that hover (a mouse or stylus); a finger never moves without pressing. */
    open fun Graphics.mouseMoved() {}
    /** A hovering pointer (a mouse or stylus) came onto the canvas. */
    open fun Graphics.mouseEntered() {}
    /** A hovering pointer (a mouse or stylus) left the canvas. */
    open fun Graphics.mouseExited() {}
    open fun Graphics.touchStarted() {}
    open fun Graphics.touchMoved() {}
    open fun Graphics.touchEnded() {}
    /** The system took the gesture away, e.g. a scrolling list around the canvas started to scroll. */
    open fun Graphics.touchCancelled() {}

    // Lifecycle
    /** The canvas left the screen for now (app in background, scrolled away…). */
    open fun pause() {}
    open fun resume() {}
    /** The canvas is gone; release anything the sketch holds. */
    open fun dispose() {}

    fun addObserver(observer: SketchObserver) {
        observers = observers + observer
    }

    fun removeObserver(observer: SketchObserver) {
        observers = observers - observer
    }

    // Loop control
    /** Sets the target frames per second; read the measured one from [Graphics.frameRate]. */
    fun frameRate(fps: Float) = requireHost.frameRate(fps)
    fun loop() = requireHost.loop()
    fun noLoop() = requireHost.noLoop()
    /** Draws one more frame while not looping. */
    fun redraw() = requireHost.redraw()
    val isLooping: Boolean get() = requireHost.isLooping

    /**
     * Shows this sketch's next frame [milliseconds] later. Other sketches keep running, and unlike
     * Processing the code after it in the same draw() runs straight away.
     */
    fun delay(milliseconds: Int) = requireHost.delay(milliseconds)

    // Images
    /**
     * Loads an image from the app's assets folder (src/main/assets), a file path, or a URL, and
     * returns null if it can't. It loads before returning: fine in setup() and preload(), but in
     * draw() every sketch on screen waits for it, so load in advance or use [requestImage].
     */
    fun loadImage(path: String): Image? = requireHost.loadImage(path)

    /** Starts loading an image in the background, like [loadImage]; [Image.width] shows the progress. */
    fun requestImage(path: String): Image = requireHost.requestImage(path)

    /** A new image of [width] × [height] pixels, all transparent (or black for [ImageFormat.Rgb]). */
    fun createImage(width: Int, height: Int, format: ImageFormat = ImageFormat.Argb): Image =
        requireHost.createImage(width, height, format)

    /** Milliseconds since this sketch was created. */
    fun millis(): Int = startTime.elapsedNow().inWholeMilliseconds.toInt()

    // Random numbers and noise: each sketch has its own generators, the same ones Processing uses,
    // so a seed gives the same numbers as in Processing.
    /** A random number from 0 up to, but not including, [high]. */
    fun random(high: Float): Float {
        if (high == 0f || high.isNaN()) return 0f
        var value: Float
        do value = randomGenerator.nextFloat() * high while (value == high)
        return value
    }

    /** A random number from [low] up to, but not including, [high]. */
    fun random(low: Float, high: Float): Float {
        if (low >= high) return low
        var value: Float
        do value = random(high - low) + low while (value == high)
        return value
    }

    /** A random number from a normal distribution with mean 0 and standard deviation 1. */
    fun randomGaussian(): Float = randomGenerator.nextGaussian().toFloat()

    fun randomSeed(seed: Long) = randomGenerator.setSeed(seed)

    /** Perlin noise at the given coordinates, from 0 to 1; nearby coordinates give nearby values. */
    fun noise(x: Float, y: Float = 0f, z: Float = 0f): Float = perlinNoise.noise(x, y, z)

    /** How many octaves of noise to add up (4 by default); more is rougher. */
    fun noiseDetail(lod: Int) = perlinNoise.detail(lod)

    /** Like noiseDetail(lod), and how much each octave counts compared to the previous (0.5 by default). */
    fun noiseDetail(lod: Int, falloff: Float) = perlinNoise.detail(lod, falloff)

    fun noiseSeed(seed: Long) = perlinNoise.seed(seed)
}

/** One finger on the canvas. [id] stays the same while that finger stays down. */
data class Touch(val id: Int, val x: Float, val y: Float, val area: Float, val pressure: Float) {
    val position: Vector2 get() = Vector2(x, y)
}

/** Hears about a sketch's frames and lifecycle, like Processing's `registerMethod`; every method is optional. */
interface SketchObserver {
    /** Before each draw(). */
    fun pre() {}
    /** After each draw(). */
    fun post() {}
    fun pause() {}
    fun resume() {}
    fun dispose() {}
}
