package com.beatwave.music.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch

/**
 * Spotify Account Connect & Saved Playlists screen for BeatWave PC.
 * Uses real Spotify OAuth 2.0 PKCE loopback auth — zero client secret required.
 */
@Composable
internal fun DesktopSpotifyPlaylistsPage(
    contentPadding: PaddingValues,
    onPlaySpotifyTrack: (title: String, artist: String) -> Unit,
) {
    val connected by DesktopSpotifyPlaylists.connected.collectAsState()
    val playlists by DesktopSpotifyPlaylists.playlists.collectAsState()
    val status by DesktopSpotifyPlaylists.status.collectAsState()

    var clientId by remember { mutableStateOf(DesktopSpotifyPlaylists.savedClientId()) }
    var busy by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var openPlaylist by remember { mutableStateOf<SpotifyPlaylistSummary?>(null) }
    var tracks by remember { mutableStateOf<List<SpotifyTrackDto>>(emptyList()) }
    var loadingTracks by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                start = 24.dp,
                end = 24.dp,
                top = 20.dp,
                bottom = contentPadding.calculateBottomPadding() + 16.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (openPlaylist != null) {
                    DesktopToolbarButton(onClick = { openPlaylist = null; tracks = emptyList() }, size = 34.dp) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = BeatWaveTokens.TextPrimary)
                    }
                }
                Column {
                    Text(
                        text = openPlaylist?.name ?: "Spotify Playlists",
                        color = BeatWaveTokens.TextPrimary,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (openPlaylist != null) "${tracks.size} tracks loaded" else (status ?: "Connect your Spotify account to view saved playlists"),
                        color = BeatWaveTokens.TextSecondary,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            if (connected && openPlaylist == null) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ActionPill("Sync", icon = { Icon(Icons.Rounded.Refresh, null, Modifier.size(16.dp), tint = BeatWaveTokens.TextPrimary) }) {
                        if (!busy) {
                            busy = true
                            errorMsg = null
                            scope.launch {
                                DesktopSpotifyPlaylists.refreshPlaylists().onFailure { errorMsg = it.message }
                                busy = false
                            }
                        }
                    }
                    ActionPill("Disconnect") {
                        DesktopSpotifyPlaylists.disconnect()
                        openPlaylist = null
                        tracks = emptyList()
                    }
                }
            }
        }

        if (errorMsg != null) {
            Text(
                text = errorMsg.orEmpty(),
                color = DesktopDestructive,
                style = MaterialTheme.typography.bodySmall,
            )
        }

        when {
            !connected -> {
                // Clean Liquid Glass Connect card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(BeatWaveTokens.Surface)
                        .border(1.dp, BeatWaveTokens.HairlineStrong, RoundedCornerShape(18.dp))
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        "Connect via Spotify OAuth PKCE",
                        color = BeatWaveTokens.TextPrimary,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        "Create a free app in developer.spotify.com/dashboard, add redirect URI ${DesktopSpotifyPlaylists.REDIRECT_URI}, then paste your Client ID below.",
                        color = BeatWaveTokens.TextSecondary,
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 20.sp,
                    )
                    OutlinedTextField(
                        value = clientId,
                        onValueChange = { clientId = it },
                        singleLine = true,
                        label = { Text("Spotify Client ID") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(BeatWaveTokens.TextPrimary)
                                .clickable(enabled = !busy && clientId.isNotBlank()) {
                                    busy = true
                                    errorMsg = null
                                    scope.launch {
                                        DesktopSpotifyPlaylists.connectWithPkce(clientId)
                                            .onFailure { errorMsg = it.message }
                                        busy = false
                                    }
                                }
                                .padding(horizontal = 20.dp, vertical = 10.dp),
                        ) {
                            if (busy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = BeatWaveTokens.BgPrimary,
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Text(
                                    "Connect Spotify",
                                    color = BeatWaveTokens.BgPrimary,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }

            openPlaylist != null -> {
                if (loadingTracks) {
                    Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = BeatWaveTokens.AccentPrimary)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        items(tracks, key = { it.id ?: it.name }) { t ->
                            val artist = t.artists.joinToString(", ") { it.name }.ifBlank { "Unknown artist" }
                            val art = t.album.images.firstOrNull()?.url
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onPlaySpotifyTrack(t.name, artist) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (!art.isNullOrBlank()) {
                                    AsyncImage(
                                        model = art,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(8.dp)),
                                    )
                                } else {
                                    Box(
                                        Modifier.size(44.dp).clip(RoundedCornerShape(8.dp)).background(BeatWaveTokens.SurfaceElevated),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, null, tint = BeatWaveTokens.TextMuted)
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(t.name, color = BeatWaveTokens.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium)
                                    Text(artist, color = BeatWaveTokens.TextSecondary, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Icon(Icons.Rounded.PlayArrow, "Play", tint = BeatWaveTokens.AccentPrimary, modifier = Modifier.size(20.dp))
                            }
                            HorizontalDivider(color = BeatWaveTokens.Hairline.copy(alpha = 0.5f))
                        }
                    }
                }
            }

            else -> {
                if (playlists.isEmpty() && !busy) {
                    Text(
                        "No playlists loaded yet. Click Sync to fetch your saved Spotify playlists.",
                        color = BeatWaveTokens.TextSecondary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(playlists, key = { it.id }) { pl ->
                        val art = pl.images.firstOrNull()?.url
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(BeatWaveTokens.Surface.copy(alpha = 0.72f))
                                .border(1.dp, BeatWaveTokens.Hairline, RoundedCornerShape(12.dp))
                                .clickable {
                                    openPlaylist = pl
                                    loadingTracks = true
                                    errorMsg = null
                                    scope.launch {
                                        DesktopSpotifyPlaylists.fetchPlaylistTracks(pl.id)
                                            .onSuccess { tracks = it }
                                            .onFailure { errorMsg = it.message }
                                        loadingTracks = false
                                    }
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (!art.isNullOrBlank()) {
                                AsyncImage(
                                    model = art,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(56.dp).clip(RoundedCornerShape(10.dp)),
                                )
                            } else {
                                Box(
                                    Modifier.size(56.dp).clip(RoundedCornerShape(10.dp)).background(BeatWaveTokens.SurfaceElevated),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.PlaylistPlay, null, tint = BeatWaveTokens.AccentPrimary)
                                }
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(pl.name, color = BeatWaveTokens.TextPrimary, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${pl.tracks.total} tracks · ${pl.owner.displayName.ifBlank { "Spotify" }}",
                                    color = BeatWaveTokens.TextSecondary,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun ActionPill(
    label: String,
    icon: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(BeatWaveTokens.Surface)
            .border(1.dp, BeatWaveTokens.HairlineStrong, RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        icon?.invoke()
        Text(label, color = BeatWaveTokens.TextPrimary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
    }
}
