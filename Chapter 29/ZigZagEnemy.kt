package com.example.stardefender

// Weaves from side to side while descending.
class ZigZagEnemy(x: Float, y: Float, size: Float) : Enemy(x, y, size) {

    private val downSpeed = (Math.random() * 100 + 150).toFloat()
    private var velX = if (Math.random() < 0.5) -260f else 260f

    override fun update(deltaSeconds: Float, playerX: Float) {
        y += downSpeed * deltaSeconds
        x += velX * deltaSeconds
        // Occasionally reverse direction to weave
        if (Math.random() < 0.02) {
            velX = -velX
        }
    }
}
