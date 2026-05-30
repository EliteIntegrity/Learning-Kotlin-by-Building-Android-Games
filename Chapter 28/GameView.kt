package com.example.stardefender

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.media.SoundPool
import android.view.MotionEvent
import android.view.SurfaceView

// PART 1: the architecture. A state machine (MENU / PLAYING / GAME_OVER) on the
// Chapter 21 engine, with a ship, lasers, and one enemy type. Later parts add
// varied enemies and waves (Ch29) and polish (Ch30).
class GameView(context: Context) : SurfaceView(context), Runnable {

    private var gameThread: Thread? = null
    @Volatile private var playing = false
    private var deltaTime = 0f
    private val targetFrameMs = 16L

    private val paint = Paint()
    private val atlas = Atlas(context)

    private val shipSize = 200f
    private val enemySize = 150f
    private val ship = PlayerShip(0f, 0f, shipSize)
    private val lasers = mutableListOf<Laser>()
    private val enemies = mutableListOf<Enemy>()

    private val soundPool = SoundPool.Builder().setMaxStreams(8).build()
    private val laserSound = soundPool.load(context, R.raw.sfx_laser, 1)
    private val explosionSound = soundPool.load(context, R.raw.sfx_explosion, 1)

    private var fireTimer = 0f
    private val fireInterval = 0.35f
    private var spawnTimer = 0f
    private val spawnInterval = 0.9f

    private var state = GameState.MENU
    private var score = 0
    private var lives = 3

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
            if (frameMs < targetFrameMs) Thread.sleep(targetFrameMs - frameMs)
            deltaTime = (System.currentTimeMillis() - frameStart) / 1000f
        }
    }

    // ---- Update: the state machine decides what (if anything) moves ----
    private fun update() {
        when (state) {
            GameState.PLAYING -> updatePlaying()
            else -> { /* MENU and GAME_OVER are still screens */ }
        }
    }

    private fun updatePlaying() {
        // Auto-fire
        fireTimer += deltaTime
        if (fireTimer >= fireInterval) {
            fireTimer = 0f
            lasers.add(Laser(ship.centerX(), ship.y))
            soundPool.play(laserSound, 0.6f, 0.6f, 1, 0, 1f)
        }

        // Spawn enemies
        spawnTimer += deltaTime
        if (spawnTimer >= spawnInterval) {
            spawnTimer = 0f
            val ex = (Math.random() * (width - enemySize)).toFloat()
            enemies.add(StraightEnemy(ex, -enemySize, enemySize))
        }

        // Move lasers
        for (i in lasers.indices.reversed()) {
            lasers[i].update(deltaTime)
            if (lasers[i].isOffScreen()) lasers.removeAt(i)
        }

        // Move enemies, handle hits / escapes / collisions
        for (e in enemies.indices.reversed()) {
            enemies[e].update(deltaTime, ship.centerX())
            val enemyBox = enemies[e].hitBox()

            var destroyed = false
            for (l in lasers.indices.reversed()) {
                if (RectF.intersects(enemyBox, lasers[l].hitBox())) {
                    lasers.removeAt(l)
                    destroyed = true
                    break
                }
            }
            if (destroyed) {
                enemies.removeAt(e)
                score += 1
                soundPool.play(explosionSound, 1f, 1f, 1, 0, 1f)
                continue
            }

            if (enemies[e].isOffScreen(height)) {
                enemies.removeAt(e)
                loseLife()
                continue
            }

            if (RectF.intersects(enemyBox, ship.hitBox())) {
                enemies.removeAt(e)
                soundPool.play(explosionSound, 1f, 1f, 1, 0, 1f)
                loseLife()
            }
        }
    }

    private fun loseLife() {
        lives -= 1
        if (lives <= 0) {
            state = GameState.GAME_OVER
        }
    }

    private fun startGame() {
        lasers.clear()
        enemies.clear()
        score = 0
        lives = 3
        fireTimer = 0f
        spawnTimer = 0f
        ship.x = width / 2f - shipSize / 2f
        ship.y = height - shipSize - 80f
        state = GameState.PLAYING
    }

    // ---- Draw: again the state machine chooses the screen ----
    private fun draw() {
        val canvas = holder.lockCanvas()
        when (state) {
            GameState.MENU -> drawMenu(canvas)
            GameState.PLAYING -> drawPlaying(canvas)
            GameState.GAME_OVER -> drawGameOver(canvas)
        }
        holder.unlockCanvasAndPost(canvas)
    }

    private fun drawSpace(canvas: Canvas) {
        canvas.drawColor(Color.rgb(8, 8, 20))
    }

    private fun drawPlaying(canvas: Canvas) {
        drawSpace(canvas)
        for (enemy in enemies) enemy.draw(canvas, paint, atlas)
        for (laser in lasers) laser.draw(canvas, paint)
        ship.draw(canvas, paint, atlas)

        paint.color = Color.WHITE
        paint.textSize = 70f
        canvas.drawText("Score: $score", 40f, 100f, paint)
        canvas.drawText("Lives: $lives", 40f, 180f, paint)
    }

    private fun drawMenu(canvas: Canvas) {
        drawSpace(canvas)
        paint.color = Color.WHITE
        paint.textSize = 130f
        canvas.drawText("STAR DEFENDER", 40f, height / 2f - 60f, paint)
        paint.textSize = 70f
        canvas.drawText("Tap to start", 40f, height / 2f + 60f, paint)
    }

    private fun drawGameOver(canvas: Canvas) {
        drawSpace(canvas)
        paint.color = Color.WHITE
        paint.textSize = 130f
        canvas.drawText("Game Over", 40f, height / 2f - 60f, paint)
        paint.textSize = 70f
        canvas.drawText("Score: $score", 40f, height / 2f + 40f, paint)
        canvas.drawText("Tap to continue", 40f, height / 2f + 140f, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val action = event.action
        when (state) {
            GameState.MENU -> if (action == MotionEvent.ACTION_DOWN) startGame()
            GameState.PLAYING ->
                if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
                    ship.moveTo(event.x, width)
                }
            GameState.GAME_OVER -> if (action == MotionEvent.ACTION_DOWN) state = GameState.MENU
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
