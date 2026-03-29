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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hulika.app.data.model.Word
import com.hulika.app.ui.components.HuliKaButton
import com.hulika.app.ui.components.WordPeekCard

@Composable
fun PassPlayRevealScreen(
    playerName: String,
    playerIndex: Int,
    totalPlayers: Int,
    word: Word?,
    isImpostor: Boolean,
    categoryHint: String,
    onNext: () -> Unit
) {
    var hasViewed by remember(playerIndex) { mutableStateOf(false) }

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
            text = playerName,
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 4.dp)
        )
        Text(
            text = "(Player ${playerIndex + 1} of $totalPlayers)",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
        )

        Spacer(modifier = Modifier.height(32.dp))

        WordPeekCard(
            word = word,
            isImpostor = isImpostor,
            categoryHint = categoryHint
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Tap the card to peek, then tap again to hide.\nDon't let anyone else see!",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        HuliKaButton(
            text = if (playerIndex < totalPlayers - 1) "Done! Pass to Next Player ➡️" else "Everyone's Ready! Start! 🚀",
            onClick = onNext
        )
    }
}
