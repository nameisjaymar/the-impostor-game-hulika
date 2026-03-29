package com.hulika.app.voicechat

import android.content.Context
import android.util.Log
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * WebRTC Voice Chat Manager using Firebase RTDB for signaling.
 *
 * NOTE: This is a simplified implementation. Full WebRTC requires the
 * org.webrtc native library which has compatibility concerns on newer Android versions.
 *
 * For production, consider using:
 * - io.getstream:stream-webrtc-android for a maintained WebRTC wrapper
 * - Agora.io SDK for turnkey voice chat
 * - Daily.co SDK for simple voice rooms
 *
 * This class provides the signaling infrastructure and a fallback to
 * external voice chat apps (Discord/Google Meet).
 */
@Singleton
class WebRtcManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val db = FirebaseDatabase.getInstance()
    private val TAG = "WebRtcManager"

    private val _isMuted = MutableStateFlow(false)
    val isMuted = _isMuted.asStateFlow()

    private val _isConnected = MutableStateFlow(false)
    val isConnected = _isConnected.asStateFlow()

    private val _speakingPlayers = MutableStateFlow<Set<String>>(emptySet())
    val speakingPlayers = _speakingPlayers.asStateFlow()

    private var roomCode: String? = null
    private var localUid: String? = null
    private var signalingListener: ChildEventListener? = null

    fun initialize(roomCode: String, uid: String) {
        this.roomCode = roomCode
        this.localUid = uid
        Log.d(TAG, "Initialized for room $roomCode, uid $uid")

        // Set up signaling listener
        setupSignaling(roomCode, uid)
    }

    private fun setupSignaling(roomCode: String, uid: String) {
        val signalingRef = db.getReference("rooms/$roomCode/signaling")

        // Register our presence
        signalingRef.child(uid).child("connected").setValue(true)
        signalingRef.child(uid).child("connected").onDisconnect().setValue(false)

        // Listen for other peers
        signalingListener = object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                val peerId = snapshot.key ?: return
                if (peerId == uid) return
                Log.d(TAG, "Peer joined: $peerId")
                // In a full implementation, we'd create a PeerConnection here
                // and exchange SDP offers/answers via Firebase
            }

            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onChildRemoved(snapshot: DataSnapshot) {
                val peerId = snapshot.key ?: return
                Log.d(TAG, "Peer left: $peerId")
            }

            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "Signaling error: ${error.message}")
            }
        }
        signalingRef.addChildEventListener(signalingListener!!)
        _isConnected.value = true
    }

    fun toggleMute() {
        _isMuted.value = !_isMuted.value
        Log.d(TAG, "Mute toggled: ${_isMuted.value}")
        // In a full implementation, this would enable/disable the audio track
    }

    fun setMuted(muted: Boolean) {
        _isMuted.value = muted
    }

    fun disconnect() {
        val code = roomCode ?: return
        val uid = localUid ?: return

        signalingListener?.let {
            db.getReference("rooms/$code/signaling").removeEventListener(it)
        }
        db.getReference("rooms/$code/signaling/$uid").removeValue()

        _isConnected.value = false
        roomCode = null
        localUid = null
        Log.d(TAG, "Disconnected from voice chat")
    }

    /**
     * Generate a deep link to start a Discord or Google Meet call
     * as a fallback when WebRTC is not available.
     */
    fun getExternalVoiceChatUrl(roomCode: String): String {
        // Google Meet doesn't support pre-filled room names via deep links easily,
        // so we'll suggest Discord as the fallback
        return "https://discord.gg/new"
    }
}
