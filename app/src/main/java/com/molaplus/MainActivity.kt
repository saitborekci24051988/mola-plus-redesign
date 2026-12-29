package com.molaplus

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.molaplus.auto.MolaAutoManager
import com.molaplus.data.MolaPreferencesRepository
import com.molaplus.location.MolaSpeedTracker
import com.molaplus.ui.MolaViewModel
import com.molaplus.ui.home.MolaHomeScreen
import com.molaplus.ui.home.MolaModule
import com.molaplus.ui.maps.MolaMapsWebScreen
import com.molaplus.ui.player.MolaMediaCatalog
import com.molaplus.ui.player.MolaMediaCategory
import com.molaplus.ui.player.MolaMediaItem
import com.molaplus.ui.player.MolaPlayerScreen
import com.molaplus.ui.player.MolaPlayerUiState
import com.molaplus.ui.settings.MolaSettingsScreen
import com.molaplus.ui.speed.MolaSpeedometerScreen
import com.molaplus.ui.theme.MolaPlusTheme
import com.molaplus.voice.MolaVoiceAssistant
import com.molaplus.update.MolaUpdateChecker
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class MolaDestination { HOME, SETTINGS, PLAYER, MAPS_WEB, SPEEDOMETER }

class MainActivity : ComponentActivity() {
    private var voiceAssistant: MolaVoiceAssistant? = null
    private var speedTracker: MolaSpeedTracker? = null
    private var autoManager: MolaAutoManager? = null
    private var onMicPermissionGranted: (() -> Unit)? = null
    private var onLocationPermissionResult: ((Boolean) -> Unit)? = null

