package manoellribeiro.dev.backend_android_p4

import android.graphics.Bitmap
import android.view.SurfaceHolder
import processing.a2d.PGraphicsAndroid2D
import processing.android.AppComponent
import processing.core.PSurface

/**
 * The 2D renderer for Compose: draws exactly like [PGraphicsAndroid2D], but into a [ComposeSurface]
 * (no view), leaving each finished frame in [frame] for the host to copy to the screen.
 */
internal class ComposeGraphics2D : PGraphicsAndroid2D() {

    /** The last finished frame, or null before the first `beginDraw()`. */
    val frame: Bitmap?
        get() = bitmap

    override fun createSurface(component: AppComponent, holder: SurfaceHolder?, reset: Boolean): PSurface =
        ComposeSurface(this, component)

    // The host keeps the sketch and its bitmap in memory while paused, and a configuration change
    // starts a new sketch, so there is nothing to save to disk or restore.
    override fun saveState() = Unit

    override fun restoreState() = Unit
}
