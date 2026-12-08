package manoellribeiro.dev.processing

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import manoellribeiro.dev.backend_android_p4.SketchCanvas

/**
 * Shows a Processing [Sketch] as part of the UI, like any other composable: [modifier] sizes and
 * places it, and it is clipped, faded and animated with its parents.
 *
 * [sketch] creates the sketch. The canvas calls it to start a new sketch when it first appears,
 * when its size changes, and after a configuration change such as a rotation, so state that must
 * survive belongs to the app (pass it into the sketch's constructor). While the app is in the
 * background the sketch is paused, and when the canvas leaves the composition it is disposed.
 *
 * Touches reach the sketch without being consumed, so a sketch inside a button or a scrolling list
 * leaves their clicks and scrolling working. Sketches draw on one shared Processing thread, never
 * on the UI thread.
 */
@Composable
fun ProcessingCanvas(sketch: () -> Sketch, modifier: Modifier = Modifier) {
    SketchCanvas(sketch, modifier)
}
