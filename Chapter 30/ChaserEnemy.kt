package com.example.stardefender

class ChaserEnemy(x: Float, y: Float, size: Float) : Enemy(x, y, size) {

    private val downSpeed = (Math.random() * 60 + 110).toFloat()
    private val steerSpeed = 200f

    override fun update(deltaSeconds: Float, playerX: Float) {
        y += downSpeed * deltaSeconds
        val centerX = x + size / 2f
        if (centerX < playerX) {
            x += steerSpeed * deltaSeconds
        } else {
            x -= steerSpeed * deltaSeconds
        }
    }
}
