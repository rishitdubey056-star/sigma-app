package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.game.model.Difficulty
import com.example.game.model.DiscoveryId
import com.example.game.model.PermanentUpgradeType

@Entity(tableName = "player_progress")
data class PlayerProgressEntity(
    @PrimaryKey val profileId: Int = 1,
    val saveSchemaVersion: Int = CURRENT_SAVE_VERSION,
    val highestStageCleared: Int = 0,
    val lightShards: Int = 0,
    val ancientCores: Int = 0,
    val endlessBestWave: Int = 0,
    val endlessBestScore: Int = 0,
    val tutorialCompleted: Boolean = false,
    val replayTutorialNextRun: Boolean = false,
    val unlockedDiscoveriesCsv: String = "",
    val permanentUpgradesCsv: String = "",
    val sfxVolume: Float = 0.75f,
    val musicVolume: Float = 0.30f,
    val selectedDifficultyName: String = Difficulty.NORMAL.name,
    val updatedAtMs: Long = System.currentTimeMillis()
) {
    companion object {
        const val CURRENT_SAVE_VERSION = 1
    }
}

@Entity(tableName = "stage_records")
data class StageRecordEntity(
    @PrimaryKey val stageNumber: Int,
    val bestStars: Int = 0,
    val bestScore: Int = 0,
    val clearedDifficultyName: String = Difficulty.NORMAL.name,
    val updatedAtMs: Long = System.currentTimeMillis()
)

data class PlayerProgressState(
    val highestStageCleared: Int = 0,
    val lightShards: Int = 0,
    val ancientCores: Int = 0,
    val endlessBestWave: Int = 0,
    val endlessBestScore: Int = 0,
    val tutorialCompleted: Boolean = false,
    val replayTutorialNextRun: Boolean = false,
    val unlockedDiscoveries: Set<DiscoveryId> = emptySet(),
    val permanentUpgrades: Map<PermanentUpgradeType, Int> = emptyMap(),
    val sfxVolume: Float = 0.75f,
    val musicVolume: Float = 0.30f,
    val selectedDifficulty: Difficulty = Difficulty.NORMAL,
    val stageRecords: Map<Int, StageRecordEntity> = emptyMap()
) {
    val nextRecommendedStage: Int
        get() = (highestStageCleared + 1).coerceIn(1, com.example.game.simulation.CampaignDefinitions.TOTAL_CAMPAIGN_STAGES)

    val totalStarsEarned: Int
        get() = stageRecords.values.sumOf { it.bestStars }
}
