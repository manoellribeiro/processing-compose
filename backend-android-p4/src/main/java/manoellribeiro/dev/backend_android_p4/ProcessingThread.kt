package manoellribeiro.dev.backend_android_p4

import java.util.concurrent.Executors
import kotlinx.coroutines.asCoroutineDispatcher

/**
 * The one thread every sketch draws on, so drawing never blocks the UI thread and there is no thread
 * per sketch. Each sketch is a coroutine on it, so sketches take turns between frames.
 */
internal object ProcessingThread {
    val dispatcher = Executors.newSingleThreadExecutor { Thread(it, "Processing") }.asCoroutineDispatcher()
}
