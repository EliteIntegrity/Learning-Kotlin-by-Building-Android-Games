package com.example.vibeshooter

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.media.SoundPool
import android.view.MotionEvent
import android.view.SurfaceView

// A vertical space shooter built (with AI help) on the Chapter 21 engine.
// ONE possible outcome of the Chapter 27 vibe-coding session — yours will differ.
// Not explained line-by-line in the book.
class GameView(context: Context) : SurfaceView(context), Runnable {

    private var gameThread: Thread? = null
    @Volatile private var playing = false
    private var deltaTime = 0f
    private val targetFrameMs = 16L

    private val paint = Paint()
    private val atlas = Atlas(context)

    private val shipSize = 200f
    private val alienSize = 150f
    private val ship = PlayerShip(0f, 0f, shipSize)
    private val lasers = mutableListOf<Laser>()
    private val aliens = mutableListOf<Alien>()

    private val soundPool = SoundPool.Builder().setMaxStreams(8).build()
    private val laserSound = soundPool.load(context, R.raw.sfx_laser, 1)
    private val explosionSound = soundPool.load(context, R.raw.sfx_explosion, 1)

    private var fireTimer = 0f
    private val fireInterval = 0.35f
    private var alienTimer = 0f
    private var nextAlien = 1.0f

    private var score = 0
    private var lives = 3
    private var isGameOver = false
    private var started = false

    init {
        paint.isFilterBitmap = false
        paint.isAntiAlias = true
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
        if (!started) {
            ship.x = width / 2f - shipSize / 2f
            ship.y = height - shipSize - 80f
            started = true
        }

        if (isGameOver) {
            return
        }

        // Auto-fire lasers on a timer
        fireTimer += deltaTime
        if (fireTimer >= fireInterval) {
            fireTimer = 0f
            lasers.add(Laser(ship.centerX(), ship.y))
            soundPool.play(laserSound, 0.6f, 0.6f, 1, 0, 1f)
        }

        // Spawn aliens on a timer
        alienTimer += deltaTime
        if (alienTimer >= nextAlien) {
            alienTimer = 0f
            nextAlien = (Math.random() * 0.8 + 0.4).toFloat()
            val ax = (Math.random() * (width - alienSize)).toFloat()
            aliens.add(Alien(ax, -alienSize, alienSize))
        }

        // Move lasers, drop the ones that fly off the top
        for (i in lasers.indices.reversed()) {
            lasers[i].update(deltaTime)
            if (lasers[i].isOffScreen()) {
                lasers.removeAt(i)
            }
        }

        // Move aliens; check laser hits, escapes, and collisions with the ship
        for (a in aliens.indices.reversed()) {
            aliens[a].update(deltaTime)
            val alienBox = aliens[a].hitBox()

            // Did any laser hit this alien?
            var destroyed = false
            for (l in lasers.indices.reversed()) {
                if (RectF.intersects(alienBox, lasers[l].hitBox())) {
                    lasers.removeAt(l)
                    destroyed = true
                    break
                }
            }
            if (destroyed) {
                aliens.removeAt(a)
                score += 1
                soundPool.play(explosionSound, 1f, 1f, 1, 0, 1f)
                continue
            }

            // Did the alien slip past the bottom?
            if (aliens[a].isOffScreen(height)) {
                aliens.removeAt(a)
                loseLife()
                continue
            }

            // Did the alien crash into the ship?
            if (RectF.intersects(alienBox, ship.hitBox())) {
                aliens.removeAt(a)
                soundPool.play(explosionSound, 1f, 1f, 1, 0, 1f)
                loseLife()
            }
        }
    }

    private fun loseLife() {
        lives -= 1
        if (lives <= 0) {
            isGameOver = true
        }
    }

    private fun draw() {
        val canvas = holder.lockCanvas()

        // Deep space
        canvas.drawColor(Color.rgb(8, 8, 20))

        for (alien in aliens) {
            alien.draw(canvas, paint, atlas)
        }
        for (laser in lasers) {
            laser.draw(canvas, paint)
        }
        ship.draw(canvas, paint, atlas)

        paint.color = Color.WHITE
        paint.textSize = 70f
        canvas.drawText("Score: $score", 40f, 100f, paint)
        canvas.drawText("Lives: $lives", 40f, 180f, paint)

        if (isGameOver) {
            paint.textSize = 130f
            canvas.drawText("Game Over", 40f, height / 2f - 80f, paint)
            paint.textSize = 60f
            canvas.drawText("Tap to play again", 40f, height / 2f + 30f, paint)
        }

        holder.unlockCanvasAndPost(canvas)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val action = event.action
        if (isGameOver) {
            if (action == MotionEvent.ACTION_DOWN) {
                restart()
            }
        } else if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
            ship.moveTo(event.x, width)
        }
        return true
    }

    private fun restart() {
        lasers.clear()
        aliens.clear()
        score = 0
        lives = 3
        fireTimer = 0f
        alienTimer = 0f
        nextAlien = 1.0f
        isGameOver = false
        ship.x = width / 2f - shipSize / 2f
        ship.y = height - shipSize - 80f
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
