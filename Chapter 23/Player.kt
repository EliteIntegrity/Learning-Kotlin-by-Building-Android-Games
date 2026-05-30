package com.example.runner

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF

class Player(var x: Float, private val size: Float) {

    var y = 0f
    private var velY = 0f
    private val gravity = 3000f       // downward acceleration, pixels per second per second
    private val jumpSpeed = -1400f    // upward launch speed (negative = up)
    private var onGround = false

    // Run animation (player_0 .. player_5 in the atlas)
    private val frameCount = 6
    private var currentFrame = 0
    private var frameTimer = 0f
    private val frameDuration = 0.08f

    // Try to jump. Returns true only if the jump actually started (we were on the ground).
    fun jump(): Boolean {
        if (onGround) {
            velY = jumpSpeed
            onGround = false
            return true
        }
        return false
    }

    fun update(deltaSeconds: Float, groundY: Float) {
        // Gravity and movement (delta time, so it's frame-rate independent)
        velY += gravity * deltaSeconds
        y += velY * deltaSeconds

        // Land on the ground
        if (y + size >= groundY) {
            y = groundY - size
            velY = 0f
            onGround = true
        }

        // Advance the run animation
        frameTimer += deltaSeconds
        if (frameTimer >= frameDuration) {
            frameTimer = 0f
            currentFrame = (currentFrame + 1) % frameCount
        }
    }

    fun draw(canvas: Canvas, paint: Paint, atlas: Atlas) {
        atlas.draw(canvas, paint, "player_$currentFrame", x, y, size, size)
    }

    // A slightly inset hit box feels fairer than the full sprite square
    fun hitBox(): RectF {
        val inset = size * 0.15f
        return RectF(x + inset, y + inset, x + size - inset, y + size - inset)
    }

    fun reset(groundY: Float) {
        y = groundY - size
        velY = 0f
        onGround = true
        currentFrame = 0
        frameTimer = 0f
    }
}
