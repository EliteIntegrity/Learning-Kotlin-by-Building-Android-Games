package com.example.levelgrid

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
        setContentView(LevelGridView(this))
    }
}

class LevelGridView(context: Context) : View(context) {

    private val paint = Paint()

    // Tile codes: 0 = floor, 1 = wall, 2 = goal

    // The level is a 2D grid. Each inner array is one row of tile codes.
    private val level = arrayOf(
        intArrayOf(1, 1, 1, 1, 1, 1, 1, 1),
        intArrayOf(1, 0, 0, 0, 0, 0, 2, 1),
        intArrayOf(1, 0, 1, 1, 0, 1, 1, 1),
        intArrayOf(1, 0, 1, 0, 0, 0, 0, 1),
        intArrayOf(1, 0, 0, 0, 1, 1, 0, 1),
        intArrayOf(1, 1, 1, 0, 1, 0, 0, 1),
        intArrayOf(1, 0, 0, 0, 0, 0, 1, 1),
        intArrayOf(1, 1, 1, 1, 1, 1, 1, 1)
    )

    // A map from tile code to the color we draw it with
    private val tileColors = mapOf(
        0 to Color.rgb(40, 44, 60),     // floor
        1 to Color.rgb(120, 80, 40),    // wall
        2 to Color.rgb(240, 200, 40)    // goal
    )

    init {
        paint.isAntiAlias = true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.BLACK)

        val cellSize = cellSize()

        // Nested loops walk every cell of the grid: outer = rows, inner = columns
        for (row in level.indices) {
            for (col in level[row].indices) {
                val code = level[row][col]
                paint.color = tileColors.getValue(code)

                val left = col * cellSize
                val top = row * cellSize
                // The small gaps (the +2 / -2) let the black background show as grid lines
                canvas.drawRect(left + 2f, top + 2f, left + cellSize - 2f, top + cellSize - 2f, paint)
            }
        }

        drawHint(canvas)
    }

    // How big each square must be so the grid fills the screen's width
    fun cellSize(): Float {
        val columns = level[0].size
        return width.toFloat() / columns
    }

    fun drawHint(canvas: Canvas) {
        paint.color = Color.WHITE
        paint.textSize = 50f
        canvas.drawText("Tap a tile to toggle wall / floor", 20f, height - 40f, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val cellSize = cellSize()

            // Turn the tap's pixel position into a grid column and row
            val col = (event.x / cellSize).toInt()
            val row = (event.y / cellSize).toInt()

            // Only act if the tap landed inside the grid
            if (row >= 0 && row < level.size && col >= 0 && col < level[row].size) {
                val code = level[row][col]
                // Toggle floor <-> wall, but leave the goal tile alone
                if (code == 0) {
                    level[row][col] = 1
                } else if (code == 1) {
                    level[row][col] = 0
                }
                invalidate()   // redraw so the change shows immediately
            }
        }
        return true
    }
}
