package com.hulika.app.ui.screens.passplay

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.hulika.app.navigation.Routes
import com.hulika.app.ui.components.HuliKaButton
import com.hulika.app.util.Constants

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PassPlaySetupScreen(
    navController: NavController
) {
    // Pre-fill with 4 player names so the game is immediately startable
    val playerNames = remember {
        mutableStateListOf("Player 1", "Player 2", "Player 3", "Player 4")
    }
    var impostorCount by remember { mutableIntStateOf(1) }
    var timerMinutes by remember { mutableIntStateOf(5) }
    var selectedCategory by remember { mutableStateOf("all") }

    val categories = listOf(
        "all" to "All",
        "food" to "🍜 Food",
        "places" to "📍 Places",
        "celebrities" to "🌟 Celebs",
        "movies_tv" to "🎬 Movies",
        "music" to "🎵 Music",
        "culture" to "🎉 Culture",
        "slang" to "💬 Slang",
        "international" to "🌏 International"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pass & Play Setup") },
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
        ) {
            Text(
                text = "Add Players (${playerNames.size}/${Constants.MAX_PLAYERS})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(playerNames) { index, name ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { playerNames[index] = it },
                            label = { Text("Player ${index + 1}") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        if (playerNames.size > 1) {
                            IconButton(onClick = { playerNames.removeAt(index) }) {
                                Icon(Icons.Default.Close, contentDescription = "Remove")
                            }
                        }
                    }
                }

                if (playerNames.size < Constants.MAX_PLAYERS) {
                    item {
                        OutlinedButton(
                            onClick = { playerNames.add("Player ${playerNames.size + 1}") },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null)
                            Text("  Add Player", modifier = Modifier.padding(start = 4.dp))
                        }
                    }
                }
            }

            // Settings
            Text(
                text = "Impostors: $impostorCount",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Constants.IMPOSTOR_OPTIONS.forEach { count ->
                    FilterChip(
                        selected = impostorCount == count,
                        onClick = { impostorCount = count },
                        label = { Text("$count") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Timer: $timerMinutes min",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Slider(
                value = timerMinutes.toFloat(),
                onValueChange = { timerMinutes = it.toInt() },
                valueRange = 3f..10f,
                steps = 6
            )

            Text(
                text = "Category",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach { (id, label) ->
                    FilterChip(
                        selected = selectedCategory == id,
                        onClick = { selectedCategory = id },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val validPlayers = playerNames.filter { it.isNotBlank() }

            HuliKaButton(
                text = "Start Game! 🎮 (${validPlayers.size} players)",
                onClick = {
                    val playersArg = validPlayers.joinToString(",")
                    navController.navigate(
                        Routes.passPlayGame(playersArg, impostorCount, timerMinutes, selectedCategory)
                    ) {
                        popUpTo(Routes.PASS_PLAY_SETUP) { inclusive = true }
                    }
                },
                enabled = validPlayers.size >= Constants.MIN_PLAYERS && impostorCount < validPlayers.size,
                modifier = Modifier.padding(bottom = 24.dp)
            )
        }
    }
}
