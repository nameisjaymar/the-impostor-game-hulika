package com.hulika.app.ui.screens.game

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.hulika.app.data.model.GamePhase
import com.hulika.app.data.model.PlayerRole
import com.hulika.app.data.model.Winner
import com.hulika.app.data.model.Word
import com.hulika.app.navigation.Routes

@Composable
fun OnlineGameScreen(
    navController: NavController,
    roomCode: String,
    viewModel: GameViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(roomCode) {
        viewModel.initGame(roomCode)
    }

    when (val state = uiState) {
        is OnlineGameUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }

        is OnlineGameUiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Ay! ${state.message}",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        is OnlineGameUiState.Playing -> {
            AnimatedContent(
                targetState = state.phase,
                label = "online_game_phase"
            ) { phase ->
                when (phase) {
                    GamePhase.WORD_REVEAL -> {
                        WordRevealScreen(
                            navController = navController,
                            word = state.myWord,
                            isImpostor = state.myRole == PlayerRole.IMPOSTOR,
                            categoryHint = state.categoryHint,
                            onReady = { viewModel.onWordRevealed() }
                        )
                    }

                    GamePhase.DISCUSSION -> {
                        DiscussionScreen(
                            players = state.players,
                            word = state.myWord,
                            isImpostor = state.myRole == PlayerRole.IMPOSTOR,
                            categoryHint = state.categoryHint,
                            remainingSeconds = state.remainingSeconds,
                            totalSeconds = state.totalSeconds,
                            onCallVote = { /* Vote is triggered server-side by timer */ }
                        )
                    }

                    GamePhase.VOTING -> {
                        VotingScreen(
                            players = state.players,
                            currentPlayerId = "", // Firebase UID would go here
                            hasVoted = state.hasVoted,
                            onVote = { targetId -> viewModel.submitVote(targetId) }
                        )
                    }

                    GamePhase.IMPOSTOR_GUESS -> {
                        ImpostorGuessScreen(
                            impostorName = "The Impostor",
                            categoryHint = state.categoryHint,
                            isCurrentPlayerImpostor = state.isMyTurnToGuess,
                            onGuess = { viewModel.submitImpostorGuess(it) },
                            onSkip = { /* Server handles timeout */ }
                        )
                    }

                    GamePhase.RESULTS -> {
                        val revealWord = state.wordReveal ?: state.myWord?.display ?: ""
                        ResultsScreen(
                            winner = state.winner ?: Winner.CREWMATES,
                            word = Word(
                                display = revealWord,
                                english = "",
                                tagalog = "",
                                category = state.categoryHint,
                                categoryIcon = state.categoryIcon
                            ),
                            players = state.players,
                            onPlayAgain = { viewModel.resetRoom() },
                            onLeave = {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(Routes.HOME) { inclusive = true }
                                }
                            }
                        )
                    }

                    else -> {}
                }
            }
        }
    }
}
