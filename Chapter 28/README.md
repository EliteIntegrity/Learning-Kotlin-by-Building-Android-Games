# Chapter 28 Code Assets — Star Defender (Final Project, Part 1)

Part 1 of the book's final project: the **architecture and state machine**. A `MENU → PLAYING → GAME_OVER` state machine on the Chapter 21 engine, with a ship that fires lasers and one enemy type. Parts 2 (Ch29) and 3 (Ch30) build on this.

## Files (package `com.example.stardefender`)
- `MainActivity.kt` — lifecycle.
- `GameState.kt` — the `MENU / PLAYING / GAME_OVER` enum.
- `GameView.kt` — the engine plus the state machine, update, and draw.
- `Atlas.kt` — sprite drawing from the texture atlas.
- `PlayerShip.kt`, `Laser.kt` — the player and its shots.
- `Enemy.kt` (abstract) + `StraightEnemy.kt` — the enemy hierarchy (one type so far).

## Setup
1. New **Empty Views Activity** project named `StarDefender`, Kotlin.
2. Replace `MainActivity.kt`; create the other classes (right-click package > **New > Kotlin Class/File**).
3. Add assets (below).

## Assets Required
- `assets/`: `lkbbag_texture.png` (uses `spaceship`, `alienship`) and `lkbbag_atlas.txt` (provided).
- `res/raw/`: `sfx_laser.wav`, `sfx_explosion.wav` (from Chapter 27).
