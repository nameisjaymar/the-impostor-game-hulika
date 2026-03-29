package com.hulika.app.ui.screens.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hulika.app.data.model.Player
import com.hulika.app.data.model.PlayerRole
import com.hulika.app.data.model.Winner
import com.hulika.app.data.model.Word
import com.hulika.app.ui.components.HuliKaButton
import com.hulika.app.ui.components.HuliKaOutlinedButton
import com.hulika.app.ui.components.PlayerAvatar
import com.hulika.app.ui.theme.CrewmateGreen
import com.hulika.app.ui.theme.ImpostorRed

@Composable
fun ResultsScreen(
    winner: Winner,
    word: Word,
    players: List<Player>,
    onPlayAgain: () -> Unit,
    onLeave: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        // Winner announcement
        Text(
            text = if (winner == Winner.CREWMATES) "🎉" else "🕵️",
            fontSize = 64.sp
        )
        Text(
            text = if (winner == Winner.CREWMATES) "CREWMATES WIN!" else "IMPOSTOR WINS!",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Black,
            color = if (winner == Winner.CREWMATES) CrewmateGreen else ImpostorRed,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // The word
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "The secret word was:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Text(
                    text = "${word.categoryIcon} ${word.display}",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Player roles reveal
        Text(
            text = "Player Roles",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth()
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(players) { player ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (player.role == PlayerRole.IMPOSTOR) {
                            ImpostorRed.copy(alpha = 0.15f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PlayerAvatar(avatar = player.avatar, size = 40.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = player.name,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = if (player.role == PlayerRole.IMPOSTOR) "🕵️ Impostor" else "✅ Crewmate",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (player.role == PlayerRole.IMPOSTOR) ImpostorRed else CrewmateGreen
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        HuliKaButton(
            text = "Play Again! 🔄",
            onClick = onPlayAgain
        )
        Spacer(modifier = Modifier.height(8.dp))
        HuliKaOutlinedButton(
            text = "Leave",
            onClick = onLeave
        )
        Spacer(modifier = Modifier.height(16.dp))
    }
}
