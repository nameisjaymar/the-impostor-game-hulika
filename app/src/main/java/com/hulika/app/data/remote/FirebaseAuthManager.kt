package com.hulika.app.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseAuthManager @Inject constructor() {
    private val auth = FirebaseAuth.getInstance()

    val currentUser: FirebaseUser? get() = auth.currentUser
    val currentUid: String? get() = auth.currentUser?.uid

    suspend fun signInAnonymously(): FirebaseUser {
        if (auth.currentUser != null) return auth.currentUser!!

        val result = auth.signInAnonymously().await()
        return result.user ?: throw Exception("Anonymous sign-in failed")
    }

    fun isSignedIn(): Boolean = auth.currentUser != null
}
