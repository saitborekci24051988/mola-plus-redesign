package com.molaplus.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.molaplus.ui.theme.MolaPalette

enum class MolaModule(val title: String, val subtitle: String, val icon: ImageVector) {
    TV("TV", "Canlı kanallar", Icons.Rounded.LiveTv),
    YOUTUBE("Video", "YouTube oynatıcı", Icons.Rounded.PlayCircle),
    RADIO("Radyo", "Son dinlenen", Icons.Rounded.Radio),
    MAPS_WEB("Harita & Web", "Rota ve arama", Icons.Rounded.Map),
    SPEEDOMETER("Hız", "Canlı gösterge", Icons.Rounded.Speed),
    SETTINGS("Ayarlar", "Renk ve araç", Icons.Rounded.Tune)
}

data class MolaHomeUiState(
    val speedValue: Int = 0,
    val useMiles: Boolean = false,
    val weatherLabel: String = "Açık • 14°",
    val isCarConnected: Boolean = true,
    val isAssistantListening: Boolean = false,
    val nowPlayingTitle: String = "Son dinlenen radyo hazır",
    val nowPlayingSubtitle: String = "Oynatmak için dokunun",
    val isPlaying: Boolean = false
)

@Composable
fun MolaHomeScreen(
    state: MolaHomeUiState,
    onModuleClick: (MolaModule) -> Unit,
    onVoiceAssistantClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextTrackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.screenWidthDp > configuration.screenHeightDp

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        if (isLandscape) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(modifier = Modifier.weight(0.42f).fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
                    MolaStatusHeader(state) { onModuleClick(MolaModule.SPEEDOMETER) }
                    Spacer(modifier = Modifier.height(12.dp))
                    MolaVoiceAssistantCard(state.isAssistantListening, onVoiceAssistantClick)
                    Spacer(modifier = Modifier.height(12.dp))
                    MolaNowPlayingBar(state, onPlayPauseClick, onNextTrackClick)
                }
                MolaModuleGrid(2, onModuleClick, Modifier.weight(0.58f).fillMaxHeight())
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MolaStatusHeader(state) { onModuleClick(MolaModule.SPEEDOMETER) }
                MolaVoiceAssistantCard(state.isAssistantListening, onVoiceAssistantClick)
                MolaModuleGrid(2, onModuleClick, Modifier.weight(1f))
                MolaNowPlayingBar(state, onPlayPauseClick, onNextTrackClick)
            }
        }
    }
}

@Composable
private fun MolaStatusHeader(state: MolaHomeUiState, onSpeedClick: () -> Unit) {
    val unit = if (state.useMiles) "mph" else "km/s"
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column {
            Text("Mola+", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(if (state.isCarConnected) MolaPalette.StatusSuccess else MolaPalette.StatusWarning))
                Text(if (state.isCarConnected) "Araç ekranı bağlı" else "Telefon modu", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Surface(
            modifier = Modifier.clip(RoundedCornerShape(16.dp)).clickable(onClick = onSpeedClick),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${state.speedValue} $unit", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text(state.weatherLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun MolaVoiceAssistantCard(isListening: Boolean, onClick: () -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    val gradient = Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.surfaceVariant))
    Surface(
        modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp).clip(RoundedCornerShape(22.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, primary.copy(alpha = if (isListening) 0.9f else 0.4f))
    ) {
        Row(modifier = Modifier.background(gradient).padding(horizontal = 18.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(primary), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Mic, "Sesli Asistan", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(26.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(if (isListening) "Dinliyorum..." else "Sesli Asistan", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text("“Bana bir şey öner” veya rota söyleyin", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun MolaModuleGrid(columns: Int, onModuleClick: (MolaModule) -> Unit, modifier: Modifier = Modifier) {
    LazyVerticalGrid(columns = GridCells.Fixed(columns), modifier = modifier, horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(MolaModule.entries) { module ->
            Surface(
                modifier = Modifier.fillMaxWidth().heightIn(min = 104.dp).clip(RoundedCornerShape(22.dp)).clickable { onModuleClick(module) },
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                        Icon(module.icon, module.title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Column {
                        Text(module.title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                        Text(module.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun MolaNowPlayingBar(state: MolaHomeUiState, onPlayPauseClick: () -> Unit, onNextTrackClick: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceVariant, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.GraphicEq, null, tint = MaterialTheme.colorScheme.primary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(state.nowPlayingTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(state.nowPlayingSubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onPlayPauseClick, modifier = Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary)) {
                Icon(if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, if (state.isPlaying) "Duraklat" else "Oynat", tint = MaterialTheme.colorScheme.onPrimary)
            }
            IconButton(onClick = onNextTrackClick, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Rounded.SkipNext, "Sonraki", tint = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}
