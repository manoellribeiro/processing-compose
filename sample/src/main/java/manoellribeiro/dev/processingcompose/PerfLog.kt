package manoellribeiro.dev.processingcompose

import android.os.Debug
import android.os.SystemClock
import android.util.Log

/**
 * Collects frame timings from a sketch's `pre()`/`post()` hooks and logs them under the
 * `SketchPerf` tag. Kept identical in both comparison apps, apart from the package.
 */
class PerfLog(private val label: String) {
    private val windowCosts = ArrayList<Long>()
    private val windowIntervals = ArrayList<Long>()
    private val allCosts = ArrayList<Long>()
    private val allIntervals = ArrayList<Long>()
    private var preNanos = 0L
    private var lastPreNanos = 0L
    private var startNanos = 0L
    private var windowStartNanos = 0L
    private var done = false

    fun pre() {
        val now = System.nanoTime()
        if (lastPreNanos != 0L) {
            windowIntervals += now - lastPreNanos
            allIntervals += now - lastPreNanos
        }
        lastPreNanos = now
        preNanos = now
    }

    fun post() {
        if (done) return
        val now = System.nanoTime()
        val cost = now - preNanos
        windowCosts += cost
        allCosts += cost

        if (startNanos == 0L) {
            startNanos = now
            windowStartNanos = now
            val sinceCreate = SystemClock.elapsedRealtime() - activityCreatedAtMs
            Log.i(TAG, "[$label] first draw() frame $sinceCreate ms after Activity.onCreate")
        }
        if (now - windowStartNanos >= WINDOW_NANOS) {
            Log.i(TAG, "[$label] ${describe(windowCosts, windowIntervals, now - windowStartNanos)}")
            windowCosts.clear()
            windowIntervals.clear()
            windowStartNanos = now
        }
        if (now - startNanos >= DURATION_NANOS) {
            done = true
            Log.i(TAG, "[$label] SUMMARY ${describe(allCosts, allIntervals, now - startNanos)}")
            Log.i(TAG, "[$label] MEMORY ${memory()}")
        }
    }

    private fun describe(costs: List<Long>, intervals: List<Long>, elapsedNanos: Long): String {
        val seconds = elapsedNanos / 1e9
        val fps = intervals.size / seconds
        val dropped = intervals.count { it > DROPPED_FRAME_NANOS }
        val sorted = costs.sorted()
        return "%.0fs: %.1f fps, frames %d, dropped %d (%.1f%%), frame cost p50 %.2f ms, p95 %.2f ms, max %.2f ms".format(
            seconds, fps, intervals.size, dropped, 100.0 * dropped / maxOf(1, intervals.size),
            percentile(sorted, 0.50), percentile(sorted, 0.95), (sorted.lastOrNull() ?: 0L) / 1e6,
        )
    }

    private fun percentile(sorted: List<Long>, p: Double): Double =
        if (sorted.isEmpty()) 0.0 else sorted[((sorted.size - 1) * p).toInt()] / 1e6

    private fun memory(): String {
        val info = Debug.MemoryInfo().also { Debug.getMemoryInfo(it) }
        val runtime = Runtime.getRuntime()
        val javaHeapMb = (runtime.totalMemory() - runtime.freeMemory()) / MB
        val nativeHeapMb = Debug.getNativeHeapAllocatedSize() / MB
        return "PSS %.1f MB, Java heap %.1f MB, native heap %.1f MB".format(info.totalPss / 1024.0, javaHeapMb, nativeHeapMb)
    }

    companion object {
        private const val TAG = "SketchPerf"
        private const val WINDOW_NANOS = 5_000_000_000L
        private const val DURATION_NANOS = 30_000_000_000L
        private const val DROPPED_FRAME_NANOS = 25_000_000L // 1.5 × a 60 fps frame
        private const val MB = 1024.0 * 1024.0

        private var activityCreatedAtMs = 0L

        fun markActivityCreated() {
            activityCreatedAtMs = SystemClock.elapsedRealtime()
        }
    }
}
