package com.molaplus.ui.player

import android.annotation.SuppressLint
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.ui.viewinterop.AndroidView

data class MolaMediaItem(
    val id: String,
    val title: String,
    val channelOrSource: String,
    val durationLabel: String,
    val url: String = ""
)

data class MolaPlayerUiState(
    val title: String = "Seçili yayın",
    val subtitle: String = "Mola+",
    val currentUrl: String = "",
    val isPlaying: Boolean = true,
    val isRepeatEnabled: Boolean = false,
    val quality: String = "Oto",
    val speed: String = "1x",
    val audioLanguage: String = "Türkçe",
    val subtitlesEnabled: Boolean = false,
    val sleepTimerMinutes: Int? = null,
    val upNext: List<MolaMediaItem> = emptyList()
)

@SuppressLint("SetJavaScriptEnabled")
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
    var showSearchBar by remember { mutableStateOf(false) }
    var searchOrUrl by remember { mutableStateOf("") }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var fullscreenView by remember { mutableStateOf<View?>(null) }
    var fullscreenCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

    // Tam ekran video oynatma modu (YouTube tam ekran düğmesi için)
    if (fullscreenView != null) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            AndroidView(
                factory = { ctx ->
                    android.widget.FrameLayout(ctx).apply {
                        val fv = fullscreenView
                        if (fv != null) {
                            (fv.parent as? ViewGroup)?.removeView(fv)
                            addView(
                                fv,
                                ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            IconButton(
                onClick = {
                    fullscreenCallback?.onCustomViewHidden()
                    fullscreenView = null
                    fullscreenCallback = null
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.6f))
            ) {
                Icon(Icons.Rounded.FullscreenExit, "Tam ekrandan çık", tint = Color.White)
            }
        }
        return
    }

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        val wv = webViewRef
                        if (wv != null && wv.canGoBack()) wv.goBack() else onBack()
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Rounded.ArrowBack, "Geri", tint = MaterialTheme.colorScheme.onBackground)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(state.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${state.subtitle} • ${state.audioLanguage}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = { showSearchBar = !showSearchBar }, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Rounded.Search, "Ara veya URL", tint = MaterialTheme.colorScheme.onBackground)
                }
                IconButton(onClick = { webViewRef?.reload() }, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Rounded.Refresh, "Yenile", tint = MaterialTheme.colorScheme.onBackground)
                }
                IconButton(onClick = onTogglePlayPause, modifier = Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary)) {
                    Icon(if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, "Oynat/Duraklat", tint = MaterialTheme.colorScheme.onPrimary)
                }
                IconButton(onClick = onNextClick, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Rounded.SkipNext, "Sonraki", tint = MaterialTheme.colorScheme.onBackground)
                }
            }

            if (showSearchBar) {
                OutlinedTextField(
                    value = searchOrUrl,
                    onValueChange = { searchOrUrl = it },
                    placeholder = { Text("YouTube'da ara veya URL yapıştır...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    trailingIcon = {
                        IconButton(onClick = {
                            val trimmed = searchOrUrl.trim()
                            if (trimmed.isNotEmpty()) {
                                val target = when {
                                    trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
                                    trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
                                    else -> "https://www.youtube.com/results?search_query=${Uri.encode(trimmed)}"
                                }
                                onSelectUpNext(MolaMediaItem("search_${System.currentTimeMillis()}", trimmed, "YouTube", "ARAMA", target))
                                showSearchBar = false
                            }
                        }) {
                            Icon(Icons.Rounded.PlayArrow, "Ara / Aç", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                )
            }

            Box(modifier = Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(20.dp)).background(Color.Black), contentAlignment = Alignment.Center) {
                if (state.currentUrl.isNotEmpty() && state.isPlaying) {
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                val cookies = CookieManager.getInstance()
                                cookies.setAcceptCookie(true)
                                cookies.setAcceptThirdPartyCookies(this, true)
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.databaseEnabled = true
                                settings.loadWithOverviewMode = true
                                settings.useWideViewPort = true
                                settings.mediaPlaybackRequiresUserGesture = false
                                settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                                settings.setSupportZoom(true)
                                settings.builtInZoomControls = true
                                settings.displayZoomControls = false
                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                        return false
                                    }
                                }
                                webChromeClient = object : WebChromeClient() {
                                    override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                        if (view != null) {
                                            fullscreenView = view
                                            fullscreenCallback = callback
                                        }
                                    }

                                    override fun onHideCustomView() {
                                        fullscreenCallback?.onCustomViewHidden()
                                        fullscreenView = null
                                        fullscreenCallback = null
                                    }
                                }
                                loadUrl(state.currentUrl)
                                webViewRef = this
                            }
                        },
                        update = { webView ->
                            webViewRef = webView
                            if (webView.url != state.currentUrl) {
                                webView.loadUrl(state.currentUrl)
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.PlayCircle, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(64.dp))
                        Text(state.title, style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text(if (state.isPlaying) "Yayın yükleniyor" else "Duraklatıldı", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.7f))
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
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    items(state.upNext, key = { it.id }) { item ->
                        val isSelected = item.title == state.title
                        Surface(
                            modifier = Modifier.widthIn(min = 148.dp, max = 210.dp).clip(RoundedCornerShape(16.dp)).clickable { onSelectUpNext(item) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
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
