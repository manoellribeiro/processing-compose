package manoellribeiro.dev.processingcompose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import manoellribeiro.dev.backend_android_p4.ProcessingCanvas as LegacyProcessingCanvas
import manoellribeiro.dev.processing.ProcessingCanvas

private enum class Demo(val title: String) { FullScreen("Full screen"), Button("Button"), List("List"), Image("Image") }

@Composable
fun SampleApp() {
    var demo by rememberSaveable { mutableStateOf(Demo.FullScreen) }
    Scaffold(
        topBar = {
            PrimaryTabRow(selectedTabIndex = demo.ordinal, modifier = Modifier.statusBarsPadding()) {
                Demo.entries.forEach {
                    Tab(selected = it == demo, onClick = { demo = it }, text = { Text(it.title) })
                }
            }
        },
    ) { padding ->
        val modifier = Modifier.fillMaxSize().padding(padding)
        when (demo) {
            Demo.FullScreen -> ProcessingCanvas(sketch = ::TouchSketch, modifier = modifier)
            Demo.Button -> ButtonDemo(modifier)
            Demo.List -> ListDemo(modifier)
            Demo.Image -> ProcessingCanvas(sketch = ::ImageSketch, modifier = modifier)
        }
    }
}

@Composable
private fun ButtonDemo(modifier: Modifier) {
    var clicks by rememberSaveable { mutableIntStateOf(0) }
    Column(
        modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Text("Clicked $clicks times")
        Button(onClick = { clicks++ }, shape = RoundedCornerShape(48.dp), contentPadding = PaddingValues(0.dp)) {
            LegacyProcessingCanvas(sketch = { FingerSketch(hue = 200f) }, modifier = Modifier.size(280.dp, 96.dp))
        }
        Button(onClick = { clicks++ }, shape = RoundedCornerShape(48.dp)) {
            LegacyProcessingCanvas(sketch = { FingerSketch(hue = 30f) }, modifier = Modifier.size(232.dp, 64.dp))
        }
    }
}

@Composable
private fun ListDemo(modifier: Modifier) {
    LazyColumn(
        modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(30) { index ->
            Card {
                Text("Sketch ${index + 1}", Modifier.padding(12.dp))
                LegacyProcessingCanvas(
                    sketch = { FingerSketch(hue = index * 37f % 360f) },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                )
            }
        }
    }
}
