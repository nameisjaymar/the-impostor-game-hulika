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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hulika.app.data.model.VoteResult
import com.hulika.app.ui.components.HuliKaButton
import com.hulika.app.ui.theme.CrewmateGreen
import com.hulika.app.ui.theme.ImpostorRed

@Composable
fun VoteResultScreen(
    result: VoteResult,
    onContinue: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (result.wasImpostor) "🎯" else "😱",
            fontSize = 64.sp
        )

        Text(
            text = result.targetName,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Black,
            modifier = Modifier.padding(top = 16.dp)
        )

        Text(
            text = "was voted out with ${result.voteCount} vote(s)!",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (result.wasImpostor) {
                "They WERE an impostor!"
            } else {
                "They were NOT an impostor! Ay nako!"
            },
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = if (result.wasImpostor) CrewmateGreen else ImpostorRed,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        HuliKaButton(
            text = "Continue",
            onClick = onContinue
        )
    }
}
