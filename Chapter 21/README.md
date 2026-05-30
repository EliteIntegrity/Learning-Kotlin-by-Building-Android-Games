# Chapter 21 Code Assets — The Threaded Game Loop

This folder contains the completed code for Chapter 21 — the reusable game-loop "engine" that every later game is built on. It is split across **three files**, one class each.

## Files
- `MainActivity.kt` — creates the `GameView` and starts/stops the loop from `onResume`/`onPause`.
- `GameView.kt` — a `SurfaceView` that also implements `Runnable`; its `run()` is the threaded game loop (lock–draw–post, ~60 FPS pacing, delta time).
- `Ball.kt` — a simple object that moves itself using delta time (speed in pixels per second) and draws itself.

All three share the package `com.example.gameloop`, so they reference each other with **no imports** between them.

## Setup Instructions
1. In Android Studio, create a new project using the **Empty Views Activity** template. Name it `GameLoop`.
2. Ensure the language is set to **Kotlin**.
3. Open `app/src/main/java/com/example/gameloop/MainActivity.kt` and replace its contents with the `MainActivity.kt` provided here.
4. Right-click the `com.example.gameloop` package, choose **New > Kotlin Class/File**, and create `Ball` and `GameView`, pasting in the matching file contents.

## Assets Required
None. The ball is drawn with the `Canvas` and `Paint` APIs. (Real graphics — bitmaps, the texture atlas, and sound — arrive in Chapter 22, which builds on this engine.)

## Note
This is the architectural foundation for the rest of the book: a threaded `SurfaceView` game loop with frame-rate-independent (delta-time) movement and clean start/stop tied to the activity lifecycle.
