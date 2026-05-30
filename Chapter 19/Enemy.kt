package com.example.variedenemies

import android.graphics.Canvas
import android.graphics.Paint

// The abstract base. Every enemy has a position and a radius, can be tested for a
// hit, but MUST supply its own move() and draw().
abstract class Enemy(var x: Float, var y: Float) {

    val radius = 55f

    abstract fun move()
    abstract fun draw(canvas: Canvas, paint: Paint)

    // Shared by all enemies: was this tap close enough to count as a hit?
    fun isHit(touchX: Float, touchY: Float): Boolean {
        val dx = touchX - x
        val dy = touchY - y
        return dx * dx + dy * dy < radius * radius
    }
}
