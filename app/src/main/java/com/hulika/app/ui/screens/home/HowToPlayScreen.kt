package com.hulika.app.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HowToPlayScreen(navController: NavController) {
    val steps = listOf(
        "🎮" to "Create or Join a Room\nMag-create ng room o mag-join gamit ang 6-letter code.",
        "👥" to "Wait for Players\nKailangan ng 4-12 players para magsimula. The more, the merrier!",
        "🔒" to "Peek at Your Card\nLahat may secret word — EXCEPT the impostor! If impostor ka, makikita mo lang ang category.",
        "🗣️" to "Discussion Time\nMag-tanungan kayo! Ask questions na related sa word. Ang impostor? Mag-bluff lang nang mabuti!",
        "🗳️" to "Vote!\nSino sa tingin mo ang impostor? Vote na! Majority vote = eliminated.",
        "🕵️" to "Impostor's Last Chance\nKapag na-vote out ang impostor, may ONE chance pa siya to guess the word! Pag tama, impostor wins!",
        "🏆" to "Win Conditions\n• Crewmates win: lahat ng impostor na-vote out!\n• Impostor wins: naka-survive hanggang 2 na lang ang players, o na-guess ang word!"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("How to Play") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Paano Maglaro?",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )

            steps.forEachIndexed { index, (icon, text) ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(16.dp)) {
                        Text(text = icon, fontSize = 32.sp, modifier = Modifier.size(48.dp))
                        Column(modifier = Modifier.padding(start = 12.dp)) {
                            Text(
                                text = "Step ${index + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = text,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
