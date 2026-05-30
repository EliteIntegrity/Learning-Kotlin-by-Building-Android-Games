package com.example.gameloop

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    // We keep a reference so we can start and stop the loop with the app's lifecycle
    private var gameView: GameView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val view = GameView(this)
        gameView = view
        setContentView(view)
    }

    // When the app comes to the foreground, start the game loop
    override fun onResume() {
        super.onResume()
        gameView?.resume()
    }

    // When the app goes to the background, stop the loop so it isn't running unseen
    override fun onPause() {
        super.onPause()
        gameView?.pause()
    }
}
