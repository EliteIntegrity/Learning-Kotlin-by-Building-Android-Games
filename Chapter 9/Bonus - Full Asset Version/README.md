# Chapter 9 — Bonus: Full-Asset Fruit Catcher

This is the same game as the in-book Chapter 9 capstone, rebuilt to use **graphics** (sprites from the book-wide texture atlas) and **sound effects**. It is a bonus for the curious. The techniques it uses are taught properly in **Chapter 22 (Graphics and Audio)** and are deliberately *not* explained in the Chapter 9 text.

Because it uses real assets, you must add a few files before it will run. Everything below is also the template we will follow for every asset-using project in the book.

---

## Assets this project needs

### 1. Graphics — `lkbbag_texture.png` + `lkbbag_atlas.txt`  (go in `assets/`)

This project draws two sprites. Add them to the book-wide texture, `lkbbag_texture.png`, at the coordinates below, and make sure those lines are in the book-wide atlas, `lkbbag_atlas.txt` (a copy is included in this folder).

| name   | x  | y | width | height | what to draw                         |
|--------|----|---|-------|--------|--------------------------------------|
| basket | 0  | 0 | 16    | 16     | A brown woven basket / fruit bowl    |
| apple  | 16 | 0 | 16    | 16     | A red apple with a small green leaf  |

Notes for the art:
- Both are **16x16 pixel art**. The code scales them up on screen, so keep them bold and simple — fine detail will be lost.
- Use a **transparent background** (the PNG's alpha channel) so the sprites sit cleanly over the night-sky background.
- The texture can be any convenient size (e.g. 256x256) with lots of empty space for future sprites; only the listed coordinates matter.

### 2. Sound — two `.wav` files  (go in `res/raw/`)

Create these two short effects (your BFXR will be perfect for them). The filenames must match exactly, all lowercase, no spaces:

| filename        | when it plays      | suggested character                                  |
|-----------------|--------------------|------------------------------------------------------|
| `sfx_catch.wav` | you catch an apple | short, bright, rising "pickup/coin" blip (~0.2s)     |
| `sfx_miss.wav`  | you miss an apple  | short, low "thud" or soft buzzer (~0.3s)             |

Keep them short and not too loud — they fire often during play.

---

## How to add the assets to the Android project

**Create the `assets` folder (for the texture and atlas):**
1. In Android Studio's Project view, right-click the **`app`** module.
2. Choose **New > Folder > Assets Folder**, accept the default location, and click **Finish**. This creates `app/src/main/assets`.
3. Drag `lkbbag_texture.png` and `lkbbag_atlas.txt` into that `assets` folder.

**Create the `res/raw` folder (for the sounds):**
1. Right-click the **`res`** folder and choose **New > Android Resource Directory**.
2. Set **Resource type** to **raw** and click **OK**. This creates `app/src/main/res/raw`.
3. Drag `sfx_catch.wav` and `sfx_miss.wav` into that `raw` folder.

**Add the code:**
1. Create the project exactly as for the in-book version: **Empty Views Activity**, Kotlin, named `FruitCatcher` (package `com.example.fruitcatcher`).
2. Replace `MainActivity.kt` with the `MainActivity.kt` from this folder.

Run it. The basket and apple now appear as your artwork, and you will hear a blip on every catch and a thud on every miss.

---

## Troubleshooting
- **Crash on launch mentioning `lkbbag_texture.png` or `FileNotFound`** — the texture or atlas isn't in `assets`, or a filename is misspelled. Names are case-sensitive.
- **`Unresolved reference: raw` or `sfx_catch`** — the `.wav` files aren't in `res/raw`, or are named differently. They must be lowercase with no spaces.
- **Sprites look blurry** — make sure you're editing the real 16x16 art; the code already turns off smoothing (`paint.isFilterBitmap = false`) for crisp pixels.
- **No sound** — check the device/emulator volume, and that the `.wav` files actually contain audio.
