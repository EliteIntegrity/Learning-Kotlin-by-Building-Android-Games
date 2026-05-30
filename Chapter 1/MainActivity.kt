package com.example.hellocanvas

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
        
        // Instead of a standard layout, we set our custom View as the entire screen
        setContentView(HelloCanvasView(this))
    }
}

// This is our custom drawing board
class HelloCanvasView(context: Context) : View(context) {
    
    // We create a Paint object. Think of this as our paintbrush.
    private val paint = Paint()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Clear the entire screen with a dark gray color
        canvas.drawColor(Color.DKGRAY)

        // Dip our paintbrush in red paint
        paint.color = Color.RED
        // Set the style to fill in the shape completely
        paint.style = Paint.Style.FILL

        // Draw a rectangle using our canvas and paint
        // Coordinates are (left, top, right, bottom)
        canvas.drawRect(100f, 100f, 400f, 400f, paint)
    }
}
