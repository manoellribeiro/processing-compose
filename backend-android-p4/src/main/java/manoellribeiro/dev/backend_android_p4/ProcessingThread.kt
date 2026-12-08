package manoellribeiro.dev.backend_android_p4

import java.util.concurrent.Executors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asCoroutineDispatcher

/**
 * The one thread every sketch draws on, so drawing never blocks the UI thread and there is no thread
 * per sketch. Each sketch is a coroutine on it, so sketches take turns between frames.
 */
internal object ProcessingThread {
    val dispatcher = Executors.newSingleThreadExecutor { Thread(it, "Processing") }.asCoroutineDispatcher()

    /**
     * Where each sketch's setup() runs, so a slow setup (e.g. loadImage) never stops the other
     * sketches. The runner starts touches and lifecycle only after setup(), so nothing else in that
     * sketch runs at the same time.
     */
    val setupDispatcher = Dispatchers.IO.limitedParallelism(4)
}
