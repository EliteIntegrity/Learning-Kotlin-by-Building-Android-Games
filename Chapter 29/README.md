# Chapter 29 Code Assets — Star Defender (Final Project, Part 2)

Part 2 adds **depth** to the Part 1 shell: two more enemy types (via the `Enemy` hierarchy) and a **wave system** that ramps up difficulty.

## What changed from Part 1
- Added `ZigZagEnemy.kt` (weaves) and `ChaserEnemy.kt` (homes toward the ship).
- `GameView.kt` now runs **waves**: a "WAVE n" banner, a set number of enemies per wave, harder/faster as `wave` climbs, and the next wave starts once the current one is cleared. Higher waves mix in the tougher enemy types.
- Score is now +10 per kill; the HUD shows the wave; game over shows the wave reached.

## Files (package `com.example.stardefender`)
`MainActivity.kt`, `GameState.kt`, `GameView.kt`, `Atlas.kt`, `PlayerShip.kt`, `Laser.kt`, `Enemy.kt`, `StraightEnemy.kt`, `ZigZagEnemy.kt`, `ChaserEnemy.kt`.

## Setup & Assets
Same as Part 1 (Chapter 28): `assets/` holds `lkbbag_texture.png` + `lkbbag_atlas.txt`; `res/raw/` holds `sfx_laser.wav` and `sfx_explosion.wav`. No new art or sound this part.
