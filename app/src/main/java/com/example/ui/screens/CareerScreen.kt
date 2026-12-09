package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.RacingCatalog
import com.example.data.local.RaceRecordEntity
import com.example.game.formatRaceTime
import com.example.model.RaceMode
import com.example.ui.RacingUiState
import com.example.ui.components.CreditsBadge
import com.example.ui.theme.ApexCrimson
import com.example.ui.theme.CarbonBg
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CarbonSurfaceHigh
import com.example.ui.theme.CarbonSurfaceVariant
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.EmeraldBoost
import com.example.ui.theme.NitroCyan
import com.example.ui.theme.TelemetryMuted
import com.example.ui.theme.TelemetryNumberStyle
import com.example.ui.theme.TelemetryWhite

@Composable
fun CareerScreen(state: RacingUiState) {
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.career_title),
                            style = MaterialTheme.typography.headlineLarge,
                            color = TelemetryWhite
                        )
                        Text(
                            text = stringResource(R.string.career_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TelemetryMuted
                        )
                    }
                    CreditsBadge(credits = state.profile.credits)
                }
            }

            // Podium Trophy Summary Card
            item {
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
                            .height(175.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_podium_trophy_1796805803979),
                            contentDescription = "Championship trophy",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xEE080E1A),
                                            Color(0xCC080E1A),
                                            Color(0x44080E1A)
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
                            Text(
                                text = "DRIVER TELEMETRY",
                                style = MaterialTheme.typography.labelLarge,
                                color = ChampionshipGold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                CareerMetric("RACES", state.profile.totalRaces.toString(), TelemetryWhite)
                                CareerMetric("WINS", state.profile.totalWins.toString(), ChampionshipGold)
                                CareerMetric("TOP KM/H", state.profile.topSpeedKmh.toString(), NitroCyan)
                                CareerMetric("DRIFT PTS", state.profile.totalDriftScore.toString(), EmeraldBoost)
                            }
                        }
                    }
                }
            }

            // Circuit Records
            item {
                Text(
                    text = "Circuit Lap Records",
                    style = MaterialTheme.typography.titleLarge,
                    color = TelemetryWhite
                )
            }

            items(RacingCatalog.tracks) { track ->
                val bestMs = state.bestTimeByTrack[track.id]
                val medalText = when {
                    bestMs == null -> "UNSET"
                    bestMs <= track.goldTimeMs -> "GOLD"
                    bestMs <= track.silverTimeMs -> "SILVER"
                    bestMs <= track.bronzeTimeMs -> "BRONZE"
                    else -> "FINISHED"
                }
                val medalColor = when (medalText) {
                    "GOLD" -> ChampionshipGold
                    "SILVER" -> TelemetryWhite
                    "BRONZE" -> Color(0xFFCD7F32)
                    else -> TelemetryMuted
                }
                Surface(
                    color = CarbonSurface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CarbonSurfaceVariant, RoundedCornerShape(16.dp))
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
                                text = track.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = TelemetryWhite
                            )
                            Text(
                                text = "Gold Target: ${formatRaceTime(track.goldTimeMs)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TelemetryMuted
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = formatRaceTime(bestMs ?: 0L),
                                style = TelemetryNumberStyle.copy(fontSize = 15.sp),
                                color = if (bestMs != null) track.accentColor else TelemetryMuted
                            )
                            Text(
                                text = medalText,
                                style = MaterialTheme.typography.labelSmall,
                                color = medalColor
                            )
                        }
                    }
                }
            }

            // Recent Race History
            item {
                Text(
                    text = "Recent Telemetry Log",
                    style = MaterialTheme.typography.titleLarge,
                    color = TelemetryWhite
                )
            }

            if (state.recentRecords.isEmpty()) {
                item {
                    Surface(
                        color = CarbonSurface,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CarbonSurfaceVariant, RoundedCornerShape(18.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Flag,
                                contentDescription = null,
                                tint = TelemetryMuted,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = stringResource(R.string.empty_records_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = TelemetryWhite
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.empty_records_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TelemetryMuted
                            )
                        }
                    }
                }
            } else {
                items(state.recentRecords) { record ->
                    RaceHistoryRow(record = record)
                }
            }

            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun CareerMetric(label: String, value: String, color: Color) {
    Column {
        Text(
            text = value,
            style = TelemetryNumberStyle.copy(fontSize = 20.sp),
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TelemetryMuted
        )
    }
}

@Composable
private fun RaceHistoryRow(record: RaceRecordEntity) {
    val track = RacingCatalog.getTrack(record.trackId)
    val car = RacingCatalog.getCar(record.carId)
    val mode = RaceMode.entries.firstOrNull { it.name == record.mode } ?: RaceMode.GRAND_PRIX

    Surface(
        color = CarbonSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CarbonSurfaceVariant, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CarbonSurfaceHigh),
                contentAlignment = Alignment.Center
            ) {
                if (record.position == 1) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = "Winner",
                        tint = ChampionshipGold
                    )
                } else {
                    Text(
                        text = "#${record.position}",
                        style = TelemetryNumberStyle.copy(fontSize = 15.sp),
                        color = ApexCrimson
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${track.name} • ${mode.title}",
                    style = MaterialTheme.typography.titleMedium,
                    color = TelemetryWhite
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = car.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TelemetryMuted
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Filled.Speed,
                        contentDescription = null,
                        tint = NitroCyan,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = "${record.topSpeedKmh} km/h",
                        style = MaterialTheme.typography.labelSmall,
                        color = NitroCyan
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (mode == RaceMode.ENDLESS_RUSH) {
                        "${record.driftScore} PTS"
                    } else {
                        formatRaceTime(record.finishTimeMs)
                    },
                    style = TelemetryNumberStyle.copy(fontSize = 14.sp),
                    color = TelemetryWhite
                )
                Text(
                    text = "+${record.creditsEarned} CR",
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampionshipGold
                )
            }
        }
    }
}
