package com.example.viberunner

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.media.SoundPool
import android.view.MotionEvent
import android.view.SurfaceView

// The Chapter 23 runner, expanded (with AI help) with a parallax background and a
// particle explosion on crash. This is ONE possible outcome of the Chapter 26
// vibe-coding session — yours will differ. It is not explained line-by-line in the book.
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
    private val particles = mutableListOf<Particle>()

    private val soundPool = SoundPool.Builder().setMaxStreams(8).build()
    private val jumpSound = soundPool.load(context, R.raw.sfx_jump, 1)
    private val crashSound = soundPool.load(context, R.raw.sfx_crash, 1)

    private var gameSpeed = 700f
    private var groundScroll = 0f
    private var hillScroll = 0f
    private var cloudScroll = 0f
    private val hillSpacing = 520f
    private val cloudSpacing = 700f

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

    private fun groundY(): Float = height - tileSize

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
            player.reset(groundY())
            started = true
        }

        if (!isGameOver) {
            player.update(deltaTime, groundY())

            // Three layers scroll at different speeds for a parallax effect
            groundScroll = wrap(groundScroll + gameSpeed * deltaTime, tileSize)
            hillScroll = wrap(hillScroll + gameSpeed * 0.4f * deltaTime, hillSpacing)
            cloudScroll = wrap(cloudScroll + gameSpeed * 0.15f * deltaTime, cloudSpacing)

            distance += gameSpeed * deltaTime
            score = (distance / 50f).toInt()
            gameSpeed += 8f * deltaTime
            if (gameSpeed > 1600f) gameSpeed = 1600f

            spawnTimer += deltaTime
            if (spawnTimer >= nextSpawn) {
                spawnTimer = 0f
                nextSpawn = (Math.random() * 0.9 + 0.9).toFloat()
                obstacles.add(Obstacle(width.toFloat(), groundY() - obstacleSize, obstacleSize))
            }

            val playerBox = player.hitBox()
            for (i in obstacles.indices.reversed()) {
                obstacles[i].update(deltaTime, gameSpeed)
                if (RectF.intersects(playerBox, obstacles[i].hitBox())) {
                    crash()
                }
                if (obstacles[i].isOffScreen()) {
                    obstacles.removeAt(i)
                }
            }
        }

        // Particles keep animating even after the crash so the explosion plays out
        for (i in particles.indices.reversed()) {
            particles[i].update(deltaTime)
            if (particles[i].isDead()) {
                particles.removeAt(i)
            }
        }
    }

    private fun crash() {
        soundPool.play(crashSound, 1f, 1f, 1, 0, 1f)
        val box = player.hitBox()
        spawnExplosion(box.centerX(), box.centerY())
        isGameOver = true
    }

    private fun spawnExplosion(x: Float, y: Float) {
        for (i in 0 until 28) {
            val vx = (Math.random() * 900 - 450).toFloat()
            val vy = (Math.random() * 900 - 650).toFloat()
            particles.add(Particle(x, y, vx, vy))
        }
    }

    private fun wrap(value: Float, span: Float): Float {
        return if (value >= span) value - span else value
    }

    private fun draw() {
        val canvas = holder.lockCanvas()
        val groundTop = groundY()

        // Sky
        canvas.drawColor(Color.rgb(120, 190, 255))

        // Far layer: clouds (scroll slowest)
        paint.color = Color.rgb(245, 245, 255)
        var cx = -cloudScroll
        while (cx < width) {
            canvas.drawCircle(cx, 220f, 70f, paint)
            canvas.drawCircle(cx + 80, 200f, 95f, paint)
            canvas.drawCircle(cx + 170, 230f, 65f, paint)
            cx += cloudSpacing
        }

        // Mid layer: hills
        paint.color = Color.rgb(70, 150, 80)
        var hx = -hillScroll
        while (hx < width) {
            canvas.drawCircle(hx, groundTop + 60f, 300f, paint)
            hx += hillSpacing
        }

        // Foreground: scrolling grass
        var gx = -groundScroll
        while (gx < width) {
            atlas.draw(canvas, paint, "grass", gx, groundTop, tileSize, tileSize)
            gx += tileSize
        }

        for (obstacle in obstacles) {
            obstacle.draw(canvas, paint, atlas)
        }
        player.draw(canvas, paint, atlas)
        for (particle in particles) {
            particle.draw(canvas, paint)
        }

        paint.alpha = 255
        paint.color = Color.BLACK
        paint.textSize = 70f
        canvas.drawText("Score: $score", 40f, 100f, paint)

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
            } else if (player.jump()) {
                soundPool.play(jumpSound, 1f, 1f, 1, 0, 1f)
            }
        }
        return true
    }

    private fun restart() {
        obstacles.clear()
        particles.clear()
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
