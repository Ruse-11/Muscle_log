package com.musclelog.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.musclelog.app.data.prefs.SettingsRepository
import com.musclelog.app.data.repository.WorkoutRepository
import com.musclelog.app.domain.model.AppSettings
import com.musclelog.app.ui.navigation.MuscleLogNavHost
import com.musclelog.app.ui.theme.MuscleLogTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var workoutRepository: WorkoutRepository

    private val requestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        val stateFlow = combine(
            settingsRepository.settings,
            workoutRepository.observeOpenSession()
        ) { settings, openSession ->
            settings to (openSession != null)
        }

        setContent {
            val combined by stateFlow.collectAsStateWithLifecycle(initialValue = AppSettings() to false)
            val (settings, hasOpenSession) = combined

            LaunchedEffect(settings.keepScreenAwake, hasOpenSession) {
                if (settings.keepScreenAwake && hasOpenSession) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            MuscleLogTheme(themeMode = settings.theme) {
                MuscleLogNavHost()
            }
        }
    }
}
