package com.example.spritedemo

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.media.SoundPool
import android.view.MotionEvent
import android.view.SurfaceView

// The Chapter 21 game-loop engine, now drawing real sprites and playing a sound.
class GameView(context: Context) : SurfaceView(context), Runnable {

    private var gameThread: Thread? = null
    @Volatile private var playing = false
    private var deltaTime = 0f
    private val targetFrameMs = 16L

    private val paint = Paint()
    private val atlas = Atlas(context)

    private val tileSize = 150f
    private val playerSize = 220f
    private val player = Player(300f, 0f, playerSize)

    // Low-latency sound effects
    private val soundPool = SoundPool.Builder().setMaxStreams(4).build()
    private val jumpSound = soundPool.load(context, R.raw.sfx_jump, 1)

    init {
        // Keep our 16x16 pixel art crisp when we scale it up on screen
        paint.isFilterBitmap = false
    }

    override fun run() {
        while (playing) {
            val frameStart = System.currentTimeMillis()
            if (holder.surface.isValid) {
                update()
                draw()
            }
            val frameMs = System.currentTimeMillis() - frameStart
            if (frameMs < targetFrameMs) {
                Thread.sleep(targetFrameMs - frameMs)
            }
            deltaTime = (System.currentTimeMillis() - frameStart) / 1000f
        }
    }

    private fun update() {
        player.update(deltaTime)
        // Stand the player on top of the grass row
        player.y = height - tileSize - playerSize
    }

    private fun draw() {
        val canvas = holder.lockCanvas()

        // Sky-blue background
        canvas.drawColor(Color.rgb(120, 190, 255))

        // A row of grass tiles across the bottom of the screen
        val groundTop = height - tileSize
        var x = 0f
        while (x < width) {
            atlas.draw(canvas, paint, "grass", x, groundTop, tileSize, tileSize)
            x += tileSize
        }

        // The animated player
        player.draw(canvas, paint, atlas)

        holder.unlockCanvasAndPost(canvas)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            soundPool.play(jumpSound, 1f, 1f, 1, 0, 1f)
        }
        return true
    }

    fun resume() {
        playing = true
        gameThread = Thread(this)
        gameThread?.start()
    }

    fun pause() {
        playing = false
        gameThread?.join()
    }
}
