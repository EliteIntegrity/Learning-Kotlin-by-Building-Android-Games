package com.example.variedenemies

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.MotionEvent
import android.view.View

class EnemiesView(context: Context) : View(context) {

    private val paint = Paint()

    // One list holds EVERY kind of enemy, thanks to polymorphism.
    // Enemy, ChaserEnemy, and WanderEnemy live in their own files, but we need
    // no imports for them because they share this package.
    private val enemies = mutableListOf<Enemy>()

    private var score = 0
    private var lives = 5
    private var isGameOver = false

    private var spawnTimer = 0
    private val spawnEvery = 40       // spawn a new enemy every 40 frames

    init {
        paint.isAntiAlias = true
    }

    fun spawnEnemy() {
        val startX = (Math.random() * width).toFloat()
        val startY = -60f
        if (Math.random() < 0.5) {
            enemies.add(WanderEnemy(startX, startY))
        } else {
            // Chasers aim for a point just below the bottom-center "base"
            enemies.add(ChaserEnemy(startX, startY, width / 2f, height.toFloat() + 300f))
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.rgb(18, 20, 28))

        if (!isGameOver) {
            updateEnemies()
            drawEnemies(canvas)
            drawHud(canvas)
        } else {
            drawGameOver(canvas)
        }

        invalidate()
    }

    fun updateEnemies() {
        // Spawn new enemies on a timer
        spawnTimer += 1
        if (spawnTimer >= spawnEvery) {
            spawnTimer = 0
            spawnEnemy()
        }

        // Move every enemy (polymorphism: each runs its own move), removing escapees
        for (i in enemies.indices.reversed()) {
            enemies[i].move()
            if (enemies[i].y > height) {
                // This enemy got past us
                enemies.removeAt(i)
                lives -= 1
                if (lives <= 0) {
                    isGameOver = true
                }
            }
        }
    }

    fun drawEnemies(canvas: Canvas) {
        // One loop draws every type — each enemy draws itself
        for (enemy in enemies) {
            enemy.draw(canvas, paint)
        }
    }

    fun drawHud(canvas: Canvas) {
        paint.color = Color.WHITE
        paint.textSize = 70f
        canvas.drawText("Score: $score", 40f, 90f, paint)
        canvas.drawText("Lives: $lives", 40f, 170f, paint)
        paint.textSize = 45f
        canvas.drawText("Tap the enemies before they reach the bottom!", 40f, height - 50f, paint)
    }

    fun drawGameOver(canvas: Canvas) {
        paint.color = Color.WHITE
        paint.textSize = 120f
        canvas.drawText("Game Over", 40f, height / 2f - 100f, paint)
        paint.textSize = 70f
        canvas.drawText("Final score: $score", 40f, height / 2f, paint)
        canvas.drawText("Tap to play again", 40f, height / 2f + 100f, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            if (isGameOver) {
                restartGame()
                return true
            }

            // Check the enemies for a hit. Walk backwards so removal is safe.
            for (i in enemies.indices.reversed()) {
                if (enemies[i].isHit(event.x, event.y)) {
                    enemies.removeAt(i)
                    score += 1
                    break          // one tap destroys at most one enemy
                }
            }
        }
        return true
    }

    fun restartGame() {
        enemies.clear()
        score = 0
        lives = 5
        isGameOver = false
        spawnTimer = 0
    }
}
