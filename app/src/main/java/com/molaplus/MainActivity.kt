package com.molaplus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.molaplus.data.MolaPreferencesRepository
import com.molaplus.ui.MolaViewModel
import com.molaplus.ui.home.MolaHomeScreen
import com.molaplus.ui.home.MolaModule
import com.molaplus.ui.maps.MolaMapsWebScreen
import com.molaplus.ui.player.MolaMediaItem
import com.molaplus.ui.player.MolaPlayerScreen
import com.molaplus.ui.player.MolaPlayerUiState
import com.molaplus.ui.settings.MolaSettingsScreen
import com.molaplus.ui.theme.MolaPlusTheme

private enum class MolaDestination { HOME, SETTINGS, PLAYER, MAPS_WEB }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = MolaPreferencesRepository(applicationContext)
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = MolaViewModel(repo) as T
        }
        setContent {
            val vm: MolaViewModel = viewModel(factory = factory)
            val uiState by vm.uiState.collectAsStateWithLifecycle()
            var destination by remember { mutableStateOf(MolaDestination.HOME) }
            var playerState by remember {
                mutableStateOf(
                    MolaPlayerUiState(
                        title = "Mola+ Yayın",
                        subtitle = "TV / YouTube",
                        upNext = listOf(
                            MolaMediaItem("1", "Canlı Haber", "TV", "CANLI"),
                            MolaMediaItem("2", "Yol Müzikleri", "YouTube", "42:10"),
                            MolaMediaItem("3", "Son Dinlenen Radyo", "Radyo", "CANLI")
                        )
                    )
                )
            }
            MolaPlusTheme(accentColor = uiState.accentColor) {
                when (destination) {
                    MolaDestination.HOME -> MolaHomeScreen(
                        state = uiState.homeState,
                        onModuleClick = { module ->
                            destination = when (module) {
                                MolaModule.SETTINGS -> MolaDestination.SETTINGS
                                MolaModule.TV, MolaModule.YOUTUBE, MolaModule.RADIO -> MolaDestination.PLAYER
                                MolaModule.MAPS_WEB -> MolaDestination.MAPS_WEB
                            }
                        },
                        onVoiceAssistantClick = vm::toggleVoiceAssistant,
                        onPlayPauseClick = vm::togglePlayPause,
                        onNextTrackClick = {}
                    )
                    MolaDestination.SETTINGS -> MolaSettingsScreen(
                        selectedAccent = uiState.accentColor,
                        useMiles = uiState.homeState.useMiles,
                        drivingAlertsEnabled = uiState.drivingAlertsEnabled,
                        steeringKeyAction = uiState.steeringKeyAction,
                        isAutoHealthy = uiState.isAutoHealthy,
                        onAccentChange = vm::setAccentColor,
                        onUseMilesChange = vm::setUseMiles,
                        onDrivingAlertsChange = vm::setDrivingAlerts,
                        onSteeringKeyChange = vm::setSteeringKeyAction,
                        onRepairAndroidAuto = {},
                        onBack = { destination = MolaDestination.HOME }
                    )
                    MolaDestination.PLAYER -> MolaPlayerScreen(
                        state = playerState,
                        onBack = { destination = MolaDestination.HOME },
                        onTogglePlayPause = { playerState = playerState.copy(isPlaying = !playerState.isPlaying) },
                        onNextClick = {},
                        onToggleRepeat = { playerState = playerState.copy(isRepeatEnabled = !playerState.isRepeatEnabled) },
                        onToggleSubtitles = { playerState = playerState.copy(subtitlesEnabled = !playerState.subtitlesEnabled) },
                        onCycleQuality = { playerState = playerState.copy(quality = when (playerState.quality) { "480p" -> "720p"; "720p" -> "1080p"; else -> "480p" }) },
                        onCycleSpeed = { playerState = playerState.copy(speed = when (playerState.speed) { "1x" -> "1.25x"; "1.25x" -> "1.5x"; "1.5x" -> "2x"; else -> "1x" }) },
                        onCycleSleepTimer = { playerState = playerState.copy(sleepTimerMinutes = when (playerState.sleepTimerMinutes) { null -> 15; 15 -> 30; 30 -> 60; else -> null }) },
                        onSelectUpNext = { item -> playerState = playerState.copy(title = item.title, subtitle = item.channelOrSource) }
                    )
                MolaDestination.MAPS_WEB -> MolaMapsWebScreen(onBack = { destination = MolaDestination.HOME })
                }
            }
        }
    }
}
