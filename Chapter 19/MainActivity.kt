package com.example.variedenemies

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // EnemiesView lives in its own file, but because it's in the same
        // package we can use it here with no import at all.
        setContentView(EnemiesView(this))
    }
}
