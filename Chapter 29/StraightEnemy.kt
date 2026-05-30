package com.example.stardefender

class StraightEnemy(x: Float, y: Float, size: Float) : Enemy(x, y, size) {

    private val speed = (Math.random() * 120 + 180).toFloat()

    override fun update(deltaSeconds: Float, playerX: Float) {
        y += speed * deltaSeconds
    }
}
