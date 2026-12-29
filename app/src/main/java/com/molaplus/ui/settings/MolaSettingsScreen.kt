package com.molaplus.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.molaplus.ui.theme.MolaPalette

enum class SteeringKeyAction(val label: String) {
    OFF("Kapalı"),
    NEXT("Sonraki"),
    PREVIOUS("Önceki")
}

@Composable
fun MolaSettingsScreen(
    selectedAccent: Color,
    useMiles: Boolean,
    drivingAlertsEnabled: Boolean,
    steeringKeyAction: SteeringKeyAction,
    isAutoHealthy: Boolean,
currentVersion: String = "1.6",
    onAccentChange: (Color) -> Unit,
    onUseMilesChange: (Boolean) -> Unit,
    onDrivingAlertsChange: (Boolean) -> Unit,
    onSteeringKeyChange: (SteeringKeyAction) -> Unit,
    onRepairAndroidAuto: () -> Unit,
    onCheckForUpdate: () -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hsv = remember(selectedAccent) {
        val array = FloatArray(3)
        android.graphics.Color.colorToHSV(
            android.graphics.Color.argb(
                255,
                (selectedAccent.red * 255).toInt(),
                (selectedAccent.green * 255).toInt(),
                (selectedAccent.blue * 255).toInt()
            ),
            array
        )
        array
    }
    var hue by remember(selectedAccent) { mutableFloatStateOf(hsv[0]) }

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.ArrowBack, "Geri", tint = MaterialTheme.colorScheme.onBackground)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ayarlar", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
            }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (isAutoHealthy) MolaPalette.StatusSuccess.copy(alpha = 0.4f) else MolaPalette.StatusWarning.copy(alpha = 0.6f))
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(if (isAutoHealthy) Icons.Rounded.CheckCircle else Icons.Rounded.Build, null, tint = if (isAutoHealthy) MolaPalette.StatusSuccess else MolaPalette.StatusWarning)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (isAutoHealthy) "Android Auto hazır" else "Android Auto onarımı gerekli", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(if (isAutoHealthy) "Araç ekranında görünür durumda" else "Ayarlarınız silinmeden onarılır", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                                  Button(onClick = onRepairAndroidAuto) { Text("Ayarlar") }
                }
            }
            SettingsSectionCard("Uygulama güncellemesi") {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Mola+ v$currentVersion", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text("En son sürüm APK dosyasını GitHub'dan indir", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(onClick = onCheckForUpdate) {
                        Icon(Icons.Rounded.SystemUpdate, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Güncelle")
                    }
                }
            }
            SettingsSectionCard("Ekran rengi") {
                Text("Seçilen renk telefon ve araç ekranında anlık güncellenir.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(MolaPalette.AccentPresets) { preset ->
                        val isSelected = selectedAccent == preset.primary
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onAccentChange(preset.primary) }) {
                            Box(
                                modifier = Modifier.size(44.dp).clip(CircleShape).background(preset.primary).border(if (isSelected) 3.dp else 1.dp, if (isSelected) Color.White else MaterialTheme.colorScheme.outline, CircleShape),
                                contentAlignment = Alignment.Center
                            ) { if (isSelected) Icon(Icons.Rounded.Check, null, tint = preset.onPrimary, modifier = Modifier.size(20.dp)) }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(preset.label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("Ton ayarı", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Slider(value = hue, onValueChange = { newHue -> hue = newHue; onAccentChange(Color(android.graphics.Color.HSVToColor(floatArrayOf(newHue, 0.72f, 0.88f)))) }, valueRange = 0f..360f)
                TextButton(onClick = { onAccentChange(MolaPalette.DefaultCopper.primary) }, modifier = Modifier.align(Alignment.End)) { Text("Varsayılan bakıra dön") }
            }
            SettingsSectionCard("Sürüş ve kontroller") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Hız ve sarsıntı uyarıları", style = MaterialTheme.typography.titleMedium)
                        Text("Kasis, ani fren ve sert virajlarda sesli uyarı", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = drivingAlertsEnabled, onCheckedChange = onDrivingAlertsChange)
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outline)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Hız birimi", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !useMiles, onClick = { onUseMilesChange(false) }, label = { Text("km/s") })
                        FilterChip(selected = useMiles, onClick = { onUseMilesChange(true) }, label = { Text("mph") })
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outline)
                Text("Direksiyon tuşuyla asistan", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SteeringKeyAction.entries.forEach { action ->
                        FilterChip(selected = steeringKeyAction == action, onClick = { onSteeringKeyChange(action) }, label = { Text(action.label) })
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}
