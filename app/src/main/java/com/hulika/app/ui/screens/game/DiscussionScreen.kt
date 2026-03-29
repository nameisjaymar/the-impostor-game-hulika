package com.hulika.app.ui.screens.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hulika.app.data.model.Player
import com.hulika.app.data.model.Word
import com.hulika.app.ui.components.CountdownTimer
import com.hulika.app.ui.components.HuliKaButton
import com.hulika.app.ui.components.PlayerAvatar
import com.hulika.app.ui.components.WordPeekCard
import com.hulika.app.ui.theme.CrewmateGreen

@Composable
fun DiscussionScreen(
    players: List<Player>,
    word: Word?,
    isImpostor: Boolean,
    categoryHint: String,
    remainingSeconds: Int,
    totalSeconds: Int,
    speakingPlayers: Set<String> = emptySet(),
    onCallVote: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CountdownTimer(
            remainingSeconds = remainingSeconds,
            totalSeconds = totalSeconds
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Peekable word card (smaller version)
        WordPeekCard(
            word = word,
            isImpostor = isImpostor,
            categoryHint = categoryHint,
            modifier = Modifier.height(120.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Players",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth()
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 8.dp)
        ) {
            items(players) { player ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    PlayerAvatar(
                        avatar = player.avatar,
                        size = 52.dp,
                        isEliminated = !player.isAlive,
                        isSpeaking = player.id in speakingPlayers
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (player.id in speakingPlayers) {
                            Text(
                                text = "🔊",
                                fontSize = 10.sp,
                                modifier = Modifier.padding(end = 2.dp)
                            )
                        }
                        Text(
                            text = player.name,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            color = if (player.id in speakingPlayers) {
                                CrewmateGreen
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }
        }

        HuliKaButton(
            text = "🗳️ Call Vote!",
            onClick = onCallVote,
            color = MaterialTheme.colorScheme.tertiary
        )
    }
}
