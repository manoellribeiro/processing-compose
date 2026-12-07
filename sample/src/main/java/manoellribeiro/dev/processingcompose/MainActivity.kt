package manoellribeiro.dev.processingcompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.Modifier
import manoellribeiro.dev.backend_android_p4.ProcessingCanvas

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        PerfLog.markActivityCreated()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val benchmark = intent.getStringExtra(EXTRA_SCREEN) == SCREEN_PERF
        setContent {
            MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
                if (benchmark) {
                    ProcessingCanvas(sketch = ::PerfSketch, modifier = Modifier.fillMaxSize())
                } else {
                    SampleApp()
                }
            }
        }
    }

    private companion object {
        const val EXTRA_SCREEN = "screen"
        const val SCREEN_PERF = "perf"
    }
}
