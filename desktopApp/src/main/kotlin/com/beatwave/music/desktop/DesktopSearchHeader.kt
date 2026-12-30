package com.beatwave.music.desktop

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.beatwave.music.ui.icons.BeatWaveIcons

private val SEARCH_SOURCES = listOf(
    null to "All Sources",
    "youtube" to "YouTube Music",
    "jiosaavn" to "JioSaavn",
    "audius" to "Audius",
    "radio" to "Live Radio",
)

private val QUICK_MOODS = listOf(
    "Lo-fi",
    "Synthwave",
    "Ambient",
    "Indie",
    "Jazz",
    "Classical",
    "Hip-Hop",
    "Focus",
)

/**
 * Dedicated Liquid Glass search command header for BeatWave PC.
 * Gives direct access to all streaming sources (YouTube, JioSaavn, Audius, Live Radio)
 * and quick discovery chips without cluttering the results list.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DesktopSearchHeader(
    query: String,
    selectedSourceId: String?,
    onQueryChange: (String) -> Unit,
    onSourceChange: (String?) -> Unit,
    onSubmit: () -> Unit,
    onQuickSearch: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    val borderColor by animateColorAsState(
        targetValue = if (focused) BeatWaveTokens.AccentPrimary.copy(alpha = 0.65f) else BeatWaveTokens.HairlineStrong,
        animationSpec = spring(stiffness = 420f, dampingRatio = 0.85f),
        label = "search_border",
    )
    val elevationPad by animateDpAsState(
        targetValue = if (focused) 2.dp else 0.dp,
        animationSpec = spring(stiffness = 420f, dampingRatio = 0.9f),
        label = "search_pad",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 24.dp, top = 18.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Search",
            color = BeatWaveTokens.TextPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.6).sp,
        )

        // Elevated Liquid Glass search field
        val shape = RoundedCornerShape(14.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp + elevationPad)
                .clip(shape)
                .background(BeatWaveTokens.GlassDockFill)
                .border(1.dp, borderColor, shape)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                BeatWaveIcons.Search,
                contentDescription = null,
                tint = if (focused) BeatWaveTokens.AccentPrimary else BeatWaveTokens.TextSecondary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(12.dp))
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isBlank()) {
                    Text(
                        text = "Search songs, artists, albums, Audius tracks, or live radio…",
                        color = BeatWaveTokens.TextMuted,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = BeatWaveTokens.TextPrimary),
                    cursorBrush = SolidColor(BeatWaveTokens.AccentPrimary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { focused = it.isFocused },
                )
            }
            if (query.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onQueryChange("") },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = BeatWaveTokens.TextSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }

        // Source filter pills
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SEARCH_SOURCES.forEach { (id, label) ->
                val selected = id == selectedSourceId
                val bg by animateColorAsState(
                    if (selected) BeatWaveTokens.AccentPrimary else BeatWaveTokens.Surface,
                    animationSpec = spring(stiffness = 460f, dampingRatio = 0.85f),
                    label = "src_pill_bg",
                )
                val fg by animateColorAsState(
                    if (selected) BeatWaveTokens.BgPrimary else BeatWaveTokens.TextSecondary,
                    animationSpec = spring(stiffness = 460f, dampingRatio = 0.85f),
                    label = "src_pill_fg",
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(bg)
                        .border(
                            1.dp,
                            if (selected) BeatWaveTokens.AccentPrimary else BeatWaveTokens.Hairline,
                            RoundedCornerShape(999.dp),
                        )
                        .clickable { onSourceChange(id) }
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                ) {
                    Text(
                        text = label,
                        color = fg,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    )
                }
            }
        }

        // Quick discovery mood chips when search is empty
        if (query.isBlank()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 2.dp),
            ) {
                QUICK_MOODS.forEach { mood ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.045f))
                            .border(1.dp, BeatWaveTokens.Hairline, RoundedCornerShape(10.dp))
                            .clickable { onQuickSearch(mood) }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = mood,
                            color = BeatWaveTokens.TextSecondary,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}
