package com.example.stardefender

// Descends slowly but steers sideways to home in on the player's ship.
class ChaserEnemy(x: Float, y: Float, size: Float) : Enemy(x, y, size) {

    private val downSpeed = (Math.random() * 60 + 110).toFloat()
    private val steerSpeed = 200f

    override fun update(deltaSeconds: Float, playerX: Float) {
        y += downSpeed * deltaSeconds
        // Steer the center toward the player's x (this is why Enemy.update takes playerX)
        val centerX = x + size / 2f
        if (centerX < playerX) {
            x += steerSpeed * deltaSeconds
        } else {
            x -= steerSpeed * deltaSeconds
        }
    }
}
