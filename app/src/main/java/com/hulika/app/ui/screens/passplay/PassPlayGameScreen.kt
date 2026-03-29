package com.hulika.app.ui.screens.passplay

import androidx.compose.animation.AnimatedContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.hulika.app.data.model.GamePhase
import com.hulika.app.data.model.PlayerRole
import com.hulika.app.navigation.Routes
import com.hulika.app.ui.screens.game.DiscussionScreen
import com.hulika.app.ui.screens.game.ImpostorGuessScreen
import com.hulika.app.ui.screens.game.ResultsScreen
import com.hulika.app.ui.screens.game.VotingScreen

@Composable
fun PassPlayGameScreen(
    navController: NavController,
    playerNames: List<String>,
    impostorCount: Int,
    timerMinutes: Int,
    category: String,
    viewModel: PassPlayViewModel = hiltViewModel()
) {
    val gameState by viewModel.gameState.collectAsState()
    val currentRevealIndex by viewModel.currentRevealIndex.collectAsState()
    val remainingSeconds by viewModel.remainingSeconds.collectAsState()

    // Start the game when this screen first loads
    LaunchedEffect(Unit) {
        if (gameState.phase == GamePhase.LOBBY) {
            viewModel.startGame(
                playerNames = playerNames,
                impostorCount = impostorCount,
                timerMinutes = timerMinutes,
                category = category
            )
        }
    }

    AnimatedContent(
        targetState = gameState.phase,
        label = "game_phase"
    ) { phase ->
        when (phase) {
            GamePhase.WORD_REVEAL -> {
                val currentPlayer = gameState.players.getOrNull(currentRevealIndex)
                if (currentPlayer != null) {
                    PassPlayRevealScreen(
                        playerName = currentPlayer.name,
                        playerIndex = currentRevealIndex,
                        totalPlayers = gameState.players.size,
                        word = if (currentPlayer.role == PlayerRole.IMPOSTOR) null else gameState.currentWord,
                        isImpostor = currentPlayer.role == PlayerRole.IMPOSTOR,
                        categoryHint = gameState.currentWord?.category ?: "",
                        onNext = { viewModel.nextReveal() }
                    )
                }
            }

            GamePhase.DISCUSSION -> {
                DiscussionScreen(
                    players = gameState.players,
                    word = null,
                    isImpostor = false,
                    categoryHint = "",
                    remainingSeconds = remainingSeconds,
                    totalSeconds = gameState.timerSeconds,
                    onCallVote = { viewModel.startVoting() }
                )
            }

            GamePhase.VOTING -> {
                val currentVoterIndex by viewModel.currentVoterIndex.collectAsState()
                val currentVoter = gameState.players.filter { it.isAlive }.getOrNull(currentVoterIndex)
                if (currentVoter != null) {
                    PassPlayVoteWrapper(
                        voterName = currentVoter.name,
                        players = gameState.players,
                        currentPlayerId = currentVoter.id,
                        onVote = { targetId -> viewModel.submitVote(currentVoter.id, targetId) }
                    )
                }
            }

            GamePhase.VOTE_RESULT -> {
                val voteResult by viewModel.lastVoteResult.collectAsState()
                voteResult?.let { result ->
                    VoteResultScreen(
                        result = result,
                        onContinue = { viewModel.processVoteResult() }
                    )
                }
            }

            GamePhase.IMPOSTOR_GUESS -> {
                val caughtImpostor = gameState.players.find {
                    it.role == PlayerRole.IMPOSTOR && !it.isAlive
                }
                ImpostorGuessScreen(
                    impostorName = caughtImpostor?.name ?: "Impostor",
                    categoryHint = gameState.currentWord?.category ?: "",
                    isCurrentPlayerImpostor = true,
                    onGuess = { viewModel.impostorGuess(it) },
                    onSkip = { viewModel.skipImpostorGuess() }
                )
            }

            GamePhase.RESULTS -> {
                gameState.currentWord?.let { word ->
                    ResultsScreen(
                        winner = gameState.winner!!,
                        word = word,
                        players = gameState.players,
                        onPlayAgain = {
                            navController.navigate(Routes.PASS_PLAY_SETUP) {
                                popUpTo(Routes.HOME)
                            }
                        },
                        onLeave = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.HOME) { inclusive = true }
                            }
                        }
                    )
                }
            }

            else -> {}
        }
    }
}
