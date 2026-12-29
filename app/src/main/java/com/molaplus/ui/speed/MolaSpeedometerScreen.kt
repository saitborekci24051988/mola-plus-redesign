package com.molaplus.ui.speed

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.molaplus.ui.theme.MolaPalette
import kotlin.math.roundToInt

@Composable
fun MolaSpeedometerScreen(
    speedKmh: Int,
    maxSpeedKmh: Int,
    useMiles: Boolean,
    hasLocationPermission: Boolean,
    onRequestPermission: () -> Unit,
    onResetMaxSpeed: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val factor = if (useMiles) 0.621371f else 1f
    val unit = if (useMiles) "mph" else "km/s"
    val maxScale = if (useMiles) 140f else 220f
    val displaySpeed = (speedKmh * factor).roundToInt()
    val displayMax = (maxSpeedKmh * factor).roundToInt()
    val targetSweep = ((displaySpeed / maxScale).coerceIn(0f, 1f)) * 240f
    val animatedSweep by animateFloatAsState(
        targetValue = targetSweep,
        animationSpec = tween(durationMillis = 350),
        label = "speed_sweep"
    )
    val gaugeColor = when {
        speedKmh >= 130 -> MolaPalette.StatusError
        speedKmh >= 100 -> MolaPalette.StatusWarning
        else -> MaterialTheme.colorScheme.primary
    }

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.ArrowBack, "Geri", tint = MaterialTheme.colorScheme.onBackground)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Hız Göstergesi", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
            }

            Box(modifier = Modifier.size(280.dp), contentAlignment = Alignment.Center) {
                val trackColor = MaterialTheme.colorScheme.outline
                Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                    val stroke = 20.dp.toPx()
                    val diameter = size.minDimension - stroke
                    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                    val arcSize = Size(diameter, diameter)
                    drawArc(
                        color = trackColor,
                        startAngle = 150f,
                        sweepAngle = 240f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = gaugeColor,
                        startAngle = 150f,
                        sweepAngle = animatedSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$displaySpeed",
                        fontSize = 68.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = unit,
                        style = MaterialTheme.typography.titleLarge,
                        color = gaugeColor
                    )
                }
            }

            if (!hasLocationPermission) {
                Button(onClick = onRequestPermission, modifier = Modifier.fillMaxWidth()) {
                    Text("GPS Hız İzni Ver")
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("En yüksek hız", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$displayMax $unit", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                    }
                    IconButton(onClick = onResetMaxSpeed, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Refresh, "Sıfırla", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}
