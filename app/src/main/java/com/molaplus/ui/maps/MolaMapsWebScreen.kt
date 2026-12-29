package com.molaplus.ui.maps

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

private data class QuickPlace(val label: String, val queryUrl: String)

private val QuickPlaces = listOf(
    QuickPlace("Benzinlik", "https://www.google.com/maps/search/benzinlik"),
    QuickPlace("Şarj", "https://www.google.com/maps/search/sarj+istasyonu"),
    QuickPlace("Kafe", "https://www.google.com/maps/search/kafe"),
    QuickPlace("Otopark", "https://www.google.com/maps/search/otopark"),
    QuickPlace("Web", "https://www.google.com")
)

private val RecentRoutes = listOf(
    "Ev",
    "İş",
    "En yakın dinlenme tesisi",
    "Şehir merkezi"
)

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MolaMapsWebScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchText by remember { mutableStateOf("") }
    var activeUrl by remember { mutableStateOf<String?>(null) }

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = { if (activeUrl != null) activeUrl = null else onBack() },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Rounded.ArrowBack, "Geri", tint = MaterialTheme.colorScheme.onBackground)
                }
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    placeholder = { Text("Adres veya site ara...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    trailingIcon = {
                        IconButton(onClick = {
                            val q = searchText.trim()
                            if (q.isNotEmpty()) {
                                activeUrl = if (q.startsWith("http")) q
                                else "https://www.google.com/maps/search/${q.replace(" ", "+")}"
                            }
                        }) {
                            Icon(Icons.Rounded.Search, "Ara", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                )
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(QuickPlaces) { place ->
                    FilterChip(
                        selected = activeUrl == place.queryUrl,
                        onClick = { activeUrl = place.queryUrl },
                        label = { Text(place.label) }
                    )
                }
            }

            if (activeUrl != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.javaScriptEnabled = true
                                webViewClient = WebViewClient()
                                loadUrl(activeUrl!!)
                            }
                        },
                        update = { webView ->
                            if (webView.url != activeUrl) webView.loadUrl(activeUrl!!)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                Text("Hızlı rotalar", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                    items(RecentRoutes) { route ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable {
                                activeUrl = "https://www.google.com/maps/search/${route.replace(" ", "+")}"
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(Icons.Rounded.Place, null, tint = MaterialTheme.colorScheme.primary)
                                Text(route, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }
        }
    }
}
