package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM player_progress WHERE profileId = 1 LIMIT 1")
    fun observeProgress(): Flow<PlayerProgressEntity?>

    @Query("SELECT * FROM player_progress WHERE profileId = 1 LIMIT 1")
    suspend fun getProgressOnce(): PlayerProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(entity: PlayerProgressEntity)

    @Query("SELECT * FROM stage_records ORDER BY stageNumber ASC")
    fun observeStageRecords(): Flow<List<StageRecordEntity>>

    @Query("SELECT * FROM stage_records WHERE stageNumber = :stageNumber LIMIT 1")
    suspend fun getStageRecordOnce(stageNumber: Int): StageRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStageRecord(record: StageRecordEntity)

    @Query("DELETE FROM player_progress")
    suspend fun clearProgress()

    @Query("DELETE FROM stage_records")
    suspend fun clearStageRecords()
}
