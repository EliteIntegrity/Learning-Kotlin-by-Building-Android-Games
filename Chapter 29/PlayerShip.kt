package com.example.stardefender

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF

class PlayerShip(var x: Float, var y: Float, val size: Float) {

    fun moveTo(targetX: Float, screenWidth: Int) {
        x = targetX - size / 2f
        if (x < 0f) x = 0f
        if (x + size > screenWidth) x = screenWidth - size
    }

    fun centerX(): Float = x + size / 2f

    fun draw(canvas: Canvas, paint: Paint, atlas: Atlas) {
        atlas.draw(canvas, paint, "spaceship", x, y, size, size)
    }

    fun hitBox(): RectF {
        val inset = size * 0.12f
        return RectF(x + inset, y + inset, x + size - inset, y + size - inset)
    }
}
