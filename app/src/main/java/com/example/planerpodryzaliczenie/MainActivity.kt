package com.example.planerpodryzaliczenie

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.planerpodryzaliczenie.data.settings.SettingsRepository
import com.example.planerpodryzaliczenie.domain.model.AppSettings
import com.example.planerpodryzaliczenie.domain.model.ThemeMode
import com.example.planerpodryzaliczenie.ui.navigation.TravelPlannerAppUi
import com.example.planerpodryzaliczenie.ui.theme.PlanerPodróżyZaliczenieTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by settingsRepository.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
            val darkTheme = when (settings.theme) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            PlanerPodróżyZaliczenieTheme(darkTheme = darkTheme) {
                TravelPlannerAppUi()
            }
        }
    }
}
