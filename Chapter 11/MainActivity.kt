package com.example.particleswarm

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
        setContentView(ParticleSwarmView(this))
    }
}

class ParticleSwarmView(context: Context) : View(context) {

    private val paint = Paint()

    // Parallel lists: the data for particle number i is spread across all five.
    // particleX[i], particleY[i], particleVelX[i]... all describe the same particle.
    private val particleX = mutableListOf<Float>()
    private val particleY = mutableListOf<Float>()
    private val particleVelX = mutableListOf<Float>()
    private val particleVelY = mutableListOf<Float>()
    private val particleLife = mutableListOf<Int>()

    private val gravity = 0.3f
    private val startingLife = 120     // about two seconds at 60 frames per second

    // Position the first burst only once the screen size is known
    private var setupDone = false

    init {
        paint.isAntiAlias = true
    }

    // Add 'count' new particles, all starting at (x, y) with random velocities
    fun spawnBurst(x: Float, y: Float, count: Int) {
        for (i in 0 until count) {
            particleX.add(x)
            particleY.add(y)
            particleVelX.add((Math.random() * 30 - 15).toFloat())   // -15 to +15
            particleVelY.add((Math.random() * 30 - 20).toFloat())   // -20 to +10 (mostly upward)
            particleLife.add(startingLife)
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (!setupDone) {
            spawnBurst(width / 2f, height / 2f, 40)
            setupDone = true
        }

        // A near-black night sky
        canvas.drawColor(Color.rgb(10, 10, 20))

        update()
        drawParticles(canvas)
        drawCount(canvas)

        invalidate()
    }

    fun update() {
        // Walk the lists BACKWARDS so removing a dead particle doesn't disturb
        // the indices we have not visited yet.
        for (i in particleX.indices.reversed()) {
            // Gravity pulls the particle down a little more each frame
            particleVelY[i] += gravity

            // Move the particle by its velocity
            particleX[i] += particleVelX[i]
            particleY[i] += particleVelY[i]

            // Age the particle
            particleLife[i] -= 1

            // When a particle's life runs out, remove it from every list
            if (particleLife[i] <= 0) {
                particleX.removeAt(i)
                particleY.removeAt(i)
                particleVelX.removeAt(i)
                particleVelY.removeAt(i)
                particleLife.removeAt(i)
            }
        }
    }

    fun drawParticles(canvas: Canvas) {
        for (i in particleX.indices) {
            // Fade out as life runs down: alpha goes from 255 toward 0
            val alpha = particleLife[i] * 255 / startingLife
            paint.color = Color.rgb(255, 180, 40)
            paint.alpha = alpha
            canvas.drawCircle(particleX[i], particleY[i], 12f, paint)
        }
    }

    fun drawCount(canvas: Canvas) {
        paint.alpha = 255
        paint.color = Color.WHITE
        paint.textSize = 60f
        canvas.drawText("Particles: ${particleX.size}", 40f, 90f, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN || event.action == MotionEvent.ACTION_MOVE) {
            spawnBurst(event.x, event.y, 8)
        }
        return true
    }
}
