package com.hulika.app.ui.screens.home

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hulika.app.R
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.hulika.app.data.model.AVATAR_OPTIONS
import com.hulika.app.navigation.Routes
import com.hulika.app.ui.components.HuliKaButton
import com.hulika.app.ui.components.HuliKaOutlinedButton
import com.hulika.app.ui.components.HuliKaSecondaryButton
import com.hulika.app.ui.components.PlayerAvatar

@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val displayName by viewModel.displayName.collectAsState()
    val avatar by viewModel.avatar.collectAsState()
    var showNameDialog by remember { mutableStateOf(false) }
    var showAvatarDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Image picker launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            // Take persistable permission so the URI survives app restarts
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) { }
            viewModel.setAvatar(uri.toString())
            showAvatarDialog = false
        }
    }

    // Show name dialog on first launch
    if (displayName.isEmpty()) {
        showNameDialog = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(48.dp))

        // Logo
        androidx.compose.foundation.Image(
            painter = painterResource(R.drawable.logo_hulika),
            contentDescription = "Huli Ka Logo",
            modifier = Modifier.height(140.dp)
        )
        Text(
            text = "THE IMPOSTOR GAME",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Huli Ka!",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 2.dp)
        )
        Text(
            text = "Hanapin ang Impostor!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
            modifier = Modifier.padding(top = 2.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Player info
        AnimatedVisibility(visible = displayName.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlayerAvatar(
                    avatar = avatar,
                    size = 56.dp,
                    onClick = { showAvatarDialog = true }
                )
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Tap avatar to change",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }
        }

        // Main buttons
        HuliKaButton(
            text = "🎮  Create Room",
            onClick = { navController.navigate(Routes.CREATE_ROOM) },
            enabled = displayName.isNotEmpty()
        )
        Spacer(modifier = Modifier.height(12.dp))

        HuliKaSecondaryButton(
            text = "🚪  Join Room",
            onClick = { navController.navigate(Routes.JOIN_ROOM) },
            enabled = displayName.isNotEmpty()
        )
        Spacer(modifier = Modifier.height(12.dp))

        HuliKaOutlinedButton(
            text = "📱  Pass & Play (Kasama Mode)",
            onClick = { navController.navigate(Routes.PASS_PLAY_SETUP) },
            enabled = displayName.isNotEmpty()
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Secondary buttons
        TextButton(
            onClick = { navController.navigate(Routes.HOW_TO_PLAY) }
        ) {
            Text("❓ How to Play")
        }

        TextButton(
            onClick = { showNameDialog = true }
        ) {
            Text("✏️ Change Name")
        }
    }

    // Name entry dialog
    if (showNameDialog) {
        var nameInput by remember { mutableStateOf(displayName) }
        AlertDialog(
            onDismissRequest = {
                if (displayName.isNotEmpty()) showNameDialog = false
            },
            title = {
                Text(
                    text = if (displayName.isEmpty()) "Ano pangalan mo, besh?" else "Change Display Name",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { if (it.length <= 16) nameInput = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (nameInput.isNotBlank()) {
                            viewModel.setDisplayName(nameInput.trim())
                            showNameDialog = false
                        }
                    },
                    enabled = nameInput.isNotBlank()
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                if (displayName.isNotEmpty()) {
                    TextButton(onClick = { showNameDialog = false }) {
                        Text("Cancel")
                    }
                }
            }
        )
    }

    // Avatar picker dialog
    if (showAvatarDialog) {
        AlertDialog(
            onDismissRequest = { showAvatarDialog = false },
            title = { Text("Pick Your Avatar", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    // Upload from gallery button
                    OutlinedButton(
                        onClick = { imagePickerLauncher.launch("image/*") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                        Text("  Upload from Gallery", modifier = Modifier.padding(start = 4.dp))
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Or pick a preset:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(200.dp)
                    ) {
                        items(AVATAR_OPTIONS) { avatarOption ->
                            PlayerAvatar(
                                avatar = avatarOption,
                                size = 56.dp,
                                isSelected = avatarOption == avatar,
                                onClick = {
                                    viewModel.setAvatar(avatarOption)
                                    showAvatarDialog = false
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAvatarDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}
