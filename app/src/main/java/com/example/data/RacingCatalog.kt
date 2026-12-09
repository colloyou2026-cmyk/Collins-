package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.model.CarBodyShape
import com.example.model.CarLivery
import com.example.model.CarSpec
import com.example.model.TrackEnvironment
import com.example.model.TrackSpec

object RacingCatalog {

    val cars: List<CarSpec> = listOf(
        CarSpec(
            id = "vortex_gt",
            name = "Vortex GT",
            division = "STREET CLASS",
            tagline = "Balanced twin-cam coupe built for crisp apex exits.",
            bodyShape = CarBodyShape.COUPE,
            baseSpeedStat = 64,
            baseAccelStat = 68,
            baseHandlingStat = 70,
            baseNitroStat = 65,
            unlockCost = 0,
            liveries = listOf(
                CarLivery("Apex Crimson", Color(0xFFFF4D2D), Color(0xFF1A1E29), Color(0xFFFFFFFF)),
                CarLivery("Midnight Pearl", Color(0xFF3949AB), Color(0xFF0E1424), Color(0xFF00E5FF)),
                CarLivery("Viper Lime", Color(0xFF76FF03), Color(0xFF141E14), Color(0xFFFFFFFF)),
                CarLivery("Stealth Carbon", Color(0xFF37474F), Color(0xFF11161D), Color(0xFFFFC83D))
            )
        ),
        CarSpec(
            id = "cobalt_interceptor",
            name = "Cobalt R-9",
            division = "GT PRO",
            tagline = "Long-gear twin-turbo missile built for high-speed straights.",
            bodyShape = CarBodyShape.INTERCEPTOR,
            baseSpeedStat = 76,
            baseAccelStat = 72,
            baseHandlingStat = 68,
            baseNitroStat = 72,
            unlockCost = 900,
            liveries = listOf(
                CarLivery("Electric Cobalt", Color(0xFF0091EA), Color(0xFF0A192F), Color(0xFF00E5FF)),
                CarLivery("Solar Flare", Color(0xFFFF6D00), Color(0xFF1F130B), Color(0xFFFFE082)),
                CarLivery("Arctic White", Color(0xFFECEFF1), Color(0xFF263238), Color(0xFFFF4D2D)),
                CarLivery("Emerald Spec", Color(0xFF00BFA5), Color(0xFF09201D), Color(0xFFFFFFFF))
            )
        ),
        CarSpec(
            id = "solaris_drift",
            name = "Solaris Widebody",
            division = "DRIFT SPEC",
            tagline = "Ultra-wide stance with razor sharp turn-in and long drift chains.",
            bodyShape = CarBodyShape.WIDEBODY,
            baseSpeedStat = 72,
            baseAccelStat = 78,
            baseHandlingStat = 82,
            baseNitroStat = 76,
            unlockCost = 1600,
            liveries = listOf(
                CarLivery("Championship Gold", Color(0xFFFFC83D), Color(0xFF211A0A), Color(0xFFFF4D2D)),
                CarLivery("Neon Magenta", Color(0xFFFF2E93), Color(0xFF1F0C1C), Color(0xFF00E5FF)),
                CarLivery("Tarmac Slate", Color(0xFF607D8B), Color(0xFF121820), Color(0xFF2EE59D)),
                CarLivery("Crimson Track", Color(0xFFD50000), Color(0xFF180808), Color(0xFFFFC83D))
            )
        ),
        CarSpec(
            id = "phantom_hyper",
            name = "Phantom Hyper-X",
            division = "PROTOTYPE",
            tagline = "Active-aero carbon prototype engineered to shatter track records.",
            bodyShape = CarBodyShape.HYPER_PROTO,
            baseSpeedStat = 84,
            baseAccelStat = 84,
            baseHandlingStat = 80,
            baseNitroStat = 84,
            unlockCost = 2800,
            liveries = listOf(
                CarLivery("Hyper Cyan", Color(0xFF121B2B), Color(0xFF05080F), Color(0xFF00E5FF)),
                CarLivery("Prototype Red", Color(0xFFE53935), Color(0xFF0B0E14), Color(0xFFFFC83D)),
                CarLivery("Ghost Silver", Color(0xFFB0BEC5), Color(0xFF151C24), Color(0xFF00E5FF)),
                CarLivery("Obsidian Gold", Color(0xFF1C1C24), Color(0xFF07070A), Color(0xFFFFC83D))
            )
        )
    )

    val tracks: List<TrackSpec> = listOf(
        TrackSpec(
            id = "neon_harbor",
            name = "Neon Harbor Circuit",
            location = "PACIFIC DOCKS",
            subtitle = "Sweeping coastal curves lit by container-port floodlights.",
            environment = TrackEnvironment.HARBOR_NIGHT,
            laps = 3,
            lapLengthMeters = 1350f,
            difficulty = "ROOKIE",
            curveAmplitude = 0.55f,
            curveFrequency = 0.0028f,
            rivalCount = 5,
            goldTimeMs = 62_000L,
            silverTimeMs = 70_000L,
            bronzeTimeMs = 79_000L,
            rewardMultiplier = 1.0f,
            skyTop = Color(0xFF060B16),
            skyBottom = Color(0xFF10223D),
            shoulderColor = Color(0xFF0B1526),
            accentColor = Color(0xFF00E5FF)
        ),
        TrackSpec(
            id = "redrock_canyon",
            name = "Redrock Canyon Run",
            location = "MOJAVE RIDGE",
            subtitle = "Dusk canyon switchbacks demanding early braking and clean drifts.",
            environment = TrackEnvironment.CANYON_SUNSET,
            laps = 3,
            lapLengthMeters = 1550f,
            difficulty = "PRO",
            curveAmplitude = 0.85f,
            curveFrequency = 0.0037f,
            rivalCount = 5,
            goldTimeMs = 74_000L,
            silverTimeMs = 83_000L,
            bronzeTimeMs = 93_000L,
            rewardMultiplier = 1.3f,
            skyTop = Color(0xFF1B0B18),
            skyBottom = Color(0xFF4A1B1D),
            shoulderColor = Color(0xFF281414),
            accentColor = Color(0xFFFF8C42)
        ),
        TrackSpec(
            id = "apex_gp",
            name = "Apex Grand Prix",
            location = "TOKYO BAY ARENA",
            subtitle = "Floodlit championship speedway with double-apex chicanes.",
            environment = TrackEnvironment.APEX_GP,
            laps = 4,
            lapLengthMeters = 1650f,
            difficulty = "ELITE",
            curveAmplitude = 1.0f,
            curveFrequency = 0.0044f,
            rivalCount = 5,
            goldTimeMs = 98_000L,
            silverTimeMs = 109_000L,
            bronzeTimeMs = 122_000L,
            rewardMultiplier = 1.65f,
            skyTop = Color(0xFF05070E),
            skyBottom = Color(0xFF181633),
            shoulderColor = Color(0xFF0F1322),
            accentColor = Color(0xFFFF4D2D)
        )
    )

    fun getCar(carId: String): CarSpec = cars.firstOrNull { it.id == carId } ?: cars.first()
    fun getTrack(trackId: String): TrackSpec = tracks.firstOrNull { it.id == trackId } ?: tracks.first()
}
