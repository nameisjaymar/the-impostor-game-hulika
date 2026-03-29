package com.hulika.app.ui.screens.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.sp
import com.hulika.app.ui.components.HuliKaButton
import com.hulika.app.ui.theme.ImpostorRed

@Composable
fun ImpostorGuessScreen(
    impostorName: String,
    categoryHint: String,
    isCurrentPlayerImpostor: Boolean,
    onGuess: (String) -> Unit,
    onSkip: () -> Unit
) {
    var guess by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "🕵️", fontSize = 64.sp)

        Text(
            text = "Impostor Caught!",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Black,
            color = ImpostorRed,
            modifier = Modifier.padding(top = 16.dp)
        )

        Text(
            text = "$impostorName was the impostor!",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (isCurrentPlayerImpostor) {
            Text(
                text = "Last chance! Guess the secret word to win!",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = "Hint: Category is $categoryHint",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = guess,
                onValueChange = { guess = it },
                label = { Text("Your guess...") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            HuliKaButton(
                text = "Submit Guess!",
                onClick = { onGuess(guess) },
                enabled = guess.isNotBlank(),
                color = ImpostorRed
            )
        } else {
            Text(
                text = "The impostor gets one chance to guess the word...",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(24.dp))

            HuliKaButton(
                text = "Skip (Impostor can't guess)",
                onClick = onSkip
            )
        }
    }
}
