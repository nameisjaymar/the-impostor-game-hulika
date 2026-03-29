package com.hulika.app.ui.screens.passplay

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hulika.app.data.model.Player
import com.hulika.app.ui.components.HuliKaButton
import com.hulika.app.ui.screens.game.VotingScreen

@Composable
fun PassPlayVoteWrapper(
    voterName: String,
    players: List<Player>,
    currentPlayerId: String,
    onVote: (String) -> Unit
) {
    var isReady by remember(voterName) { mutableStateOf(false) }

    if (!isReady) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "📱 Pass the phone to:",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Text(
                text = voterName,
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Time to vote! Sino sa tingin mo ang impostor?",
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(24.dp))

            HuliKaButton(
                text = "I'm ready to vote!",
                onClick = { isReady = true }
            )
        }
    } else {
        VotingScreen(
            players = players,
            currentPlayerId = currentPlayerId,
            hasVoted = false,
            onVote = onVote
        )
    }
}
