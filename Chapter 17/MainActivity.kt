package com.example.particleclass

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
        setContentView(ParticleClassView(this))
    }
}

// One particle, as a single self-contained object: its own data AND its own behavior.
class Particle(var x: Float, var y: Float, var velX: Float, var velY: Float) {

    private val maxLife = 120
    var life = maxLife

    fun update() {
        velY += 0.3f       // gravity
        x += velX
        y += velY
        life -= 1
    }

    fun isDead(): Boolean {
        return life <= 0
    }

    fun draw(canvas: Canvas, paint: Paint) {
        // Fade out as life runs down
        paint.color = Color.rgb(255, 180, 40)
        paint.alpha = life * 255 / maxLife
        canvas.drawCircle(x, y, 12f, paint)
    }
}

class ParticleClassView(context: Context) : View(context) {

    private val paint = Paint()

    // The entire swarm is now ONE list of Particle objects
    private val particles = mutableListOf<Particle>()

    private var setupDone = false

    init {
        paint.isAntiAlias = true
    }

    fun spawnBurst(x: Float, y: Float, count: Int) {
        for (i in 0 until count) {
            val velX = (Math.random() * 30 - 15).toFloat()
            val velY = (Math.random() * 30 - 20).toFloat()
            particles.add(Particle(x, y, velX, velY))
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (!setupDone) {
            spawnBurst(width / 2f, height / 2f, 40)
            setupDone = true
        }

        canvas.drawColor(Color.rgb(10, 10, 20))

        // Update every particle, removing the dead. Each one updates itself.
        for (i in particles.indices.reversed()) {
            particles[i].update()
            if (particles[i].isDead()) {
                particles.removeAt(i)
            }
        }

        // Draw every particle. Each one draws itself.
        for (particle in particles) {
            particle.draw(canvas, paint)
        }

        drawCount(canvas)

        invalidate()
    }

    fun drawCount(canvas: Canvas) {
        paint.alpha = 255
        paint.color = Color.WHITE
        paint.textSize = 60f
        canvas.drawText("Particles: ${particles.size}", 40f, 90f, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN || event.action == MotionEvent.ACTION_MOVE) {
            spawnBurst(event.x, event.y, 8)
        }
        return true
    }
}
