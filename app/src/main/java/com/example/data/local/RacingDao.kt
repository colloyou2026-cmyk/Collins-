package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RacingDao {

    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfileOnce(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)

    @Query("SELECT * FROM car_ownership")
    fun observeCarOwnership(): Flow<List<CarOwnershipEntity>>

    @Query("SELECT * FROM car_ownership WHERE carId = :carId")
    suspend fun getCarOwnershipOnce(carId: String): CarOwnershipEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCarOwnership(car: CarOwnershipEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllCarOwnershipIfAbsent(cars: List<CarOwnershipEntity>)

    @Query("SELECT * FROM race_records ORDER BY timestampMs DESC LIMIT 40")
    fun observeRecentRecords(): Flow<List<RaceRecordEntity>>

    @Query("SELECT MIN(finishTimeMs) FROM race_records WHERE trackId = :trackId AND mode != 'ENDLESS_RUSH' AND finishTimeMs > 0")
    suspend fun getBestFinishTimeForTrack(trackId: String): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRaceRecord(record: RaceRecordEntity)
}
