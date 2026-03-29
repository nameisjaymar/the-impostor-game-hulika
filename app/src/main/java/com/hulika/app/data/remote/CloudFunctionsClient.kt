package com.hulika.app.data.remote

import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CloudFunctionsClient @Inject constructor() {
    private val functions = FirebaseFunctions.getInstance()

    suspend fun createRoom(
        playerName: String,
        playerAvatar: String,
        maxImpostors: Int,
        timerMinutes: Int,
        categoryFilter: String,
        mode: String
    ): String {
        val data = hashMapOf(
            "playerName" to playerName,
            "playerAvatar" to playerAvatar,
            "maxImpostors" to maxImpostors,
            "timerMinutes" to timerMinutes,
            "categoryFilter" to categoryFilter,
            "mode" to mode
        )
        val result = functions.getHttpsCallable("createRoom").call(data).await()
        val roomCode = (result.data as? Map<*, *>)?.get("roomCode") as? String
        return roomCode ?: throw Exception("Failed to create room")
    }

    suspend fun joinRoom(roomCode: String, playerName: String, playerAvatar: String) {
        val data = hashMapOf(
            "roomCode" to roomCode,
            "playerName" to playerName,
            "playerAvatar" to playerAvatar
        )
        functions.getHttpsCallable("joinRoom").call(data).await()
    }

    suspend fun startGame(roomCode: String) {
        val data = hashMapOf("roomCode" to roomCode)
        functions.getHttpsCallable("startGame").call(data).await()
    }

    data class RoleInfo(
        val role: String,
        val word: String?,
        val wordEnglish: String?,
        val category: String,
        val categoryIcon: String
    )

    suspend fun getMyRole(roomCode: String): RoleInfo {
        val data = hashMapOf("roomCode" to roomCode)
        val result = functions.getHttpsCallable("getMyRole").call(data).await()
        val map = result.data as? Map<*, *> ?: throw Exception("Invalid response")
        return RoleInfo(
            role = map["role"] as? String ?: "crewmate",
            word = map["word"] as? String,
            wordEnglish = map["wordEnglish"] as? String,
            category = map["category"] as? String ?: "",
            categoryIcon = map["categoryIcon"] as? String ?: ""
        )
    }

    suspend fun submitVote(roomCode: String, targetId: String) {
        val data = hashMapOf(
            "roomCode" to roomCode,
            "targetId" to targetId
        )
        functions.getHttpsCallable("submitVote").call(data).await()
    }

    suspend fun impostorGuess(roomCode: String, guess: String): Boolean {
        val data = hashMapOf(
            "roomCode" to roomCode,
            "guess" to guess
        )
        val result = functions.getHttpsCallable("impostorGuess").call(data).await()
        val map = result.data as? Map<*, *>
        return map?.get("correct") as? Boolean ?: false
    }

    suspend fun resetRoom(roomCode: String) {
        val data = hashMapOf("roomCode" to roomCode)
        functions.getHttpsCallable("resetRoom").call(data).await()
    }
}
