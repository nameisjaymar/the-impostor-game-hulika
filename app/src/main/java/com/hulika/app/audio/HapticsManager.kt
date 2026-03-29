package com.hulika.app.audio

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.hulika.app.data.local.SettingsDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HapticsManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsDataStore: SettingsDataStore
) {
    private val scope = CoroutineScope(Dispatchers.Main)
    private val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        manager.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    private fun vibrate(milliseconds: Long, amplitude: Int = VibrationEffect.DEFAULT_AMPLITUDE) {
        scope.launch {
            val enabled = settingsDataStore.hapticsEnabled.first()
            if (enabled && vibrator.hasVibrator()) {
                val effect = VibrationEffect.createOneShot(milliseconds, amplitude)
                vibrator.vibrate(effect)
            }
        }
    }

    fun impostorReveal() {
        // Strong dramatic vibration for impostor reveal
        scope.launch {
            val enabled = settingsDataStore.hapticsEnabled.first()
            if (enabled && vibrator.hasVibrator()) {
                val pattern = longArrayOf(0, 100, 50, 100, 50, 200)
                val amplitudes = intArrayOf(0, 128, 0, 128, 0, 255)
                val effect = VibrationEffect.createWaveform(pattern, amplitudes, -1)
                vibrator.vibrate(effect)
            }
        }
    }

    fun lightTap() = vibrate(30, 100)
    fun mediumTap() = vibrate(50, 150)
    fun vote() = vibrate(100, 200)
    fun success() = vibrate(80, 128)
    fun error() = vibrate(200, 255)
}
