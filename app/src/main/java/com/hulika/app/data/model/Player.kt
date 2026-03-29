package com.hulika.app.data.model

data class Player(
    val id: String,
    val name: String,
    val avatar: String = "tarsier",
    val isHost: Boolean = false,
    val isAlive: Boolean = true,
    val isConnected: Boolean = true,
    val role: PlayerRole = PlayerRole.CREWMATE,
    val vote: String? = null,
    val hasVoted: Boolean = false
)

enum class PlayerRole {
    CREWMATE,
    IMPOSTOR
}

val AVATAR_OPTIONS = listOf(
    "carabao", "jeepney", "tarsier", "sari_sari", "balut",
    "barong", "sampaguita", "walis", "tsinelas", "lechon",
    "adobo", "parol", "bangka", "kalesa", "bahay_kubo",
    "tinikling"
)

val AVATAR_EMOJIS = mapOf(
    "carabao" to "🐃",
    "jeepney" to "🚌",
    "tarsier" to "🐵",
    "sari_sari" to "🏪",
    "balut" to "🥚",
    "barong" to "👔",
    "sampaguita" to "🌸",
    "walis" to "🧹",
    "tsinelas" to "🩴",
    "lechon" to "🐷",
    "adobo" to "🍖",
    "parol" to "⭐",
    "bangka" to "🚣",
    "kalesa" to "🐴",
    "bahay_kubo" to "🏠",
    "tinikling" to "💃"
)
