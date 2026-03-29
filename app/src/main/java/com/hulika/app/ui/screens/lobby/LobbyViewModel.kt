package com.hulika.app.ui.screens.lobby

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hulika.app.data.local.SettingsDataStore
import com.hulika.app.data.model.Player
import com.hulika.app.data.remote.CloudFunctionsClient
import com.hulika.app.data.remote.FirebaseAuthManager
import com.hulika.app.data.remote.FirebaseRoomManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface LobbyUiState {
    data object Loading : LobbyUiState
    data class Ready(
        val roomCode: String,
        val players: List<Player>,
        val isHost: Boolean,
        val roomStatus: String
    ) : LobbyUiState
    data class Error(val message: String) : LobbyUiState
}

@HiltViewModel
class LobbyViewModel @Inject constructor(
    private val authManager: FirebaseAuthManager,
    private val roomManager: FirebaseRoomManager,
    private val functionsClient: CloudFunctionsClient,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow<LobbyUiState>(LobbyUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private var currentRoomCode: String? = null

    fun observeRoom(roomCode: String) {
        currentRoomCode = roomCode
        viewModelScope.launch {
            try {
                // Ensure signed in
                authManager.signInAnonymously()
                val uid = authManager.currentUid ?: return@launch

                // Observe players
                roomManager.observePlayers(roomCode).collect { players ->
                    val isHost = players.any { it.id == uid && it.isHost }
                    _uiState.value = LobbyUiState.Ready(
                        roomCode = roomCode,
                        players = players,
                        isHost = isHost,
                        roomStatus = "lobby"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = LobbyUiState.Error(e.message ?: "Unknown error")
            }
        }

        // Also observe room status
        viewModelScope.launch {
            roomManager.observeRoomStatus(roomCode).collect { status ->
                val current = _uiState.value
                if (current is LobbyUiState.Ready) {
                    _uiState.value = current.copy(roomStatus = status)
                }
            }
        }
    }

    fun createRoom(
        maxImpostors: Int,
        timerMinutes: Int,
        categoryFilter: String,
        mode: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                authManager.signInAnonymously()
                val name = settingsDataStore.displayName.first().ifEmpty { "Player" }
                val avatar = settingsDataStore.avatar.first()

                val roomCode = functionsClient.createRoom(
                    playerName = name,
                    playerAvatar = avatar,
                    maxImpostors = maxImpostors,
                    timerMinutes = timerMinutes,
                    categoryFilter = categoryFilter,
                    mode = mode
                )
                onSuccess(roomCode)
            } catch (e: Exception) {
                onError(e.message ?: "Ay! Hindi ma-create ang room. Try again!")
            }
        }
    }

    fun joinRoom(
        roomCode: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                authManager.signInAnonymously()
                val name = settingsDataStore.displayName.first().ifEmpty { "Player" }
                val avatar = settingsDataStore.avatar.first()

                functionsClient.joinRoom(roomCode, name, avatar)
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Ay! Hindi maka-join. Try again!")
            }
        }
    }

    fun startGame(
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val roomCode = currentRoomCode ?: return
        viewModelScope.launch {
            try {
                functionsClient.startGame(roomCode)
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Hindi ma-start ang game!")
            }
        }
    }
}
