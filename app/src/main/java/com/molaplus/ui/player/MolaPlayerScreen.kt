package com.molaplus.ui.player

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

data class MolaMediaItem(val id: String, val title: String, val channelOrSource: String, val durationLabel: String)

data class MolaPlayerUiState(
    val title: String = "Seçili yayın",
    val subtitle: String = "YouTube • Türkçe dublaj",
    val isPlaying: Boolean = true,
    val isRepeatEnabled: Boolean = false,
    val quality: String = "1080p",
    val speed: String = "1x",
    val audioLanguage: String = "Türkçe",
    val subtitlesEnabled: Boolean = false,
    val sleepTimerMinutes: Int? = null,
    val upNext: List<MolaMediaItem> = emptyList()
)

@Composable
fun MolaPlayerScreen(
    state: MolaPlayerUiState,
    onBack: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextClick: () -> Unit,
    onToggleRepeat: () -> Unit,
    onToggleSubtitles: () -> Unit,
    onCycleQuality: () -> Unit,
    onCycleSpeed: () -> Unit,
    onCycleSleepTimer: () -> Unit,
    onSelectUpNext: (MolaMediaItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var controlsVisible by remember { mutableStateOf(true) }
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(22.dp)).background(Color.Black).clickable { controlsVisible = !controlsVisible }) {
                if (controlsVisible) {
                    Row(modifier = Modifier.fillMaxWidth().align(Alignment.TopStart).background(Color.Black.copy(alpha = 0.55f)).padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) { Icon(Icons.Rounded.ArrowBack, "Geri", tint = Color.White) }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(state.title, style = MaterialTheme.typography.titleMedium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${state.subtitle} • ${state.audioLanguage}", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.78f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Row(modifier = Modifier.align(Alignment.Center), horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onToggleRepeat, modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.55f))) {
                            Icon(Icons.Rounded.Repeat, "Tekrarla", tint = if (state.isRepeatEnabled) MaterialTheme.colorScheme.primary else Color.White)
                        }
                        IconButton(onClick = onTogglePlayPause, modifier = Modifier.size(64.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary)) {
                            Icon(if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, if (state.isPlaying) "Duraklat" else "Oynat", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(32.dp))
                        }
                        IconButton(onClick = onNextClick, modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.55f))) {
                            Icon(Icons.Rounded.SkipNext, "Sonraki", tint = Color.White)
                        }
                    }
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                item { FilterChip(selected = true, onClick = onCycleQuality, label = { Text("Kalite: ${state.quality}") }) }
                item { FilterChip(selected = state.speed != "1x", onClick = onCycleSpeed, label = { Text("Hız: ${state.speed}") }) }
                item { FilterChip(selected = state.subtitlesEnabled, onClick = onToggleSubtitles, label = { Text(if (state.subtitlesEnabled) "Altyazı: Açık" else "Altyazı: Kapalı") }) }
                item { FilterChip(selected = state.sleepTimerMinutes != null, onClick = onCycleSleepTimer, label = { Text(state.sleepTimerMinutes?.let { "Uyku: $it dk" } ?: "Uyku zamanlayıcısı") }) }
            }
            if (state.upNext.isNotEmpty()) {
                Text("Sıradaki", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    items(state.upNext, key = { it.id }) { item ->
                        Surface(modifier = Modifier.widthIn(min = 180.dp, max = 230.dp).clip(RoundedCornerShape(16.dp)).clickable { onSelectUpNext(item) }, shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(item.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${item.channelOrSource} • ${item.durationLabel}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}
