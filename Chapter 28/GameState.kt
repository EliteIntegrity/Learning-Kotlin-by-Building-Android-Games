package com.example.stardefender

// The three screens the game can be in. Using an enum (Chapter 24) lets `when`
// check we have handled every state.
enum class GameState {
    MENU,
    PLAYING,
    GAME_OVER
}
