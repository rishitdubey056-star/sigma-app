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
 * 12 handcrafted, progressive 16:9 landscape campaign stages (1600x900, 100x100 tiles)
 * plus a dedicated 3-emitter Endless Sanctum survival courtyard.
 *
 * Every emitter is aligned cleanly to grid centers and every stage gives generous starting
 * Lumen so players can build satisfying optical chains right away and progress steadily.
 */
object CampaignDefinitions {

    const val TOTAL_CAMPAIGN_STAGES = 12

    private fun deg(degrees: Float): Float = (degrees * PI / 180.0).toFloat()

    private fun runner(count: Int, interval: Float, path: Int = 0, delay: Float = 0f) =
        WaveSpawnGroup(EnemyType.SHADOW_RUNNER, count, interval, path, delay)

    private fun brute(count: Int, interval: Float, path: Int = 0, delay: Float = 0f) =
        WaveSpawnGroup(EnemyType.SHADOW_BRUTE, count, interval, path, delay)

    private fun shield(count: Int, interval: Float, path: Int = 0, delay: Float = 0f) =
        WaveSpawnGroup(EnemyType.SHIELD_SHADE, count, interval, path, delay)

    val stages: List<CampaignStage> = listOf(
        // 1. FIRST LIGHT — Welcoming Mirror Tutorial (straight East killzone)
        CampaignStage(
            stageNumber = 1,
            title = "First Light",
            subtitle = "Mirror Tutorial",
            teachesLabel = "Teaches: Mirror Placement & Aiming",
            objectiveSummary = "Place a Mirror inside the white beam, aim it straight along the dark road, and defend the Gate.",
            unlockedComponents = listOf(OpticalComponentType.MIRROR),
            startingLumen = 95,
            baseGateHp = 120,
            gatePosition = Vec2(1480f, 450f),
            lightSources = listOf(
                LightSource("s1_n", Vec2(450f, 75f), deg(90f), BeamColor.WHITE, 1.15f, 1900f)
            ),
            paths = listOf(
                listOf(Vec2(60f, 450f), Vec2(1450f, 450f))
            ),
            obstacles = listOf(Obstacle("p1_a", Vec2(1050f, 250f), 36f)),
            waves = listOf(
                WaveDefinition(1, "First Shadows", listOf(runner(4, 1.7f)), 40, offersUpgradeAfterClear = true),
                WaveDefinition(2, "Swift Pack", listOf(runner(6, 1.35f)), 50)
            ),
            tutorialSteps = listOf(
                TutorialStep(
                    id = "s1_place_mirror",
                    stepIndex = 1,
                    totalSteps = 4,
                    title = "Place a Mirror",
                    instruction = "Tap or drag MIRROR onto the glowing socket, adjust angle if needed, then tap Place.",
                    condition = TutorialCondition.PLACE_MIRROR_IN_BEAM,
                    targetComponent = OpticalComponentType.MIRROR,
                    highlightWorldPos = WorldConfig.cellCenter(4, 2)
                ),
                TutorialStep(
                    id = "s1_aim_mirror",
                    stepIndex = 2,
                    totalSteps = 4,
                    title = "Aim the Beam",
                    instruction = "Drag the golden handle around your Mirror so the beam shines straight along the dark road.",
                    condition = TutorialCondition.AIM_BEAM_ON_PATH,
                    targetComponent = OpticalComponentType.MIRROR,
                    highlightWorldPos = WorldConfig.cellCenter(9, 4)
                ),
                TutorialStep(
                    id = "s1_start_wave",
                    stepIndex = 3,
                    totalSteps = 4,
                    title = "Send Wave 1",
                    instruction = "Tap SEND WAVE on the right to start the wave and earn Lumen!",
                    condition = TutorialCondition.START_FIRST_WAVE
                ),
                TutorialStep(
                    id = "s1_claim_upgrade",
                    stepIndex = 4,
                    totalSteps = 4,
                    title = "Pick an Upgrade",
                    instruction = "Clear Wave 1 and choose 1 of 3 power-ups.",
                    condition = TutorialCondition.CLAIM_UPGRADE
                )
            ),
            rewardShards = 60,
            rewardCores = 0
        ),

        // 2. DOUBLE BOUNCE — Mirror Chaining
        CampaignStage(
            stageNumber = 2,
            title = "Double Bounce",
            subtitle = "Mirror Chaining",
            teachesLabel = "Teaches: Chaining 2 Mirrors Together",
            objectiveSummary = "Bounce the beam across the courtyard to cover both the upper and lower turns.",
            unlockedComponents = listOf(OpticalComponentType.MIRROR),
            startingLumen = 115,
            baseGateHp = 120,
            gatePosition = Vec2(1480f, 550f),
            lightSources = listOf(
                LightSource("s2_n", Vec2(350f, 75f), deg(90f), BeamColor.WHITE, 1.15f, 1950f)
            ),
            paths = listOf(
                listOf(Vec2(60f, 250f), Vec2(750f, 250f), Vec2(750f, 550f), Vec2(1450f, 550f))
            ),
            obstacles = listOf(Obstacle("p2_a", Vec2(1050f, 250f), 36f)),
            waves = listOf(
                WaveDefinition(1, "Outer Bend", listOf(runner(5, 1.55f)), 45),
                WaveDefinition(2, "Double Rush", listOf(runner(8, 1.25f)), 55, offersUpgradeAfterClear = true),
                WaveDefinition(3, "Courtyard Run", listOf(runner(10, 1.1f)), 65)
            ),
            tutorialSteps = emptyList(),
            rewardShards = 70,
            rewardCores = 1
        ),

        // 3. PRISMATIC SPLIT — Prism 3-Colour Dispersion
        CampaignStage(
            stageNumber = 3,
            title = "Prismatic Split",
            subtitle = "Prism Dispersion",
            teachesLabel = "Teaches: Prism 3-Way Chromatic Split",
            objectiveSummary = "Place a Prism inside the West beam to split light into 3 vivid rays covering both shadow lanes.",
            unlockedComponents = listOf(OpticalComponentType.MIRROR, OpticalComponentType.PRISM),
            startingLumen = 135,
            baseGateHp = 120,
            gatePosition = Vec2(1480f, 450f),
            lightSources = listOf(
                LightSource("s3_w", Vec2(85f, 450f), deg(0f), BeamColor.WHITE, 1.18f, 1950f)
            ),
            paths = listOf(
                listOf(Vec2(70f, 220f), Vec2(1100f, 220f), Vec2(1450f, 450f)),
                listOf(Vec2(70f, 680f), Vec2(1100f, 680f), Vec2(1450f, 450f))
            ),
            obstacles = listOf(Obstacle("p3_a", Vec2(950f, 450f), 36f)),
            waves = listOf(
                WaveDefinition(1, "Twin Approach", listOf(runner(4, 1.5f, 0), runner(4, 1.5f, 1, 0.7f)), 45),
                WaveDefinition(2, "Rainbow Sweep", listOf(runner(6, 1.25f, 0), runner(6, 1.25f, 1, 0.5f)), 55, offersUpgradeAfterClear = true),
                WaveDefinition(3, "Cloister Rush", listOf(runner(8, 1.1f, 0), runner(8, 1.1f, 1, 0.4f)), 65)
            ),
            tutorialSteps = listOf(
                TutorialStep(
                    id = "s3_place_prism",
                    stepIndex = 1,
                    totalSteps = 2,
                    title = "Split Light With a Prism",
                    instruction = "Stage a PRISM on the glowing center socket to split the beam into 3 rays, then tap Place.",
                    condition = TutorialCondition.PLACE_PRISM_IN_BEAM,
                    targetComponent = OpticalComponentType.PRISM,
                    highlightWorldPos = WorldConfig.cellCenter(4, 4)
                ),
                TutorialStep(
                    id = "s3_send_wave",
                    stepIndex = 2,
                    totalSteps = 2,
                    title = "Cover Both Lanes",
                    instruction = "Add Mirrors if you want extra reach, then tap SEND WAVE.",
                    condition = TutorialCondition.START_FIRST_WAVE
                )
            ),
            rewardShards = 85,
            rewardCores = 1
        ),

        // 4. TWIN BEAMS — North & South Emitters
        CampaignStage(
            stageNumber = 4,
            title = "Twin Beams",
            subtitle = "Dual Emitters",
            teachesLabel = "Teaches: Combining 2 Light Sources",
            objectiveSummary = "Use both the North and South emitters with Mirrors and Prisms to shut down an S-curve march.",
            unlockedComponents = listOf(OpticalComponentType.MIRROR, OpticalComponentType.PRISM),
            startingLumen = 150,
            baseGateHp = 125,
            gatePosition = Vec2(1480f, 450f),
            lightSources = listOf(
                LightSource("s4_n", Vec2(450f, 75f), deg(90f), BeamColor.WHITE, 1.15f, 1950f),
                LightSource("s4_s", Vec2(950f, 825f), deg(270f), BeamColor.WHITE, 1.15f, 1950f)
            ),
            paths = listOf(
                listOf(Vec2(60f, 220f), Vec2(650f, 220f), Vec2(650f, 650f), Vec2(1150f, 650f), Vec2(1150f, 450f), Vec2(1450f, 450f))
            ),
            obstacles = listOf(Obstacle("p4_a", Vec2(350f, 550f), 36f)),
            waves = listOf(
                WaveDefinition(1, "Dual Patrol", listOf(runner(6, 1.4f)), 50),
                WaveDefinition(2, "Crossing Tide", listOf(runner(9, 1.15f)), 60, offersUpgradeAfterClear = true),
                WaveDefinition(3, "Valley Surge", listOf(runner(12, 0.98f)), 70)
            ),
            tutorialSteps = emptyList(),
            rewardShards = 95,
            rewardCores = 1
        ),

        // 5. SOLAR FOCUS — Focus Lens Tutorial vs Shadow Brutes
        CampaignStage(
            stageNumber = 5,
            title = "Solar Focus",
            subtitle = "Focus Lens Fusion",
            teachesLabel = "Teaches: Fusing 2 Beams vs Brutes",
            objectiveSummary = "Place a Focus Lens where the North and South beams intersect to unleash a Gold super-beam that melts Brute armour.",
            unlockedComponents = listOf(OpticalComponentType.MIRROR, OpticalComponentType.PRISM, OpticalComponentType.FOCUS_LENS),
            startingLumen = 165,
            baseGateHp = 130,
            gatePosition = Vec2(1480f, 450f),
            lightSources = listOf(
                LightSource("s5_n", Vec2(550f, 75f), deg(90f), BeamColor.WHITE, 1.1f, 1950f),
                LightSource("s5_s", Vec2(550f, 825f), deg(270f), BeamColor.WHITE, 1.1f, 1950f)
            ),
            paths = listOf(
                listOf(Vec2(70f, 220f), Vec2(320f, 220f), Vec2(320f, 680f), Vec2(850f, 680f), Vec2(850f, 450f), Vec2(1450f, 450f))
            ),
            obstacles = listOf(
                Obstacle("p5_a", Vec2(1150f, 250f), 36f),
                Obstacle("p5_b", Vec2(1150f, 650f), 36f)
            ),
            waves = listOf(
                WaveDefinition(1, "Armoured Scout", listOf(brute(2, 3.0f), runner(4, 1.4f, delay = 1.6f)), 55),
                WaveDefinition(2, "Heavy Pair", listOf(brute(3, 2.6f), runner(5, 1.2f, delay = 1.2f)), 60, offersUpgradeAfterClear = true),
                WaveDefinition(3, "Iron Column", listOf(brute(4, 2.3f), runner(7, 1.05f, delay = 0.8f)), 70),
                WaveDefinition(4, "Altar Siege", listOf(brute(5, 2.1f), runner(8, 0.95f, delay = 0.8f)), 80)
            ),
            tutorialSteps = listOf(
                TutorialStep(
                    id = "s5_converge_lens",
                    stepIndex = 1,
                    totalSteps = 2,
                    title = "Fuse Both Beams",
                    instruction = "Place a FOCUS LENS where the North & South beams meet and aim it East down the road.",
                    condition = TutorialCondition.CONVERGE_LENS_BEAMS,
                    targetComponent = OpticalComponentType.FOCUS_LENS,
                    highlightWorldPos = WorldConfig.cellCenter(5, 4)
                ),
                TutorialStep(
                    id = "s5_start_wave",
                    stepIndex = 2,
                    totalSteps = 2,
                    title = "Melt Brute Armour",
                    instruction = "Your Converged Gold super-beam shreds Brutes! Tap SEND WAVE.",
                    condition = TutorialCondition.START_FIRST_WAVE
                )
            ),
            rewardShards = 110,
            rewardCores = 2
        ),

        // 6. EMBER CROSSING — West & North Intersection
        CampaignStage(
            stageNumber = 6,
            title = "Ember Crossing",
            subtitle = "Twin-Lane Focus",
            teachesLabel = "Teaches: Redirecting Focused Beams",
            objectiveSummary = "Fuse the West and North emitters at the crossing and bounce light over twin Brute lanes.",
            unlockedComponents = listOf(OpticalComponentType.MIRROR, OpticalComponentType.PRISM, OpticalComponentType.FOCUS_LENS),
            startingLumen = 175,
            baseGateHp = 130,
            gatePosition = Vec2(1480f, 450f),
            lightSources = listOf(
                LightSource("s6_w", Vec2(85f, 450f), deg(0f), BeamColor.WHITE, 1.15f, 1950f),
                LightSource("s6_n", Vec2(650f, 75f), deg(90f), BeamColor.WHITE, 1.12f, 1950f)
            ),
            paths = listOf(
                listOf(Vec2(70f, 220f), Vec2(1150f, 220f), Vec2(1455f, 450f)),
                listOf(Vec2(70f, 680f), Vec2(1150f, 680f), Vec2(1455f, 450f))
            ),
            obstacles = listOf(Obstacle("p6_a", Vec2(450f, 250f), 34f)),
            waves = listOf(
                WaveDefinition(1, "Split Advance", listOf(brute(2, 3.0f, 0), runner(5, 1.3f, 1, 0.8f)), 55),
                WaveDefinition(2, "Twin Iron", listOf(brute(2, 2.7f, 0), brute(2, 2.7f, 1, 1.0f), runner(6, 1.1f, 0, 2.0f)), 65, offersUpgradeAfterClear = true),
                WaveDefinition(3, "Ember Push", listOf(brute(3, 2.4f, 0), brute(3, 2.4f, 1, 0.8f), runner(6, 1.0f, 1, 1.5f)), 75),
                WaveDefinition(4, "Gate Rush", listOf(brute(4, 2.1f, 0), brute(3, 2.2f, 1, 0.8f), runner(8, 0.9f, 0, 1.2f)), 85)
            ),
            tutorialSteps = emptyList(),
            rewardShards = 120,
            rewardCores = 2
        ),

        // 7. FLANKING ANGLES — Splitter Tutorial vs Shield Shades
        CampaignStage(
            stageNumber = 7,
            title = "Flanking Angles",
            subtitle = "Splitter & Shields",
            teachesLabel = "Teaches: Flanking Shield Shades",
            objectiveSummary = "Shield Shades reduce frontal beams! Fork the South beam with a Splitter to strike from the side or rear.",
            unlockedComponents = OpticalComponentType.entries,
            startingLumen = 190,
            baseGateHp = 135,
            gatePosition = Vec2(1480f, 450f),
            lightSources = listOf(
                LightSource("s7_n", Vec2(450f, 75f), deg(90f), BeamColor.WHITE, 1.15f, 1950f),
                LightSource("s7_s", Vec2(950f, 825f), deg(270f), BeamColor.WHITE, 1.15f, 1950f)
            ),
            paths = listOf(
                listOf(Vec2(70f, 450f), Vec2(320f, 450f), Vec2(320f, 220f), Vec2(750f, 220f), Vec2(750f, 650f), Vec2(1180f, 650f), Vec2(1180f, 450f), Vec2(1450f, 450f))
            ),
            obstacles = listOf(Obstacle("p7_a", Vec2(550f, 450f), 36f)),
            waves = listOf(
                WaveDefinition(1, "Shield Scouts", listOf(shield(3, 2.4f), runner(4, 1.3f, delay = 1.6f)), 60),
                WaveDefinition(2, "Phalanx Line", listOf(shield(4, 2.0f), runner(6, 1.1f, delay = 1.0f)), 65, offersUpgradeAfterClear = true),
                WaveDefinition(3, "Shield & Brute", listOf(shield(4, 1.9f), brute(3, 2.5f, delay = 1.4f)), 75),
                WaveDefinition(4, "Crossfire Test", listOf(shield(5, 1.7f), brute(3, 2.3f, delay = 1.0f), runner(7, 0.9f, delay = 2.0f)), 85)
            ),
            tutorialSteps = listOf(
                TutorialStep(
                    id = "s7_place_splitter",
                    stepIndex = 1,
                    totalSteps = 2,
                    title = "Fork With a Splitter",
                    instruction = "Place a SPLITTER on the glowing socket inside the South beam to fire dual 90° rays.",
                    condition = TutorialCondition.PLACE_SPLITTER_IN_BEAM,
                    targetComponent = OpticalComponentType.SPLITTER,
                    highlightWorldPos = WorldConfig.cellCenter(9, 4)
                ),
                TutorialStep(
                    id = "s7_send_wave",
                    stepIndex = 2,
                    totalSteps = 2,
                    title = "Strike From the Side",
                    instruction = "Flanking rays deal bonus damage to Shield Shades! Tap SEND WAVE.",
                    condition = TutorialCondition.START_FIRST_WAVE
                )
            ),
            rewardShards = 135,
            rewardCores = 2
        ),

        // 8. PILLAR MAZE — Creative Angles
        CampaignStage(
            stageNumber = 8,
            title = "Pillar Maze",
            subtitle = "Precision Bounces",
            teachesLabel = "All Optics • Obstacle Sightlines",
            objectiveSummary = "Thread beams around carved courtyard pillars to cover both flanks of the shadow march.",
            unlockedComponents = OpticalComponentType.entries,
            startingLumen = 200,
            baseGateHp = 135,
            gatePosition = Vec2(1480f, 450f),
            lightSources = listOf(
                LightSource("s8_n", Vec2(350f, 75f), deg(90f), BeamColor.WHITE, 1.15f, 1950f),
                LightSource("s8_s", Vec2(1050f, 825f), deg(270f), BeamColor.WHITE, 1.15f, 1950f)
            ),
            paths = listOf(
                listOf(Vec2(70f, 200f), Vec2(750f, 200f), Vec2(750f, 450f), Vec2(1450f, 450f)),
                listOf(Vec2(70f, 700f), Vec2(750f, 700f), Vec2(750f, 450f), Vec2(1450f, 450f))
            ),
            obstacles = listOf(
                Obstacle("p8_a", Vec2(550f, 450f), 36f),
                Obstacle("p8_b", Vec2(1150f, 250f), 36f),
                Obstacle("p8_c", Vec2(1150f, 650f), 36f)
            ),
            waves = listOf(
                WaveDefinition(1, "Maze Scouts", listOf(runner(6, 1.25f, 0), shield(3, 2.2f, 1, 0.8f)), 60),
                WaveDefinition(2, "Twin Hammer", listOf(brute(3, 2.5f, 0), shield(3, 2.0f, 1, 0.8f)), 70, offersUpgradeAfterClear = true),
                WaveDefinition(3, "Pillar Rush", listOf(runner(10, 0.9f, 0), runner(8, 1.0f, 1, 0.5f), brute(2, 2.4f, 0, 2.0f)), 80),
                WaveDefinition(4, "Maze Mastery", listOf(brute(3, 2.2f, 0), shield(4, 1.7f, 1, 0.8f), runner(10, 0.8f, 1, 1.8f)), 90)
            ),
            tutorialSteps = emptyList(),
            rewardShards = 150,
            rewardCores = 3
        ),

        // 9. TRIPLE RAY — First 3-Emitter Campaign Arena
        CampaignStage(
            stageNumber = 9,
            title = "Triple Ray",
            subtitle = "3 Emitters",
            teachesLabel = "3 Light Emitters • Mega Convergence",
            objectiveSummary = "Harness West, North, and South beams simultaneously to vaporize dense armoured waves.",
            unlockedComponents = OpticalComponentType.entries,
            startingLumen = 220,
            baseGateHp = 140,
            gatePosition = Vec2(1485f, 450f),
            lightSources = listOf(
                LightSource("s9_w", Vec2(85f, 450f), deg(0f), BeamColor.WHITE, 1.15f, 1950f),
                LightSource("s9_n", Vec2(550f, 75f), deg(90f), BeamColor.WHITE, 1.15f, 1950f),
                LightSource("s9_s", Vec2(850f, 825f), deg(270f), BeamColor.WHITE, 1.15f, 1950f)
            ),
            paths = listOf(
                listOf(Vec2(70f, 200f), Vec2(1150f, 200f), Vec2(1455f, 450f)),
                listOf(Vec2(70f, 700f), Vec2(1150f, 700f), Vec2(1455f, 450f))
            ),
            obstacles = listOf(Obstacle("p9_a", Vec2(1250f, 450f), 36f)),
            waves = listOf(
                WaveDefinition(1, "Triple Opening", listOf(runner(8, 1.15f, 0), brute(2, 2.7f, 1, 0.8f)), 65),
                WaveDefinition(2, "Shield Column", listOf(shield(4, 1.9f, 0), shield(4, 1.9f, 1, 0.7f)), 70, offersUpgradeAfterClear = true),
                WaveDefinition(3, "Iron Tide", listOf(brute(4, 2.2f, 0), brute(3, 2.3f, 1, 0.9f), runner(8, 0.9f, 0, 1.8f)), 80),
                WaveDefinition(4, "Prism Storm", listOf(runner(12, 0.8f, 0), runner(12, 0.8f, 1, 0.4f), shield(4, 1.7f, 0, 2.0f)), 90, offersUpgradeAfterClear = true),
                WaveDefinition(5, "Triple Finale", listOf(brute(4, 2.0f, 0), shield(5, 1.6f, 1, 0.8f), runner(12, 0.75f, 0, 2.2f)), 100)
            ),
            tutorialSteps = emptyList(),
            rewardShards = 165,
            rewardCores = 3
        ),

        // 10. MIRROR CITADEL — Twin Fortress
        CampaignStage(
            stageNumber = 10,
            title = "Mirror Citadel",
            subtitle = "Twin Lanes",
            teachesLabel = "Fortress Defence • All Enemies",
            objectiveSummary = "Dual shadow lanes converge into the Citadel mouth. Build layered crossfire across all 3 emitters.",
            unlockedComponents = OpticalComponentType.entries,
            startingLumen = 235,
            baseGateHp = 145,
            gatePosition = Vec2(1485f, 450f),
            lightSources = listOf(
                LightSource("s10_n1", Vec2(450f, 75f), deg(90f), BeamColor.WHITE, 1.18f, 1950f),
                LightSource("s10_s1", Vec2(750f, 825f), deg(270f), BeamColor.WHITE, 1.18f, 1950f),
                LightSource("s10_n2", Vec2(1050f, 75f), deg(90f), BeamColor.WHITE, 1.15f, 1950f)
            ),
            paths = listOf(
                listOf(Vec2(70f, 210f), Vec2(650f, 210f), Vec2(850f, 340f), Vec2(1200f, 340f), Vec2(1455f, 450f)),
                listOf(Vec2(70f, 690f), Vec2(650f, 690f), Vec2(850f, 560f), Vec2(1200f, 560f), Vec2(1455f, 450f))
            ),
            obstacles = listOf(
                Obstacle("p10_a", Vec2(250f, 450f), 36f),
                Obstacle("p10_b", Vec2(1050f, 450f), 36f)
            ),
            waves = listOf(
                WaveDefinition(1, "Citadel Approach", listOf(runner(8, 1.05f, 0), runner(8, 1.05f, 1, 0.5f)), 70),
                WaveDefinition(2, "Iron Gate", listOf(brute(3, 2.3f, 0), shield(4, 1.8f, 1, 0.8f)), 75, offersUpgradeAfterClear = true),
                WaveDefinition(3, "Dual Phalanx", listOf(shield(5, 1.7f, 0), shield(5, 1.7f, 1, 0.6f)), 85),
                WaveDefinition(4, "Heavy Siege", listOf(brute(4, 2.0f, 0), brute(4, 2.0f, 1, 0.8f), runner(10, 0.85f, 0, 2.0f)), 95, offersUpgradeAfterClear = true),
                WaveDefinition(5, "Citadel Peak", listOf(brute(5, 1.9f, 0), shield(5, 1.55f, 1, 0.7f), runner(14, 0.72f, 0, 1.8f)), 110)
            ),
            tutorialSteps = emptyList(),
            rewardShards = 180,
            rewardCores = 4
        ),

        // 11. PRISM VAULT — Winding Chromatic Gauntlet
        CampaignStage(
            stageNumber = 11,
            title = "Prism Vault",
            subtitle = "Chromatic Vault",
            teachesLabel = "High-Density Winding Corridor",
            objectiveSummary = "Three angled emitters overlook a long winding vault. Combine Prisms and Focus Lenses for maximum uptime.",
            unlockedComponents = OpticalComponentType.entries,
            startingLumen = 250,
            baseGateHp = 150,
            gatePosition = Vec2(1485f, 450f),
            lightSources = listOf(
                LightSource("s11_w", Vec2(85f, 450f), deg(0f), BeamColor.WHITE, 1.2f, 1950f),
                LightSource("s11_n", Vec2(650f, 75f), deg(90f), BeamColor.WHITE, 1.18f, 1950f),
                LightSource("s11_s", Vec2(1050f, 825f), deg(270f), BeamColor.WHITE, 1.18f, 1950f)
            ),
            paths = listOf(
                listOf(Vec2(70f, 200f), Vec2(450f, 200f), Vec2(450f, 650f), Vec2(850f, 650f), Vec2(850f, 220f), Vec2(1250f, 220f), Vec2(1250f, 450f), Vec2(1455f, 450f))
            ),
            obstacles = listOf(Obstacle("p11_a", Vec2(650f, 450f), 34f)),
            waves = listOf(
                WaveDefinition(1, "Vault Scouts", listOf(runner(10, 0.95f), shield(3, 2.0f, delay = 1.5f)), 75),
                WaveDefinition(2, "Vault Guard", listOf(brute(4, 2.1f), shield(4, 1.8f, delay = 1.2f)), 85, offersUpgradeAfterClear = true),
                WaveDefinition(3, "Chromatic Rush", listOf(runner(18, 0.65f), brute(3, 2.1f, delay = 2.0f)), 90),
                WaveDefinition(4, "Twin Shields", listOf(shield(7, 1.45f), brute(4, 2.0f, delay = 1.5f)), 100, offersUpgradeAfterClear = true),
                WaveDefinition(5, "Vault Finale", listOf(brute(5, 1.8f), shield(6, 1.45f, delay = 1.0f), runner(14, 0.65f, delay = 2.0f)), 120)
            ),
            tutorialSteps = emptyList(),
            rewardShards = 200,
            rewardCores = 5
        ),

        // 12. GRAND BASTION — Epic 3-Emitter Finale
        CampaignStage(
            stageNumber = 12,
            title = "Grand Bastion",
            subtitle = "Final Citadel",
            teachesLabel = "Grand Finale • 3 Emitters • 6 Waves",
            objectiveSummary = "Put every optic and upgrade together across 3 synchronized emitters to claim total victory!",
            unlockedComponents = OpticalComponentType.entries,
            startingLumen = 270,
            baseGateHp = 160,
            gatePosition = Vec2(1485f, 450f),
            lightSources = listOf(
                LightSource("s12_w", Vec2(85f, 450f), deg(0f), BeamColor.WHITE, 1.22f, 2000f),
                LightSource("s12_n", Vec2(550f, 75f), deg(90f), BeamColor.WHITE, 1.22f, 2000f),
                LightSource("s12_s", Vec2(950f, 825f), deg(270f), BeamColor.WHITE, 1.22f, 2000f)
            ),
            paths = listOf(
                listOf(Vec2(70f, 190f), Vec2(450f, 190f), Vec2(680f, 290f), Vec2(1150f, 290f), Vec2(1455f, 450f)),
                listOf(Vec2(70f, 710f), Vec2(450f, 710f), Vec2(680f, 610f), Vec2(1150f, 610f), Vec2(1455f, 450f))
            ),
            obstacles = listOf(
                Obstacle("p12_a", Vec2(1250f, 250f), 34f),
                Obstacle("p12_b", Vec2(1250f, 650f), 34f)
            ),
            waves = listOf(
                WaveDefinition(1, "Outer Tide", listOf(runner(10, 0.95f, 0), runner(10, 0.95f, 1, 0.45f)), 80),
                WaveDefinition(2, "Shield Vanguard", listOf(shield(5, 1.7f, 0), shield(5, 1.7f, 1, 0.6f)), 85, offersUpgradeAfterClear = true),
                WaveDefinition(3, "Iron March", listOf(brute(4, 2.0f, 0), brute(4, 2.0f, 1, 0.8f), runner(10, 0.8f, 0, 2.0f)), 95),
                WaveDefinition(4, "Twin Storm", listOf(runner(16, 0.65f, 0), runner(16, 0.65f, 1, 0.4f), shield(4, 1.6f, 0, 1.8f)), 105, offersUpgradeAfterClear = true),
                WaveDefinition(5, "Eclipse Herald", listOf(brute(5, 1.8f, 0), shield(6, 1.45f, 1, 0.7f), runner(12, 0.7f, 0, 1.8f)), 115),
                WaveDefinition(6, "Final Convergence", listOf(brute(6, 1.65f, 0), brute(6, 1.65f, 1, 0.7f), shield(6, 1.35f, 0, 1.4f), shield(6, 1.35f, 1, 2.0f), runner(16, 0.6f, 0, 2.8f)), 140)
            ),
            tutorialSteps = emptyList(),
            rewardShards = 260,
            rewardCores = 8
        )
    )

