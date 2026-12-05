package com.musclelog.app.timer

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

data class RestTimerState(
    val isRunning: Boolean = false,
    val totalSeconds: Int = 90,
    val remainingSeconds: Int = 0
)

@Singleton
class RestTimerController @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var timerJob: Job? = null

    private val _state = MutableStateFlow(RestTimerState())
    val state: StateFlow<RestTimerState> = _state.asStateFlow()

    fun start(seconds: Int) {
        val clamped = seconds.coerceIn(10, 600)
        timerJob?.cancel()
        _state.value = RestTimerState(
            isRunning = true,
            totalSeconds = clamped,
            remainingSeconds = clamped
        )
        startForegroundService(clamped)

        timerJob = scope.launch {
            var remaining = clamped
            while (remaining > 0) {
                delay(1000L)
                remaining--
                _state.value = _state.value.copy(
                    isRunning = remaining > 0,
                    remainingSeconds = remaining
                )
            }
            onTimerFinished()
        }
    }

    fun addSeconds(delta: Int) {
        val current = _state.value
        if (!current.isRunning) return
        val nextRemaining = (current.remainingSeconds + delta).coerceIn(1, 600)
        start(nextRemaining)
    }

    fun stop() {
        timerJob?.cancel()
        timerJob = null
        _state.value = _state.value.copy(isRunning = false, remainingSeconds = 0)
        stopForegroundService()
    }

    private fun onTimerFinished() {
        vibrateDone()
        stopForegroundService()
    }

    private fun startForegroundService(seconds: Int) {
        runCatching {
            val intent = Intent(context, RestTimerService::class.java).apply {
                action = RestTimerService.ACTION_START
                putExtra(RestTimerService.EXTRA_SECONDS, seconds)
            }
            ContextCompat.startForegroundService(context, intent)
        }
    }

    private fun stopForegroundService() {
        runCatching {
            val intent = Intent(context, RestTimerService::class.java).apply {
                action = RestTimerService.ACTION_STOP
            }
            context.startService(intent)
        }
    }

    @Suppress("DEPRECATION")
    private fun vibrateDone() {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            vibrator?.let {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    it.vibrate(VibrationEffect.createOneShot(300L, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    it.vibrate(300L)
                }
            }
        }
    }
}
