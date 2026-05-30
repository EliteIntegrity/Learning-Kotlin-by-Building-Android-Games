package com.example.variedenemies

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint

// A wanderer drifts downward while weaving from side to side.
class WanderEnemy(x: Float, y: Float) : Enemy(x, y) {

    private var velX = (Math.random() * 10 - 5).toFloat()
    private val velY = (Math.random() * 3 + 3).toFloat()

    override fun move() {
        x += velX
        y += velY
        // Occasionally change horizontal direction, to wander
        if (Math.random() < 0.03) {
            velX = -velX
        }
    }

    override fun draw(canvas: Canvas, paint: Paint) {
        paint.color = Color.rgb(80, 170, 230)
        canvas.drawRect(x - radius, y - radius, x + radius, y + radius, paint)
    }
}
