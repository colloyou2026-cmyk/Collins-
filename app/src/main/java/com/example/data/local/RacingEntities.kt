package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.ControlScheme
import com.example.model.RaceMode

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val credits: Int = 750,
    val selectedCarId: String = "vortex_gt",
    val selectedTrackId: String = "neon_harbor",
    val selectedMode: String = RaceMode.GRAND_PRIX.name,
    val controlScheme: String = ControlScheme.ARCADE_PEDALS.name,
    val autoThrottle: Boolean = true,
    val totalRaces: Int = 0,
    val totalWins: Int = 0,
    val totalDriftScore: Int = 0,
    val topSpeedKmh: Int = 0
)

@Entity(tableName = "car_ownership")
data class CarOwnershipEntity(
    @PrimaryKey val carId: String,
    val isUnlocked: Boolean,
    val engineLevel: Int = 1,
    val nitroLevel: Int = 1,
    val handlingLevel: Int = 1,
    val selectedPaintIndex: Int = 0
)

@Entity(tableName = "race_records")
data class RaceRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val trackId: String,
    val mode: String,
    val carId: String,
    val position: Int,
    val totalRacers: Int,
    val finishTimeMs: Long,
    val bestLapMs: Long,
    val topSpeedKmh: Int,
    val driftScore: Int,
    val creditsEarned: Int,
    val timestampMs: Long = System.currentTimeMillis()
)
