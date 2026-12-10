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
5. **Compose-native rendering.** A sketch is shown as part of the normal Compose UI, through Compose's own
   `AndroidEmbeddedExternalSurface` (composited by the GPU like any other element): never by a
   `SurfaceView`, `GLSurfaceView`, or Processing's own views. It must behave like any other composable:
   clipped by shapes, affected by `alpha`/`graphicsLayer`/animations, usable inside `Button`, `Card`, or
   `LazyColumn` items. Sketches draw on one shared Processing thread: never the UI thread, never a thread
   per sketch. One exception: `setup()` runs on a small shared background pool (at most 4 threads), so a
   sketch that loads files in `setup()` doesn't stop the others; nothing else of that sketch runs until
   `setup()` returns. `preload()` suspends instead, on the Processing thread, while images decode in the
   background. The core still does all the drawing; only where the frame is shown and who drives the
   frames is ours. "Compose-native" is about how a sketch is used and reasoned about: like any other
   composable (a `Modifier`, a place in layout, the composable's lifetime). What Compose uses internally
   to show it is an implementation detail, chosen by measured performance. (Measured against the Fragment approach on a Moto G6 Plus, 2026-12-07: drawing on the UI thread into a bitmap that Compose draws cost
   about a third of the frame rate and blocked the UI with heavy sketches. Re-checked after step 3, with
   sketches going through the public API, 2026-12-08: light load 53 fps (was 48), heavy load 11.2 fps
   (was 11.6, frame cost +3%), within run-to-run variation.)
6. **A sketch is a UI component, not an app.** It can fill the screen, be a background, or be a button,
   but window- and app-level concerns always belong to the host app: permissions, back navigation, menus,
   Activity results and intents, orientation, system bars, opening links or other apps, and finishing the
   Activity. They are removed from our core (see `CORE_CHANGES.md`) and the public API never exposes them;
   a sketch that needs one tells the app through a callback, and the app decides.
   A sketch lives like any composable's `remember`ed state: kept in memory while paused, disposed when it
   leaves composition, and started again (`setup()`) after a configuration change. State that must survive
   belongs to the app, which hoists it and passes it in. Sketches are never kept in a ViewModel, and pixels
   are never saved to disk.
7. **Processing Compose, not Processing *Jetpack* Compose.** The goal is Compose on every platform.
   Jetpack Compose on Android is the first host and the test bench for the API, not the target: the
   API (`:processing-compose-api`) never depends on Android or Jetpack Compose, and only
   `:processing-compose`'s platform source sets and the backends know a platform.

## Modules

| Module | Type | Role |
|---|---|---|
| `:processing-compose-api` | KMP | Public API: `Sketch` (lifecycle, settings, input, `preload()`, observers), `Graphics`, `Image`, our own `Color`/`Vector2` types, and Processing's math, random, noise, number-formatting and time helpers. No platform or Processing types; backends plug in through the `@BackendApi` `SketchHost`. |
| `:processing-compose` | KMP | The `ProcessingCanvas(sketch, modifier)` composable. For now it lives in `androidMain` only (Jetpack Compose); it becomes `expect`/`actual` with Compose Multiplatform when a second backend exists. Exposes `:processing-compose-api` as `api`. |
| `:backend-android-p4` | Android library | Adapter to the core: a Compose `AppComponent`, our own `PSurface` (no view, no thread), a `PGraphicsAndroid2D` subclass whose frame `Bitmap` is copied to an `AndroidEmbeddedExternalSurface`, `SketchRunner` (the frame loop on the shared Processing thread), pointer input → Processing events, `SketchApplet` (an internal `PApplet` that forwards to `Sketch`), `AppletGraphics`/`AppletImage`/`AppletHost` (our types → Processing calls), and the lifecycle bridge. Its only public symbol is `SketchCanvas`, for `:processing-compose`. The only module that depends on the core. |
| `:processing-android-core` | Android library (Java) | Vendored Processing for Android core, with our patches. Internal. |
| `:sample` | Android app | Demo and test app. Plain `ComponentActivity` that depends on the libraries like an external user would. Never published, and contains no library code. |

Dependency direction: `sample` → `processing-compose` → `processing-compose-api`;
`processing-compose` (androidMain) → `backend-android-p4` → `processing-android-core`.

KMP modules may contain iOS (or other) source sets from the template. Non-Android `actual`s
can stay as stubs (`TODO()` or "not supported yet") until a real backend exists.

## Rules for `:processing-android-core`

- **Source:** copied from `processing/processing-android`, `libs/processing-core/src/main/` only
  (`java/processing/**` and `assets/shaders/`; never the mode, IDE, or templates), at a pinned
  upstream release tag. Record the tag in `processing-android-core/CORE_CHANGES.md`.
- **First commit is unmodified upstream code.** Every change after that is a small, focused commit
  prefixed `core:` and logged in `CORE_CHANGES.md` with what changed and why.
- **Keep it Java and keep the original package names** (`processing.core`, `processing.android`, …).
  This keeps upstream merges easy. Renaming packages to avoid clashes with the official jar is an
  open question to revisit before 1.0.
- **License:** the core is LGPL 2.1. Keep the license headers, mark modified files, and publish a
  sources jar with the artifact.
- **Upstream:** changes of general use (e.g. `AppComponent.getActivity()`) should also be
  proposed upstream as pull requests.
- **Allowed cleanup:** removing code that blocks a modern AndroidX/Compose build, has no use here, or
  gives the sketch an app-level responsibility (rule 6) is fine, as its own `core:` commit logged in
  `CORE_CHANGES.md`. Rows 1–6 are the cleanup done so far: watch faces, `PFragment`, wallpapers and
  component kinds, permissions, back/menus/Activity hooks, window control and `exit()`.

## Known facts about the core

**Upstream** (`android-413`, and the IDE 4.5.2 `processing-core.jar`): Java 8 bytecode; hosted by
`PFragment` (AndroidX Fragment), live wallpapers, or watch faces through `AppComponent` kinds; depends on
`legacy-support-v4` and the old `android.support.wearable` library.

**Our copy today** (after `CORE_CHANGES.md` rows 1–6):
- No AndroidX dependency at all. The core module's runtime classpath is just `kotlin-stdlib` (added by AGP).
- `AppComponent` has a single kind of host (an Activity): display size and density, `setSketch`/`getSketch`,
  `requestDraw`/`canDraw`, `dispose`, and `getActivity()` (default `null`). No `getKind`, services, or `startActivity`.
- `PApplet.initSurface(AppComponent, SurfaceHolder)` plus `onResume`/`onPause`/`onDestroy` and
  `surfaceTouchEvent`/`surfaceKeyDown`/`surfaceKeyUp` are how a host drives a sketch. The sketch's own
  `start`/`stop`/`pause`/`resume` hooks remain.
- `PSurface` keeps context, files, assets, `runOnUiThread`, view setup, the thread methods, and `setFrameRate`.
  The stock surfaces (`PSurfaceAndroid2D`, `PSurfaceGLES`) take the Activity from `component.getActivity()`.
- **Compose-native hosting needs no core patch for 2D:** `PApplet.makeGraphics` is `protected`, so a
  `PApplet` subclass can supply its own renderer; `PGraphicsAndroid2D.createSurface` can be overridden to
  return our own `PSurface`; `PGraphicsAndroid2D` always draws into its `bitmap` field, and `endDraw` skips
  the copy to the screen when the surface has no `SurfaceHolder`; `PApplet.handleDraw()` is `public`, so
  our host can drive frames.
- Hooks we override instead of patching: `delay()` sleeps the drawing thread (the shared Processing thread
  here), so `ComposePApplet` overrides it to postpone only that sketch's next frame. `handleMethods(String)`
  is `protected`, so `SketchApplet` runs `SketchObserver`s exactly where `registerMethod` listeners would
  run, without reflection.
- Still in the core, to revisit: `saveState`/`restoreState` write the frame to a `restore_pixels` cache file
  on every pause (conflicts with rule 6; our renderer skips them).

## Roadmap

1. ✅ Import the core unmodified and get `./gradlew :processing-android-core:assemble` passing.
   Then remove watch-face, wallpaper, Fragment, and app-level code (`CORE_CHANGES.md` rows 1–6).
2. ✅ Compose-native 2D host in `:backend-android-p4` (no core patch): our `PSurface`, a `PGraphicsAndroid2D`
   subclass, a Compose `AppComponent`, a frame loop on the shared Processing thread copying the frame
   `Bitmap` to an `AndroidEmbeddedExternalSurface`, pointer input, and the lifecycle bridged through
   `LocalLifecycleOwner`. Its temporary `ProcessingCanvas(papplet)` was replaced in step 3.
   Milestone: in a plain `ComponentActivity`, a circle follows the finger full screen, inside a rounded
   `Button` (corners, ripple, and click intact), and in several `LazyColumn` items that scroll smoothly.
3. ✅ Public `Sketch`/`Graphics` API in `:processing-compose-api` plus the adapter. Switch `:sample` to it.
   Start with what every backend can support: 2D shapes, color, transforms, text, images, and input.
   3D and shaders come later as optional capabilities.
   Decisions: `ProcessingCanvas` is Android-only for now and the API is pure Kotlin in `commonMain`
   (rule 7); drawing uses Processing names with Kotlin types (`fill(Color)`, `circle(x, y, d)`, `push { }`).
   Drawing callbacks are member extensions (`override fun Graphics.draw()`), so drawing only compiles where
   a canvas exists. Processing features are kept unless a decision says otherwise: `colorMode` → `Color`;
   no `fullScreen()` (the canvas fills its composable); `registerMethod` → `SketchObserver`; `delay()` waits
   only for that sketch. Still to add: keyboard input, fonts, offscreen buffers, and shapes beyond the basics.
4. ✅ Publishing: set up and first release `0.0.1` on Maven Central (2026-12-10). All four library modules are published to Maven Central as
   `io.github.manoellribeiro:<module name>` (LGPL 2.1, Android artifacts only) by
   `.github/workflows/release.yml` when a GitHub Release is published; see "Releasing".
   Still to do: CI on every push and pull request.
5. Later: more KMP targets, and a `backend-libprocessing` (FFI to the Rust core) once it supports
   embedding in a host-provided surface on mobile.
   3D (`P2D`/`P3D`) through `AndroidEmbeddedExternalSurface` (Compose-native GL), possibly reusing
   `PSurfaceGLES` (already Fragment-free since `CORE_CHANGES.md` #2).

## Releasing

- Publish a GitHub Release (Releases → Draft a new release) with a new tag. Saving a draft does nothing.
  The tag is the version: `X.Y.Z` (stable, "Set as a pre-release" unticked) or `X.Y.Z-alpha01` /
  `-beta01` / `-rc01` (pre-release, ticked). The workflow refuses any other tag or a mismatched box.
- Before tagging, update the version in `README.md`'s install snippet.
- The workflow runs the tests, then signs and publishes all four artifacts with that version and
  releases them on Maven Central. A version on Central is permanent: never reuse one; fix forward.
- If the run fails before publishing, delete the Release and its tag, fix, and create them again.
- Secrets (repo settings → Actions): `MAVEN_CENTRAL_USERNAME`/`MAVEN_CENTRAL_PASSWORD` (a Central Portal
  user token), `SIGNING_KEY` (ASCII-armored private GPG key, public half on keyserver.ubuntu.com) and
  `SIGNING_KEY_PASSWORD`.
- Local builds are `0.0.0-SNAPSHOT` and unsigned. To inspect artifacts without touching `~/.m2`:
  `./gradlew publishToMavenLocal -Dmaven.repo.local=<folder>`.
- `:processing-compose-api` keeps its iOS targets as the rule-7 compile check, but its iOS publications are
  switched off until an iOS backend exists.

## Conventions

- Kotlin for everything except `:processing-android-core` (Java).
- Base package: `manoellribeiro.dev`.
- Gradle Kotlin DSL with the version catalog in `gradle/libs.versions.toml`.
- `compileSdk` is never higher than what the Compose BOM requires (37.1 for BOM 2026.12.00, hence
  `minorApiLevel = 1`); when the BOM changes, follow its requirement, not more.
- Keep Processing's features and names in the API. Leaving one out or redesigning it is a decision recorded
  in the roadmap, never a default.
- Optional Android-only escape hatch (later): a `LegacyProcessingView(papplet)` for existing Java sketches,
  kept clearly outside the portable API.
