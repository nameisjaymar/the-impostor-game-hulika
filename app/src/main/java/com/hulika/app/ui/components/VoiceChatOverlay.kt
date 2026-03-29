package com.hulika.app.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.hulika.app.ui.theme.CrewmateGreen
import com.hulika.app.ui.theme.ImpostorRed
import com.hulika.app.voicechat.WebRtcManager

@Composable
fun VoiceChatOverlay(
    webRtcManager: WebRtcManager,
    roomCode: String,
    modifier: Modifier = Modifier
) {
    val isMuted by webRtcManager.isMuted.collectAsState()
    val isConnected by webRtcManager.isConnected.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // External voice chat fallback
        if (!isConnected) {
            SmallFloatingActionButton(
                onClick = {
                    val url = webRtcManager.getExternalVoiceChatUrl(roomCode)
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    context.startActivity(intent)
                },
                containerColor = MaterialTheme.colorScheme.tertiary
            ) {
                Icon(
                    Icons.Default.Call,
                    contentDescription = "External voice chat"
                )
            }
        }

        // Mic toggle
        FloatingActionButton(
            onClick = { webRtcManager.toggleMute() },
            containerColor = if (isMuted) ImpostorRed else CrewmateGreen,
            modifier = Modifier.size(56.dp)
        ) {
            Icon(
                imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                contentDescription = if (isMuted) "Unmute" else "Mute",
                tint = MaterialTheme.colorScheme.onPrimary
            )
        }

        // Connection status
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isConnected) CrewmateGreen else ImpostorRed)
                )
                Text(
                    text = if (isConnected) "Voice On" else "Voice Off",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}
