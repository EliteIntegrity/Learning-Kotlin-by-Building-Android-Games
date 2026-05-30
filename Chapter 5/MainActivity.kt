package com.example.tapresponder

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

        setContentView(TapResponderView(this))
    }
}

class TapResponderView(context: Context) : View(context) {

    private val paint = Paint()

    // Our shape's variables
    var squareX = 400f
    var squareY = 500f
    var squareVelX = 0f  // Starts stationary horizontally
    var squareVelY = 10f // Moving downwards
    val squareSize = 100f

    var canvasBackgroundColor = Color.DKGRAY

    init {
        paint.color = Color.CYAN
        paint.style = Paint.Style.FILL
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Draw the background using our variable
        canvas.drawColor(canvasBackgroundColor)

        // Update position
        squareX += squareVelX
        squareY += squareVelY

        // Bounce off the top and bottom walls
        if (squareY < 0f) {
            squareY = 0f
            squareVelY = -squareVelY
        } else if (squareY + squareSize > height.toFloat()) {
            squareY = height.toFloat() - squareSize
            squareVelY = -squareVelY
        }

        // Wrap around the left and right walls to keep it interesting
        if (squareX > width.toFloat()) {
            squareX = -squareSize
        } else if (squareX + squareSize < 0f) {
            squareX = width.toFloat()
        }

        // Draw the square
        canvas.drawRect(squareX, squareY, squareX + squareSize, squareY + squareSize, paint)

        // The Game Loop
        invalidate()
    }

    // This function catches user taps!
    override fun onTouchEvent(event: MotionEvent): Boolean {

        // We only care about the moment the finger touches the screen (ACTION_DOWN)
        if (event.action == MotionEvent.ACTION_DOWN) {

            // Did they tap the left half of the screen?
            if (event.x < width / 2) {
                // Move left
                squareVelX = -15f
                canvasBackgroundColor = Color.parseColor("#440000") // Dark red background
            } else {
                // They tapped the right half! Move right.
                squareVelX = 15f
                canvasBackgroundColor = Color.parseColor("#000044") // Dark blue background
            }
        }

        // Return true to tell Android we successfully handled the touch event
        return true
    }
}
