package com.example.stardefender

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF

// The abstract base for every enemy. Each subclass moves its own way.
abstract class Enemy(var x: Float, var y: Float, val size: Float) {

    // playerX is passed in so chasing enemies can home toward the ship.
    // Enemies that don't need it simply ignore it.
    abstract fun update(deltaSeconds: Float, playerX: Float)

    fun draw(canvas: Canvas, paint: Paint, atlas: Atlas) {
        atlas.draw(canvas, paint, "alienship", x, y, size, size)
    }

    fun hitBox(): RectF = RectF(x, y, x + size, y + size)

    fun isOffScreen(screenHeight: Int): Boolean = y > screenHeight
}
