package com.example.game.simulation

import com.example.game.model.BeamColor
import com.example.game.model.CampaignStage
import com.example.game.model.EnemyType
import com.example.game.model.LightSource
import com.example.game.model.Obstacle
import com.example.game.model.OpticalComponentType
import com.example.game.model.TutorialCondition
import com.example.game.model.TutorialStep
import com.example.game.model.Vec2
import com.example.game.model.WaveDefinition
import com.example.game.model.WaveSpawnGroup
import com.example.game.model.WorldConfig
import kotlin.math.PI

/**
 * 5 progressive 16:9 landscape stages (1600x900 grid, 100x100 tiles) where enemies advance
 * Left -> Right toward the Bastion Gate on the East side.
 * Every stage teaches or tests a distinct optical mechanic with clean geometry aligned to grid centers.
 */
object CampaignDefinitions {

    private fun deg(degrees: Float): Float = (degrees * PI / 180.0).toFloat()

    val stages: List<CampaignStage> = listOf(
        // =========================================================================
        // STAGE 1: FIRST REFLECTION (Mirror Interactive Tutorial - 3 Waves)
        // =========================================================================
        CampaignStage(
            stageNumber = 1,
            title = "First Reflection",
            subtitle = "Outer Walk • Mirror Basics",
            teachesLabel = "Teaches: Mirror Placement & Direct-Aim Reflection",
            objectiveSummary = "Place a Mirror inside the vertical beam, drag its Aim Handle toward the road, and repel 3 waves of Shadow Runners.",
            unlockedComponents = listOf(OpticalComponentType.MIRROR),
            startingLumen = 80,
            baseGateHp = 100,
            gatePosition = Vec2(1480f, 450f),
            lightSources = listOf(
                // North emitter firing straight South down col 4 (x = 450)
                LightSource(
                    id = "src_north_1",
                    position = Vec2(450f, 75f),
                    angleRad = deg(90f),
                    color = BeamColor.WHITE,
                    baseIntensity = 1.08f,
                    maxRange = 1850f
                )
            ),
            paths = listOf(
                // Clean horizontal corridor from West to Gate on East
                listOf(
                    Vec2(60f, 550f),
                    Vec2(650f, 550f),
                    Vec2(850f, 450f),
                    Vec2(1450f, 450f)
                )
            ),
            obstacles = listOf(
                Obstacle("pillar_1", Vec2(950f, 250f), 38f)
            ),
            waves = listOf(
                WaveDefinition(
                    waveNumber = 1,
                    title = "First Shadows",
                    groups = listOf(WaveSpawnGroup(EnemyType.SHADOW_RUNNER, count = 4, intervalSeconds = 1.8f)),
                    clearRewardLumen = 35,
                    offersUpgradeAfterClear = true
                ),
                WaveDefinition(
                    waveNumber = 2,
                    title = "Swift Pack",
                    groups = listOf(WaveSpawnGroup(EnemyType.SHADOW_RUNNER, count = 7, intervalSeconds = 1.3f)),
                    clearRewardLumen = 40
                ),
                WaveDefinition(
                    waveNumber = 3,
                    title = "Dusk Surge",
                    groups = listOf(WaveSpawnGroup(EnemyType.SHADOW_RUNNER, count = 10, intervalSeconds = 1.0f)),
                    clearRewardLumen = 50
                )
            ),
            tutorialSteps = listOf(
                TutorialStep(
                    id = "s1_place_mirror",
                    stepIndex = 1,
                    totalSteps = 4,
                    title = "Place a Mirror",
                    instruction = "Tap or drag MIRROR onto the highlighted socket, rotate the handle to preview, then tap Place.",
                    condition = TutorialCondition.PLACE_MIRROR_IN_BEAM,
                    targetComponent = OpticalComponentType.MIRROR,
                    highlightWorldPos = WorldConfig.cellCenter(4, 2) // (450, 250) cleanly above road in x=450 beam
                ),
                TutorialStep(
                    id = "s1_aim_mirror",
                    stepIndex = 2,
                    totalSteps = 4,
                    title = "Aim the Reflected Beam",
                    instruction = "Drag the brass Aim Handle around your Mirror to point the beam directly along the dark road.",
                    condition = TutorialCondition.AIM_BEAM_ON_PATH,
                    targetComponent = OpticalComponentType.MIRROR,
                    highlightWorldPos = WorldConfig.cellCenter(9, 4)
                ),
                TutorialStep(
                    id = "s1_start_wave",
                    stepIndex = 3,
                    totalSteps = 4,
                    title = "Send Wave 1",
                    instruction = "Tap SEND WAVE on the right. Every defeated shadow drops Lumen to expand your mirror chain.",
                    condition = TutorialCondition.START_FIRST_WAVE
                ),
                TutorialStep(
                    id = "s1_claim_upgrade",
                    stepIndex = 4,
                    totalSteps = 4,
                    title = "Pick Your Upgrade",
                    instruction = "Clear Wave 1 and pick one of 3 randomized optical upgrades.",
                    condition = TutorialCondition.CLAIM_UPGRADE
                )
            ),
            rewardShards = 55,
            rewardCores = 0
        ),

        // =========================================================================
        // STAGE 2: PRISMATIC SPLIT (Prism 3-Colour Dispersion - 4 Waves)
        // =========================================================================
        CampaignStage(
            stageNumber = 2,
            title = "Prismatic Split",
            subtitle = "Twin Cloister • Prism Dispersion",
            teachesLabel = "Teaches: Prism 3-Way Chromatic Splitting",
            objectiveSummary = "Place a Prism in the central West beam to disperse light into 3 coloured rays sweeping both shadow lanes.",
            unlockedComponents = listOf(OpticalComponentType.MIRROR, OpticalComponentType.PRISM),
            startingLumen = 115,
            baseGateHp = 100,
            gatePosition = Vec2(1480f, 450f),
            lightSources = listOf(
                // West emitter firing straight East down row 4 (y = 450)
                LightSource(
                    id = "src_west_2",
                    position = Vec2(85f, 450f),
                    angleRad = deg(0f),
                    color = BeamColor.WHITE,
                    baseIntensity = 1.15f,
                    maxRange = 1850f
                )
            ),
            paths = listOf(
                listOf(Vec2(70f, 200f), Vec2(1050f, 200f), Vec2(1280f, 360f), Vec2(1450f, 450f)),
                listOf(Vec2(70f, 700f), Vec2(1050f, 700f), Vec2(1280f, 540f), Vec2(1450f, 450f))
            ),
            obstacles = listOf(
                Obstacle("pillar_2a", Vec2(850f, 450f), 38f)
            ),
            waves = listOf(
                WaveDefinition(
                    1, "Twin Approach",
                    listOf(
                        WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 4, 1.5f, 0),
                        WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 4, 1.5f, 1, 0.8f)
                    ),
                    clearRewardLumen = 40
                ),
                WaveDefinition(
                    2, "Split Swarms",
                    listOf(
                        WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 7, 1.1f, 0),
                        WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 7, 1.1f, 1, 0.5f)
                    ),
                    clearRewardLumen = 45,
                    offersUpgradeAfterClear = true
                ),
                WaveDefinition(
                    3, "Dual Blitz",
                    listOf(
                        WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 10, 0.88f, 0),
                        WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 10, 0.88f, 1, 0.4f)
                    ),
                    clearRewardLumen = 55
                ),
                WaveDefinition(
                    4, "Cloister Flood",
                    listOf(
                        WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 13, 0.75f, 0),
                        WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 13, 0.75f, 1, 0.4f)
                    ),
                    clearRewardLumen = 65
                )
            ),
            tutorialSteps = listOf(
                TutorialStep(
                    id = "s2_place_prism",
                    stepIndex = 1,
                    totalSteps = 2,
                    title = "Split Light With a Prism",
                    instruction = "Select PRISM and place it on the highlighted center socket to split the beam into 3 coloured rays.",
                    condition = TutorialCondition.PLACE_PRISM_IN_BEAM,
                    targetComponent = OpticalComponentType.PRISM,
                    highlightWorldPos = WorldConfig.cellCenter(4, 4) // (450, 450) dead center in West beam!
                ),
                TutorialStep(
                    id = "s2_send_wave",
                    stepIndex = 2,
                    totalSteps = 2,
                    title = "Cover Both Lanes",
                    instruction = "Use Mirrors to bounce any ray straight along the North and South roads, then tap SEND WAVE.",
                    condition = TutorialCondition.START_FIRST_WAVE
                )
            ),
            rewardShards = 75,
            rewardCores = 1
        ),

        // =========================================================================
        // STAGE 3: FOCUSED CONVERGENCE (Focus Lens vs Shadow Brutes - 5 Waves)
        // =========================================================================
        CampaignStage(
            stageNumber = 3,
            title = "Focused Convergence",
            subtitle = "Sun Altar • Lens Fusion",
            teachesLabel = "Teaches: Focus Lens Fusion vs Armoured Brutes",
            objectiveSummary = "Place a Focus Lens where the North & South beams collide to fire a Converged Gold beam that melts Shadow Brute armour.",
            unlockedComponents = listOf(
                OpticalComponentType.MIRROR,
                OpticalComponentType.PRISM,
                OpticalComponentType.FOCUS_LENS
            ),
            startingLumen = 155,
            baseGateHp = 110,
            gatePosition = Vec2(1480f, 450f),
            lightSources = listOf(
                LightSource("src_north_3", Vec2(550f, 75f), deg(90f), BeamColor.WHITE, 1.02f, 1850f),
                LightSource("src_south_3", Vec2(550f, 825f), deg(270f), BeamColor.WHITE, 1.02f, 1850f)
            ),
            paths = listOf(
                listOf(
                    Vec2(70f, 220f),
                    Vec2(320f, 220f),
                    Vec2(320f, 680f),
                    Vec2(860f, 680f),
                    Vec2(860f, 450f),
                    Vec2(1450f, 450f)
                )
            ),
            obstacles = listOf(
                Obstacle("pillar_3a", Vec2(1150f, 250f), 38f),
                Obstacle("pillar_3b", Vec2(1150f, 650f), 38f)
            ),
            waves = listOf(
                WaveDefinition(
                    1, "Armoured Vanguard",
                    listOf(
                        WaveSpawnGroup(EnemyType.SHADOW_BRUTE, 2, 3.2f),
                        WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 4, 1.4f, startDelaySeconds = 2.0f)
                    ),
                    clearRewardLumen = 45
                ),
                WaveDefinition(
                    2, "Heavy March",
                    listOf(
                        WaveSpawnGroup(EnemyType.SHADOW_BRUTE, 3, 2.7f),
                        WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 6, 1.1f, startDelaySeconds = 1.4f)
                    ),
                    clearRewardLumen = 55,
                    offersUpgradeAfterClear = true
                ),
                WaveDefinition(
                    3, "Iron Shadows",
                    listOf(
                        WaveSpawnGroup(EnemyType.SHADOW_BRUTE, 4, 2.3f),
                        WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 8, 1.0f, startDelaySeconds = 1.0f)
                    ),
                    clearRewardLumen = 60
                ),
                WaveDefinition(
                    4, "Crushing Advance",
                    listOf(
                        WaveSpawnGroup(EnemyType.SHADOW_BRUTE, 5, 2.0f),
                        WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 10, 0.85f, startDelaySeconds = 0.8f)
                    ),
                    clearRewardLumen = 65,
                    offersUpgradeAfterClear = true
                ),
                WaveDefinition(
                    5, "Altar Siege",
                    listOf(
                        WaveSpawnGroup(EnemyType.SHADOW_BRUTE, 7, 1.8f),
                        WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 12, 0.78f, startDelaySeconds = 1.0f)
                    ),
                    clearRewardLumen = 80
                )
            ),
            tutorialSteps = listOf(
                TutorialStep(
                    id = "s3_converge_lens",
                    stepIndex = 1,
                    totalSteps = 2,
                    title = "Fuse Both Beams in a Focus Lens",
                    instruction = "Place a FOCUS LENS on the highlighted socket where the North and South beams meet, then aim it East along the road.",
                    condition = TutorialCondition.CONVERGE_LENS_BEAMS,
                    targetComponent = OpticalComponentType.FOCUS_LENS,
                    highlightWorldPos = WorldConfig.cellCenter(5, 4) // (550, 450) exact intersection!
                ),
                TutorialStep(
                    id = "s3_start_wave",
                    stepIndex = 2,
                    totalSteps = 2,
                    title = "Melt Brute Armour",
                    instruction = "Your Converged Gold super-beam pierces Brute armour! Tap SEND WAVE when aimed.",
                    condition = TutorialCondition.START_FIRST_WAVE
                )
            ),
            rewardShards = 95,
            rewardCores = 2
        ),

        // =========================================================================
        // STAGE 4: FLANKING ANGLES (Splitter & Shield Shades - 6 Waves)
        // =========================================================================
        CampaignStage(
            stageNumber = 4,
            title = "Flanking Angles",
            subtitle = "Mirror Nave • Crossfire",
            teachesLabel = "Teaches: Splitter Forks & Flanking Shield Shades",
            objectiveSummary = "Shield Shades block frontal rays! Place a Splitter and Mirrors to hit them from the side or rear for 135% flank damage.",
            unlockedComponents = OpticalComponentType.entries,
            startingLumen = 175,
            baseGateHp = 115,
            gatePosition = Vec2(1480f, 450f),
            lightSources = listOf(
                LightSource("src_north_4", Vec2(450f, 75f), deg(90f), BeamColor.WHITE, 1.1f, 1850f),
                LightSource("src_south_4", Vec2(950f, 825f), deg(270f), BeamColor.WHITE, 1.08f, 1850f)
            ),
            paths = listOf(
                listOf(
                    Vec2(70f, 450f),
                    Vec2(320f, 450f),
                    Vec2(320f, 220f),
                    Vec2(750f, 220f),
                    Vec2(750f, 650f),
                    Vec2(1180f, 650f),
                    Vec2(1180f, 450f),
                    Vec2(1450f, 450f)
                )
            ),
            obstacles = listOf(
                Obstacle("pillar_4a", Vec2(550f, 450f), 38f)
            ),
            waves = listOf(
                WaveDefinition(
                    1, "Shielded Scouts",
                    listOf(
                        WaveSpawnGroup(EnemyType.SHIELD_SHADE, 3, 2.5f),
                        WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 4, 1.3f, startDelaySeconds = 2.0f)
                    ),
                    clearRewardLumen = 50
                ),
                WaveDefinition(
                    2, "Phalanx Column",
                    listOf(
                        WaveSpawnGroup(EnemyType.SHIELD_SHADE, 5, 2.0f),
                        WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 6, 1.1f, startDelaySeconds = 1.2f)
                    ),
                    clearRewardLumen = 55,
                    offersUpgradeAfterClear = true
                ),
                WaveDefinition(
                    3, "Shield & Hammer",
                    listOf(
                        WaveSpawnGroup(EnemyType.SHIELD_SHADE, 4, 2.0f),
                        WaveSpawnGroup(EnemyType.SHADOW_BRUTE, 3, 2.6f, startDelaySeconds = 1.5f)
                    ),
                    clearRewardLumen = 65
                ),
                WaveDefinition(
                    4, "Crossfire Test",
                    listOf(
                        WaveSpawnGroup(EnemyType.SHIELD_SHADE, 6, 1.6f),
                        WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 10, 0.8f, startDelaySeconds = 0.8f)
                    ),
                    clearRewardLumen = 70,
                    offersUpgradeAfterClear = true
                ),
                WaveDefinition(
                    5, "Armoured Escort",
                    listOf(
                        WaveSpawnGroup(EnemyType.SHADOW_BRUTE, 4, 2.2f),
                        WaveSpawnGroup(EnemyType.SHIELD_SHADE, 6, 1.5f, startDelaySeconds = 1.0f)
                    ),
                    clearRewardLumen = 75
                ),
                WaveDefinition(
                    6, "Nave Reckoning",
                    listOf(
                        WaveSpawnGroup(EnemyType.SHIELD_SHADE, 7, 1.35f),
                        WaveSpawnGroup(EnemyType.SHADOW_BRUTE, 4, 2.1f, startDelaySeconds = 1.5f),
                        WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 10, 0.75f, startDelaySeconds = 2.5f)
                    ),
                    clearRewardLumen = 90
                )
            ),
            tutorialSteps = listOf(
                TutorialStep(
                    id = "s4_place_splitter",
                    stepIndex = 1,
                    totalSteps = 2,
                    title = "Fork Light With a Splitter",
                    instruction = "Place a SPLITTER on the highlighted socket in the South beam to fire dual 90° rays that flank Shield Shades.",
                    condition = TutorialCondition.PLACE_SPLITTER_IN_BEAM,
                    targetComponent = OpticalComponentType.SPLITTER,
                    highlightWorldPos = WorldConfig.cellCenter(9, 4) // (950, 450) in the x=950 South beam!
                ),
                TutorialStep(
                    id = "s4_start_wave",
                    stepIndex = 2,
                    totalSteps = 2,
                    title = "Strike From Behind",
                    instruction = "Shield Shades wear a violet shield in front — strike their side or back for bonus damage. Tap SEND WAVE.",
                    condition = TutorialCondition.START_FIRST_WAVE
                )
            ),
            rewardShards = 120,
            rewardCores = 3
        ),

        // =========================================================================
        // STAGE 5: THE BASTION GAUNTLET (Full 10-Wave Vertical Slice Mastery Test!)
        // =========================================================================
        CampaignStage(
            stageNumber = 5,
            title = "Bastion Gauntlet",
            subtitle = "Inner Sanctum • 10 Waves",
            teachesLabel = "Mastery Test: 10 Waves • All Optics • Dual Lanes",
            objectiveSummary = "Combine Mirrors, Prisms, Focus Lenses, and Splitters across two light emitters to survive all 10 escalating waves.",
            unlockedComponents = OpticalComponentType.entries,
            startingLumen = 210,
            baseGateHp = 125,
            gatePosition = Vec2(1485f, 450f),
            lightSources = listOf(
                LightSource("src_north_5", Vec2(450f, 75f), deg(90f), BeamColor.WHITE, 1.15f, 1900f),
                LightSource("src_south_5", Vec2(850f, 825f), deg(270f), BeamColor.WHITE, 1.15f, 1900f)
            ),
            paths = listOf(
                listOf(
                    Vec2(70f, 200f),
                    Vec2(650f, 200f),
                    Vec2(850f, 320f),
                    Vec2(1180f, 320f),
                    Vec2(1455f, 450f)
                ),
                listOf(
                    Vec2(70f, 700f),
                    Vec2(650f, 700f),
                    Vec2(850f, 580f),
                    Vec2(1180f, 580f),
                    Vec2(1455f, 450f)
                )
            ),
            obstacles = listOf(
                Obstacle("pillar_5a", Vec2(250f, 450f), 38f),
                Obstacle("pillar_5b", Vec2(1050f, 450f), 38f)
            ),
            waves = listOf(
                WaveDefinition(1, "Dusk Scouts", listOf(WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 5, 1.4f, 0), WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 5, 1.4f, 1, 0.8f)), 45),
                WaveDefinition(2, "Vanguard Sweep", listOf(WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 7, 1.1f, 0), WaveSpawnGroup(EnemyType.SHIELD_SHADE, 3, 2.2f, 1, 1.0f)), 50),
                WaveDefinition(3, "Heavy Approach", listOf(WaveSpawnGroup(EnemyType.SHADOW_BRUTE, 3, 2.6f, 0), WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 8, 1.0f, 1, 0.6f)), 60, offersUpgradeAfterClear = true),
                WaveDefinition(4, "Twin Phalanx", listOf(WaveSpawnGroup(EnemyType.SHIELD_SHADE, 4, 1.9f, 0), WaveSpawnGroup(EnemyType.SHIELD_SHADE, 4, 1.9f, 1, 0.9f)), 60),
                WaveDefinition(5, "Obsidian Tide", listOf(WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 12, 0.72f, 0), WaveSpawnGroup(EnemyType.SHADOW_BRUTE, 4, 2.3f, 1, 1.0f)), 65),
                WaveDefinition(6, "Sanctum Pressure", listOf(WaveSpawnGroup(EnemyType.SHADOW_BRUTE, 4, 2.1f, 0), WaveSpawnGroup(EnemyType.SHIELD_SHADE, 5, 1.7f, 1, 0.8f), WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 8, 0.85f, 0, 3.0f)), 75, offersUpgradeAfterClear = true),
                WaveDefinition(7, "Shadow Blitz", listOf(WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 15, 0.6f, 0), WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 15, 0.6f, 1, 0.4f)), 75),
                WaveDefinition(8, "Iron Wall", listOf(WaveSpawnGroup(EnemyType.SHADOW_BRUTE, 6, 1.85f, 0), WaveSpawnGroup(EnemyType.SHIELD_SHADE, 6, 1.55f, 1, 0.7f)), 85, offersUpgradeAfterClear = true),
                WaveDefinition(9, "Eclipse Vanguard", listOf(WaveSpawnGroup(EnemyType.SHADOW_BRUTE, 5, 1.7f, 0), WaveSpawnGroup(EnemyType.SHADOW_BRUTE, 5, 1.7f, 1, 0.8f), WaveSpawnGroup(EnemyType.SHIELD_SHADE, 6, 1.35f, 0, 2.2f), WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 12, 0.65f, 1, 2.8f)), 95),
                WaveDefinition(10, "Final Convergence", listOf(WaveSpawnGroup(EnemyType.SHADOW_BRUTE, 7, 1.55f, 0), WaveSpawnGroup(EnemyType.SHADOW_BRUTE, 7, 1.55f, 1, 0.7f), WaveSpawnGroup(EnemyType.SHIELD_SHADE, 8, 1.25f, 0, 1.5f), WaveSpawnGroup(EnemyType.SHIELD_SHADE, 8, 1.25f, 1, 2.0f), WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 16, 0.55f, 0, 3.5f)), 120)
            ),
            tutorialSteps = emptyList(),
            rewardShards = 200,
            rewardCores = 6
        )
    )

    fun getStage(stageNumber: Int): CampaignStage =
        stages.firstOrNull { it.stageNumber == stageNumber } ?: stages.first()

    fun generateEndlessWave(waveNumber: Int): WaveDefinition {
        val isSurgeWave = waveNumber % 5 == 0
        val intervalBase = (1.28f - waveNumber * 0.038f).coerceAtLeast(0.42f)
        val bruteInterval = (2.15f - waveNumber * 0.045f).coerceAtLeast(1.05f)
        val shadeInterval = (1.85f - waveNumber * 0.035f).coerceAtLeast(0.90f)

        val (title, groups) = when {
            isSurgeWave -> {
                val tier = waveNumber / 5
                val surgeTitle = when (tier % 3) {
                    1 -> "Eclipse Surge"
                    2 -> "Iron Citadel"
                    else -> "Solar Siege"
                }
                val rCount = 8 + waveNumber * 2
                val bCount = 2 + tier * 2
                val sCount = 2 + tier * 2
                surgeTitle to listOf(
                    WaveSpawnGroup(EnemyType.SHADOW_RUNNER, rCount / 2, (intervalBase * 0.85f).coerceAtLeast(0.36f), pathIndex = 0),
                    WaveSpawnGroup(EnemyType.SHADOW_RUNNER, rCount / 2, (intervalBase * 0.85f).coerceAtLeast(0.36f), pathIndex = 1, startDelaySeconds = 0.45f),
                    WaveSpawnGroup(EnemyType.SHADOW_BRUTE, bCount, bruteInterval, pathIndex = 0, startDelaySeconds = 1.4f),
                    WaveSpawnGroup(EnemyType.SHADOW_BRUTE, bCount, bruteInterval, pathIndex = 1, startDelaySeconds = 2.0f),
                    WaveSpawnGroup(EnemyType.SHIELD_SHADE, sCount, shadeInterval, pathIndex = waveNumber % 2, startDelaySeconds = 2.8f)
                )
            }

            waveNumber == 1 -> {
                "Opening Sweep" to listOf(
                    WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 5, 1.35f, pathIndex = 0),
                    WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 5, 1.35f, pathIndex = 1, startDelaySeconds = 0.7f)
                )
            }

            waveNumber % 4 == 2 -> {
                val brutes = (waveNumber / 2) + 1
                val runners = 4 + waveNumber
                "Armoured Vanguard" to listOf(
                    WaveSpawnGroup(EnemyType.SHADOW_BRUTE, brutes, bruteInterval, pathIndex = 0),
                    WaveSpawnGroup(EnemyType.SHADOW_BRUTE, (brutes - 1).coerceAtLeast(1), bruteInterval, pathIndex = 1, startDelaySeconds = 1.2f),
                    WaveSpawnGroup(EnemyType.SHADOW_RUNNER, runners, intervalBase, pathIndex = waveNumber % 2, startDelaySeconds = 1.8f)
                )
            }

            waveNumber % 4 == 3 -> {
                val shades = 2 + waveNumber / 2
                val runners = 5 + waveNumber
                "Shield Phalanx" to listOf(
                    WaveSpawnGroup(EnemyType.SHIELD_SHADE, shades, shadeInterval, pathIndex = 0),
                    WaveSpawnGroup(EnemyType.SHIELD_SHADE, shades, shadeInterval, pathIndex = 1, startDelaySeconds = 0.8f),
                    WaveSpawnGroup(EnemyType.SHADOW_RUNNER, runners, intervalBase, pathIndex = (waveNumber + 1) % 2, startDelaySeconds = 2.2f)
                )
            }

            waveNumber % 4 == 0 -> {
                val runners = 9 + waveNumber * 2
                val shades = (waveNumber / 3).coerceAtLeast(2)
                "Shadow Blitz" to listOf(
                    WaveSpawnGroup(EnemyType.SHADOW_RUNNER, runners / 2, (intervalBase * 0.72f).coerceAtLeast(0.35f), pathIndex = 0),
                    WaveSpawnGroup(EnemyType.SHADOW_RUNNER, runners / 2, (intervalBase * 0.72f).coerceAtLeast(0.35f), pathIndex = 1, startDelaySeconds = 0.35f),
                    WaveSpawnGroup(EnemyType.SHIELD_SHADE, shades, shadeInterval, pathIndex = waveNumber % 2, startDelaySeconds = 1.9f)
                )
            }

            else -> {
                val runners = 6 + waveNumber
                val brutes = (waveNumber / 3).coerceAtLeast(2)
                val shades = (waveNumber / 3).coerceAtLeast(2)
                "Crossfire Tide" to listOf(
                    WaveSpawnGroup(EnemyType.SHADOW_RUNNER, runners / 2, intervalBase, pathIndex = 0),
                    WaveSpawnGroup(EnemyType.SHADOW_RUNNER, runners / 2, intervalBase, pathIndex = 1, startDelaySeconds = 0.55f),
                    WaveSpawnGroup(EnemyType.SHADOW_BRUTE, brutes, bruteInterval, pathIndex = waveNumber % 2, startDelaySeconds = 1.2f),
                    WaveSpawnGroup(EnemyType.SHIELD_SHADE, shades, shadeInterval, pathIndex = (waveNumber + 1) % 2, startDelaySeconds = 1.9f)
                )
            }
        }

        val bonusLumen = if (isSurgeWave) 45 + waveNumber * 5 else 0
        return WaveDefinition(
            waveNumber = waveNumber,
            title = title,
            groups = groups,
            clearRewardLumen = 50 + waveNumber * 7 + bonusLumen,
            offersUpgradeAfterClear = isSurgeWave || waveNumber % 2 == 0
        )
    }

    /**
     * Dedicated 3-Emitter Endless Sanctum courtyard designed for high replayability:
     * - West-center, North, and South emitters intersect cleanly at grid centers for effortless Lens fusions,
     *   Prism 3-way splits, and Splitter crossfire flanking across both converging shadow lanes.
     */
    fun createEndlessStage(): CampaignStage = CampaignStage(
        stageNumber = 0,
        title = "Endless Sanctum",
        subtitle = "3 Emitters • Infinite Waves",
        teachesLabel = "Survive Infinite Waves • Surge Bosses Every 5 Waves",
        objectiveSummary = "Harness 3 grid-aligned emitters across twin shadow lanes. Upgrade every 2 waves and endure Eclipse Surges.",
        unlockedComponents = OpticalComponentType.entries,
        startingLumen = 225,
        baseGateHp = 130,
        gatePosition = Vec2(1485f, 450f),
        lightSources = listOf(
            // West-center emitter firing East along row 4 (y = 450)
            LightSource("src_endless_west", Vec2(85f, 450f), deg(0f), BeamColor.WHITE, 1.15f, 1950f),
            // North emitter firing South along col 5 (x = 550) — intersects West beam at (550, 450)!
            LightSource("src_endless_north", Vec2(550f, 75f), deg(90f), BeamColor.WHITE, 1.12f, 1950f),
            // South emitter firing North along col 9 (x = 950) — intersects West beam at (950, 450)!
            LightSource("src_endless_south", Vec2(950f, 825f), deg(270f), BeamColor.WHITE, 1.12f, 1950f)
        ),
        paths = listOf(
            listOf(
                Vec2(70f, 190f),
                Vec2(450f, 190f),
                Vec2(680f, 290f),
                Vec2(1150f, 290f),
                Vec2(1455f, 450f)
            ),
            listOf(
                Vec2(70f, 710f),
                Vec2(450f, 710f),
                Vec2(680f, 610f),
                Vec2(1150f, 610f),
                Vec2(1455f, 450f)
            )
        ),
        obstacles = listOf(
            Obstacle("endless_pillar_n", Vec2(1250f, 250f), 36f),
            Obstacle("endless_pillar_s", Vec2(1250f, 650f), 36f)
        ),
        waves = listOf(generateEndlessWave(1)),
        tutorialSteps = emptyList(),
        rewardShards = 120,
        rewardCores = 3
    )
}
