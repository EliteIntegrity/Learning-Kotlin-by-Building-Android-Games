package com.example.vibeshooter

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF

// A laser bolt fired by the player. x is its center; it travels straight up.
class Laser(var x: Float, var y: Float) {

    private val speed = 1600f      // pixels per second, upward
    private val width = 12f
    private val height = 50f

    fun update(deltaSeconds: Float) {
        y -= speed * deltaSeconds
    }

    fun isOffScreen(): Boolean {
        return y + height < 0f
    }

    fun draw(canvas: Canvas, paint: Paint) {
        paint.color = Color.rgb(255, 240, 90)
        canvas.drawRect(x - width / 2f, y, x + width / 2f, y + height, paint)
    }

    fun hitBox(): RectF {
        return RectF(x - width / 2f, y, x + width / 2f, y + height)
    }
}
