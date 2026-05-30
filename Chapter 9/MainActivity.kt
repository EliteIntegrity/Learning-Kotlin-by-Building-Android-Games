package com.example.fruitcatcher

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(FruitCatcherView(this))
    }
}

class FruitCatcherView(context: Context) : View(context) {

    private val paint = Paint()

    // --- The paddle (the basket the player controls) ---
    val paddleWidth = 280f
    val paddleHeight = 60f
    var paddleX = 0f            // left edge of the paddle
    var paddleY = 0f            // top edge; set once we know the screen height

    // --- The falling apple ---
    val appleSize = 90f
    var appleX = 0f
    var appleY = 0f
    var appleSpeed = 12f

    // --- The score and lives ---
    var score = 0
    var lives = 3
    var isGameOver = false

    // Makes sure we position things only once the screen size is known
    private var setupDone = false

    init {
        paint.isAntiAlias = true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // The first time we draw, set things up now that the screen size is known
        if (!setupDone) {
            setupGame()
            setupDone = true
        }

        // Clear the screen to a dark night-sky blue
        canvas.drawColor(Color.rgb(20, 24, 40))

        if (!isGameOver) {
            update()
            drawApple(canvas)
            drawPaddle(canvas)
            drawHud(canvas)
        } else {
            drawGameOver(canvas)
        }

        // Keep the game loop running
        invalidate()
    }

    // Place the paddle in the middle and drop the first apple
    fun setupGame() {
        paddleY = height - 250f
        paddleX = width / 2f - paddleWidth / 2f
        spawnApple()
    }

    // Move the apple, then decide whether it was caught or missed
    fun update() {
        appleY += appleSpeed

        // Has the apple dropped into the paddle's height band?
        val appleBottom = appleY + appleSize
        if (appleBottom >= paddleY && appleBottom <= paddleY + paddleHeight) {
            if (overlapsPaddle()) {
                score += 1
                appleSpeed += 0.5f      // speed up a little with every catch
                spawnApple()
            }
        }

        // Has the apple fallen all the way off the bottom of the screen?
        if (appleY > height) {
            lives -= 1
            if (lives <= 0) {
                isGameOver = true
            }
            spawnApple()
        }
    }

    // Send the apple back to the top at a new random horizontal position
    fun spawnApple() {
        appleX = (Math.random() * (width - appleSize)).toFloat()
        appleY = -appleSize
    }

    // Does the apple overlap the paddle horizontally?
    fun overlapsPaddle(): Boolean {
        val appleLeft = appleX
        val appleRight = appleX + appleSize
        val paddleLeft = paddleX
        val paddleRight = paddleX + paddleWidth
        return appleRight >= paddleLeft && appleLeft <= paddleRight
    }

    fun drawApple(canvas: Canvas) {
        paint.color = Color.rgb(220, 50, 50)
        val centerX = appleX + appleSize / 2f
        val centerY = appleY + appleSize / 2f
        canvas.drawCircle(centerX, centerY, appleSize / 2f, paint)
    }

    fun drawPaddle(canvas: Canvas) {
        paint.color = Color.rgb(150, 90, 40)
        canvas.drawRoundRect(
            paddleX, paddleY,
            paddleX + paddleWidth, paddleY + paddleHeight,
            20f, 20f, paint
        )
    }

    fun drawHud(canvas: Canvas) {
        paint.color = Color.WHITE
        paint.textSize = 70f
        canvas.drawText("Score: $score", 40f, 90f, paint)
        canvas.drawText("Lives: $lives", 40f, 170f, paint)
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
        if (event.action == MotionEvent.ACTION_DOWN || event.action == MotionEvent.ACTION_MOVE) {
            if (isGameOver) {
                // A tap on the game over screen restarts the game
                if (event.action == MotionEvent.ACTION_DOWN) {
                    restartGame()
                }
            } else {
                // Center the paddle on the player's finger
                paddleX = event.x - paddleWidth / 2f

                // Keep the paddle on screen
                if (paddleX < 0f) {
                    paddleX = 0f
                }
                if (paddleX + paddleWidth > width) {
                    paddleX = width - paddleWidth
                }
            }
        }
        return true
    }

    fun restartGame() {
        score = 0
        lives = 3
        appleSpeed = 12f
        isGameOver = false
        spawnApple()
    }
}
