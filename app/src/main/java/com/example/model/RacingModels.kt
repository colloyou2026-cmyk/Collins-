package com.example.model

import androidx.compose.ui.graphics.Color

enum class RaceMode(val title: String, val subtitle: String, val badge: String) {
    GRAND_PRIX(
        title = "Grand Prix",
        subtitle = "Battle 5 AI rivals across full circuit laps for podium credits.",
        badge = "6 CARS"
    ),
    TIME_ATTACK(
        title = "Time Attack",
        subtitle = "Solo hotlap sprint against Gold, Silver, and Bronze target times.",
        badge = "GHOST TIME"
    ),
    ENDLESS_RUSH(
        title = "Endless Rush",
        subtitle = "Survive escalating highway traffic waves and chain drift combos.",
        badge = "SURVIVAL"
    )
}

enum class ControlScheme(val title: String, val description: String) {
    ARCADE_PEDALS(
        title = "Arcade Pedals",
        description = "Dedicated left/right steering pads with Drift & Nitro buttons."
    ),
    TOUCH_DRAG(
        title = "Touch Drag",
        description = "Slide your finger horizontally anywhere on the track to steer."
    )
}

enum class CarBodyShape {
    COUPE,
    INTERCEPTOR,
    WIDEBODY,
    HYPER_PROTO
}

data class CarLivery(
    val name: String,
    val primary: Color,
    val secondary: Color,
    val accent: Color
)

data class CarSpec(
    val id: String,
    val name: String,
    val division: String,
    val tagline: String,
    val bodyShape: CarBodyShape,
    val baseSpeedStat: Int,
    val baseAccelStat: Int,
    val baseHandlingStat: Int,
    val baseNitroStat: Int,
    val unlockCost: Int,
    val liveries: List<CarLivery>
)

data class CarGarageState(
    val spec: CarSpec,
    val isUnlocked: Boolean,
    val engineLevel: Int,
    val nitroLevel: Int,
    val handlingLevel: Int,
    val selectedPaintIndex: Int
) {
    val activeLivery: CarLivery
        get() = spec.liveries.getOrElse(selectedPaintIndex) { spec.liveries.first() }

    val totalSpeedStat: Int
        get() = (spec.baseSpeedStat + (engineLevel - 1) * 5).coerceAtMost(100)

    val totalAccelStat: Int
        get() = (spec.baseAccelStat + (engineLevel - 1) * 4 + (nitroLevel - 1) * 2).coerceAtMost(100)

    val totalHandlingStat: Int
        get() = (spec.baseHandlingStat + (handlingLevel - 1) * 6).coerceAtMost(100)

    val totalNitroStat: Int
        get() = (spec.baseNitroStat + (nitroLevel - 1) * 6).coerceAtMost(100)

    val maxSpeedKmh: Float
        get() = 245f + totalSpeedStat * 1.15f

    val accelRate: Float
        get() = 115f + totalAccelStat * 1.25f

    val steerAgility: Float
        get() = 1.0f + (totalHandlingStat / 100f) * 0.75f

    val nitroBoostMultiplier: Float
        get() = 1.24f + (totalNitroStat / 100f) * 0.14f

    val nextEngineCost: Int get() = engineLevel * 250
    val nextNitroCost: Int get() = nitroLevel * 220
    val nextHandlingCost: Int get() = handlingLevel * 220
}

enum class UpgradeStat {
    ENGINE,
    NITRO,
    HANDLING
}

enum class TrackEnvironment {
    HARBOR_NIGHT,
    CANYON_SUNSET,
    APEX_GP
}

data class TrackSpec(
    val id: String,
    val name: String,
    val location: String,
    val subtitle: String,
    val environment: TrackEnvironment,
    val laps: Int,
    val lapLengthMeters: Float,
    val difficulty: String,
    val curveAmplitude: Float,
    val curveFrequency: Float,
    val rivalCount: Int,
    val goldTimeMs: Long,
    val silverTimeMs: Long,
    val bronzeTimeMs: Long,
    val rewardMultiplier: Float,
    val skyTop: Color,
    val skyBottom: Color,
    val shoulderColor: Color,
    val accentColor: Color
)

data class RaceSummary(
    val trackId: String,
    val mode: RaceMode,
    val carId: String,
    val position: Int,
    val totalRacers: Int,
    val finishTimeMs: Long,
    val bestLapMs: Long,
    val topSpeedKmh: Int,
    val driftScore: Int,
    val nearMissCount: Int,
    val creditsEarned: Int,
    val isNewRecord: Boolean,
    val completedRace: Boolean
)
