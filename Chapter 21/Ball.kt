package com.example.gameloop

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint

class Ball(var x: Float, var y: Float) {

    private val radius = 60f

    // Velocity in pixels PER SECOND (not per frame!). This is the key to
    // frame-rate independence: we multiply by delta time when we move.
    private var velX = 400f
    private var velY = 360f

    fun update(deltaSeconds: Float, screenWidth: Int, screenHeight: Int) {
        // Distance = speed x time. Move by the speed scaled by how much time
        // actually passed this frame, so the ball travels the same real distance
        // each second no matter how fast or slow the device runs the loop.
        x += velX * deltaSeconds
        y += velY * deltaSeconds

        // Bounce off the four edges
        if (x - radius < 0f) {
            x = radius
            velX = -velX
        }
        if (x + radius > screenWidth) {
            x = screenWidth - radius
            velX = -velX
        }
        if (y - radius < 0f) {
            y = radius
            velY = -velY
        }
        if (y + radius > screenHeight) {
            y = screenHeight - radius
            velY = -velY
        }
    }

    fun draw(canvas: Canvas, paint: Paint) {
        paint.color = Color.rgb(255, 120, 40)
        canvas.drawCircle(x, y, radius, paint)
    }
}
