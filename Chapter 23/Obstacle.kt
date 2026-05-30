package com.example.runner

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF

class Obstacle(var x: Float, private val y: Float, private val size: Float) {

    // Move left at the current game speed
    fun update(deltaSeconds: Float, speed: Float) {
        x -= speed * deltaSeconds
    }

    fun isOffScreen(): Boolean {
        return x + size < 0f
    }

    fun draw(canvas: Canvas, paint: Paint, atlas: Atlas) {
        atlas.draw(canvas, paint, "wall", x, y, size, size)
    }

    fun hitBox(): RectF {
        return RectF(x, y, x + size, y + size)
    }
}