    private val micPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onMicPermissionGranted?.invoke()
    }

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        onLocationPermissionResult?.invoke(granted)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = MolaPreferencesRepository(applicationContext)
        val manager = MolaAutoManager(this)
        autoManager = manager
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = MolaViewModel(repo) as T
        }
        setContent {
            val vm: MolaViewModel = viewModel(factory = factory)
            val uiState by vm.uiState.collectAsStateWithLifecycle()
            val scope = rememberCoroutineScope()
            var destination by remember { mutableStateOf(MolaDestination.HOME) }
            var currentSpeedKmh by remember { mutableIntStateOf(0) }
            var maxSpeedKmh by remember { mutableIntStateOf(0) }
            var hasLocationPerm by remember {
                mutableStateOf(
                    ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                )
            }
            var playerState by remember {
                val first = MolaMediaCatalog.radioStations.first()
                mutableStateOf(
                    MolaPlayerUiState(
                        title = first.title,
                        subtitle = first.channelOrSource,
                        currentUrl = first.url,
                        isPlaying = false,
                        upNext = MolaMediaCatalog.radioStations
                    )
                )
            }

            fun openCategory(category: MolaMediaCategory) {
                val list = MolaMediaCatalog.itemsFor(category)
                val first = list.first()
                playerState = playerState.copy(
                    title = first.title,
                    subtitle = first.channelOrSource,
                    currentUrl = first.url,
                    isPlaying = true,
                    upNext = list
                )
                if (category == MolaMediaCategory.RADIO) {
                    scope.launch { repo.setLastRadioStation(first.title) }
                }
                destination = MolaDestination.PLAYER
            }

            fun playItem(item: MolaMediaItem) {
                playerState = playerState.copy(
                    title = item.title,
                    subtitle = item.channelOrSource,
                    currentUrl = item.url,
                    isPlaying = true
                )
                if (item.channelOrSource == "Radyo") {
                    scope.launch { repo.setLastRadioStation(item.title) }
                }
            }

            fun nextInList() {
                val list = playerState.upNext
                if (list.isEmpty()) return
                val idx = list.indexOfFirst { it.title == playerState.title }
                playItem(list[(idx + 1) % list.size])
            }

            DisposableEffect(Unit) {
                manager.observeConnection(this@MainActivity) { isConnected, _ ->
                    vm.updateAutoHealth(isConnected = isConnected, isHealthy = true)
                }
                onDispose { manager.stopObserving() }
            }

            DisposableEffect(hasLocationPerm, uiState.homeState.useMiles) {
                val tracker = MolaSpeedTracker(applicationContext) { kmh ->
                    currentSpeedKmh = kmh
                    if (kmh > maxSpeedKmh) maxSpeedKmh = kmh
                    val displayed = if (uiState.homeState.useMiles) (kmh * 0.621371f).roundToInt() else kmh
                    vm.updateSpeedAndWeather(displayed, uiState.homeState.weatherLabel)
                }
                speedTracker = tracker
                if (hasLocationPerm) tracker.start()
                onDispose {
                    tracker.stop()
                    speedTracker = null
                }
            }

            DisposableEffect(Unit) {
                val assistant = MolaVoiceAssistant(
                    context = applicationContext,
                    onListeningChanged = { listening ->
                        if (uiState.homeState.isAssistantListening != listening) vm.toggleVoiceAssistant()
                    },
                    onCommand = { cmd ->
                        when (cmd) {
                            "tv" -> openCategory(MolaMediaCategory.TV)
                            "youtube" -> openCategory(MolaMediaCategory.YOUTUBE)
                            "radio" -> openCategory(MolaMediaCategory.RADIO)
                            "maps" -> destination = MolaDestination.MAPS_WEB
                            "settings" -> destination = MolaDestination.SETTINGS
                            "pause" -> playerState = playerState.copy(isPlaying = false)
                        }
                    }
                )
                voiceAssistant = assistant
                onDispose {
                    assistant.release()
                    voiceAssistant = null
                }
            }

            MolaPlusTheme(accentColor = uiState.accentColor) {
                when (destination) {
                    MolaDestination.HOME -> MolaHomeScreen(
                        state = uiState.homeState.copy(
                            nowPlayingTitle = playerState.title,
                            isPlaying = playerState.isPlaying
                        ),
                        onModuleClick = { module ->
                            when (module) {
                                MolaModule.SETTINGS -> destination = MolaDestination.SETTINGS
                                MolaModule.TV -> openCategory(MolaMediaCategory.TV)
                                MolaModule.YOUTUBE -> openCategory(MolaMediaCategory.YOUTUBE)
                                MolaModule.RADIO -> openCategory(MolaMediaCategory.RADIO)
                                MolaModule.MAPS_WEB -> destination = MolaDestination.MAPS_WEB
                                MolaModule.SPEEDOMETER -> destination = MolaDestination.SPEEDOMETER
                            }
                        },
                        onVoiceAssistantClick = {
                            val startAction = {
                                val assistant = voiceAssistant
                                if (assistant != null) {
                                    if (uiState.homeState.isAssistantListening) assistant.stopListening()
                                    else {
                                        assistant.speak(assistant.greetingForTimeOfDay())
                                        assistant.startListening()
                                    }
                                }
                            }
                            if (ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) startAction()
                            else {
                                onMicPermissionGranted = startAction
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                        onPlayPauseClick = {
                            playerState = playerState.copy(isPlaying = !playerState.isPlaying)
                        },
                        onNextTrackClick = { nextInList() }
                    )
                    MolaDestination.SETTINGS -> MolaSettingsScreen(
                        selectedAccent = uiState.accentColor,
                        useMiles = uiState.homeState.useMiles,
                        drivingAlertsEnabled = uiState.drivingAlertsEnabled,
                        steeringKeyAction = uiState.steeringKeyAction,
                        isAutoHealthy = uiState.isAutoHealthy,
                    currentVersion = MolaUpdateChecker.currentVersionName(this@MainActivity),
                                        onCheckForUpdate = { MolaUpdateChecker.downloadLatestApk(this@MainActivity) },
                        onAccentChange = vm::setAccentColor,
                        onUseMilesChange = vm::setUseMiles,
                        onDrivingAlertsChange = vm::setDrivingAlerts,
                        onSteeringKeyChange = vm::setSteeringKeyAction,
                        onRepairAndroidAuto = { autoManager?.openAndroidAutoSettings() },
                        onBack = { destination = MolaDestination.HOME }
                    )
                    MolaDestination.PLAYER -> MolaPlayerScreen(
                        state = playerState,
                        onBack = { destination = MolaDestination.HOME },
                        onTogglePlayPause = { playerState = playerState.copy(isPlaying = !playerState.isPlaying) },
                        onNextClick = { nextInList() },
                        onToggleRepeat = { playerState = playerState.copy(isRepeatEnabled = !playerState.isRepeatEnabled) },
                        onToggleSubtitles = { playerState = playerState.copy(subtitlesEnabled = !playerState.subtitlesEnabled) },
                        onCycleQuality = { playerState = playerState.copy(quality = when (playerState.quality) { "Oto" -> "480p"; "480p" -> "720p"; "720p" -> "1080p"; else -> "Oto" }) },
                        onCycleSpeed = { playerState = playerState.copy(speed = when (playerState.speed) { "1x" -> "1.25x"; "1.25x" -> "1.5x"; "1.5x" -> "2x"; else -> "1x" }) },
                        onCycleSleepTimer = { playerState = playerState.copy(sleepTimerMinutes = when (playerState.sleepTimerMinutes) { null -> 15; 15 -> 30; 30 -> 60; else -> null }) },
                        onSelectUpNext = { item -> playItem(item) }
                    )
                    MolaDestination.MAPS_WEB -> MolaMapsWebScreen(
                        onBack = { destination = MolaDestination.HOME }
                    )
                    MolaDestination.SPEEDOMETER -> MolaSpeedometerScreen(
                        speedKmh = currentSpeedKmh,
                        maxSpeedKmh = maxSpeedKmh,
                        useMiles = uiState.homeState.useMiles,
                        hasLocationPermission = hasLocationPerm,
                        onRequestPermission = {
                            onLocationPermissionResult = { granted ->
                                hasLocationPerm = granted
                                if (granted) speedTracker?.start()
                            }
                            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                        },
                        onResetMaxSpeed = { maxSpeedKmh = 0 },
                        onBack = { destination = MolaDestination.HOME }
                    )
                }
            }
        }
    }
}
