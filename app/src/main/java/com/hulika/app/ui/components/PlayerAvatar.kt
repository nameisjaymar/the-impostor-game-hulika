package com.hulika.app.ui.components

import android.net.Uri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.hulika.app.data.model.AVATAR_EMOJIS
import com.hulika.app.ui.theme.CrewmateGreen
import com.hulika.app.ui.theme.EliminatedGray

@Composable
fun PlayerAvatar(
    avatar: String,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    isEliminated: Boolean = false,
    isSelected: Boolean = false,
    isSpeaking: Boolean = false,
    borderColor: Color = MaterialTheme.colorScheme.primary,
    onClick: (() -> Unit)? = null
) {
    val isCustomImage = avatar.startsWith("content://") || avatar.startsWith("file://")
    val bgColor = if (isEliminated) {
        EliminatedGray.copy(alpha = 0.3f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    // Pulsing animation for speaking indicator
    val speakingTransition = rememberInfiniteTransition(label = "speaking")
    val speakingAlpha by speakingTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "speaking_alpha"
    )
    val speakingBorderWidth by speakingTransition.animateFloat(
        initialValue = 2f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "speaking_border"
    )

    val borderModifier = when {
        isSpeaking -> Modifier
            .border(speakingBorderWidth.dp, CrewmateGreen.copy(alpha = speakingAlpha), CircleShape)
            .shadow(8.dp, CircleShape, ambientColor = CrewmateGreen, spotColor = CrewmateGreen)
        isSelected -> Modifier.border(3.dp, borderColor, CircleShape)
        else -> Modifier
    }

    Box(
        modifier = modifier
            .size(size)
            .then(borderModifier)
            .clip(CircleShape)
            .background(bgColor)
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick)
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isCustomImage) {
            AsyncImage(
                model = Uri.parse(avatar),
                contentDescription = "Avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
            )
        } else {
            val emoji = AVATAR_EMOJIS[avatar] ?: "🐵"
            Text(
                text = emoji,
                fontSize = (size.value * 0.5f).sp
            )
        }
    }
}
