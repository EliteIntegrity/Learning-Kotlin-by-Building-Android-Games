package com.example.runner

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.media.SoundPool
import android.view.MotionEvent
import android.view.SurfaceView

class GameView(context: Context) : SurfaceView(context), Runnable {

    private var gameThread: Thread? = null
    @Volatile private var playing = false
    private var deltaTime = 0f
    private val targetFrameMs = 16L

    private val paint = Paint()
    private val atlas = Atlas(context)

    private val tileSize = 150f
    private val playerSize = 200f
    private val obstacleSize = 150f

    private val player = Player(250f, playerSize)
    private val obstacles = mutableListOf<Obstacle>()

    private val soundPool = SoundPool.Builder().setMaxStreams(4).build()
    private val jumpSound = soundPool.load(context, R.raw.sfx_jump, 1)
    private val crashSound = soundPool.load(context, R.raw.sfx_crash, 1)

    private var gameSpeed = 700f
    private var groundScroll = 0f
    private var spawnTimer = 0f
    private var nextSpawn = 1.5f

    private var distance = 0f
    private var score = 0
    private var isGameOver = false
    private var started = false

    init {
        paint.isFilterBitmap = false
        paint.isAntiAlias = true
    }

    private fun groundY(): Float {
        return height - tileSize
    }

    override fun run() {
        while (playing) {
            val frameStart = System.currentTimeMillis()
            if (holder.surface.isValid) {
                if (!isGameOver) {
                    update()
                }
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
        // The first valid frame, stand the player on the ground
        if (!started) {
            player.reset(groundY())
            started = true
        }

        // Player physics and animation
        player.update(deltaTime, groundY())

        // Scroll the ground, wrapping by one tile
        groundScroll += gameSpeed * deltaTime
        if (groundScroll >= tileSize) {
            groundScroll -= tileSize
        }

        // Distance, score, and a gradual speed-up
        distance += gameSpeed * deltaTime
        score = (distance / 50f).toInt()
        gameSpeed += 8f * deltaTime
        if (gameSpeed > 1500f) {
            gameSpeed = 1500f
        }

        // Spawn walls on a timer
        spawnTimer += deltaTime
        if (spawnTimer >= nextSpawn) {
            spawnTimer = 0f
            nextSpawn = (Math.random() * 0.9 + 0.9).toFloat()    // 0.9 to 1.8 seconds
            obstacles.add(Obstacle(width.toFloat(), groundY() - obstacleSize, obstacleSize))
        }

        // Move obstacles, check collisions, remove the ones that have left the screen
        val playerBox = player.hitBox()
        for (i in obstacles.indices.reversed()) {
            obstacles[i].update(deltaTime, gameSpeed)
            if (RectF.intersects(playerBox, obstacles[i].hitBox())) {
                soundPool.play(crashSound, 1f, 1f, 1, 0, 1f)
                isGameOver = true
            }
            if (obstacles[i].isOffScreen()) {
                obstacles.removeAt(i)
            }
        }
    }

    private fun draw() {
        val canvas = holder.lockCanvas()

        // Sky
        canvas.drawColor(Color.rgb(120, 190, 255))

        // Scrolling row of grass along the bottom
        val groundTop = groundY()
        var x = -groundScroll
        while (x < width) {
            atlas.draw(canvas, paint, "grass", x, groundTop, tileSize, tileSize)
            x += tileSize
        }

        // Obstacles
        for (obstacle in obstacles) {
            obstacle.draw(canvas, paint, atlas)
        }

        // Player
        player.draw(canvas, paint, atlas)

        // Score
        paint.color = Color.BLACK
        paint.textSize = 70f
        canvas.drawText("Score: $score", 40f, 100f, paint)

        // Game over message
        if (isGameOver) {
            paint.textSize = 130f
            canvas.drawText("Game Over", 40f, height / 2f - 80f, paint)
            paint.textSize = 60f
            canvas.drawText("Tap to play again", 40f, height / 2f + 30f, paint)
        }

        holder.unlockCanvasAndPost(canvas)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            if (isGameOver) {
                restart()
            } else {
                // Only play the jump sound if the jump actually happened
                if (player.jump()) {
                    soundPool.play(jumpSound, 1f, 1f, 1, 0, 1f)
                }
            }
        }
        return true
    }

    private fun restart() {
        obstacles.clear()
        gameSpeed = 700f
        groundScroll = 0f
        spawnTimer = 0f
        nextSpawn = 1.5f
        distance = 0f
        score = 0
        isGameOver = false
        player.reset(groundY())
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
