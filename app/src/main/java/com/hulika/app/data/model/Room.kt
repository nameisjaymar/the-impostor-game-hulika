package com.hulika.app.data.model

data class Room(
    val code: String,
    val hostId: String,
    val settings: GameSettings = GameSettings(),
    val state: GameState = GameState(),
    val createdAt: Long = System.currentTimeMillis()
)
