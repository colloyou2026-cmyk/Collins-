package com.example

import com.example.data.RacingCatalog
import com.example.data.RacingRepository
import com.example.data.local.CarOwnershipEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.RaceRecordEntity
import com.example.data.local.RacingDao
import com.example.game.RaceEngine
import com.example.game.RaceInput
import com.example.game.RacePhase
import com.example.model.CarGarageState
import com.example.model.RaceMode
import com.example.model.UpgradeStat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeRacingDao : RacingDao {
    private val profile = MutableStateFlow<PlayerProfileEntity?>(null)
    private val cars = MutableStateFlow<List<CarOwnershipEntity>>(emptyList())
    private val records = MutableStateFlow<List<RaceRecordEntity>>(emptyList())
    private var nextRecordId = 1L

    override fun observeProfile(): Flow<PlayerProfileEntity?> = profile
    override suspend fun getProfileOnce(): PlayerProfileEntity? = profile.value
    override suspend fun upsertProfile(profile: PlayerProfileEntity) {
        this.profile.value = profile
    }

    override fun observeCarOwnership(): Flow<List<CarOwnershipEntity>> = cars
    override suspend fun getCarOwnershipOnce(carId: String): CarOwnershipEntity? =
        cars.value.find { it.carId == carId }

    override suspend fun upsertCarOwnership(car: CarOwnershipEntity) {
        cars.value = cars.value.filterNot { it.carId == car.carId } + car
    }

    override suspend fun insertAllCarOwnershipIfAbsent(cars: List<CarOwnershipEntity>) {
        val existingIds = this.cars.value.map { it.carId }.toSet()
        this.cars.value = this.cars.value + cars.filterNot { it.carId in existingIds }
    }

    override fun observeRecentRecords(): Flow<List<RaceRecordEntity>> = records
    override suspend fun getBestFinishTimeForTrack(trackId: String): Long? =
        records.value.filter { it.trackId == trackId && it.finishTimeMs > 0 }
            .minOfOrNull { it.finishTimeMs }

    override suspend fun insertRaceRecord(record: RaceRecordEntity) {
        records.value = listOf(record.copy(id = nextRecordId++)) + records.value
    }
}

class ExampleUnitTest {

    @Test
    fun `repository seeds starter car and processes engine upgrade`() = runTest {
        val dao = FakeRacingDao()
        val repo = RacingRepository(dao)
        repo.ensureSeeded()

        val initialProfile = repo.profile.first()
        assertEquals(750, initialProfile.credits)
        assertEquals("vortex_gt", initialProfile.selectedCarId)

        val upgraded = repo.upgradeCarStat("vortex_gt", UpgradeStat.ENGINE)
        assertTrue(upgraded)

        val updatedProfile = repo.profile.first()
        assertEquals(500, updatedProfile.credits)

        val vortex = repo.garageCars.first().first { it.spec.id == "vortex_gt" }
        assertEquals(2, vortex.engineLevel)
    }

    @Test
    fun `race engine accelerates after countdown and builds drift score`() {
        val starter = CarGarageState(
            spec = RacingCatalog.cars.first(),
            isUnlocked = true,
            engineLevel = 1,
            nitroLevel = 1,
            handlingLevel = 1,
            selectedPaintIndex = 0
        )
        val engine = RaceEngine(
            track = RacingCatalog.tracks.first(),
            mode = RaceMode.GRAND_PRIX,
            playerCar = starter,
            autoThrottle = true
        )

        // Advance past 3.2s countdown
        repeat(80) {
            engine.step(0.05f, RaceInput())
        }
        assertEquals(RacePhase.RACING, engine.snapshotHudState().phase)

        // Accelerate and drift right
        repeat(60) {
            engine.step(0.03f, RaceInput(steerInput = 1f, throttleHeld = true, brakeOrDriftHeld = false))
        }
        repeat(45) {
            engine.step(0.03f, RaceInput(steerInput = 1f, throttleHeld = true, brakeOrDriftHeld = true))
        }

        val hud = engine.snapshotHudState()
        assertTrue("Car should accelerate above 100 km/h, was ${hud.speedKmh}", hud.speedKmh > 100)
        assertTrue("Drifting should earn drift points, was ${hud.driftScore}", hud.driftScore > 0)
    }
}
