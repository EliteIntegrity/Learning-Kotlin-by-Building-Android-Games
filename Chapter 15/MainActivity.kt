package com.example.advancedspawner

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
        setContentView(SpawnerView(this))
    }
}

class SpawnerView(context: Context) : View(context) {

    private val paint = Paint()

    // --- Expanding rings (shockwaves) ---
    private val ringX = mutableListOf<Float>()
    private val ringY = mutableListOf<Float>()
    private val ringRadius = mutableListOf<Float>()
    private val ringLife = mutableListOf<Int>()
    // A parallel list of callbacks. Each entry MAY be null (some rings do nothing on completion).
    private val ringOnComplete = mutableListOf<(() -> Unit)?>()

    // --- Particles (spawned when a tapped ring finishes) ---
    private val particleX = mutableListOf<Float>()
    private val particleY = mutableListOf<Float>()
    private val particleVelX = mutableListOf<Float>()
    private val particleVelY = mutableListOf<Float>()
    private val particleLife = mutableListOf<Int>()

    private val ringStartLife = 40
    private val ringGrowth = 9f
    private val particleStartLife = 60

    init {
        paint.isAntiAlias = true
    }

    // Spawn a ring. The optional onComplete lambda runs once, when the ring finishes.
    fun spawnRing(x: Float, y: Float, onComplete: (() -> Unit)? = null) {
        ringX.add(x)
        ringY.add(y)
        ringRadius.add(0f)
        ringLife.add(ringStartLife)
        ringOnComplete.add(onComplete)
    }

    fun spawnParticleBurst(x: Float, y: Float, count: Int) {
        for (i in 0 until count) {
            particleX.add(x)
            particleY.add(y)
            particleVelX.add((Math.random() * 24 - 12).toFloat())
            particleVelY.add((Math.random() * 24 - 12).toFloat())
            particleLife.add(particleStartLife)
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.rgb(12, 14, 22))

        // Occasionally spawn a faint ambient ring with NO callback (onComplete stays null)
        if (Math.random() < 0.02) {
            spawnRing((Math.random() * width).toFloat(), (Math.random() * height).toFloat())
        }

        updateRings()
        updateParticles()
        drawRings(canvas)
        drawParticles(canvas)
        drawHud(canvas)

        invalidate()
    }

    fun updateRings() {
        for (i in ringX.indices.reversed()) {
            ringRadius[i] += ringGrowth
            ringLife[i] -= 1

            if (ringLife[i] <= 0) {
                // The ring has finished. Run its callback IF it has one.
                ringOnComplete[i]?.invoke()

                ringX.removeAt(i)
                ringY.removeAt(i)
                ringRadius.removeAt(i)
                ringLife.removeAt(i)
                ringOnComplete.removeAt(i)
            }
        }
    }

    fun updateParticles() {
        for (i in particleX.indices.reversed()) {
            particleX[i] += particleVelX[i]
            particleY[i] += particleVelY[i]
            particleLife[i] -= 1

            if (particleLife[i] <= 0) {
                particleX.removeAt(i)
                particleY.removeAt(i)
                particleVelX.removeAt(i)
                particleVelY.removeAt(i)
                particleLife.removeAt(i)
            }
        }
    }

    fun drawRings(canvas: Canvas) {
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 8f
        for (i in ringX.indices) {
            val alpha = ringLife[i] * 255 / ringStartLife
            paint.color = Color.rgb(80, 200, 255)
            paint.alpha = alpha
            canvas.drawCircle(ringX[i], ringY[i], ringRadius[i], paint)
        }
        paint.style = Paint.Style.FILL
    }

    fun drawParticles(canvas: Canvas) {
        for (i in particleX.indices) {
            val alpha = particleLife[i] * 255 / particleStartLife
            paint.color = Color.rgb(255, 220, 120)
            paint.alpha = alpha
            canvas.drawCircle(particleX[i], particleY[i], 8f, paint)
        }
    }

    fun drawHud(canvas: Canvas) {
        paint.alpha = 255
        paint.color = Color.WHITE
        paint.textSize = 55f
        canvas.drawText("Rings: ${ringX.size}   Particles: ${particleX.size}", 30f, 80f, paint)
        canvas.drawText("Tap to spawn a shockwave", 30f, height - 50f, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            // Capture the tap position into stable local values. The lambda will run
            // LATER (when the ring finishes), so it must not read the reused event object.
            val x = event.x
            val y = event.y

            // Spawn a ring and hand it a callback: when it finishes, burst particles here.
            spawnRing(x, y) {
                spawnParticleBurst(x, y, 24)
            }
        }
        return true
    }
}
