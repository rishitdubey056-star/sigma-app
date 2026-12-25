package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.LumenDatabase
import com.example.data.ProgressionRepository
import com.example.game.model.Difficulty
import com.example.game.model.DiscoveryId
import com.example.game.model.PermanentUpgradeType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var db: LumenDatabase
    private lateinit var repository: ProgressionRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, LumenDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = ProgressionRepository(db.gameDao())
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `app name string matches Lumen Bastion`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Lumen Bastion", appName)
    }

    @Test
    fun `room persistence saves campaign victory discoveries and permanent upgrades`() = runTest {
        repository.ensureInitialized()
        repository.recordCampaignVictory(
            stageNumber = 1,
            stars = 3,
            score = 1850,
            difficulty = Difficulty.NORMAL,
            shardsEarned = 75,
            coresEarned = 1
        )
        val discUnlocked = repository.recordDiscovery(DiscoveryId.FIRST_REFLECTION)
        assertTrue(discUnlocked)

        val bought = repository.purchasePermanentUpgrade(PermanentUpgradeType.BEAM_POWER)
        assertTrue(bought)

        val saved = repository.progressFlow.first()
        assertEquals(1, saved.highestStageCleared)
        assertEquals(2, saved.nextRecommendedStage)
        assertEquals(3, saved.stageRecords[1]?.bestStars)
        assertEquals(1, saved.permanentUpgrades[PermanentUpgradeType.BEAM_POWER])
        assertTrue(DiscoveryId.FIRST_REFLECTION in saved.unlockedDiscoveries)
        assertEquals(75 + DiscoveryId.FIRST_REFLECTION.rewardShards - PermanentUpgradeType.BEAM_POWER.costForNextLevel(0), saved.lightShards)
    }
}
