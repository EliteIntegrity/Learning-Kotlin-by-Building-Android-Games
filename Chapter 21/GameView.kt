package com.example.gameloop

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.SurfaceView

// A SurfaceView (so a background thread can draw to it) that is also a Runnable
// (so it can BE the body of that thread). Its run() holds the game loop.
class GameView(context: Context) : SurfaceView(context), Runnable {

    private var gameThread: Thread? = null

    // 'playing' is read by the game thread and written by the UI thread, so we
    // mark it @Volatile to be sure both threads always see the latest value.
    @Volatile private var playing = false

    private val paint = Paint()
    private val ball = Ball(300f, 300f)

    // How long the previous frame took, in seconds. Movement is scaled by this.
    private var deltaTime = 0f

    // Aim for about 60 frames per second (1000ms / 60 is roughly 16ms per frame)
    private val targetFrameMs = 16L

    init {
        paint.isAntiAlias = true
    }

    // The Runnable's run() — our game loop, running on its own thread.
    override fun run() {
        while (playing) {
            val frameStart = System.currentTimeMillis()

            // Only touch the surface while it is valid (not during pause/destroy)
            if (holder.surface.isValid) {
                update()
                draw()
            }

            // Pace the loop: if the frame finished early, sleep the rest of the budget
            val frameMs = System.currentTimeMillis() - frameStart
            if (frameMs < targetFrameMs) {
                Thread.sleep(targetFrameMs - frameMs)
            }

            // Delta time for the next frame: how long this whole frame really took
            deltaTime = (System.currentTimeMillis() - frameStart) / 1000f
        }
    }

    private fun update() {
        ball.update(deltaTime, width, height)
    }

    private fun draw() {
        // Lock the canvas, paint the frame, then post it to the screen
        val canvas = holder.lockCanvas()
        canvas.drawColor(Color.rgb(20, 20, 30))
        ball.draw(canvas, paint)
        holder.unlockCanvasAndPost(canvas)
    }

    // Called from the activity's onResume: start the loop on a fresh thread
    fun resume() {
        playing = true
        gameThread = Thread(this)
        gameThread?.start()
    }

    // Called from the activity's onPause: stop the loop and wait for the thread to end
    fun pause() {
        playing = false
        gameThread?.join()
    }
}
