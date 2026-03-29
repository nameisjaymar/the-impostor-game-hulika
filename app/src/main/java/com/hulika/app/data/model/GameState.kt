package com.hulika.app.data.model

data class GameState(
    val phase: GamePhase = GamePhase.LOBBY,
    val players: List<Player> = emptyList(),
    val currentWord: Word? = null,
    val impostorIds: Set<String> = emptySet(),
    val timerSeconds: Int = 300,
    val timerEndTime: Long = 0L,
    val currentRound: Int = 1,
    val eliminatedThisRound: String? = null,
    val votes: Map<String, String> = emptyMap(),
    val winner: Winner? = null,
    val impostorGuessWord: String? = null
)

enum class GamePhase {
    LOBBY,
    WORD_REVEAL,
    DISCUSSION,
    VOTING,
    VOTE_RESULT,
    IMPOSTOR_GUESS,
    RESULTS
}

enum class Winner {
    CREWMATES,
    IMPOSTORS
}

data class GameSettings(
    val maxImpostors: Int = 1,
    val timerMinutes: Int = 5,
    val categoryFilter: String = "all",
    val isLocalMode: Boolean = false
)

data class VoteResult(
    val targetId: String,
    val targetName: String,
    val voteCount: Int,
    val wasImpostor: Boolean,
    val voters: List<String> = emptyList()
)
