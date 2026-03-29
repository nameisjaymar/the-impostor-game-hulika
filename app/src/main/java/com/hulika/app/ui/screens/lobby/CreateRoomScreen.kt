package com.hulika.app.ui.screens.lobby

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.hulika.app.ui.components.HuliKaButton
import com.hulika.app.util.Constants

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateRoomScreen(navController: NavController) {
    var impostorCount by remember { mutableIntStateOf(1) }
    var timerMinutes by remember { mutableIntStateOf(5) }
    var selectedCategory by remember { mutableStateOf("all") }
    var isLocalMode by remember { mutableStateOf(false) }

    val categories = listOf(
        "all" to "All",
        "food" to "🍜 Pagkain",
        "places" to "📍 Lugar",
        "celebrities" to "🌟 Sikat",
        "movies_tv" to "🎬 Pelikula",
        "music" to "🎵 Kanta",
        "culture" to "🎉 Kultura",
        "slang" to "💬 Kalye",
        "international" to "🌏 Alam Mo 'To"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Room") },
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
                .verticalScroll(rememberScrollState())
        ) {
            // Impostor count
            Text(
                text = "Number of Impostors",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Constants.IMPOSTOR_OPTIONS.forEach { count ->
                    FilterChip(
                        selected = impostorCount == count,
                        onClick = { impostorCount = count },
                        label = { Text("$count") },
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Timer
            Text(
                text = "Round Timer: $timerMinutes minutes",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Slider(
                value = timerMinutes.toFloat(),
                onValueChange = { timerMinutes = it.toInt() },
                valueRange = 3f..10f,
                steps = 6,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Category
            Text(
                text = "Word Category",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Column(
                modifier = Modifier.padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                categories.chunked(3).forEach { row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        row.forEach { (id, label) ->
                            FilterChip(
                                selected = selectedCategory == id,
                                onClick = { selectedCategory = id },
                                label = { Text(label, maxLines = 1) },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Mode toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !isLocalMode,
                    onClick = { isLocalMode = false },
                    label = { Text("🌐 Online") },
                    shape = RoundedCornerShape(12.dp)
                )
                FilterChip(
                    selected = isLocalMode,
                    onClick = { isLocalMode = true },
                    label = { Text("📱 Kasama Mode") },
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            HuliKaButton(
                text = "Create Room! 🎉",
                onClick = {
                    // TODO: Create room via Firebase, navigate to lobby
                    navController.navigate("lobby/DEMO01")
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
