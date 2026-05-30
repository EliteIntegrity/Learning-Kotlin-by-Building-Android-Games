package com.example.fruitcatcher

// =====================================================================================
//  BONUS — Full-Asset Version of Fruit Catcher
//
//  This plays exactly like the in-book Fruit Catcher, but instead of plain shapes it
//  draws sprites from the book-wide texture atlas (lkbbag_texture.png + lkbbag_atlas.txt)
//  and plays sound effects when you catch or miss an apple.
//
//  It is a BONUS for the curious — it is NOT explained in the Chapter 9 text. The
//  techniques it uses (loading a bitmap, reading a texture atlas, clipping a source
//  Rect, and SoundPool audio) are taught properly in Chapter 22. If you are reading
//  this before then, enjoy it as a preview — you will understand every line later.
//
//  See README.md in this folder for the art and sound assets you need to add.
// =====================================================================================

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.media.SoundPool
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

    // --- Graphics: the texture and the atlas that says where each sprite sits in it ---
    private val texture: Bitmap =
        BitmapFactory.decodeStream(context.assets.open("lkbbag_texture.png"))!!
    private val atlas = HashMap<String, Rect>()
    private val dst = RectF()   // reused every draw so we don't make objects in the loop

    // --- Sound: low-latency effects loaded from res/raw ---
    private val soundPool = SoundPool.Builder().setMaxStreams(4).build()
    private val catchSound = soundPool.load(context, R.raw.sfx_catch, 1)
    private val missSound = soundPool.load(context, R.raw.sfx_miss, 1)

    // --- Paddle (the basket) ---
    val paddleWidth = 280f
    val paddleHeight = 90f
    var paddleX = 0f
    var paddleY = 0f

    // --- Falling apple ---
    val appleSize = 90f
    var appleX = 0f
    var appleY = 0f
    var appleSpeed = 12f

    var score = 0
    var lives = 3
    var isGameOver = false
    private var setupDone = false

    init {
        paint.isAntiAlias = true
        paint.isFilterBitmap = false   // keep the 16x16 pixel art crisp when scaled up
        loadAtlas(context)
    }

    // Read lkbbag_atlas.txt into a map of name -> source rectangle
    private fun loadAtlas(context: Context) {
        context.assets.open("lkbbag_atlas.txt").bufferedReader().forEachLine { raw ->
            val line = raw.trim()
            if (line.isNotEmpty() && !line.startsWith("#")) {
                val p = line.split(",")
                val name = p[0].trim()
                val x = p[1].trim().toInt()
                val y = p[2].trim().toInt()
                val w = p[3].trim().toInt()
                val h = p[4].trim().toInt()
                atlas[name] = Rect(x, y, x + w, y + h)
            }
        }
    }

    // Draw one named sprite from the atlas, scaled into the given screen rectangle
    private fun drawSprite(canvas: Canvas, name: String, left: Float, top: Float, w: Float, h: Float) {
        val src = atlas[name] ?: return
        dst.set(left, top, left + w, top + h)
        canvas.drawBitmap(texture, src, dst, paint)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (!setupDone) {
            setupGame()
            setupDone = true
        }

        canvas.drawColor(Color.rgb(20, 24, 40))

        if (!isGameOver) {
            update()
            drawSprite(canvas, "apple", appleX, appleY, appleSize, appleSize)
            drawSprite(canvas, "basket", paddleX, paddleY, paddleWidth, paddleHeight)
            drawHud(canvas)
        } else {
            drawGameOver(canvas)
        }

        invalidate()
    }

    fun setupGame() {
        paddleY = height - 250f
        paddleX = width / 2f - paddleWidth / 2f
        spawnApple()
    }

    fun update() {
        appleY += appleSpeed

        val appleBottom = appleY + appleSize
        if (appleBottom >= paddleY && appleBottom <= paddleY + paddleHeight) {
            if (overlapsPaddle()) {
                score += 1
                appleSpeed += 0.5f
                soundPool.play(catchSound, 1f, 1f, 1, 0, 1f)
                spawnApple()
            }
        }

        if (appleY > height) {
            lives -= 1
            soundPool.play(missSound, 1f, 1f, 1, 0, 1f)
            if (lives <= 0) {
                isGameOver = true
            }
            spawnApple()
        }
    }

    fun spawnApple() {
        appleX = (Math.random() * (width - appleSize)).toFloat()
        appleY = -appleSize
    }

    fun overlapsPaddle(): Boolean {
        val appleRight = appleX + appleSize
        val paddleRight = paddleX + paddleWidth
        return appleRight >= paddleX && appleX <= paddleRight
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
                if (event.action == MotionEvent.ACTION_DOWN) {
                    restartGame()
                }
            } else {
                paddleX = event.x - paddleWidth / 2f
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
