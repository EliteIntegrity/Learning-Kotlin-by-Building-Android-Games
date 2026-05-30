# Chapter 19 Code Assets — Varied Enemies

This folder contains the completed code for Chapter 19. This is the first project split across **multiple files** — one class per file, the way real Android projects are organized.

## Files
- `MainActivity.kt` — the activity; hands the screen to `EnemiesView`.
- `EnemiesView.kt` — the custom View that runs the game (spawning, update/draw loops, scoring, touch).
- `Enemy.kt` — the abstract base class for all enemies.
- `ChaserEnemy.kt` — a subclass that homes toward the base.
- `WanderEnemy.kt` — a subclass that drifts down while weaving.

All five files share the package `com.example.variedenemies`, so they reference each other with **no imports** — in Kotlin, classes in the same package see one another automatically.

## Setup Instructions
1. In Android Studio, create a new project using the **Empty Views Activity** template. Name it `VariedEnemies`.
2. Ensure the language is set to **Kotlin**.
3. Open `app/src/main/java/com/example/variedenemies/MainActivity.kt` and replace its contents with the `MainActivity.kt` provided here.
4. For each of the other four files, right-click the `com.example.variedenemies` package in the Project window, choose **New > Kotlin Class/File**, name it after the class (`Enemy`, `ChaserEnemy`, `WanderEnemy`, `EnemiesView`), and paste in the matching file's contents.

## Assets Required
None. Enemies are drawn with the `Canvas` and `Paint` APIs (red circles for chasers, blue squares for wanderers). Tap an enemy to destroy it before it reaches the bottom.

## Note
This project demonstrates inheritance and polymorphism: an abstract `Enemy` base class with `ChaserEnemy` and `WanderEnemy` subclasses, all managed in a single `MutableList<Enemy>` and driven by polymorphic update/draw loops — and it introduces splitting code across one-class-per-file modules.
