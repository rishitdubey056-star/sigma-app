package com.example.data

import com.example.game.model.Difficulty
import com.example.game.model.DiscoveryId
import com.example.game.model.PermanentUpgradeType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlin.math.max

/**
 * Repository abstracting Room persistence for campaign progression, currencies,
 * permanent sanctuary upgrades, Codex discoveries, high scores, and audio settings.
 */
class ProgressionRepository(private val dao: GameDao) {

    val progressFlow: Flow<PlayerProgressState> = combine(
        dao.observeProgress(),
        dao.observeStageRecords()
    ) { entity, records ->
        val safeEntity = entity ?: PlayerProgressEntity()
        safeEntity.toDomain(records)
    }

    suspend fun ensureInitialized() {
        if (dao.getProgressOnce() == null) {
            dao.upsertProgress(PlayerProgressEntity())
        }
    }

    suspend fun recordCampaignVictory(
        stageNumber: Int,
        stars: Int,
        score: Int,
        difficulty: Difficulty,
        shardsEarned: Int,
        coresEarned: Int
    ) {
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        val updatedProgress = current.copy(
            highestStageCleared = max(current.highestStageCleared, stageNumber),
            lightShards = current.lightShards + shardsEarned,
            ancientCores = current.ancientCores + coresEarned,
            tutorialCompleted = current.tutorialCompleted || stageNumber == 1,
            replayTutorialNextRun = false,
            updatedAtMs = System.currentTimeMillis()
        )
        dao.upsertProgress(updatedProgress)

        val existingRecord = dao.getStageRecordOnce(stageNumber)
        val mergedRecord = StageRecordEntity(
            stageNumber = stageNumber,
            bestStars = max(existingRecord?.bestStars ?: 0, stars),
            bestScore = max(existingRecord?.bestScore ?: 0, score),
            clearedDifficultyName = difficulty.name,
            updatedAtMs = System.currentTimeMillis()
        )
        dao.upsertStageRecord(mergedRecord)
    }

    suspend fun recordRunDefeatOrEndless(
        isEndless: Boolean,
        waveReached: Int,
        score: Int,
        shardsEarned: Int,
        coresEarned: Int
    ) {
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        val updated = current.copy(
            lightShards = current.lightShards + shardsEarned,
            ancientCores = current.ancientCores + coresEarned,
            endlessBestWave = if (isEndless) max(current.endlessBestWave, waveReached) else current.endlessBestWave,
            endlessBestScore = if (isEndless) max(current.endlessBestScore, score) else current.endlessBestScore,
            updatedAtMs = System.currentTimeMillis()
        )
        dao.upsertProgress(updated)
    }

    suspend fun recordDiscovery(discoveryId: DiscoveryId): Boolean {
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        val set = parseDiscoveries(current.unlockedDiscoveriesCsv).toMutableSet()
        if (!set.add(discoveryId)) return false
        dao.upsertProgress(
            current.copy(
                unlockedDiscoveriesCsv = set.joinToString(",") { it.name },
                lightShards = current.lightShards + discoveryId.rewardShards,
                updatedAtMs = System.currentTimeMillis()
            )
        )
        return true
    }

    suspend fun purchasePermanentUpgrade(type: PermanentUpgradeType): Boolean {
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        val upgrades = parseUpgrades(current.permanentUpgradesCsv).toMutableMap()
        val level = upgrades[type] ?: 0
        if (level >= type.maxLevel) return false
        val cost = type.costForNextLevel(level)
        if (current.lightShards < cost) return false

        upgrades[type] = level + 1
        dao.upsertProgress(
            current.copy(
                lightShards = current.lightShards - cost,
                permanentUpgradesCsv = serializeUpgrades(upgrades),
                updatedAtMs = System.currentTimeMillis()
            )
        )
        return true
    }

    suspend fun updateDifficulty(difficulty: Difficulty) {
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        dao.upsertProgress(
            current.copy(
                selectedDifficultyName = difficulty.name,
                updatedAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateAudioVolumes(sfxVolume: Float, musicVolume: Float) {
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        dao.upsertProgress(
            current.copy(
                sfxVolume = sfxVolume.coerceIn(0f, 1f),
                musicVolume = musicVolume.coerceIn(0f, 1f),
                updatedAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun setReplayTutorialNextRun(enabled: Boolean) {
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        dao.upsertProgress(
            current.copy(
                replayTutorialNextRun = enabled,
                updatedAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun resetAllProgress() {
        dao.clearStageRecords()
        dao.clearProgress()
        dao.upsertProgress(PlayerProgressEntity())
    }

    private fun PlayerProgressEntity.toDomain(records: List<StageRecordEntity>): PlayerProgressState {
        val diff = runCatching { Difficulty.valueOf(selectedDifficultyName) }.getOrDefault(Difficulty.NORMAL)
        return PlayerProgressState(
            highestStageCleared = highestStageCleared,
            lightShards = lightShards,
            ancientCores = ancientCores,
            endlessBestWave = endlessBestWave,
            endlessBestScore = endlessBestScore,
            tutorialCompleted = tutorialCompleted,
            replayTutorialNextRun = replayTutorialNextRun,
            unlockedDiscoveries = parseDiscoveries(unlockedDiscoveriesCsv),
            permanentUpgrades = parseUpgrades(permanentUpgradesCsv),
            sfxVolume = sfxVolume,
            musicVolume = musicVolume,
            selectedDifficulty = diff,
            stageRecords = records.associateBy { it.stageNumber }
        )
    }

    private fun parseDiscoveries(csv: String): Set<DiscoveryId> {
        if (csv.isBlank()) return emptySet()
        return csv.split(",").mapNotNull { token ->
            runCatching { DiscoveryId.valueOf(token.trim()) }.getOrNull()
        }.toSet()
    }

    private fun parseUpgrades(csv: String): Map<PermanentUpgradeType, Int> {
        if (csv.isBlank()) return emptyMap()
        val result = mutableMapOf<PermanentUpgradeType, Int>()
        for (entry in csv.split(",")) {
            val parts = entry.split(":")
            if (parts.size == 2) {
                val type = runCatching { PermanentUpgradeType.valueOf(parts[0].trim()) }.getOrNull()
                val lv = parts[1].trim().toIntOrNull()
                if (type != null && lv != null && lv > 0) {
                    result[type] = lv.coerceAtMost(type.maxLevel)
                }
            }
        }
        return result
    }

    private fun serializeUpgrades(map: Map<PermanentUpgradeType, Int>): String =
        map.entries.filter { it.value > 0 }.joinToString(",") { "${it.key.name}:${it.value}" }
}
