# Chapter 23 Code Assets — Endless Runner (Act 3 Capstone)

The Act 3 capstone: an endless runner built on the Chapter 21 game-loop engine, using the Chapter 22 graphics and audio. The hero runs automatically; tap to jump over the walls; mistime it and you crash. Split across five files (one class each).

## Files
- `MainActivity.kt` — lifecycle; creates the `GameView`.
- `GameView.kt` — the engine plus all the game logic: scrolling ground, spawning walls, jumping input, collision, score, game over / restart, sound.
- `Atlas.kt` — loads `lkbbag_texture.png` / `lkbbag_atlas.txt` and draws named sprites (same class as Chapter 22).
- `Player.kt` — the hero: run animation plus jump physics (gravity), with a hit box.
- `Obstacle.kt` — a wall that moves left, with a hit box.

All share package `com.example.runner`.

## Setup Instructions
1. Create a new **Empty Views Activity** project named `Runner`, language **Kotlin**.
2. Replace `MainActivity.kt`, then create `GameView`, `Atlas`, `Player`, and `Obstacle` (right-click the package > **New > Kotlin Class/File**), pasting in each file here.
3. Add the assets (below).

## Assets Required

### Graphics — go in `app/src/main/assets/`
Create the folder (right-click **app** > **New > Folder > Assets Folder**) and add:
- **`lkbbag_atlas.txt`** — provided here; copy as-is.
- **`lkbbag_texture.png`** — the book-wide texture. This game uses these sprites (all 16x16, transparent background):

| name      | x  | y  | what to draw                |
|-----------|----|----|-----------------------------|
| grass     | 0  | 16 | a grassy ground block       |
| wall      | 16 | 16 | a stone wall / barrier block|
| player_0  | 0  | 32 | run frame 1                 |
| player_1  | 16 | 32 | run frame 2                 |
| player_2  | 32 | 32 | run frame 3                 |
| player_3  | 48 | 32 | run frame 4                 |
| player_4  | 64 | 32 | run frame 5                 |
| player_5  | 80 | 32 | run frame 6                 |

### Sound — goes in `app/src/main/res/raw/`
Create the folder (right-click **res** > **New > Android Resource Directory** > type **raw**) and add:
- **`sfx_jump.wav`** — a short, bright "jump/boing" blip (~0.2s).
- **`sfx_crash.wav`** — a short "crash/thud" or explosion (~0.3s).

Both made in BFXR. Filenames must be lowercase with no spaces.

## Troubleshooting
- FileNotFound / crash on launch → the texture or atlas isn't in `assets`, or a name is misspelled.
- `Unresolved reference: sfx_jump` / `sfx_crash` → the `.wav` files aren't in `res/raw` or are misnamed.
- The game feels too hard/easy → tune `gameSpeed`, `jumpSpeed`/`gravity` (in `Player.kt`), or the spawn timing in `GameView.kt`. See the chapter's "Experimenting" section.
