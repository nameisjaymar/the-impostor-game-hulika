package com.hulika.app.ui.screens.passplay

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hulika.app.data.model.GamePhase
import com.hulika.app.data.model.GameState
import com.hulika.app.data.model.Player
import com.hulika.app.data.model.PlayerRole
import com.hulika.app.data.model.VoteResult
import com.hulika.app.data.model.Winner
import com.hulika.app.data.repository.WordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PassPlayViewModel @Inject constructor(
    private val wordRepository: WordRepository
) : ViewModel() {

    private val _gameState = MutableStateFlow(GameState())
    val gameState = _gameState.asStateFlow()

    private val _currentRevealIndex = MutableStateFlow(0)
    val currentRevealIndex = _currentRevealIndex.asStateFlow()

    private val _currentVoterIndex = MutableStateFlow(0)
    val currentVoterIndex = _currentVoterIndex.asStateFlow()

    private val _remainingSeconds = MutableStateFlow(0)
    val remainingSeconds = _remainingSeconds.asStateFlow()

    private val _lastVoteResult = MutableStateFlow<VoteResult?>(null)
    val lastVoteResult = _lastVoteResult.asStateFlow()

    private var timerJob: Job? = null
    private val votesThisRound = mutableMapOf<String, String>()

    fun startGame(
        playerNames: List<String>,
        impostorCount: Int,
        timerMinutes: Int,
        category: String
    ) {
        val word = wordRepository.getRandomWord(category)

        val players = playerNames.mapIndexed { index, name ->
            Player(
                id = "local_$index",
                name = name,
                avatar = listOf(
                    "carabao", "jeepney", "tarsier", "sari_sari", "balut",
                    "barong", "sampaguita", "walis", "tsinelas", "lechon",
                    "adobo", "parol", "bangka", "kalesa", "bahay_kubo", "tinikling"
                )[index % 16]
            )
        }

        // Randomly assign impostors
        val impostorIndices = players.indices.shuffled().take(impostorCount)
        val playersWithRoles = players.mapIndexed { index, player ->
            if (index in impostorIndices) {
                player.copy(role = PlayerRole.IMPOSTOR)
            } else {
                player.copy(role = PlayerRole.CREWMATE)
            }
        }

        val impostorIds = playersWithRoles
            .filter { it.role == PlayerRole.IMPOSTOR }
            .map { it.id }
            .toSet()

        _gameState.value = GameState(
            phase = GamePhase.WORD_REVEAL,
            players = playersWithRoles,
            currentWord = word,
            impostorIds = impostorIds,
            timerSeconds = timerMinutes * 60
        )
        _currentRevealIndex.value = 0
    }

    fun nextReveal() {
        val nextIndex = _currentRevealIndex.value + 1
        if (nextIndex >= _gameState.value.players.size) {
            // All players have seen their cards, start discussion
            _gameState.update { it.copy(phase = GamePhase.DISCUSSION) }
            startTimer()
        } else {
            _currentRevealIndex.value = nextIndex
        }
    }

    private fun startTimer() {
        _remainingSeconds.value = _gameState.value.timerSeconds
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_remainingSeconds.value > 0) {
                delay(1000)
                _remainingSeconds.update { it - 1 }
            }
            // Timer ran out, auto-start voting
            startVoting()
        }
    }

    fun startVoting() {
        timerJob?.cancel()
        votesThisRound.clear()
        _currentVoterIndex.value = 0
        _gameState.update { it.copy(phase = GamePhase.VOTING) }
    }

    fun submitVote(voterId: String, targetId: String) {
        votesThisRound[voterId] = targetId

        val alivePlayers = _gameState.value.players.filter { it.isAlive }
        val nextVoterIdx = _currentVoterIndex.value + 1

        if (nextVoterIdx >= alivePlayers.size) {
            // All votes are in, tally
            tallyVotes()
        } else {
            _currentVoterIndex.value = nextVoterIdx
        }
    }

    private fun tallyVotes() {
        val voteCounts = mutableMapOf<String, Int>()
        votesThisRound.values.forEach { targetId ->
            voteCounts[targetId] = (voteCounts[targetId] ?: 0) + 1
        }

        val maxVotes = voteCounts.values.maxOrNull() ?: 0
        val topVoted = voteCounts.filter { it.value == maxVotes }.keys

        // If tie, no one is eliminated (or pick the first, game rule varies)
        val eliminatedId = if (topVoted.size == 1) topVoted.first() else null

        if (eliminatedId != null) {
            val eliminatedPlayer = _gameState.value.players.find { it.id == eliminatedId }!!
            val voters = votesThisRound.filter { it.value == eliminatedId }.keys.toList()

            _lastVoteResult.value = VoteResult(
                targetId = eliminatedId,
                targetName = eliminatedPlayer.name,
                voteCount = maxVotes,
                wasImpostor = eliminatedPlayer.role == PlayerRole.IMPOSTOR,
                voters = voters.map { id ->
                    _gameState.value.players.find { it.id == id }?.name ?: id
                }
            )

            // Mark player as eliminated
            _gameState.update { state ->
                state.copy(
                    phase = GamePhase.VOTE_RESULT,
                    players = state.players.map { player ->
                        if (player.id == eliminatedId) player.copy(isAlive = false)
                        else player
                    }
                )
            }
        } else {
            // Tie — no elimination, back to discussion
            _lastVoteResult.value = VoteResult(
                targetId = "",
                targetName = "Tie! No one eliminated!",
                voteCount = maxVotes,
                wasImpostor = false
            )
            _gameState.update { it.copy(phase = GamePhase.VOTE_RESULT) }
        }
    }

    fun processVoteResult() {
        val state = _gameState.value
        val result = _lastVoteResult.value ?: return

        // Check win conditions
        val aliveImpostors = state.players.filter { it.isAlive && it.role == PlayerRole.IMPOSTOR }
        val aliveCrewmates = state.players.filter { it.isAlive && it.role == PlayerRole.CREWMATE }

        when {
            // All impostors eliminated
            aliveImpostors.isEmpty() -> {
                _gameState.update {
                    it.copy(phase = GamePhase.RESULTS, winner = Winner.CREWMATES)
                }
            }
            // Impostor was just caught — give them a chance to guess
            result.wasImpostor && result.targetId.isNotEmpty() && aliveImpostors.isNotEmpty() -> {
                // If there are still other impostors alive, game continues
                // Otherwise, go to impostor guess
                if (state.impostorIds.all { id ->
                        state.players.find { it.id == id }?.isAlive == false
                    }) {
                    _gameState.update {
                        it.copy(phase = GamePhase.RESULTS, winner = Winner.CREWMATES)
                    }
                } else {
                    // Continue the game
                    _gameState.update { it.copy(phase = GamePhase.DISCUSSION) }
                    startTimer()
                }
            }
            // Caught an impostor — give last guess opportunity
            result.wasImpostor && result.targetId.isNotEmpty() -> {
                _gameState.update { it.copy(phase = GamePhase.IMPOSTOR_GUESS) }
            }
            // Impostors outnumber or equal crewmates
            aliveImpostors.size >= aliveCrewmates.size -> {
                _gameState.update {
                    it.copy(phase = GamePhase.RESULTS, winner = Winner.IMPOSTORS)
                }
            }
            // Game continues
            else -> {
                _gameState.update { it.copy(phase = GamePhase.DISCUSSION) }
                startTimer()
            }
        }
    }

    fun impostorGuess(guess: String) {
        val word = _gameState.value.currentWord ?: return
        val isCorrect = guess.trim().equals(word.display.trim(), ignoreCase = true)

        _gameState.update {
            it.copy(
                phase = GamePhase.RESULTS,
                winner = if (isCorrect) Winner.IMPOSTORS else Winner.CREWMATES,
                impostorGuessWord = guess
            )
        }
    }

    fun skipImpostorGuess() {
        _gameState.update {
            it.copy(phase = GamePhase.RESULTS, winner = Winner.CREWMATES)
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
