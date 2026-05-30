package com.example.vibeshooter

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF

// An enemy ship that drifts down the screen at its own random speed.
class Alien(var x: Float, var y: Float, private val size: Float) {

    private val speed = (Math.random() * 150 + 180).toFloat()   // 180..330 px/sec

    fun update(deltaSeconds: Float) {
        y += speed * deltaSeconds
    }

    fun isOffScreen(screenHeight: Int): Boolean {
        return y > screenHeight
    }

    fun draw(canvas: Canvas, paint: Paint, atlas: Atlas) {
        atlas.draw(canvas, paint, "alienship", x, y, size, size)
    }

    fun hitBox(): RectF {
        return RectF(x, y, x + size, y + size)
    }
}
