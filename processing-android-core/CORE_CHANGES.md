# Processing for Android core: changes

`:processing-android-core` is a copy of the Processing for Android core, kept as source so we can patch it.

## Upstream

- Repository: https://github.com/processing/processing-android
- Tag: `android-413` (commit `a6b5c925651b419b41750a2cd095450de7e14d17`)
- Copied from `libs/processing-core/src/main/`: `java/processing/**` and `assets/shaders/`
- License: LGPL 2.1, with the original header kept in every source file

## Changes

Every change after the unmodified import is a commit prefixed `core:` and is listed here, oldest first.
Changes to our `build.gradle.kts` are not listed: it is our own file, not upstream code.

| # | Files | What changed | Why |
|---|---|---|---|
| 1 | `android/PWatchFaceCanvas.java`, `android/PWatchFaceGLES.java` (deleted); `core/PSurfaceNone.java`, `a2d/PSurfaceAndroid2D.java`, `opengl/PSurfaceGLES.java` | Removed Wear OS watch-face support: the two watch-face services and the `WATCHFACE` branches in the surfaces. Dropped the `com.google.android.support:wearable` and `com.google.android.wearable:wearable` dependencies. `AppComponent.WATCHFACE` and the `PApplet.wear*()` methods are kept. | We host sketches in Compose, not in watch faces. The old wearable library added appcompat, preference and recyclerview to every app using the library. |
| 2 | `android/PFragment.java` (deleted); `android/AppComponent.java`, `android/ActivityAPI.java`, `core/PApplet.java`, `core/PSurface.java`, `core/PSurfaceNone.java`, `a2d/PSurfaceAndroid2D.java`, `opengl/PSurfaceGLES.java` | Removed `PFragment` and what only it used: `PApplet.parentLayout`, the `LayoutInflater` versions of `initSurface`/`initView`, and `getFragmentManager()`. Added `AppComponent.getActivity()` (default `null`); the stock surfaces use it instead of casting to `PFragment`. `setHasOptionsMenu` is left empty until the menu removal. | Sketches are hosted by Compose, not by Fragments (CLAUDE.md rule 2). The core no longer imports `androidx.fragment` or `androidx.annotation`. |
| 3 | `android/PWallpaper.java`, `android/ServiceEngine.java` (deleted); `android/AppComponent.java`, `core/PApplet.java`, `core/PSurface.java`, `core/PSurfaceNone.java`, `a2d/PSurfaceAndroid2D.java`, `a2d/PGraphicsAndroid2D.java`, `opengl/PSurfaceGLES.java`, `opengl/PGraphicsOpenGL.java` | Removed live-wallpaper support and the service-host API: `PWallpaper`, `ServiceEngine`, `AppComponent.isService()`/`getEngine()`, `PSurface.getEngine()`, the `WALLPAPER` branches, the service path in `PSurfaceNone.requestPermissions`, and `PApplet.wallpaper*()`/`wear*()`. With one host kind left, also removed `AppComponent.getKind()` and the `FRAGMENT`/`WALLPAPER`/`WATCHFACE` constants; every `getKind() == FRAGMENT` check is collapsed to its body. | Sketches are UI components hosted in an Activity by Compose, never system services. Without other kinds, the kind checks only suggested hosting options that no longer exist. |
| 4 | `android/PermissionRequestor.java` (deleted); `core/PApplet.java`, `core/PSurface.java`, `core/PSurfaceNone.java` | Removed permission handling: `PApplet.hasPermission`, the three `requestPermission(…)` versions, `onRequestPermissionsResult` and their helpers and fields (and the call in `handleDraw`); `PSurface.REQUEST_PERMISSIONS`, `hasPermission`, `requestPermissions` and their implementation; the `PermissionRequestor` activity. | A sketch is a UI component: permissions belong to the host app, which asks before showing the sketch. The core no longer imports `androidx.core`. |
| 5 | `core/PApplet.java`, `android/ActivityAPI.java`, `core/PSurface.java`, `core/PSurfaceNone.java` | Removed the Activity callbacks forwarded to the sketch: back button (`onBackPressed`, `backPressed`, `handleBackPressed` and its flags), menus (the four menu callbacks and `setHasOptionsMenu`, also from `PSurface`), and Activity hooks (`onCreate`/`create()`, `onStart`/`onStop`, `onActivityResult`, `onNewIntent` and their `registerMethod` branches). The sketch's own `start()`/`stop()`/`pause()`/`resume()` and `onPause`/`onResume`/`onDestroy` are kept. | Back navigation, menus, Activity results and Intents belong to the host app. `handleBackPressed` also finished the Activity directly, bypassing the surface. |
