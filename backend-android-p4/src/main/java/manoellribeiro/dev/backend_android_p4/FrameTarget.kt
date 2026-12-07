package manoellribeiro.dev.backend_android_p4

import android.graphics.Bitmap
import android.view.Surface

/**
 * The [Surface] a sketch's frames are copied to. [release] runs on the main thread when the surface
 * is destroyed; the lock makes it wait for a copy in progress, so the Processing thread never
 * touches a released surface.
 */
internal class FrameTarget(private val surface: Surface) {
    private var released = false

    fun post(frame: Bitmap, backgroundColor: Int) = synchronized(this) {
        if (released) return
        val canvas = surface.lockCanvas(null)
        try {
            val left = (canvas.width - frame.width) / 2f
            val top = (canvas.height - frame.height) / 2f
            if (left != 0f || top != 0f) canvas.drawColor(backgroundColor)
            canvas.drawBitmap(frame, left, top, null)
        } finally {
            surface.unlockCanvasAndPost(canvas)
        }
    }

    fun release() = synchronized(this) {
        released = true
    }
}
