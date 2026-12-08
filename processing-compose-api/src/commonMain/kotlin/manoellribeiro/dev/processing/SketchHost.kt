package manoellribeiro.dev.processing

@RequiresOptIn("Only for backends that run sketches; sketches never use it.", RequiresOptIn.Level.ERROR)
@Retention(AnnotationRetention.BINARY)
annotation class BackendApi

/** What a backend provides to a running [Sketch]. */
@BackendApi
interface SketchHost {
    val displayWidth: Int
    val displayHeight: Int
    val displayDensity: Float
    val mouseX: Float
    val mouseY: Float
    val pmouseX: Float
    val pmouseY: Float
    val mousePressed: Boolean
    val touches: List<Touch>
    val isLooping: Boolean
    fun frameRate(fps: Float)
    fun loop()
    fun noLoop()
    fun redraw()
    fun delay(milliseconds: Int)
}

/** What a sketch's settings() asked for. A [width] or [height] of 0 means "fill the canvas". */
@BackendApi
data class SketchSettings(val width: Int, val height: Int, val smooth: Int)
