package com.example.spritedemo

import android.graphics.Canvas
import android.graphics.Paint

class Player(var x: Float, var y: Float, private val size: Float) {

    // The run animation is six frames named player_0 .. player_5 in the atlas
    private val frameCount = 6
    private var currentFrame = 0

    // A small timer that advances the animation
    private var frameTimer = 0f
    private val frameDuration = 0.1f   // show each frame for 0.1 seconds

    fun update(deltaSeconds: Float) {
        frameTimer += deltaSeconds
        if (frameTimer >= frameDuration) {
            frameTimer = 0f
            // Step to the next frame, wrapping back to 0 after the last one
            currentFrame = (currentFrame + 1) % frameCount
        }
    }

    fun draw(canvas: Canvas, paint: Paint, atlas: Atlas) {
        // Build the current frame's name, e.g. "player_3", and draw it
        atlas.draw(canvas, paint, "player_$currentFrame", x, y, size, size)
    }
}
