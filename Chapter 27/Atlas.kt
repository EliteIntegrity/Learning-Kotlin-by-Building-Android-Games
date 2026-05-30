package com.example.vibeshooter

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF

// Loads lkbbag_texture.png and lkbbag_atlas.txt from assets, then draws named sprites.
class Atlas(context: Context) {

    private val texture: Bitmap =
        BitmapFactory.decodeStream(context.assets.open("lkbbag_texture.png"))!!

    private val frames = mutableMapOf<String, Rect>()
    private val dst = RectF()

    init {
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

    fun draw(canvas: Canvas, paint: Paint, name: String, left: Float, top: Float, width: Float, height: Float) {
        val src = frames[name] ?: return
        dst.set(left, top, left + width, top + height)
        canvas.drawBitmap(texture, src, dst, paint)
    }
}
