package com.hulika.app.data.remote

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.hulika.app.data.model.GamePhase
import com.hulika.app.data.model.GameSettings
import com.hulika.app.data.model.Player
import com.hulika.app.data.model.PlayerRole
import com.hulika.app.data.model.VoteResult
import com.hulika.app.data.model.Winner
import com.hulika.app.data.model.Word
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseRoomManager @Inject constructor() {
    private val db = FirebaseDatabase.getInstance()

    fun observePlayers(roomCode: String): Flow<List<Player>> = callbackFlow {
        val ref = db.getReference("rooms/$roomCode/players")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val players = snapshot.children.mapNotNull { child ->
                    val id = child.key ?: return@mapNotNull null
                    val name = child.child("name").getValue(String::class.java) ?: "Unknown"
                    val avatar = child.child("avatar").getValue(String::class.java) ?: "tarsier"
                    val isHost = child.child("isHost").getValue(Boolean::class.java) ?: false
                    val isAlive = child.child("isAlive").getValue(Boolean::class.java) ?: true
                    val connected = child.child("connected").getValue(Boolean::class.java) ?: true
                    Player(
                        id = id,
                        name = name,
                        avatar = avatar,
                        isHost = isHost,
                        isAlive = isAlive,
                        isConnected = connected
                    )
                }
                trySend(players)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    fun observeRoomStatus(roomCode: String): Flow<String> = callbackFlow {
        val ref = db.getReference("rooms/$roomCode/status")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val status = snapshot.getValue(String::class.java) ?: "lobby"
                trySend(status)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    fun observeCurrentRound(roomCode: String): Flow<Map<String, Any?>> = callbackFlow {
        val ref = db.getReference("rooms/$roomCode/currentRound")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val data = mutableMapOf<String, Any?>()
                snapshot.children.forEach { child ->
                    data[child.key ?: ""] = child.value
                }
                trySend(data)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    fun observeResults(roomCode: String): Flow<Map<String, Any?>> = callbackFlow {
        val ref = db.getReference("rooms/$roomCode/results")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val data = mutableMapOf<String, Any?>()
                snapshot.children.forEach { child ->
                    data[child.key ?: ""] = child.value
                }
                trySend(data)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    suspend fun setPlayerConnected(roomCode: String, playerId: String, connected: Boolean) {
        db.getReference("rooms/$roomCode/players/$playerId/connected").setValue(connected)
    }

    suspend fun leaveRoom(roomCode: String, playerId: String) {
        db.getReference("rooms/$roomCode/players/$playerId").removeValue()
    }
}
