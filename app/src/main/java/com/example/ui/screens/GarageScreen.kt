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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TireRepair
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CarGarageState
import com.example.model.UpgradeStat
import com.example.ui.RacingUiState
import com.example.ui.components.CreditsBadge
import com.example.ui.components.ShowcaseCarTurntable
import com.example.ui.components.StatTelemetryBar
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
fun GarageScreen(
    state: RacingUiState,
    onSelectCar: (String) -> Unit,
    onUnlockCar: (String) -> Unit,
    onUpgradeCar: (String, UpgradeStat) -> Unit,
    onSelectPaint: (String, Int) -> Unit
) {
    var inspectedCarId by remember(state.profile.selectedCarId) {
        mutableStateOf(state.profile.selectedCarId)
    }
    val inspectedCar = state.garageCars.firstOrNull { it.spec.id == inspectedCarId }
        ?: state.activeCar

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
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.garage_title),
                            style = MaterialTheme.typography.headlineLarge,
                            color = TelemetryWhite
                        )
                        Text(
                            text = stringResource(R.string.garage_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TelemetryMuted
                        )
                    }
                    CreditsBadge(credits = state.profile.credits)
                }
            }

            // Car Selector Pills
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.garageCars) { car ->
                        val isSelected = car.spec.id == inspectedCar?.spec?.id
                        val isEquipped = car.spec.id == state.profile.selectedCarId
                        Surface(
                            color = if (isSelected) CarbonSurfaceHigh else CarbonSurface,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) car.activeLivery.primary else CarbonSurfaceVariant,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { inspectedCarId = car.spec.id }
                                .testTag("garage_car_tab_${car.spec.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(car.activeLivery.primary)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = car.spec.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TelemetryWhite
                                )
                                if (!car.isUnlocked) {
                                    Spacer(Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "Locked",
                                        tint = TelemetryMuted,
                                        modifier = Modifier.size(14.dp)
                                    )
                                } else if (isEquipped) {
                                    Spacer(Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Equipped",
                                        tint = EmeraldBoost,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Showcase Bay Card
            if (inspectedCar != null) {
                item {
                    val isEquipped = inspectedCar.spec.id == state.profile.selectedCarId
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CarbonSurfaceHigh, RoundedCornerShape(22.dp))
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(225.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_garage_bay_1796805803469),
                                    contentDescription = "Pit garage bay",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    Color(0x55080E1A),
                                                    Color(0xBB080E1A),
                                                    Color(0xEE0F1626)
                                                )
                                            )
                                        )
                                )
                                ShowcaseCarTurntable(
                                    car = inspectedCar,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp)
                                )
                                Surface(
                                    color = CarbonSurface.copy(alpha = 0.84f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(14.dp)
                                ) {
                                    Text(
                                        text = inspectedCar.spec.division,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NitroCyan,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Surface(
                                    color = CarbonSurface.copy(alpha = 0.84f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(14.dp)
                                ) {
                                    Text(
                                        text = "${inspectedCar.maxSpeedKmh.toInt()} KM/H",
                                        style = TelemetryNumberStyle.copy(fontSize = 12.sp),
                                        color = ChampionshipGold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Column(modifier = Modifier.padding(18.dp)) {
                                Text(
                                    text = inspectedCar.spec.name,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = TelemetryWhite
                                )
                                Text(
                                    text = inspectedCar.spec.tagline,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TelemetryMuted
                                )

                                Spacer(Modifier.height(14.dp))

                                // Livery Swatches
                                Text(
                                    text = "LIVERY: ${inspectedCar.activeLivery.name.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TelemetryMuted
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    inspectedCar.spec.liveries.forEachIndexed { idx, livery ->
                                        val active = idx == inspectedCar.selectedPaintIndex
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(CarbonSurfaceVariant)
                                                .border(
                                                    width = if (active) 2.dp else 1.dp,
                                                    color = if (active) TelemetryWhite else CarbonSurfaceHigh,
                                                    shape = CircleShape
                                                )
                                                .clickable {
                                                    onSelectPaint(inspectedCar.spec.id, idx)
                                                }
                                                .padding(8.dp)
                                                .testTag("livery_swatch_${inspectedCar.spec.id}_$idx"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(CircleShape)
                                                    .background(livery.primary)
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(16.dp))

                                // Telemetry Stat Bars
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    StatTelemetryBar(
                                        label = "TOP SPEED",
                                        value = inspectedCar.totalSpeedStat,
                                        accentColor = ApexCrimson
                                    )
                                    StatTelemetryBar(
                                        label = "ACCELERATION",
                                        value = inspectedCar.totalAccelStat,
                                        accentColor = ChampionshipGold
                                    )
                                    StatTelemetryBar(
                                        label = "HANDLING & GRIP",
                                        value = inspectedCar.totalHandlingStat,
                                        accentColor = EmeraldBoost
                                    )
                                    StatTelemetryBar(
                                        label = "NITRO CAPACITY",
                                        value = inspectedCar.totalNitroStat,
                                        accentColor = NitroCyan
                                    )
                                }

                                Spacer(Modifier.height(18.dp))

                                // Equip / Unlock Button
                                if (!inspectedCar.isUnlocked) {
                                    val canAfford = state.profile.credits >= inspectedCar.spec.unlockCost
                                    Button(
                                        onClick = { onUnlockCar(inspectedCar.spec.id) },
                                        enabled = canAfford,
                                        colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("unlock_car_button")
                                    ) {
                                        Icon(Icons.Filled.Lock, contentDescription = null, tint = CarbonBg)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "UNLOCK FOR ${inspectedCar.spec.unlockCost} CR",
                                            color = CarbonBg
                                        )
                                    }
                                } else {
                                    Button(
                                        onClick = { onSelectCar(inspectedCar.spec.id) },
                                        enabled = !isEquipped,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ApexCrimson,
                                            disabledContainerColor = CarbonSurfaceHigh
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("equip_car_button")
                                    ) {
                                        Text(
                                            text = if (isEquipped) {
                                                stringResource(R.string.action_equipped)
                                            } else {
                                                stringResource(R.string.action_equip)
                                            },
                                            color = if (isEquipped) EmeraldBoost else TelemetryWhite
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Upgrades Section
                if (inspectedCar.isUnlocked) {
                    item {
                        Text(
                            text = "Performance Upgrades",
                            style = MaterialTheme.typography.titleLarge,
                            color = TelemetryWhite
                        )
                    }
                    item {
                        UpgradeModuleRow(
                            car = inspectedCar,
                            credits = state.profile.credits,
                            onUpgrade = { stat -> onUpgradeCar(inspectedCar.spec.id, stat) }
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun UpgradeModuleRow(
    car: CarGarageState,
    credits: Int,
    onUpgrade: (UpgradeStat) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        UpgradeItemCard(
            title = "Twin-Turbo Engine",
            subtitle = "Raises top speed & straight-line pull",
            icon = Icons.Filled.Speed,
            level = car.engineLevel,
            cost = car.nextEngineCost,
            credits = credits,
            accent = ApexCrimson,
            testTag = "upgrade_engine_button",
            onUpgrade = { onUpgrade(UpgradeStat.ENGINE) }
        )
        UpgradeItemCard(
            title = "Nitro Injection",
            subtitle = "Stronger boost multiplier & acceleration",
            icon = Icons.Filled.Bolt,
            level = car.nitroLevel,
            cost = car.nextNitroCost,
            credits = credits,
            accent = NitroCyan,
            testTag = "upgrade_nitro_button",
            onUpgrade = { onUpgrade(UpgradeStat.NITRO) }
        )
        UpgradeItemCard(
            title = "Semi-Slick Tires",
            subtitle = "Sharper cornering & drift control",
            icon = Icons.Filled.TireRepair,
            level = car.handlingLevel,
            cost = car.nextHandlingCost,
            credits = credits,
            accent = EmeraldBoost,
            testTag = "upgrade_handling_button",
            onUpgrade = { onUpgrade(UpgradeStat.HANDLING) }
        )
    }
}

@Composable
private fun UpgradeItemCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    level: Int,
    cost: Int,
    credits: Int,
    accent: Color,
    testTag: String,
    onUpgrade: () -> Unit
) {
    val isMaxed = level >= 5
    val canAfford = credits >= cost
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CarbonSurface),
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
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TelemetryWhite
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TelemetryMuted
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (pip in 1..5) {
                        Box(
                            modifier = Modifier
                                .width(18.dp)
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (pip <= level) accent else CarbonSurfaceHigh)
                        )
                    }
                }
            }
            Spacer(Modifier.width(10.dp))
            Button(
                onClick = onUpgrade,
                enabled = !isMaxed && canAfford,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    disabledContainerColor = CarbonSurfaceHigh
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag(testTag)
            ) {
                Text(
                    text = if (isMaxed) "MAXED" else "$cost CR",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (!isMaxed && canAfford) CarbonBg else TelemetryMuted
                )
            }
        }
    }
}
