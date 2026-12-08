package manoellribeiro.dev.processingcompose

import kotlin.math.min
import manoellribeiro.dev.processing.Color
import manoellribeiro.dev.processing.Filter
import manoellribeiro.dev.processing.Graphics
import manoellribeiro.dev.processing.HorizontalAlign
import manoellribeiro.dev.processing.Image
import manoellribeiro.dev.processing.ImageMode
import manoellribeiro.dev.processing.Preload
import manoellribeiro.dev.processing.Sketch
import manoellribeiro.dev.processing.push

/**
 * A picture from the app's assets, rotating and tinted by the finger, plus a gray copy made with
 * filter() and a noise texture written pixel by pixel.
 */
class ImageSketch : Sketch() {
    private var picture: Image? = null
    private var grayPicture: Image? = null
    private lateinit var noiseTexture: Image
    private var angle = 0f

    override suspend fun Preload.preload() {
        picture = loadImage("processing.png")
    }

    override fun Graphics.setup() {
        grayPicture = picture?.copy()?.apply { filter(Filter.Gray) }
        noiseTexture = createImage(64, 64).apply {
            loadPixels()
            for (y in 0 until height) {
                for (x in 0 until width) {
                    pixels[y * width + x] = Color.gray((noise(x * 0.1f, y * 0.1f) * 255).toInt()).argb
                }
            }
            updatePixels()
        }
    }

    override fun Graphics.draw() {
        background(Color.gray(30))
        val image = picture
        if (image == null) {
            fill(Color.White)
            textSize(16 * displayDensity)
            textAlign(HorizontalAlign.Center)
            text("image not found", width / 2f, height / 2f)
            return
        }

        val size = min(width, height) * 0.6f
        push {
            translate(width / 2f, height / 2f)
            rotate(angle)
            imageMode(ImageMode.Center)
            if (mousePressed) tint(Color.hsb(mouseX / width * 360f, 0.7f, 1f))
            image(image, 0f, 0f, size, size)
        }
        angle += 0.01f

        val thumbnail = 96 * displayDensity
        val margin = 16 * displayDensity
        grayPicture?.let { image(it, margin, margin, thumbnail, thumbnail) }
        image(noiseTexture, width - margin - thumbnail, margin, thumbnail, thumbnail)
    }
}
