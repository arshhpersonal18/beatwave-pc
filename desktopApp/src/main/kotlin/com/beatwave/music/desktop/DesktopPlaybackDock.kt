package com.beatwave.music.desktop

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeMute
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.beatwave.music.data.model.ROW_ART_PX
import com.beatwave.music.data.model.Song
import com.beatwave.music.ui.icons.BeatWaveIcons

/**
 * Full-width Liquid Glass bottom playback dock spanning the entire BeatWave PC window.
 *
 * Uses live Haze frosted backdrop blur + micro-etched grain + inner specular top sheen +
 * three balanced sections with a single clean Audio Utilities menu on the right.
 */
@Composable
internal fun DesktopLiquidGlassDock(
    song: Song?,
    isPlaying: Boolean,
    isLoading: Boolean,
    liked: Boolean,
    positionMs: Long,
    durationMs: Long,
    volume: Float,
    shuffle: Boolean,
    repeatMode: DesktopRepeatMode,
    previousEnabled: Boolean,
    sidePanel: DesktopSidePanel?,
    crossfadeDurationMs: Int,
    morphQuality: VisualMorphQuality,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Float) -> Unit,
    onShuffleChange: (Boolean) -> Unit,
    onRepeatModeChange: (DesktopRepeatMode) -> Unit,
    onToggleLike: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onOpenAudioOutput: () -> Unit,
    onOpenLyrics: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenAudioQuickDialog: () -> Unit,
    onOpenEqualizerDialog: () -> Unit,
    onOpenSpatialRadar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
    val smoothProgress = remember { Animatable(progress) }
    LaunchedEffect(progress) {
        if (progress == 0f || progress < smoothProgress.value - 0.15f) {
            smoothProgress.animateTo(progress, spring(dampingRatio = 0.85f, stiffness = 320f))
        } else {
            smoothProgress.snapTo(progress)
        }
    }

    var audioMenuOpen by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, bottom = 10.dp, top = 4.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .shadow(
                    elevation = 26.dp,
                    shape = shape,
                    ambientColor = Color.Black.copy(alpha = 0.72f),
                    spotColor = Color.Black.copy(alpha = 0.84f),
                )
                .clip(shape)
                // Real live Haze backdrop blur + subtle micro-etched grain
                .desktopChromeGlass(edge = DesktopChromeEdge.NONE, fade = 0f)
                .background(BeatWaveTokens.GlassDockFill.copy(alpha = 0.72f))
                .border(1.dp, BeatWaveTokens.HairlineStrong, shape)
                .padding(horizontal = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                // ---------------- LEFT: Artwork / Looping Logo · Title · Artist · Like · More ----------------
                Row(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val clickArea = remember { MutableInteractionSource() }
                    Row(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(
                                interactionSource = clickArea,
                                indication = null,
                                enabled = song != null,
                                onClick = onOpenNowPlaying,
                            )
                            .padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (song == null) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(BeatWaveTokens.SurfaceElevated.copy(alpha = 0.65f))
                                    .border(1.dp, BeatWaveTokens.Hairline, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                BeatWaveAnimatedLogo(
                                    modifier = Modifier.size(width = 32.dp, height = 24.dp),
                                    animated = true,
                                )
                            }
                        } else {
                            DesktopMorphArtwork(
                                song.thumbnailUrl,
                                Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp)),
                                px = ROW_ART_PX,
                                durationMs = crossfadeDurationMs,
                                morphQuality = morphQuality,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            DesktopMorphText(
                                text = song?.title ?: "Nothing playing",
                                color = if (song != null) BeatWaveTokens.TextPrimary else BeatWaveTokens.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                morphQuality = morphQuality,
                            )
                            DesktopMorphText(
                                text = song?.artist ?: "Pure sound. Zero noise.",
                                color = BeatWaveTokens.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodySmall,
                                staggerDelayMs = 45,
                                morphQuality = morphQuality,
                            )
                        }
                    }

                    if (song != null) {
                        DesktopToolbarButton(onClick = onToggleLike, size = 32.dp) {
                            Icon(
                                if (liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = if (liked) "Remove from favorites" else "Add to favorites",
                                tint = if (liked) BeatWaveTokens.AccentPrimary else BeatWaveTokens.TextSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        DesktopToolbarButton(onClick = onOpenMenu, size = 32.dp) {
                            Icon(
                                Icons.Rounded.MoreHoriz,
                                contentDescription = "More options",
                                tint = BeatWaveTokens.TextSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                // ---------------- CENTER: Transport + Progress Bar ----------------
                Column(
                    modifier = Modifier
                        .weight(1.35f)
                        .widthIn(min = 260.dp, max = 560.dp)
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DesktopToolbarButton(onClick = { onShuffleChange(!shuffle) }, size = 32.dp) {
                            Icon(
                                BeatWaveIcons.Shuffle,
                                DesktopStrings["shuffle", "Shuffle"],
                                tint = if (shuffle) BeatWaveTokens.AccentPrimary else BeatWaveTokens.TextSecondary,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                        DesktopToolbarButton(onClick = onPrevious, enabled = previousEnabled, size = 34.dp) {
                            Icon(
                                Icons.Rounded.FastRewind,
                                DesktopStrings["widget_previous", "Previous"],
                                tint = if (previousEnabled) BeatWaveTokens.TextPrimary else BeatWaveTokens.TextMuted,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(BeatWaveTokens.AccentPrimary)
                                .clickable(enabled = song != null, onClick = onPlayPause),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = BeatWaveTokens.BgPrimary,
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Icon(
                                    if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    if (isPlaying) "Pause" else "Play",
                                    tint = BeatWaveTokens.BgPrimary,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                        DesktopToolbarButton(onClick = onNext, size = 34.dp) {
                            Icon(
                                Icons.Rounded.FastForward,
                                DesktopStrings["widget_next", "Next"],
                                tint = BeatWaveTokens.TextPrimary,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                        DesktopToolbarButton(onClick = { onRepeatModeChange(repeatMode.next()) }, size = 32.dp) {
                            val tint = if (repeatMode != DesktopRepeatMode.OFF) BeatWaveTokens.AccentPrimary else BeatWaveTokens.TextSecondary
                            if (repeatMode == DesktopRepeatMode.ONE) {
                                Text(
                                    "1",
                                    color = tint,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.semantics { contentDescription = "Repeat one" },
                                )
                            } else {
                                Icon(
                                    BeatWaveIcons.Repeat,
                                    "Repeat ${repeatMode.label()}",
                                    tint = tint,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = formatDockTime(positionMs),
                            color = BeatWaveTokens.TextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        DesktopThinSlider(
                            value = smoothProgress.value,
                            onValueChange = onSeek,
                            idleHeight = 3.dp,
                            activeHeight = 6.dp,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = formatDockTime(durationMs),
                            color = BeatWaveTokens.TextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }

                // ---------------- RIGHT: Lyrics · Queue · Audio Menu · Mute · Volume ----------------
                Row(
                    modifier = Modifier.weight(1f).padding(start = 8.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DesktopToolbarButton(onClick = onOpenLyrics, size = 30.dp) {
                        Icon(
                            BeatWaveIcons.LyricsQuote,
                            DesktopStrings["lyrics", "Lyrics"],
                            tint = if (sidePanel == DesktopSidePanel.LYRICS) BeatWaveTokens.AccentPrimary else BeatWaveTokens.TextSecondary,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                    DesktopToolbarButton(onClick = onOpenQueue, size = 30.dp) {
                        Icon(
                            BeatWaveIcons.Queue,
                            DesktopStrings["queue", "Queue"],
                            tint = if (sidePanel == DesktopSidePanel.QUEUE) BeatWaveTokens.AccentPrimary else BeatWaveTokens.TextSecondary,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                    // Unified Audio Settings menu (replaces 4 clustered utility icons)
                    Box {
                        DesktopToolbarButton(onClick = { audioMenuOpen = true }, size = 30.dp) {
                            Icon(
                                Icons.Rounded.Tune,
                                contentDescription = "Audio settings",
                                tint = if (audioMenuOpen) BeatWaveTokens.AccentPrimary else BeatWaveTokens.TextSecondary,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                        DropdownMenu(
                            expanded = audioMenuOpen,
                            onDismissRequest = { audioMenuOpen = false },
                            modifier = Modifier.background(BeatWaveTokens.Surface),
                        ) {
                            DropdownMenuItem(
                                text = { Text("Audio Output", color = BeatWaveTokens.TextPrimary) },
                                leadingIcon = { Icon(Icons.Rounded.Headphones, null, tint = BeatWaveTokens.TextSecondary) },
                                onClick = { audioMenuOpen = false; onOpenAudioOutput() },
                            )
                            DropdownMenuItem(
                                text = { Text("Equalizer", color = BeatWaveTokens.TextPrimary) },
                                leadingIcon = { Icon(Icons.Rounded.Tune, null, tint = BeatWaveTokens.TextSecondary) },
                                onClick = { audioMenuOpen = false; onOpenEqualizerDialog() },
                            )
                            DropdownMenuItem(
                                text = { Text("Audio & Crossfade", color = BeatWaveTokens.TextPrimary) },
                                leadingIcon = { Icon(Icons.Rounded.GraphicEq, null, tint = BeatWaveTokens.TextSecondary) },
                                onClick = { audioMenuOpen = false; onOpenAudioQuickDialog() },
                            )
                            DropdownMenuItem(
                                text = { Text("Spatial Audio", color = BeatWaveTokens.TextPrimary) },
                                leadingIcon = { Icon(Icons.Rounded.Headphones, null, tint = BeatWaveTokens.TextSecondary) },
                                onClick = { audioMenuOpen = false; onOpenSpatialRadar() },
                            )
                        }
                    }

                    Spacer(Modifier.width(4.dp))
                    DesktopToolbarButton(
                        onClick = { onVolumeChange(if (volume > 0.01f) 0f else 0.8f) },
                        size = 28.dp,
                    ) {
                        Icon(
                            if (volume <= 0.01f) Icons.AutoMirrored.Rounded.VolumeMute else Icons.AutoMirrored.Rounded.VolumeUp,
                            DesktopStrings["d_volume", "Volume"],
                            tint = BeatWaveTokens.TextSecondary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Spacer(Modifier.width(2.dp))
                    DesktopThinSlider(
                        value = volume,
                        onValueChange = onVolumeChange,
                        idleHeight = 3.dp,
                        activeHeight = 6.dp,
                        modifier = Modifier.width(68.dp),
                    )
                }
            }
        }
    }
}

private fun formatDockTime(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val totalSec = ms / 1000L
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return "$min:${sec.toString().padStart(2, '0')}"
}
