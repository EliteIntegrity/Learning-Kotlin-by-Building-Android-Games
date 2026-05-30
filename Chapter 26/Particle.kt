package com.example.viberunner

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint

// A spark thrown off when the player crashes. Velocities are in pixels per second.
class Particle(var x: Float, var y: Float, private var velX: Float, private var velY: Float) {

    private val gravity = 1500f
    private val maxLife = 0.8f
    private var life = maxLife
    private val radius = 12f

    fun update(deltaSeconds: Float) {
        velY += gravity * deltaSeconds
        x += velX * deltaSeconds
        y += velY * deltaSeconds
        life -= deltaSeconds
    }

    fun isDead(): Boolean {
        return life <= 0f
    }

    fun draw(canvas: Canvas, paint: Paint) {
        val alpha = ((life / maxLife) * 255).toInt().coerceIn(0, 255)
        paint.color = Color.rgb(255, 200, 60)
        paint.alpha = alpha
        canvas.drawCircle(x, y, radius, paint)
    }
}
