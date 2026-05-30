# Chapter 26 Code Assets — Vibe Runner (Bonus)

This is **the author's vibe-coded result** for Chapter 26 — one possible outcome of expanding the Chapter 23 endless runner with AI help. It is a bonus for the curious. The chapter does **not** explain it line-by-line, because the whole point of vibe coding is that *your* version will come out different. Read it, run it, compare it to what you and your AI produced.

## What was added on top of the Chapter 23 runner
- A **parallax background**: clouds (far, slowest) and rolling hills (mid) that scroll slower than the foreground grass, giving a sense of depth and speed.
- A **particle explosion** when the player crashes (new `Particle` class + a burst on collision).
- Slightly higher speed cap and a larger `SoundPool` stream count.

## Files
`MainActivity.kt`, `GameView.kt`, `Atlas.kt`, `Player.kt`, `Obstacle.kt`, `Particle.kt` — package `com.example.viberunner`.

## Setup Instructions
1. Create an **Empty Views Activity** project named `VibeRunner`, language **Kotlin**.
2. Replace `MainActivity.kt` and create the other classes (right-click the package > **New > Kotlin Class/File**), pasting in each file.
3. Add assets exactly as in Chapter 22/23.

## Assets Required
Same as Chapter 23 — no new art or sounds:
- `assets/`: `lkbbag_texture.png` (uses `grass`, `wall`, `player_0`..`player_5`) and `lkbbag_atlas.txt` (provided).
- `res/raw/`: `sfx_jump.wav`, `sfx_crash.wav`.

(The parallax clouds and hills are drawn as plain shapes in code, so they need no new sprites.)
