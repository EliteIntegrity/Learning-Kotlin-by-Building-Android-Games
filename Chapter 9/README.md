# Chapter 9 Code Assets — Fruit Catcher (Act 1 Capstone)

This folder contains the completed code for the Chapter 9 capstone, the in-book version.

## Setup Instructions
1. In Android Studio, create a new project using the **Empty Views Activity** template. Name it `FruitCatcher`.
2. Ensure the language is set to **Kotlin**.
3. Once the project loads, open `app/src/main/java/com/example/fruitcatcher/MainActivity.kt`.
4. Replace the entire contents of that file with the code provided in `MainActivity.kt` here.

## Assets Required
None. The in-book version draws everything with the `Canvas` and `Paint` primitives covered in Act 1 (a rounded rectangle for the basket, a circle for the apple, and text for the score). No images or sounds are needed.

## Bonus Version
A separate `Bonus - Full Asset Version` folder contains the same game rebuilt to draw sprites from the book-wide texture atlas and play sound effects. That version is a bonus for the curious and is **not** explained in the book text — the techniques it uses (loading bitmaps, clipping a texture atlas, and `SoundPool` audio) are taught properly in Chapter 22. It does require art and sound assets; see the README inside that folder.
