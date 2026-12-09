package com.example.data

import com.example.data.local.CarOwnershipEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.RaceRecordEntity
import com.example.data.local.RacingDao
import com.example.model.CarGarageState
import com.example.model.ControlScheme
import com.example.model.RaceMode
import com.example.model.RaceSummary
import com.example.model.UpgradeStat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class RacingRepository(private val dao: RacingDao) {

    val profile: Flow<PlayerProfileEntity> = dao.observeProfile().map { it ?: PlayerProfileEntity() }

    val garageCars: Flow<List<CarGarageState>> = dao.observeCarOwnership().map { ownedList ->
        val byId = ownedList.associateBy { it.carId }
        RacingCatalog.cars.map { spec ->
            val owned = byId[spec.id]
            CarGarageState(
                spec = spec,
                isUnlocked = owned?.isUnlocked ?: (spec.unlockCost == 0),
                engineLevel = owned?.engineLevel ?: 1,
                nitroLevel = owned?.nitroLevel ?: 1,
                handlingLevel = owned?.handlingLevel ?: 1,
                selectedPaintIndex = owned?.selectedPaintIndex ?: 0
            )
        }
    }

    val recentRecords: Flow<List<RaceRecordEntity>> = dao.observeRecentRecords()

    val bestTimeByTrack: Flow<Map<String, Long>> = recentRecords.map { records ->
        records
            .filter { it.mode != RaceMode.ENDLESS_RUSH.name && it.finishTimeMs > 0L }
            .groupBy { it.trackId }
            .mapValues { (_, list) -> list.minOf { it.finishTimeMs } }
    }

    val bestEndlessScore: Flow<Int> = recentRecords.map { records ->
        records
            .filter { it.mode == RaceMode.ENDLESS_RUSH.name }
            .maxOfOrNull { it.driftScore } ?: 0
    }

    suspend fun ensureSeeded() {
        if (dao.getProfileOnce() == null) {
            dao.upsertProfile(PlayerProfileEntity())
        }
        val initialCars = RacingCatalog.cars.map { spec ->
            CarOwnershipEntity(
                carId = spec.id,
                isUnlocked = spec.unlockCost == 0
            )
        }
        dao.insertAllCarOwnershipIfAbsent(initialCars)
    }

    suspend fun selectTrack(trackId: String) {
        val current = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(current.copy(selectedTrackId = trackId))
    }

    suspend fun selectMode(mode: RaceMode) {
        val current = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(current.copy(selectedMode = mode.name))
    }

    suspend fun selectCar(carId: String) {
        val ownership = dao.getCarOwnershipOnce(carId)
        val spec = RacingCatalog.getCar(carId)
        if (ownership?.isUnlocked == true || spec.unlockCost == 0) {
            val current = dao.getProfileOnce() ?: PlayerProfileEntity()
            dao.upsertProfile(current.copy(selectedCarId = carId))
        }
    }

    suspend fun updateControlSettings(scheme: ControlScheme, autoThrottle: Boolean) {
        val current = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(
            current.copy(
                controlScheme = scheme.name,
                autoThrottle = autoThrottle
            )
        )
    }

    suspend fun selectCarPaint(carId: String, paintIndex: Int) {
        val existing = dao.getCarOwnershipOnce(carId)
            ?: CarOwnershipEntity(carId = carId, isUnlocked = RacingCatalog.getCar(carId).unlockCost == 0)
        dao.upsertCarOwnership(existing.copy(selectedPaintIndex = paintIndex))
    }

    suspend fun unlockCar(carId: String): Boolean {
        val spec = RacingCatalog.getCar(carId)
        val profile = dao.getProfileOnce() ?: PlayerProfileEntity()
        val existing = dao.getCarOwnershipOnce(carId)
        if (existing?.isUnlocked == true) return true
        if (profile.credits < spec.unlockCost) return false

        dao.upsertProfile(
            profile.copy(
                credits = profile.credits - spec.unlockCost,
                selectedCarId = carId
            )
        )
        dao.upsertCarOwnership(
            (existing ?: CarOwnershipEntity(carId = carId, isUnlocked = true)).copy(isUnlocked = true)
        )
        return true
    }

    suspend fun upgradeCarStat(carId: String, stat: UpgradeStat): Boolean {
        val spec = RacingCatalog.getCar(carId)
        val profile = dao.getProfileOnce() ?: PlayerProfileEntity()
        val existing = dao.getCarOwnershipOnce(carId)
            ?: CarOwnershipEntity(carId = carId, isUnlocked = spec.unlockCost == 0)
        if (!existing.isUnlocked) return false

        val (level, cost) = when (stat) {
            UpgradeStat.ENGINE -> existing.engineLevel to existing.engineLevel * 250
            UpgradeStat.NITRO -> existing.nitroLevel to existing.nitroLevel * 220
            UpgradeStat.HANDLING -> existing.handlingLevel to existing.handlingLevel * 220
        }
        if (level >= 5 || profile.credits < cost) return false

        val updatedCar = when (stat) {
            UpgradeStat.ENGINE -> existing.copy(engineLevel = level + 1)
            UpgradeStat.NITRO -> existing.copy(nitroLevel = level + 1)
            UpgradeStat.HANDLING -> existing.copy(handlingLevel = level + 1)
        }
        dao.upsertProfile(profile.copy(credits = profile.credits - cost))
        dao.upsertCarOwnership(updatedCar)
        return true
    }

    suspend fun recordRaceResult(summary: RaceSummary): RaceSummary {
        val profile = dao.getProfileOnce() ?: PlayerProfileEntity()
        val prevBest = if (summary.mode != RaceMode.ENDLESS_RUSH && summary.finishTimeMs > 0) {
            dao.getBestFinishTimeForTrack(summary.trackId)
        } else null

        val isNewRecord = summary.completedRace &&
            summary.mode != RaceMode.ENDLESS_RUSH &&
            summary.finishTimeMs > 0 &&
            (prevBest == null || summary.finishTimeMs < prevBest)

        val finalSummary = summary.copy(isNewRecord = isNewRecord)

        dao.insertRaceRecord(
            RaceRecordEntity(
                trackId = finalSummary.trackId,
                mode = finalSummary.mode.name,
                carId = finalSummary.carId,
                position = finalSummary.position,
                totalRacers = finalSummary.totalRacers,
                finishTimeMs = finalSummary.finishTimeMs,
                bestLapMs = finalSummary.bestLapMs,
                topSpeedKmh = finalSummary.topSpeedKmh,
                driftScore = finalSummary.driftScore,
                creditsEarned = finalSummary.creditsEarned
            )
        )

        val wonRace = finalSummary.completedRace && finalSummary.position == 1
        dao.upsertProfile(
            profile.copy(
                credits = profile.credits + finalSummary.creditsEarned,
                totalRaces = profile.totalRaces + 1,
                totalWins = profile.totalWins + if (wonRace) 1 else 0,
                totalDriftScore = profile.totalDriftScore + finalSummary.driftScore,
                topSpeedKmh = maxOf(profile.topSpeedKmh, finalSummary.topSpeedKmh)
            )
        )

        return finalSummary
    }
}
