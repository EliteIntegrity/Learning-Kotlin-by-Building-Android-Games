package com.example.bouncingball

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // We set our custom View as the entire screen
        setContentView(BouncingBallView(this))
    }
}

// Our custom drawing board for the bouncing ball
class BouncingBallView(context: Context) : View(context) {
    
    private val paint = Paint()

    // Ball variables
    var ballX = 200f
    var ballY = 200f
    var ballVelX = 15f
    var ballVelY = 12f
    val ballRadius = 50f

    init {
        paint.color = Color.RED
        paint.style = Paint.Style.FILL
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Clear the screen
        canvas.drawColor(Color.DKGRAY)

        // Update the ball's position
        ballX += ballVelX
        ballY += ballVelY

        // Bounce off the left wall
        if (ballX - ballRadius < 0f) {
            ballX = ballRadius
            ballVelX = -ballVelX
        }
        
        // Bounce off the right wall (width is the width of the screen)
        if (ballX + ballRadius > width.toFloat()) {
            ballX = width.toFloat() - ballRadius
            ballVelX = -ballVelX
        }

        // Bounce off the top wall
        if (ballY - ballRadius < 0f) {
            ballY = ballRadius
            ballVelY = -ballVelY
        }
        
        // Bounce off the bottom wall (height is the height of the screen)
        if (ballY + ballRadius > height.toFloat()) {
            ballY = height.toFloat() - ballRadius
            ballVelY = -ballVelY
        }

        // Draw the ball
        canvas.drawCircle(ballX, ballY, ballRadius, paint)

        // Tell Android to redraw this view immediately so the ball keeps moving
        invalidate()
    }
}
