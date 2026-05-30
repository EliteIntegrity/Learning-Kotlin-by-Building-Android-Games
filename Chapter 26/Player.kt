package com.example.viberunner

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF

class Player(var x: Float, private val size: Float) {

    var y = 0f
    private var velY = 0f
    private val gravity = 3000f
    private val jumpSpeed = -1400f
    private var onGround = false

    private val frameCount = 6
    private var currentFrame = 0
    private var frameTimer = 0f
    private val frameDuration = 0.08f

    fun jump(): Boolean {
        if (onGround) {
            velY = jumpSpeed
            onGround = false
            return true
        }
        return false
    }

    fun update(deltaSeconds: Float, groundY: Float) {
        velY += gravity * deltaSeconds
        y += velY * deltaSeconds

        if (y + size >= groundY) {
            y = groundY - size
            velY = 0f
            onGround = true
        }

        frameTimer += deltaSeconds
        if (frameTimer >= frameDuration) {
            frameTimer = 0f
            currentFrame = (currentFrame + 1) % frameCount
        }
    }

    fun draw(canvas: Canvas, paint: Paint, atlas: Atlas) {
        atlas.draw(canvas, paint, "player_$currentFrame", x, y, size, size)
    }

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
