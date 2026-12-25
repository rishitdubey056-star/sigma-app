package com.example

import com.example.data.GameDao
import com.example.data.PlayerProgressEntity
import com.example.data.ProgressionRepository
import com.example.data.StageRecordEntity
import com.example.game.model.Difficulty
import com.example.game.model.DiscoveryId
import com.example.game.model.PermanentUpgradeType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionRepositoryTest {

    private class FakeGameDao : GameDao {
        private val progressFlow = MutableStateFlow<PlayerProgressEntity?>(null)
        private val recordsFlow = MutableStateFlow<Map<Int, StageRecordEntity>>(emptyMap())

        override fun observeProgress(): Flow<PlayerProgressEntity?> = progressFlow
        override suspend fun getProgressOnce(): PlayerProgressEntity? = progressFlow.value
        override suspend fun upsertProgress(entity: PlayerProgressEntity) {
            progressFlow.value = entity
        }

        override fun observeStageRecords(): Flow<List<StageRecordEntity>> =
            recordsFlow.map { it.values.sortedBy { r -> r.stageNumber } }

        override suspend fun getStageRecordOnce(stageNumber: Int): StageRecordEntity? =
            recordsFlow.value[stageNumber]

        override suspend fun upsertStageRecord(record: StageRecordEntity) {
            recordsFlow.value = recordsFlow.value + (record.stageNumber to record)
        }

        override suspend fun clearProgress() {
            progressFlow.value = null
        }

        override suspend fun clearStageRecords() {
            recordsFlow.value = emptyMap()
        }
    }

    @Test
    fun `progression repository persists campaign clears, discoveries, upgrades, audio, and reset`() = runTest {
        val repo = ProgressionRepository(FakeGameDao())
        repo.ensureInitialized()

        repo.recordCampaignVictory(
            stageNumber = 1,
            stars = 3,
            score = 2100,
            difficulty = Difficulty.NORMAL,
            shardsEarned = 75,
            coresEarned = 1
        )
        assertTrue(repo.recordDiscovery(DiscoveryId.FIRST_REFLECTION))
        assertFalse("Duplicate discovery should not double-award shards", repo.recordDiscovery(DiscoveryId.FIRST_REFLECTION))

        assertTrue(repo.purchasePermanentUpgrade(PermanentUpgradeType.BEAM_POWER))
        repo.updateAudioVolumes(0.5f, 0.2f)
        repo.updateDifficulty(Difficulty.HARD)

        val saved = repo.progressFlow.first()
        assertEquals(1, saved.highestStageCleared)
        assertEquals(2, saved.nextRecommendedStage)
        assertEquals(3, saved.stageRecords[1]?.bestStars)
        assertEquals(1, saved.permanentUpgrades[PermanentUpgradeType.BEAM_POWER])
        assertTrue(DiscoveryId.FIRST_REFLECTION in saved.unlockedDiscoveries)
        assertEquals(0.5f, saved.sfxVolume, 0.001f)
        assertEquals(0.2f, saved.musicVolume, 0.001f)
        assertEquals(Difficulty.HARD, saved.selectedDifficulty)

        val expectedShards = 75 + DiscoveryId.FIRST_REFLECTION.rewardShards -
            PermanentUpgradeType.BEAM_POWER.costForNextLevel(0)
        assertEquals(expectedShards, saved.lightShards)

        repo.resetAllProgress()
        val reset = repo.progressFlow.first()
        assertEquals(0, reset.highestStageCleared)
        assertEquals(0, reset.lightShards)
        assertTrue(reset.unlockedDiscoveries.isEmpty())
    }
}
