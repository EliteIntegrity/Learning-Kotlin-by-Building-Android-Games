package com.example.spritedemo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF

// Loads lkbbag_texture.png and lkbbag_atlas.txt from the assets folder, then draws
// named sprites cut out of the texture. Reused across the rest of the book.
class Atlas(context: Context) {

    // The whole texture, loaded once into memory
    private val texture: Bitmap =
        BitmapFactory.decodeStream(context.assets.open("lkbbag_texture.png"))!!

    // Maps a sprite name to the source rectangle (in pixels) inside the texture
    private val frames = mutableMapOf<String, Rect>()

    // Reused on every draw so we don't create a new object each frame
    private val dst = RectF()

    init {
        // Read the atlas file, one sprite per line: name, x, y, width, height
        context.assets.open("lkbbag_atlas.txt").bufferedReader().forEachLine { raw ->
            val line = raw.trim()
            if (line.isNotEmpty() && !line.startsWith("#")) {
                val parts = line.split(",")
                val name = parts[0].trim()
                val x = parts[1].trim().toInt()
                val y = parts[2].trim().toInt()
                val w = parts[3].trim().toInt()
                val h = parts[4].trim().toInt()
                frames[name] = Rect(x, y, x + w, y + h)
            }
        }
    }

    // Draw the named sprite into the screen rectangle (left, top, width, height)
    fun draw(canvas: Canvas, paint: Paint, name: String, left: Float, top: Float, width: Float, height: Float) {
        val src = frames[name] ?: return    // unknown name? draw nothing
        dst.set(left, top, left + width, top + height)
        canvas.drawBitmap(texture, src, dst, paint)
    }
}
