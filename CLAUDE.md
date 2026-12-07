# Processing Compose

Processing-style creative coding for Jetpack Compose, shipped as a normal Gradle dependency.
Today it targets Android, built on a vendored copy of the Processing for Android core.
Later it should run on Kotlin Multiplatform / Compose Multiplatform, possibly backed by
libprocessing (the Processing Foundation's experimental Rust core).

## Non-negotiable rules

1. **A modern Android dependency, nothing else.** Users add `implementation("…:processing-compose:x.y.z")`
   and call `ProcessingCanvas(...)` from Compose. They never download the Processing IDE,
   install Android mode, write `.pde` files, or run the Processing preprocessor.
   - Sketches are plain Kotlin classes in the user's own project, built by the normal Android Gradle Plugin.
   - No generated Activities, templates, or manifests: the user owns their Activity, theme, and manifest.
     Anything the library needs arrives through manifest merging.
   - Everything resolves from `google()` and `mavenCentral()` only. No JitPack, no local jars for consumers.
2. **No Fragment API.** `ProcessingCanvas` must work in a plain `ComponentActivity`.
   Nothing in this project may require `FragmentActivity`, `AppCompatActivity`, or `PFragment`.
3. **We maintain our own Processing for Android core** in `:processing-android-core`.
   We expect to keep changing it, so it lives in this repo as source rather than as a jar.
4. **Users never touch Processing types.** The public API (`:processing-compose-api`) exposes no
   `PApplet`, `PGraphics`, `PImage`, `PVector`, or `android.*` types. That way the backend
   (processing-android today, libprocessing later) can be swapped without breaking user code.

## Modules

| Module | Type | Role |
|---|---|---|
| `:processing-compose-api` | KMP | Public API: `Sketch`, `Graphics`, input events, our own `Color`/`Image`/`Vec2` types. No platform or Processing types. |
| `:processing-compose` | KMP | The `ProcessingCanvas(sketch, modifier)` composable (`expect`/`actual`). Only the Android `actual` is implemented for now. |
| `:backend-android-p4` | Android library | Adapter to the core: a Compose `AppComponent`, an internal `PApplet` subclass that forwards to `Sketch`, `Graphics` → `PApplet` calls, `AndroidView` hosting, and the lifecycle bridge. The only module that depends on the core. |
| `:processing-android-core` | Android library (Java) | Vendored Processing for Android core, with our patches. Internal. |
| `:sample` | Android app | Demo and test app. Plain `ComponentActivity` that depends on the libraries like an external user would. Never published, and contains no library code. |

Dependency direction: `sample` → `processing-compose` → `processing-compose-api`;
`processing-compose` (androidMain) → `backend-android-p4` → `processing-android-core`.

KMP modules may contain iOS (or other) source sets from the template. Non-Android `actual`s
can stay as stubs (`TODO()` or "not supported yet") until a real backend exists.

## Rules for `:processing-android-core`

- **Source:** copied from `processing/processing-android`, `core/` only (never the mode, IDE, or
  templates), at a pinned upstream release tag. Record the tag in `CORE_CHANGES.md`.
- **First commit is unmodified upstream code.** Every change after that is a small, focused commit
  prefixed `core:` and logged in `CORE_CHANGES.md` with what changed and why.
- **Keep it Java and keep the original package names** (`processing.core`, `processing.android`, …).
  This keeps upstream merges easy. Renaming packages to avoid clashes with the official jar is an
  open question to revisit before 1.0.
- **License:** the core is LGPL 2.1. Keep the license headers, mark modified files, and publish a
  sources jar with the artifact.
- **Upstream:** changes of general use (e.g. `AppComponent.getActivity()`) should also be
  proposed upstream as pull requests.
- **Allowed cleanup:** removing code that blocks a modern AndroidX/Compose build or has no use here
  (watch-face and wallpaper paths, the old `android.support.wearable` dependency) is fine, logged in `CORE_CHANGES.md`.

## Known facts about the core (from inspecting the Android-mode `processing-core.jar` shipped with IDE 4.5.2)

- Compiled to Java 8 bytecode (class version 52). Uses `androidx.fragment.app.Fragment` in `PFragment`.
- `PApplet.initSurface(AppComponent, SurfaceHolder)` plus `onResume`/`onPause`/`onDestroy`,
  `surfaceTouchEvent`, `surfaceKeyDown`/`surfaceKeyUp`: the sketch can be hosted by any `AppComponent`.
- `AppComponent` exposes `FRAGMENT`, `WALLPAPER`, and `WATCHFACE` kinds, `getKind`, display size and
  density, `setSketch`/`getSketch`, `requestDraw`/`canDraw`, `dispose`, and `startActivity`.
- **Fragment assumptions that block a Compose host (planned patch #1):**
  1. `processing.a2d.PSurfaceAndroid2D` constructor: `((PFragment) component).getActivity()`
  2. `processing.opengl.PSurfaceGLES` constructor: same cast
  3. `processing.core.PSurfaceNone.setHasOptionsMenu()`: casts to `PFragment`

  Fix: add `default Activity getActivity() { return null; }` to `AppComponent`, use
  `component.getActivity()` in the two surfaces, and guard the options-menu call with
  `instanceof PFragment`. `PFragment` already satisfies the new method.
- The renderers reference `android.support.wearable.watchface.WatchFaceService` (old pre-AndroidX Wear library).

## Roadmap

1. Import the core unmodified and get `./gradlew :processing-android-core:assemble` passing.
2. Apply patch #1 (Fragment-free hosting).
3. `:backend-android-p4`: Compose `AppComponent` + internal `ProcessingCanvas(papplet)` via `AndroidView`,
   lifecycle bridged through `LocalLifecycleOwner`. Milestone: `:sample` shows a circle following the finger
   in a plain `ComponentActivity`.
4. Public `Sketch`/`Graphics` API in `:processing-compose-api` plus the adapter. Switch `:sample` to it.
   Start with what every backend can support: 2D shapes, color, transforms, text, images, and input.
   3D and shaders come later as optional capabilities.
5. Publishing: publish the core to Maven Central under our own group (with sources and the LGPL license),
   then the libraries. Set up CI.
6. Later: more KMP targets, and a `backend-libprocessing` (FFI to the Rust core) once it supports
   embedding in a host-provided surface on mobile.

## Conventions

- Kotlin for everything except `:processing-android-core` (Java).
- Base package: `manoellribeiro.dev`.
- Gradle Kotlin DSL with the version catalog in `gradle/libs.versions.toml`.
- Optional Android-only escape hatch (later): a `LegacyProcessingView(papplet)` for existing Java sketches,
  kept clearly outside the portable API.
