package com.hulika.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.hulika.app.data.local.SettingsDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages game sound effects.
 * Sound files should be placed in res/raw/ as .ogg files.
 * For now, this uses system sounds as placeholders since we don't have
 * custom audio files yet. Add .ogg files to res/raw/ and load them
 * with soundPool.load() for production.
 */
@Singleton
class SoundEffectManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsDataStore: SettingsDataStore
) {
    private val scope = CoroutineScope(Dispatchers.Main)
    private var soundPool: SoundPool? = null

    // Sound IDs (would be loaded from res/raw/ files)
    private var joinSoundId = 0
    private var revealSoundId = 0
    private var voteSoundId = 0
    private var winSoundId = 0
    private var loseSoundId = 0
    private var tickSoundId = 0

    init {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(audioAttributes)
            .build()

        // TODO: Load actual sound files when added to res/raw/
        // joinSoundId = soundPool!!.load(context, R.raw.sfx_join, 1)
        // revealSoundId = soundPool!!.load(context, R.raw.sfx_reveal, 1)
        // etc.
    }

    private fun playSound(soundId: Int) {
        if (soundId == 0) return
        scope.launch {
            val enabled = settingsDataStore.soundEnabled.first()
            if (enabled) {
                soundPool?.play(soundId, 1f, 1f, 1, 0, 1f)
            }
        }
    }

    fun playJoin() = playSound(joinSoundId)
    fun playReveal() = playSound(revealSoundId)
    fun playVote() = playSound(voteSoundId)
    fun playWin() = playSound(winSoundId)
    fun playLose() = playSound(loseSoundId)
    fun playTick() = playSound(tickSoundId)

    fun release() {
        soundPool?.release()
        soundPool = null
    }
}
