package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.RacingCatalog
import com.example.game.formatRaceTime
import com.example.model.ControlScheme
import com.example.model.RaceMode
import com.example.model.TrackSpec
import com.example.ui.RacingUiState
import com.example.ui.components.CircuitOutlineGlyph
import com.example.ui.components.CreditsBadge
import com.example.ui.theme.ApexCrimson
import com.example.ui.theme.CarbonBg
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CarbonSurfaceHigh
import com.example.ui.theme.CarbonSurfaceVariant
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.NitroCyan
import com.example.ui.theme.TelemetryMuted
import com.example.ui.theme.TelemetryNumberStyle
import com.example.ui.theme.TelemetryWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RaceHubScreen(
    state: RacingUiState,
    onSelectTrack: (String) -> Unit,
    onSelectMode: (RaceMode) -> Unit,
    onUpdateControls: (ControlScheme, Boolean) -> Unit,
    onOpenGarage: () -> Unit,
    onStartRace: () -> Unit
) {
    var showControlsSheet by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CarbonBg),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.hub_hero_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = NitroCyan
                        )
                        Text(
                            text = stringResource(R.string.hub_hero_title),
                            style = MaterialTheme.typography.headlineLarge,
                            color = TelemetryWhite
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CreditsBadge(credits = state.profile.credits)
                        Surface(
                            color = CarbonSurfaceHigh,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.size(48.dp)
                        ) {
                            IconButton(
                                onClick = { showControlsSheet = true },
                                modifier = Modifier.testTag("controls_settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Tune,
                                    contentDescription = stringResource(R.string.action_controls),
                                    tint = TelemetryWhite
                                )
                            }
                        }
                    }
                }
            }

            // Hero Circuit Banner + Start Race CTA
            item {
                val activeTrack = state.activeTrack
                val activeCar = state.activeCar
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CarbonSurfaceHigh, RoundedCornerShape(22.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(216.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_raceway_1796805804157),
                            contentDescription = "Night racing street circuit",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0x33080E1A),
                                            Color(0xCC080E1A),
                                            Color(0xF5080E1A)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = activeTrack.accentColor.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.border(
                                        1.dp,
                                        activeTrack.accentColor.copy(alpha = 0.65f),
                                        RoundedCornerShape(8.dp)
                                    )
                                ) {
                                    Text(
                                        text = "${activeTrack.difficulty} • ${state.activeMode.badge}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = activeTrack.accentColor,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                if (activeCar != null) {
                                    Surface(
                                        color = CarbonSurface.copy(alpha = 0.82f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .clickable(onClick = onOpenGarage)
                                            .testTag("hero_car_chip")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.DirectionsCar,
                                                contentDescription = null,
                                                tint = activeCar.activeLivery.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = activeCar.spec.name,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = TelemetryWhite
                                            )
                                        }
                                    }
                                }
                            }

                            Column {
                                Text(
                                    text = activeTrack.name,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = TelemetryWhite
                                )
                                Text(
                                    text = activeTrack.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TelemetryMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = onStartRace,
                                    colors = ButtonDefaults.buttonColors(containerColor = ApexCrimson),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("start_race_button")
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.action_start_race),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Race Mode Selector
            item {
                Text(
                    text = stringResource(R.string.section_select_mode),
                    style = MaterialTheme.typography.titleLarge,
                    color = TelemetryWhite
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(RaceMode.entries) { mode ->
                        val selected = state.activeMode == mode
                        Surface(
                            color = if (selected) CarbonSurfaceHigh else CarbonSurface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .width(205.dp)
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) ApexCrimson else CarbonSurfaceVariant,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelectMode(mode) }
                                .testTag("mode_card_${mode.name.lowercase()}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = mode.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (selected) ApexCrimson else TelemetryWhite
                                    )
                                    Text(
                                        text = mode.badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NitroCyan
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = mode.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TelemetryMuted,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Select Circuit Cards
            item {
                Text(
                    text = stringResource(R.string.section_select_circuit),
                    style = MaterialTheme.typography.titleLarge,
                    color = TelemetryWhite
                )
            }

            items(RacingCatalog.tracks) { track ->
                TrackSelectionCard(
                    track = track,
                    isSelected = state.activeTrack.id == track.id,
                    bestTimeMs = state.bestTimeByTrack[track.id],
                    onClick = { onSelectTrack(track.id) }
                )
            }

            item { Spacer(Modifier.height(8.dp)) }
        }
    }

    if (showControlsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showControlsSheet = false },
            containerColor = CarbonSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = stringResource(R.string.controls_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TelemetryWhite
                )
                ControlScheme.entries.forEach { scheme ->
                    val selected = state.controlScheme == scheme
                    Surface(
                        color = if (selected) CarbonSurfaceHigh else CarbonSurfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onUpdateControls(scheme, state.profile.autoThrottle)
                            }
                            .testTag("control_option_${scheme.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = { onUpdateControls(scheme, state.profile.autoThrottle) }
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = scheme.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TelemetryWhite
                                )
                                Text(
                                    text = scheme.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TelemetryMuted
                                )
                            }
                        }
                    }
                }

                Surface(
                    color = CarbonSurfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.controls_auto_accel),
                                style = MaterialTheme.typography.titleMedium,
                                color = TelemetryWhite
                            )
                            Text(
                                text = stringResource(R.string.controls_auto_accel_desc),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TelemetryMuted
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Switch(
                            checked = state.profile.autoThrottle,
                            onCheckedChange = { enabled ->
                                onUpdateControls(state.controlScheme, enabled)
                            },
                            modifier = Modifier.testTag("auto_throttle_switch")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackSelectionCard(
    track: TrackSpec,
    isSelected: Boolean,
    bestTimeMs: Long?,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) CarbonSurfaceHigh else CarbonSurface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) track.accentColor else CarbonSurfaceVariant,
                shape = RoundedCornerShape(18.dp)
            )
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("track_card_${track.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircuitOutlineGlyph(
                trackId = track.id,
                accentColor = track.accentColor,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(CarbonBg)
                    .padding(6.dp)
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = track.location,
                        style = MaterialTheme.typography.labelSmall,
                        color = track.accentColor
                    )
                    Text(
                        text = "${track.laps} LAPS • ${track.rewardMultiplier}x CR",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampionshipGold
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = track.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = TelemetryWhite
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = track.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TelemetryMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Flag,
                        contentDescription = null,
                        tint = TelemetryMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "BEST: ${formatRaceTime(bestTimeMs ?: 0L)}",
                        style = TelemetryNumberStyle.copy(fontSize = 12.sp),
                        color = if (bestTimeMs != null) TelemetryWhite else TelemetryMuted
                    )
                }
            }
        }
    }
}
