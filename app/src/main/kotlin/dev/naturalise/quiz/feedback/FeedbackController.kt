package dev.naturalise.quiz.feedback

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.content.getSystemService
import dev.naturalise.quiz.settings.SettingsSnapshot
import dev.naturalise.quiz.settings.SettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Plays haptic + sound feedback on guess outcome. Reads SettingsStore in the
 * background and caches the latest snapshot so playCorrect/playWrong stay
 * non-suspending and safe to call from a ViewModel's guess() path.
 */
class FeedbackController(
    context: Context,
    settings: SettingsStore,
    scope: CoroutineScope,
) {
    private val appContext = context.applicationContext
    private val snapshot = MutableStateFlow(SettingsSnapshot.DEFAULT)

    private val toneGen: ToneGenerator? by lazy {
        runCatching { ToneGenerator(AudioManager.STREAM_NOTIFICATION, 70) }.getOrNull()
    }

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            appContext.getSystemService<VibratorManager>()?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService<Vibrator>()
        }
    }

    init {
        scope.launch {
            settings.flow.collectLatest { snapshot.value = it }
        }
    }

    fun playCorrect() {
        val s = snapshot.value
        if (s.hapticsEnabled) vibrateOneShot(durationMs = 30)
        if (s.soundEnabled) safeTone(ToneGenerator.TONE_PROP_BEEP, 120)
    }

    fun playWrong() {
        val s = snapshot.value
        if (s.hapticsEnabled) vibrateOneShot(durationMs = 120)
        if (s.soundEnabled) safeTone(ToneGenerator.TONE_PROP_NACK, 200)
    }

    private fun vibrateOneShot(durationMs: Long) {
        val v = vibrator ?: return
        runCatching {
            val effect = VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
            v.vibrate(effect)
        }
    }

    private fun safeTone(tone: Int, durationMs: Int) {
        runCatching { toneGen?.startTone(tone, durationMs) }
    }
}
