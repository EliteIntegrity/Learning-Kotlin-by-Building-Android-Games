# Chapter 27 Code Assets — Vibe Space Shooter (Bonus)

This is **the author's vibe-coded result** for Chapter 27 — one possible outcome of building a vertical space shooter from scratch with AI help, on the Chapter 21 game-loop engine. It is a bonus for the curious; the chapter does **not** explain it line-by-line, because *your* version will come out different. Read it, run it, compare.

## The game
Your ship sits near the bottom and slides left/right to follow your finger. It auto-fires lasers upward. Alien ships drift down from the top — shoot them for points. If an alien slips past the bottom, or crashes into your ship, you lose a life. Three lives, then game over (tap to restart).

## Files
`MainActivity.kt`, `GameView.kt`, `Atlas.kt`, `PlayerShip.kt`, `Alien.kt`, `Laser.kt` — package `com.example.vibeshooter`. (Lasers are drawn as plain rectangles, so they need no sprite.)

## Setup Instructions
1. Create an **Empty Views Activity** project named `VibeShooter`, language **Kotlin**.
2. Replace `MainActivity.kt` and create the other classes (right-click the package > **New > Kotlin Class/File**), pasting in each file.
3. Add the assets (below).

## Assets Required

### Graphics — go in `app/src/main/assets/`
- **`lkbbag_atlas.txt`** — provided here; copy as-is.
- **`lkbbag_texture.png`** — uses two NEW 16x16 sprites (transparent background):

| name      | x  | y  | what to draw                          |
|-----------|----|----|---------------------------------------|
| spaceship | 0  | 48 | the player's ship (pointing up)       |
| alienship | 16 | 48 | an enemy ship (pointing down)         |

### Sound — goes in `app/src/main/res/raw/`
Two NEW sounds (make them in BFXR):
- **`sfx_laser.wav`** — a short "pew" laser shot (~0.15s). It fires often, so keep it light.
- **`sfx_explosion.wav`** — a short explosion / hit (~0.3s).

Filenames must be lowercase with no spaces.

## Troubleshooting
- FileNotFound / crash on launch → texture or atlas missing from `assets`, or a sprite name misspelled.
- `Unresolved reference: sfx_laser` / `sfx_explosion` → the `.wav` files aren't in `res/raw` or are misnamed.
- Too hard/easy → tune `fireInterval`, the alien spawn timing (`nextAlien`), or alien `speed` in `Alien.kt`.
