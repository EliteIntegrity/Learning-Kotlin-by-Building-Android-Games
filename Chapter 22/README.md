# Chapter 22 Code Assets — Sprite Demo

This is the first project to use real graphics and sound. It draws an animated player on a row of grass and plays a sound on tap, all on the Chapter 21 game-loop engine. Split across four files (one class each).

## Files
- `MainActivity.kt` — lifecycle; creates the `GameView`.
- `GameView.kt` — the threaded `SurfaceView` engine; loads the atlas, draws grass + the animated player, plays a sound on tap.
- `Atlas.kt` — loads `lkbbag_texture.png` and `lkbbag_atlas.txt` and draws named sprites.
- `Player.kt` — cycles through the 6-frame run animation and draws the current frame.

All share package `com.example.spritedemo`.

## Setup Instructions
1. Create a new **Empty Views Activity** project named `SpriteDemo`, language **Kotlin**.
2. Replace `MainActivity.kt` and create `GameView`, `Atlas`, and `Player` (right-click the package > **New > Kotlin Class/File**), pasting in each file here.
3. Add the assets (see below).

## Assets Required

### Graphics — go in `app/src/main/assets/`
Create an `assets` folder: right-click the **app** module > **New > Folder > Assets Folder**. Then drop in:
- **`lkbbag_atlas.txt`** — provided in this folder; copy it as-is.
- **`lkbbag_texture.png`** — the book-wide texture. This demo uses these sprites from it (all 16x16 pixel art, transparent background):

| name      | x  | y  | what to draw                          |
|-----------|----|----|---------------------------------------|
| grass     | 0  | 16 | a grassy ground block                 |
| player_0  | 0  | 32 | run animation, frame 1                |
| player_1  | 16 | 32 | run animation, frame 2                |
| player_2  | 32 | 32 | run animation, frame 3                |
| player_3  | 48 | 32 | run animation, frame 4                |
| player_4  | 64 | 32 | run animation, frame 5                |
| player_5  | 80 | 32 | run animation, frame 6                |

(The 6 player frames should read as a little character mid-run, so cycling through them looks like running on the spot.)

### Sound — goes in `app/src/main/res/raw/`
Create the folder: right-click **res** > **New > Android Resource Directory** > type **raw**. Then add:
- **`sfx_jump.wav`** — a short, bright "jump/boing" blip (~0.2s). I made it in the free open source app BFXR.

## Troubleshooting
- Crash mentioning `lkbbag_texture.png` / FileNotFound → the texture or atlas isn't in `assets`, or a name is misspelled (names are case-sensitive).
- `Unresolved reference: sfx_jump` → `sfx_jump.wav` isn't in `res/raw`, or is misnamed (lowercase, no spaces).
- Blurry sprite → make sure you're drawing the real 16x16 art; the code already disables smoothing for crisp pixels.
