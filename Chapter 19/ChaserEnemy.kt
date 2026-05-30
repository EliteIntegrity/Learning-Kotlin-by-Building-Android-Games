package com.example.variedenemies

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint

// A chaser homes straight toward a fixed target point.
class ChaserEnemy(x: Float, y: Float, private val targetX: Float, private val targetY: Float) : Enemy(x, y) {

    private val speed = 6f

    override fun move() {
        val dx = targetX - x
        val dy = targetY - y
        val dist = Math.sqrt((dx * dx + dy * dy).toDouble()).toFloat()
        if (dist > 1f) {
            // Step 'speed' pixels along the direction toward the target
            x += dx / dist * speed
            y += dy / dist * speed
        }
    }

    override fun draw(canvas: Canvas, paint: Paint) {
        paint.color = Color.rgb(230, 70, 70)
        canvas.drawCircle(x, y, radius, paint)
        // A dark "eye" so chasers are easy to tell apart from wanderers
        paint.color = Color.rgb(80, 20, 20)
        canvas.drawCircle(x, y, radius / 3f, paint)
    }
}
