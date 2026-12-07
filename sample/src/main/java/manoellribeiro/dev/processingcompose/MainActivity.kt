package manoellribeiro.dev.processingcompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import manoellribeiro.dev.backend_android_p4.ProcessingCanvas

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        PerfLog.markActivityCreated()
        super.onCreate(savedInstanceState)
        setContent {
            ProcessingCanvas(sketch = ::TouchSketch, modifier = Modifier.fillMaxSize())
        }
    }
}
