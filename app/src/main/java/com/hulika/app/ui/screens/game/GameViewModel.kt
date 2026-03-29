package com.hulika.app.ui.screens.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hulika.app.data.model.GamePhase
import com.hulika.app.data.model.GameState
import com.hulika.app.data.model.Player
import com.hulika.app.data.model.PlayerRole
import com.hulika.app.data.model.VoteResult
import com.hulika.app.data.model.Winner
import com.hulika.app.data.model.Word
import com.hulika.app.data.remote.CloudFunctionsClient
import com.hulika.app.data.remote.FirebaseAuthManager
import com.hulika.app.data.remote.FirebaseRoomManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface OnlineGameUiState {
    data object Loading : OnlineGameUiState
    data class Playing(
        val phase: GamePhase,
        val players: List<Player>,
        val myRole: PlayerRole,
        val myWord: Word?,
        val categoryHint: String,
        val categoryIcon: String,
        val remainingSeconds: Int,
        val totalSeconds: Int,
        val hasVoted: Boolean,
        val voteResult: VoteResult?,
        val winner: Winner?,
        val wordReveal: String?,
        val isMyTurnToGuess: Boolean
    ) : OnlineGameUiState
    data class Error(val message: String) : OnlineGameUiState
}

@HiltViewModel
class GameViewModel @Inject constructor(
    private val authManager: FirebaseAuthManager,
    private val roomManager: FirebaseRoomManager,
    private val functionsClient: CloudFunctionsClient
) : ViewModel() {

    private val _uiState = MutableStateFlow<OnlineGameUiState>(OnlineGameUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var roomCode: String = ""
    private var myRole: PlayerRole = PlayerRole.CREWMATE
    private var myWord: Word? = null
    private var categoryHint = ""
    private var categoryIcon = ""
    private var totalSeconds = 300
    private var hasVoted = false

    fun initGame(roomCode: String) {
        this.roomCode = roomCode

        viewModelScope.launch {
            try {
                // Get my role from Cloud Function (secure!)
                val roleInfo = functionsClient.getMyRole(roomCode)
                myRole = if (roleInfo.role == "impostor") PlayerRole.IMPOSTOR else PlayerRole.CREWMATE
                myWord = if (roleInfo.word != null) {
                    Word(
                        display = roleInfo.word,
                        english = roleInfo.wordEnglish ?: "",
                        tagalog = "",
                        category = roleInfo.category,
                        categoryIcon = roleInfo.categoryIcon
                    )
                } else null
                categoryHint = roleInfo.category
                categoryIcon = roleInfo.categoryIcon

                emitPlaying(GamePhase.WORD_REVEAL)
            } catch (e: Exception) {
                _uiState.value = OnlineGameUiState.Error(e.message ?: "Failed to get role")
            }
        }

        // Observe room state changes
        viewModelScope.launch {
            roomManager.observeCurrentRound(roomCode).collect { roundData ->
                val phase = roundData["phase"] as? String ?: return@collect
                val timerEndTime = (roundData["timerEndTime"] as? Long) ?: 0L

                when (phase) {
                    "discussion" -> {
                        val remaining = ((timerEndTime - System.currentTimeMillis()) / 1000).toInt().coerceAtLeast(0)
                        totalSeconds = remaining
                        startTimer(remaining)
                        emitPlaying(GamePhase.DISCUSSION)
                    }
                    "voting" -> {
                        timerJob?.cancel()
                        hasVoted = false
                        emitPlaying(GamePhase.VOTING)
                    }
                    "impostor_guess" -> {
                        timerJob?.cancel()
                        emitPlaying(GamePhase.IMPOSTOR_GUESS)
                    }
                    "results" -> {
                        timerJob?.cancel()
                        emitPlaying(GamePhase.RESULTS)
                    }
                }
            }
        }

        // Observe players
        viewModelScope.launch {
            roomManager.observePlayers(roomCode).collect { players ->
                val current = _uiState.value
                if (current is OnlineGameUiState.Playing) {
                    _uiState.value = current.copy(players = players)
                }
            }
        }

        // Observe results
        viewModelScope.launch {
            roomManager.observeResults(roomCode).collect { results ->
                if (results.isNotEmpty()) {
                    val winner = when (results["winner"] as? String) {
                        "crewmates" -> Winner.CREWMATES
                        "impostors" -> Winner.IMPOSTORS
                        else -> null
                    }
                    val word = results["word"] as? String
                    val current = _uiState.value
                    if (current is OnlineGameUiState.Playing) {
                        _uiState.value = current.copy(
                            phase = GamePhase.RESULTS,
                            winner = winner,
                            wordReveal = word
                        )
                    }
                }
            }
        }
    }

    fun onWordRevealed() {
        emitPlaying(GamePhase.DISCUSSION)
    }

    fun submitVote(targetId: String) {
        hasVoted = true
        emitPlaying(GamePhase.VOTING)
        viewModelScope.launch {
            try {
                functionsClient.submitVote(roomCode, targetId)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun submitImpostorGuess(guess: String) {
        viewModelScope.launch {
            try {
                functionsClient.impostorGuess(roomCode, guess)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun resetRoom() {
        viewModelScope.launch {
            try {
                functionsClient.resetRoom(roomCode)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    private fun startTimer(seconds: Int) {
        timerJob?.cancel()
        val remaining = MutableStateFlow(seconds)
        timerJob = viewModelScope.launch {
            var secs = seconds
            while (secs > 0) {
                delay(1000)
                secs--
                val current = _uiState.value
                if (current is OnlineGameUiState.Playing) {
                    _uiState.value = current.copy(remainingSeconds = secs)
                }
            }
        }
    }

    private fun emitPlaying(phase: GamePhase) {
        val uid = authManager.currentUid ?: return
        val current = _uiState.value
        val players = if (current is OnlineGameUiState.Playing) current.players else emptyList()
        val remainingSeconds = if (current is OnlineGameUiState.Playing) current.remainingSeconds else totalSeconds

        _uiState.value = OnlineGameUiState.Playing(
            phase = phase,
            players = players,
            myRole = myRole,
            myWord = myWord,
            categoryHint = categoryHint,
            categoryIcon = categoryIcon,
            remainingSeconds = remainingSeconds,
            totalSeconds = totalSeconds,
            hasVoted = hasVoted,
            voteResult = null,
            winner = null,
            wordReveal = null,
            isMyTurnToGuess = myRole == PlayerRole.IMPOSTOR && phase == GamePhase.IMPOSTOR_GUESS
        )
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
