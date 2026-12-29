package com.molaplus.ui

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.molaplus.data.MolaPreferencesRepository
import com.molaplus.ui.home.MolaHomeUiState
import com.molaplus.ui.settings.SteeringKeyAction
import com.molaplus.ui.theme.MolaPalette
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MolaAppUiState(
    val accentColor: Color = MolaPalette.DefaultCopper.primary,
    val drivingAlertsEnabled: Boolean = true,
    val steeringKeyAction: SteeringKeyAction = SteeringKeyAction.NEXT,
    val isAutoHealthy: Boolean = true,
    val homeState: MolaHomeUiState = MolaHomeUiState()
)

private data class RuntimeUiState(
    val speedValue: Int = 0,
    val weatherLabel: String = "Açık • 14°",
    val isCarConnected: Boolean = true,
    val isAutoHealthy: Boolean = true,
    val isAssistantListening: Boolean = false,
    val isPlaying: Boolean = false
)

class MolaViewModel(
    private val prefsRepo: MolaPreferencesRepository
) : ViewModel() {

    private val runtimeState = MutableStateFlow(RuntimeUiState())

    val uiState: StateFlow<MolaAppUiState> = combine(
        prefsRepo.prefsFlow,
        runtimeState
    ) { prefs, runtime ->
        MolaAppUiState(
            accentColor = prefs.accentColor,
            drivingAlertsEnabled = prefs.drivingAlertsEnabled,
            steeringKeyAction = prefs.steeringKeyAction,
            isAutoHealthy = runtime.isAutoHealthy,
            homeState = MolaHomeUiState(
                speedValue = runtime.speedValue,
                useMiles = prefs.useMiles,
                weatherLabel = runtime.weatherLabel,
                isCarConnected = runtime.isCarConnected,
                isAssistantListening = runtime.isAssistantListening,
                nowPlayingTitle = prefs.lastRadioStation,
                nowPlayingSubtitle = if (runtime.isPlaying) "Çalıyor" else "Oynatmak için dokunun",
                isPlaying = runtime.isPlaying
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MolaAppUiState()
    )

    fun setAccentColor(color: Color) = viewModelScope.launch { prefsRepo.setAccentColor(color) }
    fun setUseMiles(useMiles: Boolean) = viewModelScope.launch { prefsRepo.setUseMiles(useMiles) }
    fun setDrivingAlerts(enabled: Boolean) = viewModelScope.launch { prefsRepo.setDrivingAlerts(enabled) }
    fun setSteeringKeyAction(action: SteeringKeyAction) = viewModelScope.launch { prefsRepo.setSteeringKeyAction(action) }
    fun togglePlayPause() { runtimeState.update { it.copy(isPlaying = !it.isPlaying) } }
    fun toggleVoiceAssistant() { runtimeState.update { it.copy(isAssistantListening = !it.isAssistantListening) } }
    fun updateSpeedAndWeather(speed: Int, weather: String) { runtimeState.update { it.copy(speedValue = speed, weatherLabel = weather) } }
    fun updateAutoHealth(isConnected: Boolean, isHealthy: Boolean) { runtimeState.update { it.copy(isCarConnected = isConnected, isAutoHealthy = isHealthy) } }
}
