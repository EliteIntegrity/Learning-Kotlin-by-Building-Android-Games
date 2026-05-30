package com.example.patterndrawer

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
        setContentView(PatternDrawerView(this))
    }
}

class PatternDrawerView(context: Context) : View(context) {

    private val paint = Paint()

    // The width and height of every square in the grid, in pixels
    val cellSize = 100f

    // Counts up once every frame; we use it to slow the animation down
    var tick = 0
    // Shifts the colors along by one each time it changes, so the pattern scrolls
    var colorShift = 0

    init {
        paint.style = Paint.Style.FILL
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Wipe the screen to black before we draw the new frame
        canvas.drawColor(Color.BLACK)

        // How many columns and rows of squares do we need to fill the screen?
        val columns = (width / cellSize).toInt()
        val rows = (height / cellSize).toInt()

        // The outer loop steps down through the rows...
        for (row in 0..rows) {
            // ...and for each row, the inner loop steps across the columns
            for (col in 0..columns) {

                // Pick a color from the square's position plus the shift.
                // The % 3 keeps the result as 0, 1, or 2.
                val colorIndex = (row + col + colorShift) % 3
                paint.color = when (colorIndex) {
                    0 -> Color.rgb(244, 67, 54)     // red
                    1 -> Color.rgb(76, 175, 80)     // green
                    else -> Color.rgb(33, 150, 243) // blue
                }

                // Turn the grid position (col, row) into pixel coordinates
                val left = col * cellSize
                val top = row * cellSize

                // Draw this one square
                canvas.drawRect(left, top, left + cellSize, top + cellSize, paint)
            }
        }

        // Slow the animation down: only shift the colors every 15 frames
        tick++
        if (tick % 15 == 0) {
            colorShift++
        }

        // Keep the loop running so the pattern scrolls
        invalidate()
    }
}