    fun getStage(stageNumber: Int): CampaignStage =
        stages.firstOrNull { it.stageNumber == stageNumber } ?: stages.first()

    fun generateEndlessWave(waveNumber: Int): WaveDefinition {
        val isSurgeWave = waveNumber % 5 == 0
        val intervalBase = (1.28f - waveNumber * 0.035f).coerceAtLeast(0.45f)
        val bruteInterval = (2.15f - waveNumber * 0.042f).coerceAtLeast(1.1f)
        val shadeInterval = (1.85f - waveNumber * 0.032f).coerceAtLeast(0.95f)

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
                    WaveSpawnGroup(EnemyType.SHADOW_RUNNER, rCount / 2, (intervalBase * 0.85f).coerceAtLeast(0.38f), pathIndex = 0),
                    WaveSpawnGroup(EnemyType.SHADOW_RUNNER, rCount / 2, (intervalBase * 0.85f).coerceAtLeast(0.38f), pathIndex = 1, startDelaySeconds = 0.45f),
                    WaveSpawnGroup(EnemyType.SHADOW_BRUTE, bCount, bruteInterval, pathIndex = 0, startDelaySeconds = 1.4f),
                    WaveSpawnGroup(EnemyType.SHADOW_BRUTE, bCount, bruteInterval, pathIndex = 1, startDelaySeconds = 2.0f),
                    WaveSpawnGroup(EnemyType.SHIELD_SHADE, sCount, shadeInterval, pathIndex = waveNumber % 2, startDelaySeconds = 2.8f)
                )
            }

            waveNumber == 1 -> {
                "Opening Sweep" to listOf(
                    WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 5, 1.4f, pathIndex = 0),
                    WaveSpawnGroup(EnemyType.SHADOW_RUNNER, 5, 1.4f, pathIndex = 1, startDelaySeconds = 0.7f)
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
                    WaveSpawnGroup(EnemyType.SHADOW_RUNNER, runners / 2, (intervalBase * 0.74f).coerceAtLeast(0.36f), pathIndex = 0),
                    WaveSpawnGroup(EnemyType.SHADOW_RUNNER, runners / 2, (intervalBase * 0.74f).coerceAtLeast(0.36f), pathIndex = 1, startDelaySeconds = 0.35f),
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

        val bonusLumen = if (isSurgeWave) 50 + waveNumber * 6 else 0
        return WaveDefinition(
            waveNumber = waveNumber,
            title = title,
            groups = groups,
            clearRewardLumen = 55 + waveNumber * 8 + bonusLumen,
            offersUpgradeAfterClear = isSurgeWave || waveNumber % 2 == 0
        )
    }

    /** Dedicated 3-Emitter Endless Sanctum courtyard with grid-aligned fusion intersections. */
    fun createEndlessStage(): CampaignStage = CampaignStage(
        stageNumber = 0,
        title = "Endless Sanctum",
        subtitle = "3 Emitters • Infinite Waves",
        teachesLabel = "Survive Infinite Waves • Surge Bosses Every 5 Waves",
        objectiveSummary = "Harness 3 grid-aligned emitters across twin shadow lanes. Upgrade every 2 waves and endure Eclipse Surges.",
        unlockedComponents = OpticalComponentType.entries,
        startingLumen = 240,
        baseGateHp = 150,
        gatePosition = Vec2(1485f, 450f),
        lightSources = listOf(
            LightSource("src_endless_west", Vec2(85f, 450f), deg(0f), BeamColor.WHITE, 1.18f, 1950f),
            LightSource("src_endless_north", Vec2(550f, 75f), deg(90f), BeamColor.WHITE, 1.16f, 1950f),
            LightSource("src_endless_south", Vec2(950f, 825f), deg(270f), BeamColor.WHITE, 1.16f, 1950f)
        ),
        paths = listOf(
            listOf(Vec2(70f, 190f), Vec2(450f, 190f), Vec2(680f, 290f), Vec2(1150f, 290f), Vec2(1455f, 450f)),
            listOf(Vec2(70f, 710f), Vec2(450f, 710f), Vec2(680f, 610f), Vec2(1150f, 610f), Vec2(1455f, 450f))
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
