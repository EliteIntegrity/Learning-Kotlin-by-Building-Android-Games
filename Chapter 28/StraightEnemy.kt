package com.example.stardefender

// The simplest enemy: drifts straight down at its own speed.
class StraightEnemy(x: Float, y: Float, size: Float) : Enemy(x, y, size) {

    private val speed = (Math.random() * 120 + 180).toFloat()   // 180..300 px/sec

    override fun update(deltaSeconds: Float, playerX: Float) {
        y += speed * deltaSeconds
    }
}
