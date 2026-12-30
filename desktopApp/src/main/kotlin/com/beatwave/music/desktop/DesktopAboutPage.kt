package com.beatwave.music.desktop

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.beatwave.music.desktop.resources.Res
import com.beatwave.music.desktop.resources.logo
import com.beatwave.music.desktop.resources.upi_support
import com.beatwave.music.desktop.resources.vortex_logo
import java.awt.Desktop
import java.net.URI
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

private const val UPI_ID = "akshanshsinha67@axl"
private const val GITHUB_URL = "https://github.com/vortexapps67/beatwavepc"
private const val WEBSITE_URL = "https://beatwave.de5.net"
private const val STUDIO_URL = "https://vortexapps.vercel.app"

/**
 * Editorial brand experience for BeatWave PC.
 * Built strictly around the Obsidian Graphite & Platinum Ice system with the official Logo.png —
 * zero colored halos, generous whitespace, and clear factual product details.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DesktopAboutPage(
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val scrollState = rememberScrollState()
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var copiedUpi by remember { mutableStateOf(false) }

    fun openUrl(url: String) {
        runCatching {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(URI(url))
            }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(BeatWaveTokens.BgPrimary)
            .lenisSmoothScroll(scrollState),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(
                    start = 48.dp,
                    end = 48.dp,
                    top = 40.dp,
                    bottom = contentPadding.calculateBottomPadding() + 64.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 920.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(44.dp),
            ) {
                // ---------------- HERO: Official Logo + Editorial Display ----------------
                Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(22.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(BeatWaveTokens.BgSecondary)
                                .border(1.dp, BeatWaveTokens.Hairline, RoundedCornerShape(20.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            BeatWaveAnimatedLogo(
                                modifier = Modifier.size(width = 72.dp, height = 52.dp),
                                animated = true,
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "BEATWAVE PC",
                                color = BeatWaveTokens.TextPrimary,
                                fontSize = 48.sp,
                                lineHeight = 50.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-1.2).sp,
                            )
                            Text(
                                text = "Pure sound. Zero noise.",
                                color = BeatWaveTokens.AccentPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 0.2.sp,
                            )
                        }
                    }

                    Text(
                        text = "Music should be accessible, private, and uninterrupted. No mandatory subscriptions, no tracking, and no compromises on the listening experience.",
                        color = BeatWaveTokens.TextSecondary,
                        fontSize = 18.sp,
                        lineHeight = 28.sp,
                        modifier = Modifier.widthIn(max = 680.dp),
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        EditorialLinkButton("Official Website", WEBSITE_URL, primary = true) { openUrl(WEBSITE_URL) }
                        EditorialLinkButton("GitHub Repository", GITHUB_URL, primary = false) { openUrl(GITHUB_URL) }
                        EditorialLinkButton("VortexApps Studio", STUDIO_URL, primary = false) { openUrl(STUDIO_URL) }
                    }
                }

                HorizontalDivider(color = BeatWaveTokens.Hairline)

                // ---------------- CAPABILITIES: Clean Typographic Grid ----------------
                Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    Text(
                        text = "Built for listening",
                        color = BeatWaveTokens.TextPrimary,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.5).sp,
                    )

                    val capabilities = listOf(
                        "Ad-Free Streaming" to "Stream tracks, albums, artists, and podcasts directly without interruptions or forced sign-ups.",
                        "Synchronized Lyrics" to "Real-time word-synced lyrics, offset controls, and cached translations across supported tracks.",
                        "Personal Library & Local Audio" to "Organize playlists, browse history, manage downloads, and play local audio files.",
                        "Precision Playback" to "Gapless playback, crossfade, equalizer, spatial audio radar, and FFmpeg-powered decoding.",
                        "Privacy First" to "No telemetry, no ad SDKs, and Windows DPAPI protection for local session credentials.",
                        "Open Source" to "Released under GPL-3.0. Built transparently with Kotlin, Compose Desktop, and Rust core modules.",
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                        capabilities.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(36.dp),
                            ) {
                                pair.forEach { (title, desc) ->
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = title,
                                            color = BeatWaveTokens.TextPrimary,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            text = desc,
                                            color = BeatWaveTokens.TextSecondary,
                                            style = MaterialTheme.typography.bodyMedium,
                                            lineHeight = 22.sp,
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(color = BeatWaveTokens.Hairline.copy(alpha = 0.6f))
                        }
                    }
                }

                // ---------------- PROJECT INFO & CREDITS ----------------
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(48.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(
                        modifier = Modifier.weight(1.2f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Release & Credits",
                            color = BeatWaveTokens.TextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        InfoLine("Platform", "Windows Desktop (x64)")
                        InfoLine("Engine", "Kotlin / Compose Desktop + Rust workspace")
                        InfoLine("License", "GNU General Public License v3.0")
                        InfoLine("Maintainers", "VortexApps · Patna, India")

                        Spacer(Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Image(
                                painter = painterResource(Res.drawable.vortex_logo),
                                contentDescription = "VortexApps",
                                modifier = Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)),
                            )
                            Text(
                                text = "Crafted independently by VortexApps",
                                color = BeatWaveTokens.TextSecondary,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }

                    // Minimal UPI support block
                    Column(
                        modifier = Modifier
                            .weight(0.8f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(BeatWaveTokens.Surface)
                            .border(1.dp, BeatWaveTokens.Hairline, RoundedCornerShape(16.dp))
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Support Development",
                            color = BeatWaveTokens.TextPrimary,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Image(
                            painter = painterResource(Res.drawable.upi_support),
                            contentDescription = "UPI QR code",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(116.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White)
                                .padding(6.dp),
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(BeatWaveTokens.SurfaceElevated)
                                .border(1.dp, BeatWaveTokens.Hairline, RoundedCornerShape(10.dp))
                                .clickable {
                                    clipboard.setText(AnnotatedString(UPI_ID))
                                    copiedUpi = true
                                    scope.launch {
                                        delay(1800)
                                        copiedUpi = false
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = UPI_ID,
                                color = BeatWaveTokens.TextPrimary,
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Icon(
                                if (copiedUpi) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                contentDescription = "Copy UPI ID",
                                tint = BeatWaveTokens.AccentPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, color = BeatWaveTokens.TextMuted, style = MaterialTheme.typography.bodyMedium)
        Text(value, color = BeatWaveTokens.TextPrimary, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun EditorialLinkButton(
    label: String,
    @Suppress("UNUSED_PARAMETER") url: String,
    primary: Boolean,
    onClick: () -> Unit,
) {
    val bg = if (primary) BeatWaveTokens.AccentPrimary else BeatWaveTokens.Surface
    val fg = if (primary) BeatWaveTokens.BgPrimary else BeatWaveTokens.TextPrimary
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .border(1.dp, if (primary) BeatWaveTokens.AccentPrimary else BeatWaveTokens.HairlineStrong, RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(label, color = fg, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = fg, modifier = Modifier.size(15.dp))
    }
}
