# Processing Compose

[![Maven Central](https://img.shields.io/maven-central/v/io.github.manoellribeiro/processing-compose)](https://central.sonatype.com/artifact/io.github.manoellribeiro/processing-compose)

Processing-style creative coding for Compose. Write a sketch in plain Kotlin with Processing's
familiar `setup()`, `draw()`, `fill()`, `circle()`, … and show it like any other composable:
full screen, inside a `Button`, or in `LazyColumn` items.

> **Early days.** Versions `0.0.x` run on Android only, and the API may still change between releases.

## Install

```kotlin
dependencies {
    implementation("io.github.manoellribeiro:processing-compose:0.0.1")
}
```

From `mavenCentral()`, nothing else: no Processing IDE, no Android mode, no `.pde` files.
Requirements: `minSdk` 24 and the same `compileSdk` the Compose BOM needs (37.1 for BOM 2026.12.00).

## A first sketch

```kotlin
class FollowSketch : Sketch() {
    override fun Graphics.setup() {
        noStroke()
    }

    override fun Graphics.draw() {
        background(Color.gray(30))
        fill(Color.hsb(frameCount % 360f, 0.7f, 1f))
        circle(mouseX, mouseY, 120f * displayDensity)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ProcessingCanvas(sketch = ::FollowSketch) }
    }
}
```

`ProcessingCanvas(sketch, modifier)` is a normal composable: size it, clip it, animate it.
A sketch lives like `remember`ed state: it pauses with the screen, is disposed when it leaves
composition, and starts again (`setup()`) after a configuration change.

## What works today

- 2D shapes, colour, transforms (`push { }`), text
- Images: `loadImage`, `preload()`, pixels, `filter`, `blend`, `mask`, `tint`, `saveFrame`
- Mouse and multi-touch input
- `random`, `noise`, `map`, `lerp`, `nf`, and the rest of Processing's math, formatting and time helpers

Next: vertex shapes and curves, keyboard input, fonts, offscreen buffers. 3D and shaders later.

## How it's built

| Module | Role |
|---|---|
| `processing-compose` | The `ProcessingCanvas` composable: the only dependency you add. |
| `processing-compose-api` | `Sketch`, `Graphics`, `Color`, `Image`, …: pure Kotlin, no Android or Processing types. |
| `backend-android-p4` | Runs sketches with the Processing for Android core. Internal. |
| `processing-android-core` | Our patched copy of the Processing for Android core. Internal. |

The demo app in `sample/` shows full-screen, button and list sketches.

## Licence

[LGPL 2.1](LICENSE).

`processing-android-core` is a modified copy of the [Processing for Android](https://github.com/processing/processing-android)
core (tag `android-413`), © the Processing Foundation and contributors; our changes are listed in
[CORE_CHANGES.md](processing-android-core/CORE_CHANGES.md). The rest is © 2026 Manoel Ribeiro.

Processing Compose is an independent project, not affiliated with or endorsed by the Processing Foundation.
