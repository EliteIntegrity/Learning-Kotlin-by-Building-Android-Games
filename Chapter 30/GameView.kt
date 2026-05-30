package com.example.stardefender

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.media.SoundPool
import android.view.MotionEvent
import android.view.SurfaceView

// PART 3: the finished game. Part 2 plus polish — particle explosions, screen
// shake, varied explosion pitch, and a high score saved with SharedPreferences.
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
    private val particles = mutableListOf<Particle>()

    private val soundPool = SoundPool.Builder().setMaxStreams(8).build()
    private val laserSound = soundPool.load(context, R.raw.sfx_laser, 1)
    private val explosionSound = soundPool.load(context, R.raw.sfx_explosion, 1)

    private var fireTimer = 0f
    private val fireInterval = 0.35f

    private var wave = 1
    private var enemiesToSpawn = 0
    private var spawnTimer = 0f
    private var spawnInterval = 0.9f
    private var waveIntroTimer = 0f

    private var shakeTimer = 0f

    // Persistent high score
    private val prefs = context.getSharedPreferences("stardefender", Context.MODE_PRIVATE)
    private var highScore = prefs.getInt("highScore", 0)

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

    private fun update() {
        when (state) {
            GameState.PLAYING -> updatePlaying()
            else -> { }
        }

        // Particles and screen shake keep animating in every state, so an
        // explosion finishes playing out even after the game ends.
        for (i in particles.indices.reversed()) {
            particles[i].update(deltaTime)
            if (particles[i].isDead()) particles.removeAt(i)
        }
        if (shakeTimer > 0f) shakeTimer -= deltaTime
    }

    private fun updatePlaying() {
        fireTimer += deltaTime
        if (fireTimer >= fireInterval) {
            fireTimer = 0f
            lasers.add(Laser(ship.centerX(), ship.y))
            soundPool.play(laserSound, 0.6f, 0.6f, 1, 0, 1f)
        }

        if (waveIntroTimer > 0f) {
            waveIntroTimer -= deltaTime
        } else if (enemiesToSpawn > 0) {
            spawnTimer += deltaTime
            if (spawnTimer >= spawnInterval) {
                spawnTimer = 0f
                spawnEnemyForWave()
                enemiesToSpawn -= 1
            }
        }

        for (i in lasers.indices.reversed()) {
            lasers[i].update(deltaTime)
            if (lasers[i].isOffScreen()) lasers.removeAt(i)
        }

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
                explode(enemyBox.centerX(), enemyBox.centerY())
                enemies.removeAt(e)
                score += 10
                continue
            }

            if (enemies[e].isOffScreen(height)) {
                enemies.removeAt(e)
                loseLife()
                continue
            }

            if (RectF.intersects(enemyBox, ship.hitBox())) {
                explode(enemyBox.centerX(), enemyBox.centerY())
                enemies.removeAt(e)
                shakeTimer = 0.35f          // a bigger jolt when YOU get hit
                loseLife()
            }
        }

        if (waveIntroTimer <= 0f && enemiesToSpawn == 0 && enemies.isEmpty()) {
            startWave(wave + 1)
        }
    }

    // A burst of sparks, a pitch-varied bang, and a little screen shake
    private fun explode(cx: Float, cy: Float) {
        for (i in 0 until 18) {
            val angle = Math.random() * 2.0 * Math.PI
            val speed = (Math.random() * 500 + 200).toFloat()
            val vx = (Math.cos(angle) * speed).toFloat()
            val vy = (Math.sin(angle) * speed).toFloat()
            particles.add(Particle(cx, cy, vx, vy))
        }
        if (shakeTimer < 0.15f) shakeTimer = 0.15f
        val rate = (Math.random() * 0.3 + 0.85).toFloat()   // vary the pitch 0.85..1.15
        soundPool.play(explosionSound, 1f, 1f, 1, 0, rate)
    }

    private fun startWave(n: Int) {
        wave = n
        enemiesToSpawn = 4 + n * 2
        spawnInterval = (1.0f - n * 0.05f)
        if (spawnInterval < 0.35f) spawnInterval = 0.35f
        spawnTimer = 0f
        waveIntroTimer = 1.8f
    }

    private fun spawnEnemyForWave() {
        val ex = (Math.random() * (width - enemySize)).toFloat()
        val r = Math.random()
        val enemy: Enemy = when {
            wave >= 5 && r < 0.30 -> ChaserEnemy(ex, -enemySize, enemySize)
            wave >= 3 && r < 0.55 -> ZigZagEnemy(ex, -enemySize, enemySize)
            else -> StraightEnemy(ex, -enemySize, enemySize)
        }
        enemies.add(enemy)
    }

    private fun loseLife() {
        lives -= 1
        if (lives <= 0) {
            if (score > highScore) {
                highScore = score
                prefs.edit().putInt("highScore", highScore).apply()
            }
            state = GameState.GAME_OVER
        }
    }

    private fun startGame() {
        lasers.clear()
        enemies.clear()
        particles.clear()
        score = 0
        lives = 3
        fireTimer = 0f
        shakeTimer = 0f
        ship.x = width / 2f - shipSize / 2f
        ship.y = height - shipSize - 80f
        startWave(1)
        state = GameState.PLAYING
    }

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

        // The shaking "world" is drawn between save() and restore() so the HUD stays still
        canvas.save()
        if (shakeTimer > 0f) {
            val dx = (Math.random() * 40 - 20).toFloat()
            val dy = (Math.random() * 40 - 20).toFloat()
            canvas.translate(dx, dy)
        }
        for (enemy in enemies) enemy.draw(canvas, paint, atlas)
        for (laser in lasers) laser.draw(canvas, paint)
        ship.draw(canvas, paint, atlas)
        paint.alpha = 255
        for (particle in particles) particle.draw(canvas, paint)
        canvas.restore()

        paint.alpha = 255
        paint.color = Color.WHITE
        paint.textSize = 70f
        canvas.drawText("Score: $score", 40f, 100f, paint)
        canvas.drawText("Lives: $lives", 40f, 180f, paint)
        canvas.drawText("Wave: $wave", 40f, 260f, paint)

        if (waveIntroTimer > 0f) {
            paint.textSize = 150f
            canvas.drawText("WAVE $wave", 40f, height / 2f, paint)
        }
    }

    private fun drawMenu(canvas: Canvas) {
        drawSpace(canvas)
        paint.color = Color.WHITE
        paint.textSize = 130f
        canvas.drawText("STAR DEFENDER", 40f, height / 2f - 120f, paint)
        paint.textSize = 70f
        canvas.drawText("High score: $highScore", 40f, height / 2f, paint)
        canvas.drawText("Tap to start", 40f, height / 2f + 100f, paint)
    }

    private fun drawGameOver(canvas: Canvas) {
        drawSpace(canvas)
        for (particle in particles) particle.draw(canvas, paint)

        paint.alpha = 255
        paint.color = Color.WHITE
        paint.textSize = 130f
        canvas.drawText("Game Over", 40f, height / 2f - 160f, paint)
        paint.textSize = 70f
        canvas.drawText("Score: $score", 40f, height / 2f - 40f, paint)
        canvas.drawText("High score: $highScore", 40f, height / 2f + 50f, paint)
        if (score >= highScore && score > 0) {
            canvas.drawText("NEW BEST!", 40f, height / 2f + 140f, paint)
        }
        canvas.drawText("Tap to continue", 40f, height / 2f + 240f, paint)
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
